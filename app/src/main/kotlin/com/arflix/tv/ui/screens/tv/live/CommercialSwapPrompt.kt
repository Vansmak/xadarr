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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * "Swap at commercials" on the TV side (server: episeerr_custom/breakwatch.py). Its own file on
 * purpose: LiveTvScreen() must not grow (Shield VerifyError, 2026-10-03).
 *
 * The prompt appears when the show you left comes back, or when yours goes to commercial while
 * the other one is on. OK (fullscreen) switches; it fades after [PROMPT_MS] otherwise.
 */
@Stable
class SwapPromptState {
    data class Prompt(val targetId: String, val title: String, val hint: String)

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
        val p = prompt ?: return false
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

    // Tuning a channel outside the pair ends the swap (frees the extra connection).
    LaunchedEffect(playingChannelId, session != null) {
        val s = session ?: return@LaunchedEffect
        val id = playingChannelId ?: return@LaunchedEffect
        if (!isLibraryChannelId(id) && !s.has(id)) {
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
            val s = swap.session.value ?: return@collect
            val here = playing
            if (!s.has(here)) return@collect
            val other = s.other(here) ?: return@collect
            when {
                t.state == "show" && t.channelId == other.id ->
                    state.prompt = SwapPromptState.Prompt(other.id, "${other.name} is back", "OK to switch")
                t.state == "break" && t.channelId == here && other.state == "show" ->
                    state.prompt = SwapPromptState.Prompt(other.id, "Commercial · ${other.name} is on", "OK to switch")
                t.state == "break" && t.channelId == state.prompt?.targetId ->
                    state.prompt = null   // the one we offered just went to commercial again
            }
        }
    }

    val p = state.prompt
    LaunchedEffect(p) {
        if (p != null) {
            delay(PROMPT_MS)
            if (state.prompt == p) state.prompt = null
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

/** Menu row for a long-pressed guide channel: start a pair with what's playing, or stop one. */
fun commercialSwapLabel(swap: CommercialSwapRepository, menu: EnrichedChannel?, playing: EnrichedChannel?): String? {
    val ch = menu ?: return null
    if (isLibraryChannelGroup(ch.source.group)) return null
    val session = swap.session.value
    if (session != null && session.has(ch.id)) return "Stop commercial swap"
    val now = playing ?: return null
    if (now.id == ch.id || isLibraryChannelGroup(now.source.group)) return null
    return "Swap with ${now.name} at commercials"
}

fun commercialSwapToggle(
    swap: CommercialSwapRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    menu: EnrichedChannel?,
    playing: EnrichedChannel?,
    onMessage: (String) -> Unit,
) {
    val ch = menu ?: return
    val session = swap.session.value
    if (session != null && session.has(ch.id)) {
        swap.stop()
        onMessage("Commercial swap off")
        return
    }
    val now = playing ?: return
    scope.launch {
        val err = swap.start(now.source, ch.source)
        onMessage(err ?: "Watching ${now.name} and ${ch.name} for commercials")
    }
}
