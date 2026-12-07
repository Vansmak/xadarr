package com.arflix.tv.music

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.arflix.tv.util.settingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

// Synced through the settings blob like the HA keys (see CloudSyncRepository), so logging in on
// one device sets up Music on every device. Only the long-lived token is kept, never the password.
val MA_URL_KEY = stringPreferencesKey("ma_url")
val MA_TOKEN_KEY = stringPreferencesKey("ma_token")
val MA_SERVER_ID_KEY = stringPreferencesKey("ma_server_id")
val MA_USERNAME_KEY = stringPreferencesKey("ma_username")
// Per device on purpose (not synced): each TV remembers which zone it last controlled.
val MA_SELECTED_PLAYER_KEY = stringPreferencesKey("ma_selected_player")
// Playlists left out of the guide's Music group (JSON array of MA uris). Synced like the keys above.
val MA_GUIDE_HIDDEN_PLAYLISTS_KEY = stringPreferencesKey("ma_guide_hidden_playlists")

const val MA_DEFAULT_URL = "http://192.168.254.205:8095"

/**
 * Everything in `com.arflix.tv.music` is self-contained on purpose: it depends only on
 * DataStore, OkHttp and Hilt, never on other Xadarr features, so it can be lifted into a
 * standalone Music Assistant remote app for devices that don't run full Xadarr. The Xadarr
 * glue (nav entry, Settings rows, settings-blob sync) lives outside this package.
 *
 * Music Assistant client — a remote control only. Every call is a command to the MA server,
 * which plays on the Sonos speakers itself; nothing here ever opens an audio stream on this
 * device.
 *
 * One WebSocket (`/ws`) is shared by every caller and only held open while something has
 * [acquire]d it (the Music screen). The first message after connecting must be `auth`, and
 * every command carries a `message_id` that its reply echoes back. Events (`player_updated`,
 * `queue_updated`, ...) arrive unprompted on the same socket and are re-emitted on [events].
 */
@Singleton
class MusicAssistantRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    enum class ConnectionState { NOT_CONFIGURED, CONNECTING, CONNECTED, OFFLINE, AUTH_FAILED }

    data class Event(val name: String, val objectId: String?, val data: Any?)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private val _state = MutableStateFlow(ConnectionState.NOT_CONFIGURED)
    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 64)
    val events: SharedFlow<Event> = _events.asSharedFlow()

    private val pending = ConcurrentHashMap<String, CompletableDeferred<Any?>>()
    private val nextId = AtomicInteger(1)
    private val users = AtomicInteger(0)
    private var socket: WebSocket? = null
    private var connectJob: Job? = null
    @Volatile private var baseUrl: String = ""
    // Whether the most recent [request] got a 2xx — commands like play_media succeed with a null
    // result, so the return value alone can't tell success from failure.
    @Volatile private var lastRequestOk = false

    val isConfigured: Flow<Boolean> = context.settingsDataStore.data
        .map { !it[MA_URL_KEY].isNullOrBlank() && !it[MA_TOKEN_KEY].isNullOrBlank() }
        .distinctUntilChanged()

    fun baseUrl(): String = baseUrl

    // ── Login ────────────────────────────────────────────────────────────────

    /**
     * Logs in with username/password, swaps the 30-day session token for a long-lived one
     * (`auth/token/create`) and stores that. Returns null on success, else a readable error.
     */
    suspend fun login(rawUrl: String, username: String, password: String): String? = withContext(Dispatchers.IO) {
        val url = normalizeUrl(rawUrl)
        try {
            val info = httpGet("$url/info") ?: return@withContext "Can't reach Music Assistant at $url"
            val serverId = info.optString("server_id")
            val loginBody = JSONObject()
                .put("credentials", JSONObject().put("username", username).put("password", password))
                .put("device_name", "Xadarr (${android.os.Build.MODEL})")
            val login = httpPost("$url/auth/login", loginBody, token = null)
            if (login == null || !login.optBoolean("success")) {
                return@withContext login?.optString("error")?.takeIf { it.isNotBlank() } ?: "Wrong username or password"
            }
            val sessionToken = login.optString("token")
            val tokenReply = httpPost(
                "$url/api",
                JSONObject().put("command", "auth/token/create")
                    .put("args", JSONObject().put("name", "Xadarr (${android.os.Build.MODEL})")),
                token = sessionToken,
            )
            // /api returns the command result directly — here a bare JSON string.
            val longLived = tokenReply?.optString("__raw")?.trim('"')?.takeIf { it.isNotBlank() } ?: sessionToken
            context.settingsDataStore.edit {
                it[MA_URL_KEY] = url
                it[MA_TOKEN_KEY] = longLived
                it[MA_SERVER_ID_KEY] = serverId
                it[MA_USERNAME_KEY] = username
            }
            if (users.get() > 0) reconnectNow()
            null
        } catch (e: Exception) {
            Log.w(TAG, "login failed", e)
            e.message ?: "Login failed"
        }
    }

    suspend fun saveUrl(rawUrl: String) {
        context.settingsDataStore.edit { it[MA_URL_KEY] = normalizeUrl(rawUrl) }
    }

    suspend fun logout() {
        context.settingsDataStore.edit {
            it.remove(MA_TOKEN_KEY)
            it.remove(MA_SERVER_ID_KEY)
            it.remove(MA_USERNAME_KEY)
        }
        disconnect()
        _state.value = ConnectionState.NOT_CONFIGURED
    }

    /** The room every Music surface controls; picking one anywhere moves the others too. */
    val selectedPlayerIdFlow: Flow<String?> = context.settingsDataStore.data
        .map { it[MA_SELECTED_PLAYER_KEY]?.takeIf { id -> id.isNotBlank() } }
        .distinctUntilChanged()

    suspend fun selectedPlayerId(): String? =
        context.settingsDataStore.data.first()[MA_SELECTED_PLAYER_KEY]?.takeIf { it.isNotBlank() }

    suspend fun saveSelectedPlayerId(id: String) {
        context.settingsDataStore.edit { it[MA_SELECTED_PLAYER_KEY] = id }
    }

    /**
     * The room this TV is in (Xadarr Music asks once). SharedPreferences, not the settings
     * DataStore: it belongs to this device and must never ride along in a settings sync.
     */
    fun homeRoomId(): String? =
        context.getSharedPreferences(HOME_ROOM_PREFS, Context.MODE_PRIVATE).getString(HOME_ROOM_KEY, null)?.takeIf { it.isNotBlank() }

    fun saveHomeRoomId(id: String) {
        context.getSharedPreferences(HOME_ROOM_PREFS, Context.MODE_PRIVATE).edit().putString(HOME_ROOM_KEY, id).apply()
    }

    // ── Connection lifecycle ────────────────────────────────────────────────

    fun acquire() {
        if (users.incrementAndGet() == 1) startConnectLoop()
    }

    fun release() {
        if (users.decrementAndGet() <= 0) {
            users.set(0)
            connectJob?.cancel()
            connectJob = null
            disconnect()
        }
    }

    fun reconnectNow() {
        disconnect()
        connectJob?.cancel()
        startConnectLoop()
    }

    private fun startConnectLoop() {
        connectJob = scope.launch {
            val backoffMs = longArrayOf(2_000, 5_000, 15_000, 30_000)
            var attempt = 0
            while (users.get() > 0) {
                val result = connectOnce()
                if (result == ConnectionState.NOT_CONFIGURED || result == ConnectionState.AUTH_FAILED) {
                    _state.value = result
                    // Wait for the stored URL/token to change (a new login) instead of hammering
                    // the server; drop(1) skips the current value, which is the one that just failed.
                    context.settingsDataStore.data
                        .map { it[MA_URL_KEY] to it[MA_TOKEN_KEY] }
                        .distinctUntilChanged()
                        .drop(1)
                        .first()
                    continue
                }
                if (result == ConnectionState.CONNECTED) attempt = 0
                // connectOnce returns once the socket has closed; back off and retry.
                if (users.get() <= 0) break
                _state.value = ConnectionState.OFFLINE
                delay(backoffMs[attempt.coerceAtMost(backoffMs.size - 1)])
                attempt++
            }
        }
    }

    /** Connects, authenticates and suspends until the socket closes. */
    private suspend fun connectOnce(): ConnectionState {
        val prefs = context.settingsDataStore.data.first()
        val url = prefs[MA_URL_KEY]?.takeIf { it.isNotBlank() }?.let(::normalizeUrl)
        val token = prefs[MA_TOKEN_KEY]?.takeIf { it.isNotBlank() }
        if (url == null || token == null) return ConnectionState.NOT_CONFIGURED
        baseUrl = url
        _state.value = ConnectionState.CONNECTING

        // Don't hand our token to a different server that happens to answer at this address.
        val expectedServerId = prefs[MA_SERVER_ID_KEY].orEmpty()
        val info = runCatching { httpGet("$url/info") }.getOrNull() ?: return ConnectionState.OFFLINE
        if (expectedServerId.isNotBlank() && info.optString("server_id") != expectedServerId) {
            Log.w(TAG, "server_id mismatch at $url — refusing to send token")
            return ConnectionState.AUTH_FAILED
        }

        val closed = CompletableDeferred<Unit>()
        val wsUrl = url.replaceFirst("http", "ws") + "/ws"
        val ws = client.newWebSocket(Request.Builder().url(wsUrl).build(), object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) = handleMessage(text)
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w(TAG, "socket failure: ${t.message}")
                failPending(t)
                closed.complete(Unit)
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                failPending(IllegalStateException("closed"))
                closed.complete(Unit)
            }
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }
        })
        socket = ws

        val authOk = try {
            val reply = sendRaw("auth", JSONObject().put("token", token), timeoutMs = 8_000)
            (reply as? JSONObject)?.optBoolean("authenticated") == true
        } catch (e: Exception) {
            Log.w(TAG, "auth failed: ${e.message}")
            if (closed.isCompleted) return ConnectionState.OFFLINE
            false
        }
        if (!authOk) {
            ws.close(1000, null)
            socket = null
            return ConnectionState.AUTH_FAILED
        }
        _state.value = ConnectionState.CONNECTED
        _events.tryEmit(Event(EVENT_CONNECTED, null, null))
        closed.await()
        socket = null
        return ConnectionState.CONNECTED
    }

    private fun disconnect() {
        socket?.close(1000, null)
        socket = null
        failPending(IllegalStateException("disconnected"))
    }

    private fun failPending(t: Throwable) {
        pending.values.forEach { it.completeExceptionally(t) }
        pending.clear()
    }

    private fun handleMessage(text: String) {
        val msg = runCatching { JSONObject(text) }.getOrNull() ?: return
        val id = msg.optString("message_id").takeIf { it.isNotBlank() }
        if (id != null) {
            val waiter = pending.remove(id) ?: return
            if (msg.has("error_code") || msg.has("error")) {
                waiter.completeExceptionally(
                    IllegalStateException(msg.optString("details").ifBlank { msg.optString("error", "error ${msg.opt("error_code")}") })
                )
            } else {
                waiter.complete(msg.opt("result").takeUnless { it == JSONObject.NULL })
            }
            return
        }
        val event = msg.optString("event").takeIf { it.isNotBlank() } ?: return
        _events.tryEmit(
            Event(event, msg.optString("object_id").takeIf { it.isNotBlank() }, msg.opt("data").takeUnless { it == JSONObject.NULL })
        )
    }

    // ── Commands ─────────────────────────────────────────────────────────────

    /** Runs an MA command over the socket and returns its `result` (JSONObject/JSONArray/primitive/null). */
    suspend fun command(name: String, args: JSONObject = JSONObject()): Any? {
        if (_state.value != ConnectionState.CONNECTED) throw IllegalStateException("Not connected")
        return sendRaw(name, args)
    }

    /** Fire-and-forget variant for controls; failures are logged, not thrown. */
    fun fire(name: String, args: JSONObject) {
        scope.launch {
            runCatching { command(name, args) }.onFailure { Log.w(TAG, "$name failed: ${it.message}") }
        }
    }

    private suspend fun sendRaw(name: String, args: JSONObject, timeoutMs: Long = 15_000): Any? {
        val ws = socket ?: throw IllegalStateException("No socket")
        val id = nextId.getAndIncrement().toString()
        val waiter = CompletableDeferred<Any?>()
        pending[id] = waiter
        val sent = ws.send(JSONObject().put("message_id", id).put("command", name).put("args", args).toString())
        if (!sent) {
            pending.remove(id)
            throw IllegalStateException("send failed")
        }
        return try {
            withTimeout(timeoutMs) { waiter.await() }
        } finally {
            pending.remove(id)
        }
    }

    /**
     * One-shot command over MA's HTTP RPC endpoint (`POST /api`), for callers that just need an
     * answer and shouldn't hold the WebSocket open (e.g. the live guide's Music channels).
     * Returns null when MA isn't set up or the call fails.
     */
    suspend fun request(name: String, args: JSONObject = JSONObject()): Any? = withContext(Dispatchers.IO) {
        val prefs = context.settingsDataStore.data.first()
        val url = prefs[MA_URL_KEY]?.takeIf { it.isNotBlank() }?.let(::normalizeUrl) ?: return@withContext null
        val token = prefs[MA_TOKEN_KEY]?.takeIf { it.isNotBlank() } ?: return@withContext null
        baseUrl = url
        lastRequestOk = false
        runCatching {
            val req = Request.Builder().url("$url/api")
                .post(JSONObject().put("command", name).put("args", args).toString().toRequestBody("application/json".toMediaType()))
                .header("Authorization", "Bearer $token")
                .build()
            client.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                lastRequestOk = resp.isSuccessful
                if (!resp.isSuccessful || text.isBlank()) return@use null
                val value = org.json.JSONTokener(text).nextValue()
                if (value is JSONObject && value.has("error_code")) {
                    lastRequestOk = false
                    Log.w(TAG, "$name error: ${value.optString("details")}")
                    null
                } else value.takeUnless { it == JSONObject.NULL }
            }
        }.onFailure { Log.w(TAG, "$name failed: ${it.message}") }.getOrNull()
    }

    /**
     * The library's playlists (Spotify's included), most recently played first -- MA keeps the
     * play log, so the order is the same on every device (Joe, 2026-10-12: "sorted esp on the
     * guide by last used"). Empty when MA isn't set up.
     */
    suspend fun playlists(): List<MaMediaItem> {
        val arr = request("music/playlists/library_items", JSONObject().put("limit", 500).put("order_by", "last_played_desc")) as? JSONArray
        return MaParse.mediaItems(arr, this)
    }

    /** The first [limit] tracks of a playlist, in playlist order, plus its song count and length. */
    suspend fun playlistTracks(uri: String, limit: Int = 40): MaPlaylistTracks? {
        // MA uris are "<provider>://playlist/<item_id>".
        val provider = uri.substringBefore("://", "").ifBlank { return null }
        val itemId = uri.substringAfterLast("/").ifBlank { return null }
        val arr = request(
            "music/playlists/playlist_tracks",
            JSONObject().put("item_id", itemId).put("provider_instance_id_or_domain", provider),
        ) as? JSONArray ?: return null
        val total = (0 until arr.length()).sumOf { arr.optJSONObject(it)?.optLong("duration", 0L) ?: 0L }
        val tracks = (0 until minOf(arr.length(), limit)).mapNotNull { i -> arr.optJSONObject(i)?.let { MaParse.track(it, this) } }
        return MaPlaylistTracks(tracks, arr.length(), total)
    }

    /** Replaces a zone's queue with exactly these tracks, in order. */
    suspend fun playTracks(playerId: String, uris: List<String>): Boolean {
        if (uris.isEmpty()) return false
        val ok = request(
            "player_queues/play_media",
            JSONObject().put("queue_id", playerId).put("media", JSONArray(uris)).put("option", "replace"),
        ) != null || lastRequestOk
        if (ok) saveSelectedPlayerId(playerId)
        return ok
    }

    /** Jumps a zone's queue to one of its items (a song cell from that zone's live lineup). */
    suspend fun playQueueItem(queueId: String, queueItemId: String): Boolean =
        request("player_queues/play_index", JSONObject().put("queue_id", queueId).put("index", queueItemId)) != null || lastRequestOk

    /** One-shot HTTP command for guide controls (play/pause, next, volume, transfer). */
    suspend fun send(name: String, args: JSONObject): Boolean = request(name, args) != null || lastRequestOk

    /**
     * Frees MA's Spotify stream before playing on [targetId] (see [roomClashFor]): stops
     * [stopIds], or groups [targetId] under [joinLeaderId] so both rooms share one stream.
     * Returns the queue to play on -- the leader when grouping.
     */
    suspend fun clearWayFor(targetId: String, stopIds: List<String>, joinLeaderId: String?): String {
        stopIds.forEach { send("player_queues/stop", JSONObject().put("queue_id", it)) }
        if (joinLeaderId != null) {
            setGrouped(joinLeaderId, targetId, true)
            // Sonos takes a moment to regroup before the leader's queue covers the new room.
            kotlinx.coroutines.delay(1_500)
            return joinLeaderId
        }
        return targetId
    }

    /** Moves a queue -- songs and position -- to another zone; the source zone stops. */
    suspend fun transferQueue(sourceQueueId: String, targetQueueId: String, autoPlay: Boolean? = null): Boolean =
        send("player_queues/transfer", JSONObject().put("source_queue_id", sourceQueueId).put("target_queue_id", targetQueueId)
            .apply { if (autoPlay != null) put("auto_play", autoPlay) })

    /** Every zone that's playing or paused, with its queue from the current song on. */
    suspend fun playingLineups(limit: Int = 40): List<MaLineup> {
        val queues = request("player_queues/all") as? JSONArray ?: return emptyList()
        return (0 until queues.length()).mapNotNull { queues.optJSONObject(it) }
            .filter { it.optString("state") == "playing" || it.optString("state") == "paused" }
            .mapNotNull { q ->
                val queueId = q.optString("queue_id").ifBlank { return@mapNotNull null }
                val items = request(
                    "player_queues/items",
                    JSONObject().put("queue_id", queueId).put("limit", limit).put("offset", q.optInt("current_index", 0)),
                ) as? JSONArray ?: return@mapNotNull null
                val tracks = (0 until items.length()).mapNotNull { i ->
                    val item = items.optJSONObject(i) ?: return@mapNotNull null
                    val image = imageUrl(item.optJSONObject("image"))
                    val track = item.optJSONObject("media_item")?.let { MaParse.track(it, this, item.optString("name"), image) }
                        ?: MaTrack(item.optString("name"), null, null, 0, image)
                    track.copy(
                        durationSec = track.durationSec.takeIf { it > 0 } ?: item.optInt("duration", 0),
                        queueItemId = item.optString("queue_item_id").takeIf { it.isNotBlank() },
                    )
                }
                // Anchored on this device's clock, not MA's timestamp: the hosts' clocks drift.
                val elapsedMs = (q.optDouble("elapsed_time", 0.0) * 1000).toLong()
                MaLineup(
                    queueId = queueId,
                    zoneName = q.optString("display_name"),
                    sourceUri = q.optJSONArray("sources")?.optJSONObject(0)?.optString("uri")?.takeIf { it.isNotBlank() },
                    tracks = tracks,
                    currentStartMillis = System.currentTimeMillis() - elapsedMs,
                    paused = q.optString("state") == "paused",
                )
            }
    }

    /** Songs, artists, albums and playlists matching [query], across every MA provider (Spotify included). */
    suspend fun searchMusic(query: String, limit: Int = 5): List<MaMediaItem> {
        val res = request(
            "music/search",
            JSONObject().put("search_query", query).put("limit", limit)
                .put("media_types", JSONArray(listOf("track", "artist", "album", "playlist"))),
        ) as? JSONObject ?: return emptyList()
        return listOf("tracks", "artists", "albums", "playlists").flatMap { MaParse.mediaItems(res.optJSONArray(it), this) }
    }

    /** Zones that can be played to, same filtering as the Music screen's zone list. */
    suspend fun zones(): List<MaPlayer> = speakers().filter { it.visible }

    /** Every available Sonos speaker, grouped ones included (zones() hides those under their leader). */
    suspend fun speakers(): List<MaPlayer> {
        val arr = request("players/all") as? JSONArray ?: return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.let { o -> MaParse.player(o, this) } }
            .mergeSameNameRooms()
            .filter { it.isSpeaker && it.name.isNotBlank() }
            .map { if (it.isThisDevice) it.copy(name = "This phone") else it }
            .sortedBy { it.name.lowercase() }
    }

    /** Adds [memberId] to [leaderId]'s group, or takes it out. */
    suspend fun setGrouped(leaderId: String, memberId: String, grouped: Boolean): Boolean {
        val args = JSONObject().put("target_player", leaderId)
            .put(if (grouped) "player_ids_to_add" else "player_ids_to_remove", JSONArray().put(memberId))
        return request("players/cmd/set_members", args) != null || lastRequestOk
    }

    /**
     * Starts [uri] on [playerId], replacing whatever it was playing. Returns false on failure.
     * [radio] asks MA for its endless radio seeded from [uri] (similar tracks, no repeats)
     * instead of just the item itself.
     */
    suspend fun playOn(playerId: String, uri: String, radio: Boolean = false, startItem: String? = null): Boolean {
        val args = JSONObject().put("queue_id", playerId).put("media", JSONArray().put(uri)).put("option", "replace")
            .put("radio_mode", radio)
        // Start a playlist partway in, at this track, and carry on from there.
        if (startItem != null) args.put("start_item", startItem)
        // Playlists and artists play shuffled -- "random should be random after all" (Joe,
        // 2026-10-12: random200 restarted from its first song). A picked song still plays
        // first. Albums and single songs play in order. MA keeps shuffle per queue, so it's set
        // every time rather than left over from the last thing played.
        val shuffle = !radio && ("://playlist/" in uri || "://artist/" in uri)
        request("player_queues/shuffle", JSONObject().put("queue_id", playerId).put("shuffle_enabled", shuffle))
        val ok = request("player_queues/play_media", args) != null || lastRequestOk
        if (ok) saveSelectedPlayerId(playerId)
        return ok
    }

    // ── Images ───────────────────────────────────────────────────────────────

    /** What the music screensaver says about an artist: genres, mood, and a one-line who-they-are. */
    data class ArtistInfo(val genres: List<String>, val mood: String?, val blurb: String?)

    private val artistInfoCache = HashMap<String, ArtistInfo>()

    /**
     * An artist's genres, mood and a short blurb (the first clause of MA's bio, from TheAudioDB /
     * MusicBrainz metadata), for the music screensaver. Cached per artist; null when the lookup fails.
     */
    suspend fun artistInfo(uri: String): ArtistInfo? {
        synchronized(artistInfoCache) { artistInfoCache[uri] }?.let { return it }
        val artist = runCatching { command("music/item_by_uri", JSONObject().put("uri", uri)) as? JSONObject }.getOrNull()
            ?: return null
        val meta = artist.optJSONObject("metadata")
        val genresArr = meta?.optJSONArray("genres")
        val genres = (0 until (genresArr?.length() ?: 0)).mapNotNull { genresArr?.optString(it)?.trim()?.takeIf { g -> g.isNotBlank() } }
            .map { g -> g.split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } } }
            .distinctBy { it.lowercase() }.take(3)
        val mood = meta?.optString("mood")?.takeIf { it.isNotBlank() && it != "null" }
        val info = ArtistInfo(genres, mood, blurb(artist.optString("name"), meta?.optString("description")))
        synchronized(artistInfoCache) { artistInfoCache[uri] = info }
        return info
    }

    /** "The Verve were an English rock band formed in 1989 in Wigan by ..." -> "English rock band formed in 1989 in Wigan". */
    private fun blurb(name: String, description: String?): String? {
        val first = description?.takeIf { it.isNotBlank() && it != "null" }
            ?.substringBefore(". ")?.substringBefore("\n")?.trim() ?: return null
        var text = first.replace(Regex("^" + Regex.escape(name) + "\\s+(is|was|are|were)\\s+(an?|the)\\s+", RegexOption.IGNORE_CASE), "")
        if (text == first) return null // not a "<name> is a ..." sentence; usually reads badly cut down
        text = text.substringBefore(" by ").substringBefore(" consisting of ").substringBefore(" featuring ")
            .substringBefore(" (").trimEnd(',', ';', '.', ' ')
        if (text.length > 80) text = text.take(80).substringBeforeLast(' ') + "…"
        return text.replaceFirstChar { it.uppercase() }.takeIf { it.length >= 8 }
    }

    /**
     * Turns an MA image reference into a URL Coil can load. Remotely-accessible images
     * (Spotify's CDN, etc.) are used directly; everything else goes through MA's imageproxy.
     */
    fun imageUrl(image: JSONObject?, size: Int = 500): String? {
        if (image == null) return null
        val path = image.optString("path")
        if (image.optBoolean("remotely_accessible") && path.startsWith("http")) return path
        val proxyId = image.optString("proxy_id")
        if (proxyId.isNotBlank()) return "$baseUrl/imageproxy/$proxyId?size=$size"
        if (path.isBlank()) return null
        val provider = image.optString("provider")
        return "$baseUrl/imageproxy?path=${android.net.Uri.encode(path)}&provider=${android.net.Uri.encode(provider)}&size=$size"
    }

    /** Absolute-izes a URL the server already built (e.g. Player.current_media.image_url). */
    fun absoluteUrl(url: String?): String? = when {
        url.isNullOrBlank() -> null
        url.startsWith("http") -> url
        else -> baseUrl + (if (url.startsWith("/")) url else "/$url")
    }

    // ── HTTP helpers (login/info only) ───────────────────────────────────────

    private fun httpGet(url: String): JSONObject? {
        val req = Request.Builder().url(url).build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.string()?.let { JSONObject(it) }
        }
    }

    private fun httpPost(url: String, body: JSONObject, token: String?): JSONObject? {
        val req = Request.Builder().url(url)
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .apply { if (token != null) header("Authorization", "Bearer $token") }
            .build()
        return client.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (resp.code == 401 && text.isBlank()) return null
            when {
                text.startsWith("{") -> JSONObject(text)
                text.startsWith("[") -> JSONObject().put("__raw", JSONArray(text))
                text.isNotBlank() && resp.isSuccessful -> JSONObject().put("__raw", text)
                else -> null
            }
        }
    }

    private fun normalizeUrl(raw: String): String {
        var u = raw.trim().trimEnd('/')
        if (u.isNotBlank() && !u.startsWith("http://") && !u.startsWith("https://")) u = "http://$u"
        return u
    }

    companion object {
        private const val TAG = "MusicAssistant"
        private const val HOME_ROOM_PREFS = "music_home_room"
        private const val HOME_ROOM_KEY = "home_room_id"
        /** Synthetic event emitted after every (re)connect so callers can re-fetch state. */
        const val EVENT_CONNECTED = "__connected"
    }
}
