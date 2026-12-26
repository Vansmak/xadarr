package com.arflix.tv.data.repository

import com.arflix.tv.data.model.MediaType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Receiving side of Remote Mode: `WebAppServer`'s remote-command handlers push commands here
 * instead of reaching into a specific screen directly, since the receiving device may be
 * sitting on any screen (or none — backgrounded). `MainActivity` collects `incoming` once at
 * the top level and acts on each command from wherever the app currently is.
 */
sealed class RemoteCommand {
    // Local channel id, already resolved against THIS device's own IPTV snapshot by the
    // /api/remote/tune-channel handler — never the sender's raw tvg-id directly.
    data class TuneChannel(val localChannelId: String) : RemoteCommand()
    data class PlayTitle(
        val mediaType: MediaType,
        val tmdbId: Int,
        val season: Int?,
        val episode: Int?,
    ) : RemoteCommand()
    data class DPad(val key: DPadKey) : RemoteCommand()
    /** Voice "go back": the live guide's own previous channel (same as a Right tap). */
    object PreviousChannel : RemoteCommand()
    /** Voice "PiP": same as holding Right — back to the previous channel, the one left stays in a PiP. */
    object Pip : RemoteCommand()
    data class TypeText(val text: String) : RemoteCommand()
    /** Voice "skip 30" / "back 10": seconds to jump in the VOD player (negative = back). */
    data class Seek(val seconds: Int) : RemoteCommand()
    /** Voice/phone "subtitles on/off" in the VOD player (the toggle is resolved by WebAppServer). */
    data class Subtitles(val on: Boolean) : RemoteCommand()
    /** Voice/phone "open the guide / favourites / recents / music / home". */
    data class Open(val screen: String) : RemoteCommand()
}

enum class DPadKey {
    UP, DOWN, LEFT, RIGHT, CENTER, BACK,
    // Media transport — dispatched the same way as the D-pad keys (see MainActivity's
    // dispatchRemoteDpadKey), landing on PlayerScreen's existing Key.MediaPlayPause/etc.
    // handling. VOLUME_UP/DOWN are the one exception: routed through AudioManager directly
    // instead of a synthetic key event, since that's the reliable way to move device volume.
    PLAY_PAUSE, STOP, REWIND, FAST_FORWARD, VOLUME_UP, VOLUME_DOWN,
    // Needed to navigate a TV's own settings menus, which is unusable without them. On an Xadarr
    // target these dispatch as KEYCODE_HOME/KEYCODE_MENU like any other key; on a TV they map to
    // that integration's own button vocabulary (see RemoteVolumeRouter.sendKey).
    HOME, MENU, EXIT,
}

@Singleton
class RemoteCommandBus @Inject constructor() {
    private val _incoming = MutableSharedFlow<RemoteCommand>(extraBufferCapacity = 4)
    val incoming: SharedFlow<RemoteCommand> = _incoming

    /**
     * Set with Open("guide"/"favorites"/"recents") so LiveTvScreen opens the guide even if it isn't
     * on screen yet: "" = the guide as it was, else the category id to show ("fav", "recent").
     */
    @Volatile var pendingGuideCategory: String? = null

    /** What Live TV is showing right now (null when not on Live TV), for voice "this game" / "what's on". */
    data class LiveNow(
        val channelId: String, val number: String, val name: String, val group: String, val program: String?,
        /** Where "previous channel" (tap Right) goes: name to number, or null. */
        val previous: Pair<String, String>? = null,
    )
    @Volatile var liveNow: LiveNow? = null

    fun emit(command: RemoteCommand) {
        _incoming.tryEmit(command)
    }
}
