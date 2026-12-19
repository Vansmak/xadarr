package com.arflix.tv.ui.screens.tv.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.arflix.tv.data.repository.CommercialSwapRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * "Tell me when this is back" on the TV side (server: episeerr_custom/breakwatch.py). Its own
 * file on purpose: LiveTvScreen() must not grow (Shield VerifyError, 2026-10-03).
 *
 * Long-press a channel in the guide -> "Tell me when X is back", then surf anywhere. When X's
 * show returns and you're elsewhere, a prompt appears; OK (fullscreen) tunes back. Going back to
 * X (by OK or by hand) or ignoring the prompt for [PROMPT_MS] ends the watch.
 */
@Stable
class SwapPromptState {
    /** [actionable] false = information only; OK isn't taken from the screen. [endsWatch] false =
     *  ignoring it keeps the watch going (an "overdue" guess; the real "is back" may still come). */
    data class Prompt(val targetId: String, val title: String, val hint: String, val actionable: Boolean = true,
                      val endsWatch: Boolean = true)

    var prompt by mutableStateOf<Prompt?>(null)
    internal var swallowOkUp = false

    /**
     * Root key hook. Returns true when it consumed the key. [onSwitch] tunes the target.
     * Only in fullscreen -- in the guide, OK belongs to the channel list.
     */
    fun handleKey(event: KeyEvent, fullscreen: Boolean, onSwitch: (String) -> Unit): Boolean {
        val isOk = event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter
        if (!isOk) return false
        if (event.type == KeyEventType.KeyUp && swallowOkUp) {
            swallowOkUp = false
            return true
        }
        val p = prompt?.takeIf { it.actionable } ?: return false
        if (!fullscreen || event.type != KeyEventType.KeyDown) return false
        if (event.nativeKeyEvent.repeatCount == 0) {
            prompt = null
            swallowOkUp = true
            onSwitch(p.targetId)
        }
        return true
    }
}

private const val PROMPT_MS = 25_000L

@Composable
fun CommercialSwapPrompt(
    swap: CommercialSwapRepository,
    playingChannelId: String?,
    state: SwapPromptState,
) {
    val session by swap.session.collectAsStateWithLifecycle()
    val playing by rememberUpdatedState(playingChannelId)

    // Back on the watched channel after being away (OK on the prompt, or by hand) = done.
    var leftWatched by remember(session?.startedAt) { mutableStateOf(false) }
    LaunchedEffect(playingChannelId, session?.startedAt) {
        val s = session ?: run { leftWatched = false; return@LaunchedEffect }
        val id = playingChannelId ?: return@LaunchedEffect
        if (isLibraryChannelId(id)) return@LaunchedEffect
        if (!s.has(id)) leftWatched = true
        else if (leftWatched) {
            leftWatched = false
            swap.stop()
            state.prompt = null
        }
    }

    // Leaving the guide or the TV going to sleep ends it too.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) swap.stop() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            swap.stop()
        }
    }

    LaunchedEffect(Unit) {
        swap.transitions.collect { t ->
            if (t.state == "nologo") {   // session already stopped by the repository
                state.prompt = SwapPromptState.Prompt(t.channelId, "Can't detect commercials on ${t.name}",
                    "Stopped watching", actionable = false)
                return@collect
            }
            val s = swap.session.value ?: return@collect
            if (t.channelId != s.channel.id) return@collect
            when {
                t.state == "show" && playing != s.channel.id ->
                    state.prompt = SwapPromptState.Prompt(s.channel.id, "${s.channel.name} is back", "OK to return")
                // Break ran well past this channel's usual length: the logo may have changed
                // (holiday logo, new show) -- a guess, so ignoring it doesn't end the watch.
                t.state == "overdue" && playing != s.channel.id ->
                    state.prompt = SwapPromptState.Prompt(s.channel.id, "${s.channel.name} should be back by now",
                        "OK to return", endsWatch = false)
                t.state == "break" && state.prompt?.targetId == s.channel.id ->
                    state.prompt = null   // went straight back to commercial
            }
        }
    }

    val p = state.prompt
    LaunchedEffect(p) {
        if (p != null) {
            delay(if (p.actionable) PROMPT_MS else 10_000L)
            if (state.prompt == p) {
                state.prompt = null
                if (p.actionable && p.endsWatch) swap.stop()   // ignored: he stayed where he is
            }
        }
    }
    if (p == null) return
    Box(
        modifier = Modifier.fillMaxSize().zIndex(302f).padding(bottom = 64.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(LiveColors.PanelRaised)
                .border(2.dp, LiveColors.Accent, RoundedCornerShape(12.dp))
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            Text(p.title, style = LiveType.CellTitle.copy(color = LiveColors.Fg, fontSize = 20.sp))
            Text(p.hint, style = LiveType.CellTitle.copy(color = LiveColors.FgDim, fontSize = 14.sp))
        }
    }
}

/** Menu row for a long-pressed guide channel: start watching it for its show to return, or stop. */
/** Off since 2026-12-18 (Joe chose the PiP, ChannelPip.kt); kept in case he wants detection back. */
const val COMMERCIAL_WATCH_ON = false

fun commercialSwapLabel(swap: CommercialSwapRepository, menu: EnrichedChannel?): String? {
    if (!COMMERCIAL_WATCH_ON && swap.session.value == null) return null
    val ch = menu ?: return null
    if (isLibraryChannelGroup(ch.source.group)) return null
    if (swap.session.value?.has(ch.id) == true) return "Stop waiting for ${ch.name}"
    return "Tell me when ${ch.name} is back"
}

fun commercialSwapToggle(
    swap: CommercialSwapRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    menu: EnrichedChannel?,
    onMessage: (String) -> Unit,
) {
    val ch = menu ?: return
    if (swap.session.value?.has(ch.id) == true) {
        swap.stop()
        onMessage("Stopped waiting for ${ch.name}")
        return
    }
    scope.launch {
        val err = swap.start(ch.source)
        onMessage(err ?: "I'll tell you when ${ch.name} is back")
    }
}

/**
 * Fullscreen Right (Joe, 2026-12-18): tap = previous channel, as always; hold = previous channel
 * AND tell me when the one I'm leaving is back from commercial. Fires once per press either way
 * (holding used to auto-repeat and ping-pong between the two channels).
 */
class RightHoldKey {
    private var job: Job? = null
    private var down = false
    private var held = false

    fun handle(event: KeyEvent, scope: kotlinx.coroutines.CoroutineScope, onTap: () -> Unit, onHold: () -> Unit): Boolean {
        when (event.type) {
            KeyEventType.KeyDown -> if (event.nativeKeyEvent.repeatCount == 0) {
                down = true
                held = false
                job?.cancel()
                job = scope.launch { delay(520L); held = true; onHold() }
            }
            KeyEventType.KeyUp -> {
                job?.cancel()
                job = null
                if (down && !held) onTap()   // a lone KeyUp (press began elsewhere) does nothing
                down = false
                held = false
            }
        }
        return true
    }
}

/** Hold-Right half: start watching [playing] (the channel being left); the caller then flips. */
fun commercialWatchLeaving(
    swap: CommercialSwapRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    playing: EnrichedChannel?,
    onMessage: (String) -> Unit,
) {
    val ch = playing ?: return
    if (isLibraryChannelGroup(ch.source.group)) return
    scope.launch {
        val err = swap.start(ch.source)
        onMessage(err ?: "I'll tell you when ${ch.name} is back")
    }
}
