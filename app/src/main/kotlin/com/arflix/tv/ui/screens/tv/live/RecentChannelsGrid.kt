package com.arflix.tv.ui.screens.tv.live

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.tv.material3.Text
import com.arflix.tv.data.model.IptvNowNext
import kotlinx.coroutines.delay

private const val COLS = 4
private const val MAX_TILES = 12

/**
 * Recent channels as a grid, opened by holding OK in fullscreen (Joe, 2026-12-10: replaces the
 * number pad there). Most recent first, the channel playing now left out. D-pad moves, OK tunes,
 * Back closes. The last tile opens the number pad, so remotes without number buttons keep it.
 */
@Composable
fun RecentChannelsGrid(
    channels: List<EnrichedChannel>,
    nowNext: Map<String, IptvNowNext>,
    onTune: (EnrichedChannel) -> Unit,
    onOpenKeypad: () -> Unit,
    onDismiss: () -> Unit,
) {
    val shown = channels.take(MAX_TILES)
    val count = shown.size + 1 // + the "Enter number" tile
    var focused by remember { mutableIntStateOf(0) }
    val focus = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        repeat(6) {
            if (runCatching { focus.requestFocus() }.isSuccess) return@LaunchedEffect
            delay(40L)
        }
    }
    val now = System.currentTimeMillis()

    ProvideLivePalette(overVideo = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(450f)
                .background(Color(0xB3000000))
                .focusRequester(focus)
                .focusable()
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent ev.key != Key.Back
                    when (ev.key) {
                        Key.DirectionLeft -> { if (focused % COLS > 0) focused--; true }
                        Key.DirectionRight -> { if (focused % COLS < COLS - 1 && focused + 1 < count) focused++; true }
                        Key.DirectionUp -> { if (focused >= COLS) focused -= COLS; true }
                        Key.DirectionDown -> { focused = (focused + COLS).coerceAtMost(count - 1); true }
                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                            // The grid opens while OK is still held; ignore that hold's repeats.
                            if (ev.nativeKeyEvent.repeatCount == 0) {
                                if (focused < shown.size) onTune(shown[focused]) else onOpenKeypad()
                            }
                            true
                        }
                        Key.Back, Key.Escape -> { onDismiss(); true }
                        else -> false
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(1050.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(LiveColors.Panel)
                    .padding(24.dp),
            ) {
                Text("Recent channels", style = LiveType.CellTitle.copy(color = LiveColors.Fg, fontSize = 20.sp))
                Spacer(Modifier.height(16.dp))
                if (shown.isEmpty()) {
                    Text("No recent channels yet", style = LiveType.BodySynopsis.copy(color = LiveColors.FgDim))
                    Spacer(Modifier.height(16.dp))
                }
                for (row in 0 until (count + COLS - 1) / COLS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(bottom = 14.dp)) {
                        for (col in 0 until COLS) {
                            val i = row * COLS + col
                            if (i >= count) { Spacer(Modifier.width(239.dp)); continue }
                            val isFocused = i == focused
                            val ch = shown.getOrNull(i)
                            Tile(isFocused) {
                                if (ch != null) {
                                    ChannelTile(ch, nowNext[ch.id], now, isFocused)
                                } else {
                                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("123", style = LiveType.CellTitle.copy(
                                            color = if (isFocused) LiveColors.FocusInk else LiveColors.Fg, fontSize = 26.sp))
                                        Text("Enter channel number", style = LiveType.BodySynopsis.copy(
                                            color = if (isFocused) LiveColors.FocusInkDim else LiveColors.FgDim))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(focused: Boolean, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .width(239.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (focused) LiveColors.FocusFill else LiveColors.PanelRaised)
            .border(2.dp, if (focused) LiveColors.FocusRing else Color.Transparent, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) { content() }
}

@Composable
private fun ChannelTile(ch: EnrichedChannel, nn: IptvNowNext?, now: Long, focused: Boolean) {
    val ink = if (focused) LiveColors.FocusInk else LiveColors.Fg
    val inkDim = if (focused) LiveColors.FocusInkDim else LiveColors.FgDim
    val program = nn?.now?.takeIf { it.isLive(now) }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ChannelLogo(channel = ch, size = 44.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(ch.name, style = LiveType.ChannelName.copy(color = ink), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("CH ${ch.numberLabel}", style = LiveType.NumberMono.copy(color = inkDim), maxLines = 1)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(program?.title ?: "No info", style = LiveType.BodySynopsis.copy(color = inkDim),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (program != null) {
            val span = (program.endUtcMillis - program.startUtcMillis).coerceAtLeast(1L)
            val frac = ((now - program.startUtcMillis).toFloat() / span).coerceIn(0f, 1f)
            Spacer(Modifier.height(5.dp))
            Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(inkDim.copy(alpha = 0.3f))) {
                Box(Modifier.fillMaxWidth(frac).height(3.dp).background(LiveColors.Accent))
            }
        }
    }
}
