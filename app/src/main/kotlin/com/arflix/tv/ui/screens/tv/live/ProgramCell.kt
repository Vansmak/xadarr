package com.arflix.tv.ui.screens.tv.live

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.layout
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.arflix.tv.data.model.IptvProgram
import com.arflix.tv.util.LocalDeviceType
import com.arflix.tv.ui.skin.LocalFocusBorderColorOverride

/**
 * A single EPG program cell placed inside a row with an absolute offset.
 * Width is determined by duration × px/min (handled by caller).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProgramCell(
    program: IptvProgram,
    clockTickMillis: Long,
    width: androidx.compose.ui.unit.Dp,
    isNow: Boolean,
    isPast: Boolean,
    isFocusTarget: Boolean,
    focusable: Boolean = true,
    isCatchupSupported: Boolean = false,
    onClick: () -> Unit,
    onFocused: () -> Unit = {},
    onMoveLeft: () -> Boolean = { false },
    onMoveRight: () -> Boolean = { false },
    onMoveUp: () -> Boolean = { false },
    onMoveDown: () -> Boolean = { false },
    rowHeight: androidx.compose.ui.unit.Dp = LiveDims.EpgRowHeight,
    focusRequester: FocusRequester? = null,
    /**
     * How far (px) the guide's visible left edge sits past this cell's start. The text is kept
     * there, like TiviMate, so a long programme that began before the visible window (a game,
     * a movie) still shows its title instead of a blank box. Read at layout time only.
     */
    stickyInsetPx: () -> Int = { 0 },
    modifier: Modifier = Modifier,
) {
    val deviceType = LocalDeviceType.current
    val isTouchDevice = deviceType.isTouchDevice()
    var focused by remember { mutableStateOf(false) }
    // Glass (launcher look): soft glass chips; focus is a white pill with dark ink, scaled 1.05
    // with a deeper shadow instead of a ring; the airing cell gets a red edge, not a blue tint.
    val glass = LiveColors.IsGlass
    val baseBg = when {
        glass -> LiveColors.Panel
        isNow -> LiveColors.FocusBg
        else -> LiveColors.Panel
    }
    val bg = if (focused) LiveColors.FocusFill else baseBg
    val borderColor = when {
        glass -> Color.Transparent
        focused -> (LocalFocusBorderColorOverride.current ?: LiveColors.FocusRing)
        isNow -> (LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val titleColor = if (focused && glass) LiveColors.FocusInk else LiveColors.Fg
    val subColor = if (focused && glass) LiveColors.FocusInkDim else LiveColors.FgDim
    val timeColor = if (focused && glass) LiveColors.FocusInkDim else LiveColors.FgMute
    val cellShape = RoundedCornerShape(if (glass) 7.dp else LiveDims.CellRadius)
    val borderWidth by animateDpAsState(
        targetValue = if (focused) 3.dp else 1.dp,
        animationSpec = tween(durationMillis = 130),
        label = "program-cell-border",
    )
    val scale by animateFloatAsState(
        targetValue = if (focused) (if (glass) 1.05f else 1.012f) else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "program-cell-scale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (isPast && !focused && !isCatchupSupported) 0.55f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "program-cell-alpha",
    )
    Box(
        modifier = modifier
            .height(rowHeight)
            .width(width)
            // Outer gutter was 3dp×2 + inner 10dp×2 = 26dp of horizontal
            // overhead. On a 60dp min-width block that left only ~34dp for
            // text + badges, which the LIVE pill alone consumed — leaving
            // blocks visually empty. Total horizontal overhead is now 8dp.
            .padding(horizontal = 1.dp, vertical = 3.dp)
            .then(if (glass && focused) Modifier.zIndex(1f) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (focusable && focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else {
                    Modifier
                }
            )
            .then(
                if (focusable) {
                    Modifier.onFocusChanged {
                        focused = it.hasFocus
                        if (it.hasFocus) onFocused()
                    }
                } else {
                    Modifier
                }
            )
            .then(
                if (glass && focused) {
                    Modifier.shadow(8.dp, cellShape, ambientColor = LiveColors.ShadowFocus, spotColor = LiveColors.ShadowFocus)
                } else {
                    Modifier
                }
            )
            .border(
                width = borderWidth,
                color = borderColor,
                shape = cellShape,
            )
            .clip(cellShape)
            .background(bg)
            .then(
                if (glass && isNow) {
                    val edge = LiveColors.LiveRed
                    Modifier.drawBehind { drawRect(edge, size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height)) }
                } else {
                    Modifier
                }
            )
            // Downloading (Shows guide): the cell fills left to right like a progress bar.
            .then(
                program.downloadProgress?.let { p ->
                    val fill = (LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.32f)
                    Modifier.drawBehind {
                        drawRect(fill, size = androidx.compose.ui.geometry.Size(size.width * p, size.height))
                    }
                } ?: Modifier
            )
            .alpha(contentAlpha)
            .then(if (focusable) Modifier.focusable() else Modifier)
            .then(
                if (focusable) {
                    Modifier.onKeyEvent { ev ->
                        if (ev.type != KeyEventType.KeyDown) return@onKeyEvent false
                        when (ev.key) {
                            Key.DirectionLeft -> onMoveLeft()
                            Key.DirectionRight -> onMoveRight()
                            Key.DirectionUp -> onMoveUp()
                            Key.DirectionDown -> onMoveDown()
                            Key.DirectionCenter, Key.Enter -> {
                                onClick()
                                true
                            }
                            else -> false
                        }
                    }
                } else {
                    Modifier
                }
            )
            .then(
                if (focusable || isTouchDevice) {
                    Modifier.pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        if (isNow && !glass) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                (LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.22f),
                                Color.Transparent,
                            )
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val minText = 90.dp.roundToPx()
                    val inset = stickyInsetPx().coerceIn(0, (constraints.maxWidth - minText).coerceAtLeast(0))
                    val placeable = measurable.measure(
                        constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth - inset)
                    )
                    layout(constraints.maxWidth, placeable.height) { placeable.place(inset, 0) }
                },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val nowMs = clockTickMillis
                // Library programmes (subLabel set) aren't broadcasts: no LIVE badge, the dates say it.
                if (isNow && program.subLabel == null) {
                    Badge("LIVE", Color.White, LiveColors.LiveRed)
                    Spacer(Modifier.size(6.dp))
                } else if (isPast && isCatchupSupported) {
                    Badge("ARCHIVE", LiveColors.Bg, (LocalFocusBorderColorOverride.current ?: LiveColors.Accent))
                    Spacer(Modifier.size(6.dp))
                } else if (!isPast) {
                    val isNewTag = (nowMs - program.startUtcMillis) in 0..24L * 60 * 60 * 1000L &&
                        !program.isLive(nowMs)
                    if (isNewTag) {
                        Badge("NEW", LiveColors.Bg, (LocalFocusBorderColorOverride.current ?: LiveColors.Accent))
                        Spacer(Modifier.size(6.dp))
                    }
                }
                Text(
                    text = program.title,
                    style = LiveType.CellTitle.copy(color = titleColor, fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            // Library cells: the date line matters more, and the synopsis is in the header anyway
            // (compact rows only fit two lines; the third was clipped).
            if (!program.description.isNullOrBlank() && program.subLabel == null) {
                Text(
                    text = program.description!!,
                    style = LiveType.BodySynopsis.copy(color = subColor, fontSize = 13.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (program.subLabel != null) {
                    Text(
                        text = program.subLabel,
                        style = LiveType.TimeMono.copy(color = timeColor, fontSize = 13.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (program.subLabel == null) Text(
                    text = formatClock(program.startUtcMillis),
                    style = LiveType.TimeMono.copy(color = timeColor, fontSize = 13.sp),
                )
                val mins = ((program.endUtcMillis - program.startUtcMillis) / 60_000L)
                    .coerceAtLeast(0L)
                if (mins > 0 && program.subLabel == null) {
                    Text(
                        text = "·  ${mins}min",
                        style = LiveType.TimeMono.copy(color = timeColor, fontSize = 13.sp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun Badge(label: String, fg: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(bg)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    ) {
        Text(label, style = LiveType.Badge.copy(color = fg, fontSize = 11.sp))
    }
}
