package com.arflix.tv.music

import org.json.JSONArray
import org.json.JSONObject

/** A Music Assistant player (a Sonos zone, a group, an AirPlay speaker...). */
data class MaPlayer(
    val id: String,
    val name: String,
    val state: String,          // "playing" | "paused" | "idle" | "unknown"
    val volume: Int?,
    val groupVolume: Int?,
    val groupMembers: List<String>,
    val activeSource: String?,
    val visible: Boolean,
    val nowTitle: String?,
    val nowArtist: String?,
    val nowImageUrl: String?,
    val nowAlbum: String? = null,
    val provider: String = "",
    /** The leader this speaker is grouped under, or null when it plays on its own. */
    val syncedTo: String? = null,
    /** Set when this "speaker" is a phone running Xadarr (see PhoneSpeaker). */
    val phoneClientId: String? = null,
    /** Sonos model ("Arc", "Play", ...), used to pick a room's main speaker. */
    val model: String = "",
) {
    /** The phone in your hand. */
    val isThisDevice get() = phoneClientId != null && phoneClientId == PhoneSpeaker.myClientId
    val isSpeaker get() = provider == "sonos" || phoneClientId != null
    /** Playing the TV's sound (Sonos home-theater input) or a line-in, not music. */
    val isTvAudio get() = activeSource == "tv" || activeSource?.startsWith("line") == true || nowTitle == "TV Audio"
    val isPlaying get() = state == "playing"
    val isGroupLeader get() = groupMembers.size > 1
    /** The volume to show/adjust: the group's when this player leads a group. */
    val effectiveVolume get() = (if (isGroupLeader) groupVolume else null) ?: volume
    /** Playing (or paused on) its own MA queue -- not the TV, a line-in or the Spotify app. */
    val playsMaQueue get() = activeSource == id && !isTvAudio
}

/**
 * Other rooms holding MA's one Spotify stream. MA streams Spotify to a single room at a time;
 * starting a second room waited 15s and failed ("limit of 1 concurrent source streams",
 * Office vs Gym, 2026-10-05). [playing] rooms are someone's music -- ask before stopping.
 * [paused] rooms interrupt no one, so they're stopped without asking.
 */
data class MaRoomClash(val playing: List<MaPlayer>, val paused: List<MaPlayer>)

fun List<MaPlayer>.roomClashFor(target: MaPlayer): MaRoomClash {
    val others = filter {
        it.id != target.id && it.playsMaQueue && it.syncedTo == null &&
            target.syncedTo != it.id && target.id !in it.groupMembers
    }
    return MaRoomClash(others.filter { it.isPlaying }, others.filter { it.state == "paused" })
}

/**
 * Sonos speakers sharing one room name are one room (Joe, 2026-12-06: the new Play speakers are
 * the Main Bedroom Arc's surrounds, but MA listed all three as separate "Main Bedroom" players and
 * the Shield followed one that wasn't playing). One stays visible -- the one playing, else the
 * soundbar -- and the rest are folded under it like grouped members (syncedTo = that one).
 */
private val SOUNDBARS = setOf("arc", "arc ultra", "beam", "ray", "playbar", "playbase", "amp", "port")

fun List<MaPlayer>.mergeSameNameRooms(): List<MaPlayer> {
    val dupes = filter { it.provider == "sonos" && it.visible }.groupBy { it.name.trim().lowercase() }.filterValues { it.size > 1 }
    if (dupes.isEmpty()) return this
    val fold = mutableMapOf<String, String>()
    dupes.values.forEach { room ->
        val main = room.sortedWith(
            compareByDescending<MaPlayer> { it.isPlaying }
                .thenByDescending { it.isGroupLeader }
                .thenByDescending { it.model.lowercase() in SOUNDBARS }
                .thenBy { it.id }
        ).first()
        room.filter { it.id != main.id }.forEach { fold[it.id] = main.id }
    }
    return map { p -> fold[p.id]?.let { p.copy(visible = false, syncedTo = it) } ?: p }
}

data class MaQueueItem(
    val id: String,
    val name: String,
    val artist: String?,
    val album: String?,
    val durationSec: Int,
    val imageUrl: String?,
    val quality: String?,
    val uri: String? = null,
    val year: Int? = null,
    /** Lyrics Music Assistant already has (its lyrics metadata providers), .lrc and plain. */
    val lrcLyrics: String? = null,
    val plainLyrics: String? = null,
    /** The first artist's MA uri, for its fanart on the screensaver. */
    val artistUri: String? = null,
    /** Set while a radio station plays: its name and logo (the song fields hold the song). */
    val stationName: String? = null,
    val stationImageUrl: String? = null,
)

data class MaQueue(
    val id: String,
    val state: String,
    val shuffle: Boolean,
    val repeat: String,          // "off" | "one" | "all"
    val currentIndex: Int?,
    val elapsedSec: Double,
    val current: MaQueueItem?,
)

/** Anything browsable/playable: a playlist, album, track, radio station or a browse folder. */
data class MaMediaItem(
    val uri: String,
    val name: String,
    val subtitle: String?,
    val mediaType: String,
    val imageUrl: String?,
    /** Set for browse folders: the path to pass back to `music/browse`. */
    val browsePath: String?,
    /** Library home: the section this row starts or belongs to; the list draws a header when it changes. */
    val section: String? = null,
) {
    val isFolder get() = browsePath != null && mediaType == "folder"
    /** A Library-home shortcut (Fresh mix, See all...) rather than something MA can play by uri. */
    val isAction get() = uri.startsWith(MA_ACTION_PREFIX)
}

const val MA_ACTION_PREFIX = "xmusic://"

/** One song in a guide lineup (a playlist's tracks, or a zone's live queue). */
data class MaTrack(
    val name: String,
    val artist: String?,
    val album: String?,
    val durationSec: Int,
    val imageUrl: String?,
    val uri: String? = null,
    /** Set for songs from a zone's live queue: the item to jump to there. */
    val queueItemId: String? = null,
)

/** A playlist's opening songs plus its full size, for the guide row. */
data class MaPlaylistTracks(val tracks: List<MaTrack>, val count: Int, val totalSec: Long)

/**
 * What a zone is playing right now, for the guide: the queue from the current song on.
 * [currentStartMillis] is when the current song started, on this device's clock.
 */
data class MaLineup(
    val queueId: String,
    val zoneName: String,
    val sourceUri: String?,
    val tracks: List<MaTrack>,
    val currentStartMillis: Long,
    /** Paused zones still get their Now Playing row, so Play is one press away. */
    val paused: Boolean = false,
)

internal object MaParse {

    fun player(o: JSONObject, repo: MusicAssistantRepository): MaPlayer {
        val media = o.optJSONObject("current_media")
        val syncedTo = o.optString("synced_to").takeIf { it.isNotBlank() && it != "null" }
        // A phone running Xadarr / Xadarr Music joins as a Sendspin player (PhoneSpeaker); MA
        // wraps it in a universal player whose Sendspin output carries our client id.
        val protocols = o.optJSONArray("output_protocols")
        val sendspin = (0 until (protocols?.length() ?: 0)).mapNotNull { protocols?.optJSONObject(it) }
            .firstOrNull { it.optString("protocol_domain") == "sendspin" }
        val phoneClientId = sendspin?.optString("output_protocol_id")
            ?.takeIf { it.startsWith(PhoneSpeaker.CLIENT_ID_PREFIX) && sendspin.optBoolean("available", false) }
        val isSpeaker = o.optString("provider") == "sonos" || phoneClientId != null
        return MaPlayer(
            id = o.optString("player_id"),
            name = o.optString("name").ifBlank { o.optString("display_name") }.ifBlank { o.optString("player_id") },
            state = o.optString("playback_state", o.optString("state", "idle")),
            volume = o.optIntOrNull("volume_level"),
            groupVolume = o.optIntOrNull("group_volume"),
            groupMembers = o.optJSONArray("group_members").strings(),
            activeSource = o.optString("active_source").takeIf { it.isNotBlank() && it != "null" },
            // Members of a synced group are controlled through their leader, so they're hidden
            // from the zone list (they'd just mirror it); same for disabled/hidden players.
            // Sonos only (Joe, 2026-10-03: "all I want is sonos") -- MA also lists TVs and
            // other universal players that aren't speakers -- plus phones running Xadarr
            // (Joe, 2026-10-12: "besides sonos speakers I still want this device, my phone").
            visible = isSpeaker &&
                o.optBoolean("available", true) &&
                o.optBoolean("enabled", true) &&
                !o.optBoolean("hide_in_ui", false) &&
                syncedTo == null,
            nowTitle = media?.optString("title")?.takeIf { it.isNotBlank() && it != "null" },
            nowArtist = media?.optString("artist")?.takeIf { it.isNotBlank() && it != "null" },
            nowAlbum = media?.optString("album")?.takeIf { it.isNotBlank() && it != "null" },
            nowImageUrl = repo.absoluteUrl(media?.optString("image_url")?.takeIf { it.isNotBlank() && it != "null" }),
            provider = o.optString("provider"),
            syncedTo = syncedTo,
            phoneClientId = phoneClientId,
            model = o.optJSONObject("device_info")?.optString("model").orEmpty(),
        )
    }

    fun queue(o: JSONObject, repo: MusicAssistantRepository): MaQueue = MaQueue(
        id = o.optString("queue_id"),
        state = o.optString("state", "idle"),
        shuffle = o.optBoolean("shuffle_enabled"),
        repeat = o.optString("repeat_mode", "off"),
        currentIndex = o.optIntOrNull("current_index"),
        elapsedSec = o.optDouble("elapsed_time", 0.0).takeUnless { it.isNaN() } ?: 0.0,
        current = o.optJSONObject("current_item")?.let { queueItem(it, repo) },
    )

    fun queueItem(o: JSONObject, repo: MusicAssistantRepository): MaQueueItem {
        val media = o.optJSONObject("media_item")
        return MaQueueItem(
            id = o.optString("queue_item_id"),
            name = media?.optString("name")?.takeIf { it.isNotBlank() } ?: o.optString("name"),
            artist = media?.let { artists(it) },
            album = media?.optJSONObject("album")?.optString("name")?.takeIf { it.isNotBlank() },
            durationSec = o.optInt("duration", media?.optInt("duration", 0) ?: 0),
            imageUrl = repo.imageUrl(o.optJSONObject("image")) ?: media?.let { itemImage(it, repo) },
            quality = o.optJSONObject("streamdetails")?.optJSONObject("audio_format")?.let(::quality),
            uri = media?.optString("uri")?.takeIf { it.isNotBlank() },
            year = media?.let(::year),
            lrcLyrics = media?.optJSONObject("metadata")?.optStringOrNull("lrc_lyrics"),
            plainLyrics = media?.optJSONObject("metadata")?.optStringOrNull("lyrics"),
            artistUri = media?.optJSONArray("artists")?.optJSONObject(0)?.optString("uri")?.takeIf { it.isNotBlank() },
        ).let { item ->
            if (media?.optString("media_type") != "radio") return@let item
            // A radio station: the queue item is the station itself. Keep its name and logo
            // aside; the song fields get filled from what's on air (MusicViewModel.radioNowPlaying).
            val meta = o.optJSONObject("streamdetails")?.optJSONObject("stream_metadata")
            item.copy(
                name = meta?.optStringOrNull("title") ?: item.name,
                artist = null,
                album = item.name,
                imageUrl = meta?.optStringOrNull("image_url") ?: item.imageUrl,
                uri = null,
                artistUri = null,
                stationName = item.name,
                stationImageUrl = item.imageUrl,
            )
        }
    }

    private fun year(media: JSONObject): Int? {
        media.optJSONObject("album")?.optIntOrNull("year")?.takeIf { it > 0 }?.let { return it }
        media.optIntOrNull("year")?.takeIf { it > 0 }?.let { return it }
        return media.optJSONObject("metadata")?.optStringOrNull("release_date")?.take(4)?.toIntOrNull()
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) optString(key).takeIf { it.isNotBlank() && it != "null" } else null

    fun mediaItem(o: JSONObject, repo: MusicAssistantRepository): MaMediaItem? {
        val uri = o.optString("uri")
        val type = o.optString("media_type")
        val path = o.optString("path").takeIf { type == "folder" && it.isNotBlank() }
        if (uri.isBlank() && path == null) return null
        val subtitle = artists(o)
            ?: o.optJSONObject("album")?.optString("name")?.takeIf { it.isNotBlank() }
            ?: o.optString("owner").takeIf { it.isNotBlank() }
        return MaMediaItem(
            uri = uri,
            name = o.optString("name").ifBlank { o.optString("label") }.ifBlank { uri },
            subtitle = subtitle,
            mediaType = type,
            imageUrl = itemImage(o, repo),
            browsePath = path,
        )
    }

    fun mediaItems(arr: JSONArray?, repo: MusicAssistantRepository): List<MaMediaItem> =
        (0 until (arr?.length() ?: 0)).mapNotNull { i -> arr?.optJSONObject(i)?.let { mediaItem(it, repo) } }

    private fun itemImage(o: JSONObject, repo: MusicAssistantRepository): String? {
        repo.imageUrl(o.optJSONObject("image"))?.let { return it }
        val images = o.optJSONObject("metadata")?.optJSONArray("images")
        if (images != null) {
            for (i in 0 until images.length()) {
                val img = images.optJSONObject(i) ?: continue
                if (img.optString("type", "thumb") == "thumb") repo.imageUrl(img)?.let { return it }
            }
        }
        return o.optJSONObject("album")?.let { itemImage(it, repo) }
    }

    /** A track media item, as returned by playlist_tracks or a queue item's `media_item`. */
    fun track(o: JSONObject, repo: MusicAssistantRepository, fallbackName: String? = null, fallbackImage: String? = null): MaTrack =
        MaTrack(
            name = o.optString("name").takeIf { it.isNotBlank() } ?: fallbackName.orEmpty(),
            artist = artists(o),
            album = o.optJSONObject("album")?.optString("name")?.takeIf { it.isNotBlank() },
            durationSec = o.optInt("duration", 0),
            imageUrl = fallbackImage ?: itemImage(o, repo),
            uri = o.optString("uri").takeIf { it.isNotBlank() },
        )

    private fun artists(o: JSONObject): String? {
        val arr = o.optJSONArray("artists") ?: return null
        val names = (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("name")?.takeIf { n -> n.isNotBlank() } }
        return names.joinToString(", ").takeIf { it.isNotBlank() }
    }

    /** "FLAC 24/44.1", or "OGG 320 kbps" for lossy streams. */
    fun quality(f: JSONObject): String? {
        val type = f.optString("content_type").substringAfterLast('.').uppercase().takeIf { it.isNotBlank() && it != "UNKNOWN" }
            ?: return null
        val lossless = type in setOf("FLAC", "ALAC", "WAV", "AIFF", "PCM", "WAVPACK", "DSF")
        return if (lossless) {
            val rate = f.optInt("sample_rate", 0)
            val bits = f.optInt("bit_depth", 0)
            if (rate > 0 && bits > 0) {
                val khz = rate / 1000.0
                val khzText = if (khz % 1.0 == 0.0) khz.toInt().toString() else "%.1f".format(khz)
                "$type $bits/$khzText"
            } else type
        } else {
            val kbps = f.optInt("bit_rate", 0).let { if (it > 10_000) it / 1000 else it }
            if (kbps > 0) "$type $kbps kbps" else type
        }
    }

    private fun JSONObject.optIntOrNull(key: String): Int? =
        if (has(key) && !isNull(key)) optDouble(key).takeUnless { it.isNaN() }?.toInt() else null

    private fun JSONArray?.strings(): List<String> =
        (0 until (this?.length() ?: 0)).mapNotNull { this?.optString(it)?.takeIf { s -> s.isNotBlank() } }
}
