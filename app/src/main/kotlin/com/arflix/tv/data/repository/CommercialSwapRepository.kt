package com.arflix.tv.data.repository

import android.content.Context
import android.provider.Settings
import android.util.Log
import com.arflix.tv.data.model.IptvChannel
import com.arflix.tv.network.OkHttpProvider
import com.arflix.tv.util.settingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * "Tell me when this is back" (Joe, 2026-12-18: a movie goes to commercial, he surfs or checks the
 * news and wants to know when it's back). Episeerr watches the one channel for the network's
 * corner logo (episeerr_custom/breakwatch.py) and this polls its state every 2s -- the poll is
 * also the heartbeat that keeps the server-side watcher alive, so stopping it frees the provider
 * connection within ~3 minutes even if [stop] never reaches the server.
 */
@Singleton
class CommercialSwapRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    data class SwapChannel(val id: String, val name: String, val state: String = "unknown")
    data class SwapSession(val channel: SwapChannel, val startedAt: Long) {
        fun has(id: String?): Boolean = channel.id == id
    }
    /** The watched channel's show came back ("show"), went to commercial ("break"), its break has
     *  run well past that channel's usual length ("overdue"), or the server gave up finding its
     *  logo ("nologo" -- the watch has already been stopped). */
    data class Transition(val channelId: String, val name: String, val state: String)

    private val tag = "CommercialSwap"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _session = MutableStateFlow<SwapSession?>(null)
    val session: StateFlow<SwapSession?> = _session.asStateFlow()
    private val _transitions = MutableSharedFlow<Transition>(extraBufferCapacity = 8)
    val transitions: SharedFlow<Transition> = _transitions.asSharedFlow()
    private var pollJob: Job? = null

    private val deviceId: String by lazy {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "tv"
    }

    private suspend fun base(): String =
        context.settingsDataStore.data.first()[SYNC_SERVER_URL_KEY]?.trimEnd('/').orEmpty()

    /** Starts watching [ch] (replacing any earlier one); returns an error line, or null on success. */
    suspend fun start(ch: IptvChannel): String? = withContext(Dispatchers.IO) {
        val base = base().ifBlank { return@withContext "No sync server set" }
        val body = JSONObject()
            .put("device", deviceId)
            .put("channels", JSONArray().apply {
                put(JSONObject().put("id", ch.id).put("name", ch.name).put("url", ch.streamUrl))
            })
        val ok = runCatching {
            val req = Request.Builder()
                .url("$base/api/integration/xadarr/breakwatch/start")
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .build()
            OkHttpProvider.client.newCall(req).execute().use { it.isSuccessful }
        }.getOrElse { Log.d(tag, "start failed: ${it.message}"); false }
        if (!ok) return@withContext "Couldn't start: this channel isn't from Dispatcharr"
        _session.value = SwapSession(SwapChannel(ch.id, ch.name), System.currentTimeMillis())
        startPolling()
        null
    }

    fun stop() {
        if (_session.value == null) return
        _session.value = null
        pollJob?.cancel()
        scope.launch {
            val base = base().ifBlank { return@launch }
            runCatching {
                val req = Request.Builder()
                    .url("$base/api/integration/xadarr/breakwatch/stop")
                    .post(JSONObject().put("device", deviceId).toString().toRequestBody("application/json".toMediaType()))
                    .build()
                OkHttpProvider.client.newCall(req).execute().close()
            }
        }
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            var failures = 0
            var overdueSent = false
            while (isActive && _session.value != null) {
                delay(2_000)
                val base = base().ifBlank { return@launch }
                val json = runCatching {
                    val req = Request.Builder().url("$base/api/integration/xadarr/breakwatch/status?device=$deviceId").get().build()
                    OkHttpProvider.client.newCall(req).execute().use { r -> if (r.isSuccessful) JSONObject(r.body?.string() ?: "{}") else null }
                }.getOrNull()
                if (json == null) {
                    if (++failures >= 15) { _session.value = null; return@launch }
                    continue
                }
                failures = 0
                val current = _session.value ?: return@launch
                if (!json.optBoolean("active")) { _session.value = null; return@launch }
                val arr = json.optJSONArray("channels") ?: continue
                val states = (0 until arr.length()).associate { i ->
                    val o = arr.getJSONObject(i)
                    o.optString("id") to o.optString("state", "unknown")
                }
                val mine = (0 until arr.length()).map { arr.getJSONObject(it) }.firstOrNull { it.optString("id") == current.channel.id }
                val noLogo = mine?.optBoolean("noLogo") == true
                val overdue = mine?.optBoolean("overdue") == true
                if (noLogo) {
                    _transitions.tryEmit(Transition(current.channel.id, current.channel.name, "nologo"))
                    stop()   // frees the provider connection; nothing more it can do
                    return@launch
                }
                val ageMs = System.currentTimeMillis() - current.startedAt
                val ch = current.channel
                val new = states[ch.id] ?: ch.state
                // break->show is the "it's back" moment; unknown->show only counts once the
                // session has run a while (the logo was learned during the break, not at
                // start, when the show was simply already on).
                val back = new == "show" && (ch.state == "break" || (ch.state == "unknown" && ageMs > 30_000))
                val toBreak = new == "break" && ch.state == "show"
                if (back || toBreak) _transitions.tryEmit(Transition(ch.id, ch.name, new))
                if (overdue && !overdueSent && new == "break") _transitions.tryEmit(Transition(ch.id, ch.name, "overdue"))
                overdueSent = overdue && new == "break"
                if (_session.value?.startedAt == current.startedAt) _session.value = current.copy(channel = ch.copy(state = new))
            }
        }
    }
}
