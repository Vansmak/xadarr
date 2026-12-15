package com.arflix.tv.ui.screens.tv.live

import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.arflix.tv.data.model.IptvNowNext
import com.arflix.tv.data.model.IptvProgram
import com.arflix.tv.ui.focus.xadarrDpadFocusGroup
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.arflix.tv.ui.skin.LocalFocusBorderColorOverride

private const val EpgWindowMinutes = 10 * 60

enum class EpgGridFocusMode {
    ChannelList,
    Epg,
}

/**
 * EPG grid per spec §3.4.
 * Window: (now - 1h rounded to :30) → +9h = 10h wide.
 * Constants: 5dp/min, 150dp per 30min, rows 84dp tall.
 * Scroll sync: header ↔ body (horizontal) + channel column ↔ body (vertical).
 */
@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EpgGrid(
    channels: List<EnrichedChannel>,
    clockTickMillis: Long,
    nowNext: Map<String, IptvNowNext>,
    selectedChannelId: String?,
    focusSelectedChannelSignal: Int,
    focusEpgSignal: Int = 0,
    scrollToNowSignal: Int = 0,
    focusMode: EpgGridFocusMode = EpgGridFocusMode.ChannelList,
    onChannelSelect: (EnrichedChannel, IptvProgram?) -> Unit,
    onProgramSelect: (EnrichedChannel, IptvProgram?) -> Unit = onChannelSelect,
    onChannelFocused: (EnrichedChannel) -> Unit = {},
    onChannelLongPress: (EnrichedChannel) -> Unit = {},
    favorites: Set<String>,
    compact: Boolean = false,
    gridFocused: Boolean = false,
    // True while something is layered over the guide (the search overlay). The focus-restoring
    // effects below re-assert repeatedly by design, to outlast the sidebar's exit animation —
    // which means that when an EPG merge hands them a new `channels` reference while an overlay
    // is open, they drag focus back out of it. Suspending them is the only way an overlay can
    // reliably hold focus, short of unmounting the grid.
    focusSuspended: Boolean = false,
    onMoveLeftFromChannels: () -> Unit = {},
    onMoveUpFromTopOfChannels: () -> Unit = {},
    onEnterEpg: (EnrichedChannel) -> Unit = {},
    onExitEpg: (EnrichedChannel?) -> Unit = {},
    emptyMessage: String = "Loading channels…",
    // Time-scale multiplier. The Music group zooms in so 3-4 minute songs are readable cells
    // instead of slivers (Joe, 2026-10-03), with 5-minute ruler labels to match.
    zoom: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val pxPerMin = (if (compact) 96f / 30f else LiveDims.EpgPxPerMinute.toFloat()) * zoom
    val slotMinutes = if (zoom >= 3f) 5 else 30
    val selectedChannelFocusRequester = remember { FocusRequester() }
    val firstChannelFocusRequester = remember { FocusRequester() }
    val headerHeight = if (compact) 32.dp else LiveDims.EpgHeaderHeight
    val channelColumnWidth = if (compact) 164.dp else LiveDims.EpgChannelColWidth
    val halfHourWidth = (pxPerMin * slotMinutes).dp
    val rowHeight = if (compact) 52.dp else LiveDims.EpgRowHeight
    val channelFocusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }
    val programFocusRequesters = remember { mutableStateMapOf<String, List<FocusRequester>>() }
    val programFocusTargets = remember { mutableStateMapOf<String, List<ProgramFocusTarget>>() }

    // Stable identity for `channels` — an EPG/nowNext merge hands this composable a fresh list
    // reference every time it ticks, even when the channel set and order haven't changed at all
    // (same underlying churn as TvViewModel's channelsIdentitySignature fix). Keying focus/scroll
    // state on the raw list reference instead of this meant a routine EPG tick — which happens
    // continuously while the guide is open — reset in-progress channel navigation back to the
    // selected channel mid-scroll, and could also drag focus away from wherever the user had
    // just moved it. Cheap by design (size + endpoints, not a full pass) since it's recomputed
    // on every `channels` reference change.
    val channelsIdentity = remember(channels) {
        Triple(channels.size, channels.firstOrNull()?.id, channels.lastOrNull()?.id)
    }

    // Dynamic PPV/event channels (UFC Fight Pass, NFL Game Pass, DAZN, generic numbered PPV
    // slots) frequently have zero real XMLTV programme data — verified directly against
    // Dispatcharr's /output/epg for NFL Game Pass: a <channel> exists but no <programme>
    // entries at all, while a normal channel like ESPN HD has 10. Falls back to parsing the
    // matchup + start time the provider already bakes into the channel name (Joe, 2026-09-20:
    // "why do they all say no info but tivimate has it?" — TiviMate evidently reads the same
    // name text). Only fills in channels with no real listing; never overrides real EPG data.
    val effectiveNowNext = remember(channels, nowNext, clockTickMillis / 30_000L) {
        if (channels.isEmpty()) {
            nowNext
        } else {
            val augmented = HashMap<String, IptvNowNext>(nowNext.size + 16)
            augmented.putAll(nowNext)
            for (ch in channels) {
                val existing = nowNext[ch.id]
                val hasRealData = existing != null &&
                    (existing.now != null || existing.next != null || existing.upcoming.isNotEmpty())
                if (!hasRealData) {
                    // HDHR's LA locals are now stacked as failover streams on the same
                    // Dispatcharr channel objects Sanctum's real EPG is already assigned to
                    // (2026-09-28), so they arrive in `nowNext` with real data like everything
                    // else -- the client-side name-matching override this used to need is gone.
                    synthesizeNowNextFromChannelName(ch.name, clockTickMillis)?.let { synth ->
                        augmented[ch.id] = synth
                    }
                }
            }
            augmented
        }
    }

    val maxCatchupDays = remember(channels) {
        channels.maxOfOrNull { ch -> effectiveCatchupDays(ch) } ?: 0
    }
    // Window is anchored to "now", unlike the old midnight anchor that stayed
    // valid all day — recompute once per half-hour bucket (via clockTickMillis,
    // which ticks every 30s from the caller) so a long-open Live TV session
    // keeps sliding the window forward instead of freezing at whatever "now"
    // was when the screen first composed.
    val todayStartMillis = remember(clockTickMillis / (30L * 60_000L)) { roundedWindowStart() }
    val windowStartMillis = remember(todayStartMillis, maxCatchupDays) {
        todayStartMillis - maxCatchupDays * 24L * 60L * 60_000L
    }
    val windowEndMillis = remember(todayStartMillis) {
        todayStartMillis + EpgWindowMinutes * 60L * 1000L
    }
    val slotCount = remember(windowStartMillis, windowEndMillis, slotMinutes) {
        (((windowEndMillis - windowStartMillis) / 60_000L) / slotMinutes).toInt().coerceAtLeast(1)
    }
    val slots = remember(windowStartMillis, slotCount, slotMinutes) { buildHalfHourSlots(windowStartMillis, slotCount, slotMinutes) }

    // Shared horizontal scroll state — always use System.currentTimeMillis() here, not
    // clockTickMillis, because clockTickMillis can be stale after device sleep.
    val nowScrollPx = with(density) {
        val nowOffsetMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).coerceAtLeast(0L).toInt()
        ((nowOffsetMin * pxPerMin).dp.roundToPx() - 30.dp.roundToPx()).coerceAtLeast(0)
    }
    val hScroll = rememberScrollState(initial = nowScrollPx)
    // Defer EPG program cell composition by one frame so the guide opens without blocking the
    // main thread — channel list appears instantly, programs render on the next frame.
    var epgReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        epgReady = true
    }
    // A single LazyListState handles vertical scrolling for both channels and EPG.
    val channelListState = rememberLazyListState()
    var didPositionInitialSelection by remember(channelsIdentity) { mutableStateOf(false) }
    var activeChannelFocusId by remember(channelsIdentity) { mutableStateOf(selectedChannelId) }
    var pendingChannelFocusId by remember(channelsIdentity) { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    // Scroll just enough to show a row, with one row of context above/below, instead of pinning
    // it to the top on every press. scrollToItem(rowIdx) on each move re-anchored the whole list
    // every up/down, so the guide slid under a highlight that never moved -- what Joe called
    // focus "jumping around" (2026-12-14). TiviMate-style: the highlight walks, the list follows.
    suspend fun bringRowIntoView(rowIdx: Int) {
        val info = channelListState.layoutInfo
        val full = info.visibleItemsInfo.filter {
            it.offset >= info.viewportStartOffset && it.offset + it.size <= info.viewportEndOffset
        }
        if (full.size < 3) { channelListState.scrollToItem(rowIdx); return }
        val first = full.first().index
        val last = full.last().index
        val lastIdx = channels.lastIndex
        val topOk = rowIdx > first || first == 0
        val bottomOk = rowIdx < last || last == lastIdx
        if (rowIdx in first..last && topOk && bottomOk) return
        val target = if (rowIdx <= first) rowIdx - 1 else rowIdx - full.size + 2
        channelListState.scrollToItem(target.coerceIn(0, lastIdx.coerceAtLeast(0)))
    }
    // Last signal/list each focus-restoring effect actually acted on. Those effects are also
    // keyed on selectedChannelId so outside jumps (search pick, remote tune) land, but the user's
    // own moves change it too; without this, every up/down re-ran them, re-scrolling the list and
    // (in the programme grid) yanking focus back to the channel column or to "now".
    val handledFocusSignal = remember { arrayOfNulls<Any>(2) }
    // Channels this grid itself just reported focused. selectedChannelId trails the real focus by
    // a recomposition, so on a quick run of presses it arrives as a channel already passed; it must
    // not count as an outside jump, or the effects pull focus back to it and swallow the presses
    // in between (office Onn, 2026-12-14: 6 quick downs moved 3 rows).
    val reportedFocusIds = remember { ArrayDeque<String>() }
    fun reportFocused(ch: EnrichedChannel) {
        reportedFocusIds.remove(ch.id)
        reportedFocusIds.addLast(ch.id)
        while (reportedFocusIds.size > 12) reportedFocusIds.removeFirst()
        onChannelFocused(ch)
    }
    val handledEpgSignal = remember { arrayOfNulls<Any>(2) }
    // Holds the in-flight keepChannelFocus() job so a new up/down move cancels the previous
    // one instead of racing it. Holding the key repeats moveChannelFocus() faster than each
    // scrollToItem()+retry-loop coroutine finishes; without cancellation, an older job's
    // delayed requestFocus() could land after a newer one and yank focus back a row, which
    // read as the channel list "sticking" during a fast up/down (Joe, 2026-09-15).
    val focusMoveJobHolder = remember { arrayOfNulls<Job>(1) }
    // Bumped whenever any program cell gains focus; requestProgramFocus() checks it.
    val cellFocusSeq = remember { intArrayOf(0) }
    fun requestProgramFocus(rowIdx: Int, targetIdx: Int): Boolean {
        val channel = channels.getOrNull(rowIdx) ?: return false
        val requesters = programFocusRequesters[channel.id].orEmpty()
        if (requesters.isEmpty()) return false
        val safeTargetIdx = targetIdx.coerceIn(0, requesters.lastIndex)
        scope.launch {
            bringRowIntoView(rowIdx)
            // Verify it took, and retry if not. Right after a popup menu closes, Compose
            // re-homes focus from the removed menu onto the grid itself in the same frame, and
            // a one-shot requestFocus() here silently lost that race: focus sat on a node with
            // no D-pad handling and the guide froze until Back (Joe, 2026-10-03, reproduced on
            // the Shield). Stops as soon as any cell gains focus, so it can't yank the user back
            // if they've already moved on.
            val start = cellFocusSeq[0]
            val keepX = hScroll.value
            repeat(8) {
                val target = programFocusRequesters[channel.id]?.getOrNull(safeTargetIdx) ?: return@launch
                runCatching { target.requestFocus() }
                withFrameNanos { }
                if (cellFocusSeq[0] != start) {
                    // Focusing a long programme (a game that began an hour ago) makes Compose
                    // scroll its *start* into view, so up/down through the 23:00 column snapped
                    // the guide back to 21:30 (office Onn, 2026-12-14). If it also covers the
                    // time already on screen, put the view back where the user was looking.
                    val t = programFocusTargets[channel.id]?.getOrNull(safeTargetIdx)
                    if (t != null) {
                        val startPx = with(density) { (t.startMin * pxPerMin).dp.toPx() }
                        val endPx = with(density) { (t.endMin * pxPerMin).dp.toPx() }
                        val margin = with(density) { 48.dp.toPx() }
                        if (startPx < keepX && endPx > keepX + margin) {
                            withFrameNanos { }
                            hScroll.scrollTo(keepX)
                        }
                    }
                    return@launch
                }
                delay(30L)
            }
        }
        return true
    }

    fun nearestProgramIndex(rowIdx: Int, anchorStartMin: Int): Int? {
        val channel = channels.getOrNull(rowIdx) ?: return null
        val targets = programFocusTargets[channel.id].orEmpty()
        if (targets.isEmpty()) return null
        return targets
            .withIndex()
            .minByOrNull { (_, target) -> target.distanceTo(anchorStartMin) }
            ?.index
    }

    fun requestNearestProgramFocus(rowIdx: Int, anchorStartMin: Int): Boolean {
        val targetIdx = nearestProgramIndex(rowIdx, anchorStartMin) ?: return false
        return requestProgramFocus(rowIdx, targetIdx)
    }

    fun keepChannelFocus(rowIdx: Int): Boolean {
        val channel = channels.getOrNull(rowIdx) ?: return true
        activeChannelFocusId = channel.id
        pendingChannelFocusId = channel.id
        // Deliberately NOT calling onChannelFocused(channel) here. It used to fire eagerly,
        // synchronously, on every single call -- i.e. on every accelerated key-repeat during a
        // hold, regardless of whether the row below ever actually got real focus. That drives
        // LiveTvScreen's focusedChannelId, which feeds the "CH ###" header and each row's
        // isActive styling, so a fast hold made the header race far ahead of wherever the
        // LazyColumn had actually managed to scroll+focus to -- "press Up on 170, header jumps
        // to 217, highlight stays on 170 for a few tries" (Joe, 2026-09-15). The row's own
        // onFocused callback below already reports onChannelFocused() the moment Compose focus
        // genuinely lands there (gated by pendingChannelFocusId against stale/out-of-order
        // events), which is the only signal that should ever drive visible UI.
        focusMoveJobHolder[0]?.cancel()
        focusMoveJobHolder[0] = scope.launch {
            bringRowIntoView(rowIdx)
            delay(16L)
            // heldStep() (ChannelRow.kt) widens the jump to up to 8 rows per key-repeat the
            // longer Up/Down is held, so a fast hold can land rowIdx well outside the LazyColumn's
            // previously-composed window. Composing+measuring freshly-scrolled-into-view rows
            // (each with its own EPG lookups/badges) can take longer than a couple of frames,
            // and under any extra jank — cold JIT right after install being the obvious one,
            // Joe 2026-09-15 — 4 attempts at 16ms (~80ms total) wasn't always enough: the
            // FocusRequester for that row wasn't registered yet, every attempt failed, and the
            // highlight visibly stuck on the last row that *did* focus instead of keeping up
            // with continued holding. Give it a much longer runway (~300ms) since it still
            // returns the instant a real requestFocus() succeeds — this only matters when the
            // fast path was already failing.
            repeat(15) { attempt ->
                val requester = channelFocusRequesters[channel.id] ?: when {
                    rowIdx == 0 -> firstChannelFocusRequester
                    channel.id == selectedChannelId -> selectedChannelFocusRequester
                    else -> null
                }
                if (requester != null && runCatching { requester.requestFocus() }.isSuccess) {
                    return@launch
                }
                if (attempt < 14) delay(20L)
            }
            // All retries exhausted — clear pending so future onFocused calls aren't blocked
            if (pendingChannelFocusId == channel.id) pendingChannelFocusId = null
        }
        return true
    }

    fun moveChannelFocus(delta: Int): Boolean {
        val anchorId = activeChannelFocusId ?: selectedChannelId
        val anchorIdx = anchorId?.let { id -> channels.indexOfFirst { it.id == id } }
            ?.takeIf { it >= 0 }
            ?: channels.indexOfFirst { it.id == selectedChannelId }
        val lastIdx = channels.lastIndex
        if (lastIdx < 0) {
            onMoveUpFromTopOfChannels()
            return true
        }
        // No anchor at all (null selectedChannelId on first entry) — start from first/last
        val safeIdx = if (anchorIdx < 0) {
            if (delta > 0) 0 else lastIdx
        } else anchorIdx

        // True circular wraparound (single remainder-preserving hop), not "snap exactly to the
        // boundary, only actually wrap on a later separate press". That older approach threw
        // away how far a jump overshot by, and heldStep() (ChannelRow.kt) can hold near its max
        // acceleration (8 rows/event) for the whole span of one continuous hold — so on a list
        // short enough for that max to matter (an 11-channel Favorites list, Joe, 2026-09-15),
        // every held repeat re-overshot the exact boundary the previous repeat had just
        // snapped/wrapped to, producing a stable 3-4 row cycle that always landed back on the
        // same couple of channels (NFL Network/ESPN) instead of moving — reads identically to
        // being stuck. Modulo arithmetic preserves the overshoot distance, so a fast hold keeps
        // advancing through genuinely new rows every repeat instead of bouncing in place,
        // regardless of list length or how large heldStep()'s delta gets.
        val listSize = lastIdx + 1
        val cappedDelta = delta.coerceIn(-lastIdx, lastIdx)
        val nextIdx = ((safeIdx + cappedDelta) % listSize + listSize) % listSize
        return keepChannelFocus(nextIdx)
    }

    // Scroll the grid to the active channel whenever the selection changes
    // from outside (e.g. search result picked). Uses a keyed LaunchedEffect
    // on both selection and channel list identity so a late-arriving list
    // still lands on the right row.
    LaunchedEffect(selectedChannelId, channelsIdentity) {
        if (didPositionInitialSelection) return@LaunchedEffect
        val id = selectedChannelId ?: return@LaunchedEffect
        val idx = channels.indexOfFirst { it.id == id }
        if (idx < 0) return@LaunchedEffect
        channelListState.scrollToItem(idx)
        didPositionInitialSelection = true
    }

    LaunchedEffect(focusSelectedChannelSignal, selectedChannelId, channelsIdentity) {
        if (focusSuspended) return@LaunchedEffect
        if (focusSelectedChannelSignal == 0) return@LaunchedEffect
        val id = selectedChannelId ?: return@LaunchedEffect
        val idx = channels.indexOfFirst { it.id == id }
        if (idx < 0) return@LaunchedEffect
        if (handledFocusSignal[0] == focusSelectedChannelSignal && handledFocusSignal[1] == channelsIdentity &&
            id in reportedFocusIds) return@LaunchedEffect // the user's own move, not an outside jump
        handledFocusSignal[0] = focusSelectedChannelSignal
        handledFocusSignal[1] = channelsIdentity
        activeChannelFocusId = id
        pendingChannelFocusId = id
        channelListState.scrollToItem(idx)
        // A single delayed attempt can lose the race against this row's own layout
        // pass right after switching categories (new channel list, freshly composed
        // rows) — that's what left the row looking focused (forceFocused/isActive
        // styling) while no row actually held real input focus, so up/down did
        // nothing until another left/right re-triggered this signal. Retry instead
        // of guessing one delay, same fix as the browse-overlay focus bug.
        //
        // When this fires because the sidebar just closed (CategorySidebar's
        // onMoveRight -> focusChannelList), requestFocus() can report success here
        // and still lose the row's real focus a moment later: CategorySidebar sits
        // behind an AnimatedVisibility with a 180ms exit animation, and the old
        // sidebar composable — with its own focused row — isn't disposed until that
        // finishes. If this row grabs focus before that disposal happens, the
        // disposal can silently clear focus again afterward, with no exception and
        // no onFocusChanged callback to catch it (confirmed via instrumented logcat:
        // requestFocus() reported success in both the working and the stuck case —
        // it only proves the call didn't throw, not that focus survived). So this
        // no longer stops at the first non-throwing requestFocus() — it keeps
        // re-asserting across a window that comfortably outlasts the sidebar's
        // 180ms exit animation, so the last attempt always lands after that
        // disposal, not before it.
        repeat(7) { attempt ->
            delay(if (attempt == 0) 32L else 40L)
            runCatching { selectedChannelFocusRequester.requestFocus() }
        }
        if (pendingChannelFocusId == id) pendingChannelFocusId = null
    }

    LaunchedEffect(focusEpgSignal, selectedChannelId, channelsIdentity, windowStartMillis) {
        if (focusSuspended) return@LaunchedEffect
        if (focusEpgSignal == 0) return@LaunchedEffect
        val id = selectedChannelId ?: return@LaunchedEffect
        val idx = channels.indexOfFirst { it.id == id }
        if (idx < 0) return@LaunchedEffect
        if (handledEpgSignal[0] == focusEpgSignal && handledEpgSignal[1] == channelsIdentity &&
            id in reportedFocusIds) return@LaunchedEffect // moving between programme rows
        handledEpgSignal[0] = focusEpgSignal
        handledEpgSignal[1] = channelsIdentity
        val nowMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).toInt()
        repeat(6) {
            if (requestNearestProgramFocus(idx, nowMin)) return@LaunchedEffect
            delay(50L)
        }
        keepChannelFocus(idx)
    }

    // Zoom change (switching into or out of the Music group): the scroll offset is in pixels, so
    // it now points at a different time. Re-anchor to "now" once the new width is laid out.
    var lastPxPerMin by remember { mutableStateOf(pxPerMin) }
    LaunchedEffect(pxPerMin) {
        if (pxPerMin == lastPxPerMin) return@LaunchedEffect
        lastPxPerMin = pxPerMin
        with(density) {
            val nowOffsetMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000f)
            val targetPx = ((nowOffsetMin * pxPerMin).dp.toPx() - 30.dp.toPx()).toInt().coerceAtLeast(0)
            withTimeoutOrNull(2_000L) { snapshotFlow { hScroll.maxValue }.first { it >= targetPx } }
            hScroll.scrollTo(targetPx)
        }
    }

    LaunchedEffect(windowStartMillis) {
        // scrollBy clamps to maxValue, which is 0 before content is laid out (epgReady=false).
        // Wait for maxValue > 0 so scrollTo doesn't reset the initial nowScrollPx to 0.
        snapshotFlow { hScroll.maxValue }.first { it > 0 }
        with(density) {
            // Use System.currentTimeMillis() directly — clockTickMillis may be stale after sleep.
            val nowOffsetMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).toInt()
            val targetPx = (nowOffsetMin * pxPerMin).dp.toPx().toInt() - 30.dp.toPx().toInt()
            hScroll.scrollTo(targetPx.coerceAtLeast(0))
        }
    }

    // Snap back to "now" when exiting EPG mode (user navigated into future programs then came back).
    LaunchedEffect(focusMode) {
        if (focusMode != EpgGridFocusMode.ChannelList) return@LaunchedEffect
        snapshotFlow { hScroll.maxValue }.first { it > 0 }
        with(density) {
            val nowOffsetMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).toInt()
            val targetPx = (nowOffsetMin * pxPerMin).dp.toPx().toInt() - 30.dp.toPx().toInt()
            hScroll.animateScrollTo(targetPx.coerceAtLeast(0))
        }
    }

    // Fired on screen resume (wake from sleep) to re-anchor the guide to current time.
    LaunchedEffect(scrollToNowSignal) {
        if (scrollToNowSignal == 0) return@LaunchedEffect
        snapshotFlow { hScroll.maxValue }.first { it > 0 }
        with(density) {
            val nowOffsetMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).toInt()
            val targetPx = (nowOffsetMin * pxPerMin).dp.toPx().toInt() - 30.dp.toPx().toInt()
            hScroll.animateScrollTo(targetPx.coerceAtLeast(0))
        }
    }

    // Glass: the grid is one frosted tray (radius 15, the launcher drawer's 30 px) instead of
    // a black slab; the header and channel column sit on it without their own fill.
    val glass = LiveColors.IsGlass
    val glassTray = RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)
    Column(
        modifier = modifier.fillMaxSize().then(
            if (glass) Modifier.clip(glassTray).background(LiveColors.PanelDeep)
            else Modifier.background(LiveColors.Bg)
        ),
    ) {
        // ─── Header row ─────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(if (glass) Color.Transparent else LiveColors.PanelDeep),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Sticky channel-column label + current CH indicator
            Row(
                modifier = Modifier
                    .width(channelColumnWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CHANNELS", style = LiveType.SectionTag.copy(color = LiveColors.FgMute))
                    Text(channels.size.toString(),
                        style = LiveType.NumberMono.copy(color = LiveColors.FgDim))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CH", style = LiveType.SectionTag.copy(color = (LocalFocusBorderColorOverride.current ?: LiveColors.Accent)))
                    val currentNumber = channels.firstOrNull { it.id == selectedChannelId }?.numberLabel
                    Text(
                        currentNumber ?: "—",
                        style = LiveType.NumberMono.copy(color = (LocalFocusBorderColorOverride.current ?: LiveColors.Accent)),
                    )
                }
            }
            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(LiveColors.DividerStrong)
            )
            // Scrolling time ruler with NOW pill pinned to the current minute.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(hScroll),
            ) {
                Row {
                    slots.forEach { slot ->
                        Box(
                            modifier = Modifier
                                .width(halfHourWidth)
                                .fillMaxHeight()
                                .padding(start = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = slot.label,
                                style = LiveType.TimeMono.copy(color = LiveColors.FgDim),
                            )
                        }
                    }
                }
                // Cyan "NOW hh:mm" pill hovering above the now-line inside the header.
                if (clockTickMillis in windowStartMillis until windowEndMillis) {
                    val nowMin = ((clockTickMillis - windowStartMillis) / 60_000L).toInt()
                    val nowOffset = (nowMin * pxPerMin).dp
                    Box(
                        modifier = Modifier
                            .offset(x = nowOffset - 46.dp, y = 6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background((LocalFocusBorderColorOverride.current ?: LiveColors.Accent))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "NOW " + formatClock(clockTickMillis),
                            style = LiveType.Badge.copy(color = if (glass) Color.White else LiveColors.Bg),
                        )
                    }
                }
            }
        }

        // Thin divider under header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(LiveColors.Divider),
        )

        // ─── Body ───────────────────────────────────────────────────
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val totalWidth = halfHourWidth * slots.size
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onKeyEvent { ev ->
                        if (ev.type != KeyEventType.KeyDown || (ev.key != Key.Back && ev.key != Key.Escape)) {
                            return@onKeyEvent false
                        }
                        if (focusMode == EpgGridFocusMode.Epg) {
                            onExitEpg(selectedChannelId?.let { id -> channels.firstOrNull { it.id == id } })
                            selectedChannelFocusRequester.requestFocus()
                        } else {
                            onMoveLeftFromChannels()
                        }
                        true
                    }
            ) {
                if (channels.isEmpty()) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emptyMessage,
                            style = LiveType.SectionTag.copy(color = LiveColors.FgMute),
                        )
                    }
                }
                LazyColumn(
                    state = channelListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .xadarrDpadFocusGroup()
                ) {
                    itemsIndexed(
                        channels,
                        key = { _, ch -> ch.id },
                        contentType = { _, _ -> "channelRowAndPrograms" }
                    ) { idx, ch ->
                        val channelFocusRequester = remember(ch.id) { FocusRequester() }
                        SideEffect {
                            channelFocusRequesters[ch.id] = channelFocusRequester
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeight)
                        ) {
                            // 1. Channel item (fixed width, doesn't scroll horizontally)
                            ChannelRow(
                                channel = ch,
                                isActive = ch.id == selectedChannelId,
                                clockTickMillis = clockTickMillis,
                                nowNext = effectiveNowNext[ch.id],
                                isFavorite = ch.id in favorites,
                                stripe = idx % 2 == 1,
                                onClick = { onChannelSelect(ch, null) },
                                onFocused = {
                                    val pendingId = pendingChannelFocusId
                                    if (pendingId != null && pendingId != ch.id) {
                                        return@ChannelRow
                                    }
                                    pendingChannelFocusId = null
                                    activeChannelFocusId = ch.id
                                    reportFocused(ch)
                                },
                                onMoveLeft = onMoveLeftFromChannels,
                                onMoveRight = {
                                    val nowMin = ((System.currentTimeMillis() - windowStartMillis) / 60_000L).toInt()
                                    onEnterEpg(ch)
                                    if (requestNearestProgramFocus(idx, nowMin)) {
                                        true
                                    } else {
                                        keepChannelFocus(idx)
                                    }
                                    true
                                },
                                onMoveUp = { step -> moveChannelFocus(-step) },
                                onMoveDown = { step -> moveChannelFocus(+step) },
                                onPageUp = { moveChannelFocus(-5) },
                                onPageDown = { moveChannelFocus(+5) },
                                onLongPress = { onChannelLongPress(ch) },
                                rowHeight = rowHeight,
                                forceFocused = gridFocused &&
                                    focusMode == EpgGridFocusMode.ChannelList &&
                                    ch.id == selectedChannelId,
                                modifier = Modifier
                                    .width(channelColumnWidth)
                                    .background(if (glass) Color.Transparent else LiveColors.PanelDeep)
                                    .focusRequester(channelFocusRequester)
                                    .then(if (idx == 0) Modifier.focusRequester(firstChannelFocusRequester) else Modifier)
                                    .then(if (ch.id == selectedChannelId) Modifier.focusRequester(selectedChannelFocusRequester) else Modifier),
                            )

                            // 2. Vertical Divider
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(LiveColors.Divider)
                            )

                            // 3. EPG programs row (scrolls horizontally using the shared hScroll)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .horizontalScroll(hScroll)
                            ) {
                                if (epgReady) {
                                val rowPrograms = remember(
                                    ch.id,
                                    effectiveNowNext[ch.id],
                                    windowStartMillis,
                                    windowEndMillis,
                                ) {
                                    programsInWindow(effectiveNowNext[ch.id], windowStartMillis, windowEndMillis)
                                }
                                ProgramsRow(
                                    channel = ch,
                                    programs = rowPrograms,
                                    clockTickMillis = clockTickMillis,
                                    windowStartMillis = windowStartMillis,
                                    windowEndMillis = windowEndMillis,
                                    totalWidth = totalWidth,
                                    pxPerMin = pxPerMin,
                                    stripe = idx % 2 == 1,
                                    isActive = ch.id == selectedChannelId && focusMode == EpgGridFocusMode.Epg,
                                    epgMode = focusMode == EpgGridFocusMode.Epg,
                                    rowHeight = rowHeight,
                                    onClick = { program ->
                                        if (isLibraryChannelGroup(ch.source.group)) {
                                            // Opens a popup menu; pulling focus back to the channel
                                            // row here (delayed retries) stole it from the menu.
                                            onProgramSelect(ch, program)
                                        } else {
                                            onExitEpg(ch)
                                            onProgramSelect(ch, program)
                                            keepChannelFocus(idx)
                                        }
                                    },
                                    onFocused = {
                                        cellFocusSeq[0]++
                                        if (focusMode == EpgGridFocusMode.Epg) {
                                            activeChannelFocusId = ch.id
                                            reportFocused(ch)
                                        }
                                    },
                                    onMoveVertically = { targetRowIdx, cellStartMin ->
                                        // The time cursor never goes earlier than what's on screen:
                                        // stepping through a game that began at 21:30 used to drag
                                        // the next row's pick (and the view) back to 21:30.
                                        val leftEdgeMin = with(density) { hScroll.value.toDp().value / pxPerMin }.toInt()
                                        val anchorStartMin = maxOf(cellStartMin, leftEdgeMin + 15)
                                        if (!requestNearestProgramFocus(targetRowIdx, anchorStartMin)) {
                                            val clampedIdx = targetRowIdx.coerceIn(0, channels.lastIndex)
                                            keepChannelFocus(clampedIdx)
                                            onExitEpg(channels.getOrNull(clampedIdx))
                                        }
                                        true
                                    },
                                    onMoveLeftFromStart = {
                                        onExitEpg(ch)
                                        keepChannelFocus(idx)
                                        true
                                    },
                                    rowIdx = idx,
                                    focusRequesters = programFocusRequesters,
                                    focusTargets = programFocusTargets,
                                    hScrollPx = { hScroll.value },
                                )
                                } // epgReady
                            }
                        }
                    }
                }

                // NOW glow line across full body
                if (clockTickMillis in windowStartMillis until windowEndMillis) {
                    val nowMin = ((clockTickMillis - windowStartMillis) / 60_000L).toInt()
                    val xDpInside = (nowMin * pxPerMin).dp - with(density) { hScroll.value.toDp() }
                    if (xDpInside >= 0.dp) {
                        val xDp = channelColumnWidth + 1.dp + xDpInside
                        // This draws on top of every row's content, including whichever program
                        // title text happens to fall at the current-time x-position in every
                        // channel row — a fully opaque 2dp bar there visually sliced through
                        // letters instead of just marking a position (Joe, 2026-09-19: "the
                        // programs line cuts the current timeline's title"). Program cells use an
                        // opaque background (LiveColors.Panel) except the one actually-airing
                        // cell per row, so drawing this behind row content instead would hide it
                        // almost everywhere rather than fix the overlap. Translucent tint reads
                        // the same as a position marker while staying readable through text,
                        // matching how other EPG guides mark "now" without obscuring it.
                        Box(
                            modifier = Modifier
                                .offset(x = xDp)
                                .fillMaxHeight()
                                .width(2.dp)
                                .background((LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.4f)),
                        )
                        // Glow behind the tinted line
                        Box(
                            modifier = Modifier
                                .offset(x = xDp - 3.dp)
                                .fillMaxHeight()
                                .width(8.dp)
                                .background((LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.16f)),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProgramsRow(
    channel: EnrichedChannel,
    programs: List<IptvProgram>,
    clockTickMillis: Long,
    windowStartMillis: Long,
    windowEndMillis: Long,
    totalWidth: Dp,
    pxPerMin: Float,
    stripe: Boolean,
    isActive: Boolean,
    epgMode: Boolean,
    rowHeight: Dp,
    onClick: (IptvProgram?) -> Unit,
    onFocused: () -> Unit,
    onMoveVertically: (rowIdx: Int, anchorStartMin: Int) -> Boolean,
    onMoveLeftFromStart: () -> Boolean,
    rowIdx: Int,
    focusRequesters: MutableMap<String, List<FocusRequester>>,
    focusTargets: MutableMap<String, List<ProgramFocusTarget>>,
    hScrollPx: () -> Int = { 0 },
) {
    val density = LocalDensity.current
    val nowMillis = clockTickMillis
    Box(
        modifier = Modifier
            .width(totalWidth)
            .height(rowHeight)
            .clipToBounds()
            .background(
                when {
                    isActive -> LiveColors.FocusBg
                    stripe -> LiveColors.RowStripe
                    else -> Color.Transparent
                }
            ),
    ) {
        val placements = remember(programs, windowStartMillis, windowEndMillis, nowMillis, channel.source.group) {
            // "Shows" channel gaps are a genuinely-not-released-yet episode, not a missing EPG
            // feed -- "No Information" would read as a data problem instead of the intended
            // "nothing airs here until then" (see plan: project_nostalgex_style_media_channel).
            val placeholderText = if (isLibraryChannelGroup(channel.source.group)) "Not yet released" else "No Information"
            buildProgramPlacements(programs, windowStartMillis, windowEndMillis, nowMillis, placeholderText)
        }
        val focusablePlacementIndices = remember(placements, channel.catchupDays, nowMillis, epgMode) {
            if (!epgMode) return@remember emptyList()
            placements.mapIndexedNotNull { index, placement ->
                val canFocus = placement.canFocus(channel, nowMillis)
                if (canFocus) index else null
            }
        }
        val rowFocusRequesters = remember(channel.id, focusablePlacementIndices.size) {
            List(focusablePlacementIndices.size) { FocusRequester() }
        }
        val rowFocusTargets = remember(placements, focusablePlacementIndices) {
            focusablePlacementIndices.mapNotNull { index ->
                placements.getOrNull(index)?.let { placement ->
                    ProgramFocusTarget(placement.startMin, placement.endMin)
                }
            }
        }
        SideEffect {
            focusRequesters[channel.id] = rowFocusRequesters
            focusTargets[channel.id] = rowFocusTargets
        }
        if (placements.isNotEmpty()) {
            placements.forEachIndexed { placementIndex, placement ->
                val offset = (if (placement.isPlaceholder) placement.startMin.toFloat() else placement.startMinExact(windowStartMillis)).let { (it * pxPerMin).dp }
                val width = (placement.durationMinExact(windowStartMillis, windowEndMillis) * pxPerMin).dp
                val isCatchupSupported = placement.isCatchupSupported(channel, nowMillis)
                val focusableIndex = focusablePlacementIndices.indexOf(placementIndex)
                val isFocusable = focusableIndex >= 0
                ProgramCell(
                    program = placement.program,
                    clockTickMillis = clockTickMillis,
                    width = width,
                    // A gap-filler placeholder spanning "now" isn't a real airing program — a
                    // "LIVE Not yet released" badge is nonsensical (Joe, 2026-09-29, screenshot:
                    // "whats with the LIVE nit yet released"). Same latent issue existed for real
                    // channels' "No Information" gaps too, just less visibly self-contradictory.
                    isNow = placement.isNow && !placement.isPlaceholder,
                    isPast = placement.isPast,
                    isFocusTarget = placement.isNow,
                    focusable = isFocusable,
                    isCatchupSupported = isCatchupSupported,
                    // Always pass the real program through — ProgramInfoPopup (the receiver at
                    // the call site) decides what's watchable (live/catchup) vs. info-only
                    // (future) itself. Used to null this out for anything that wasn't past+
                    // catchup-eligible, which was correct back when this click went straight to
                    // playback (blind-playing a future program's nonexistent catchup URL would
                    // have been worse than doing nothing) but now just silently swallows the
                    // program and skips the info popup entirely for live/future cells (Joe,
                    // 2026-08-14: "I goto the program I press and it goes back").
                    onClick = { onClick(placement.program) },
                    onFocused = onFocused,
                    onMoveLeft = {
                        if (focusableIndex > 0) {
                            rowFocusRequesters[focusableIndex - 1].requestFocus()
                            true
                        } else {
                            onMoveLeftFromStart()
                        }
                    },
                    onMoveRight = {
                        if (focusableIndex in 0 until rowFocusRequesters.lastIndex) {
                            rowFocusRequesters[focusableIndex + 1].requestFocus()
                            true
                        } else {
                            false
                        }
                    },
                    onMoveUp = {
                        onMoveVertically(rowIdx - 1, placement.startMin)
                    },
                    onMoveDown = {
                        onMoveVertically(rowIdx + 1, placement.startMin)
                    },
                    rowHeight = rowHeight,
                    focusRequester = rowFocusRequesters.getOrNull(focusableIndex),
                    stickyInsetPx = { hScrollPx() - with(density) { offset.roundToPx() } },
                    modifier = Modifier.offset(x = offset),
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun NowLine(
    clockTickMillis: Long,
    windowStartMillis: Long,
    pxPerMin: Float,
    hScrollOffsetPx: Int,
) {
    val density = LocalDensity.current
    val nowMin = ((clockTickMillis - windowStartMillis) / 60_000L).toInt()
    val xDp = with(density) { ((nowMin * pxPerMin).dp.toPx() - hScrollOffsetPx).toDp() }
    if (xDp < 0.dp) return
    Box(
        modifier = Modifier
            .offset(x = xDp)
            .fillMaxHeight()
            .width(2.dp)
            .background((LocalFocusBorderColorOverride.current ?: LiveColors.Accent)),
    )
    // Glow behind the 2dp line
    Box(
        modifier = Modifier
            .offset(x = xDp - 3.dp)
            .fillMaxHeight()
            .width(8.dp)
            .background((LocalFocusBorderColorOverride.current ?: LiveColors.Accent).copy(alpha = 0.22f)),
    )
}

private data class TimeSlot(val millis: Long, val label: String, val isNow: Boolean)

private fun buildHalfHourSlots(startMillis: Long, count: Int, slotMinutes: Int = 30): List<TimeSlot> {
    val out = ArrayList<TimeSlot>(count)
    val now = System.currentTimeMillis()
    for (i in 0 until count) {
        val t = startMillis + i * slotMinutes * 60_000L
        val isNow = now in t..(t + slotMinutes * 60_000L - 1)
        out += TimeSlot(t, formatClock(t), isNow)
    }
    return out
}

/** Round down to the start of the current day (00:00) so the user can
 *  scroll back through the full daily timeline for catchup. */
// (now - 1h) rounded down to the nearest :00/:30 — matches the 10h-wide
// window documented on EpgGrid above. Was previously rounding to midnight,
// giving a 24h+ window far wider than the at-a-glance range this grid is
// designed for.
private fun roundedWindowStart(): Long {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = System.currentTimeMillis() - 60L * 60_000L
    val roundedMinute = if (cal.get(java.util.Calendar.MINUTE) < 30) 0 else 30
    cal.set(java.util.Calendar.MINUTE, roundedMinute)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

private fun programsInWindow(
    item: IptvNowNext?,
    start: Long,
    end: Long,
): List<IptvProgram> {
    if (item == null) return emptyList()
    val buf = ArrayList<IptvProgram>(16)
    fun add(p: IptvProgram?) {
        if (p == null) return
        if (p.endUtcMillis > start && p.startUtcMillis < end) buf.add(p)
    }
    item.recent.forEach(::add)
    add(item.now)
    add(item.next)
    add(item.later)
    item.upcoming.forEach(::add)
    return buf.distinctBy { Triple(it.startUtcMillis, it.endUtcMillis, it.title) }
        .sortedBy { it.startUtcMillis }
}

private data class ProgramPlacement(
    val program: IptvProgram,
    val startMin: Int,
    val durationMin: Int,
    val isNow: Boolean,
    val isPast: Boolean,
    val isPlaceholder: Boolean = false,
) {
    val endMin: Int get() = startMin + durationMin
    // Exact position for drawing. The whole-minute fields above drive focus; drawing from them
    // left gaps and overlaps between back-to-back songs, visible once the Music zoom is on.
    fun startMinExact(windowStartMillis: Long): Float =
        (maxOf(program.startUtcMillis, windowStartMillis) - windowStartMillis) / 60_000f
    fun durationMinExact(windowStartMillis: Long, windowEndMillis: Long): Float =
        if (isPlaceholder) durationMin.toFloat()
        else ((minOf(program.endUtcMillis, windowEndMillis) - maxOf(program.startUtcMillis, windowStartMillis)) / 60_000f)
            .coerceAtLeast(durationMin.toFloat().coerceAtMost(1f))
}

private data class ProgramFocusTarget(val startMin: Int, val endMin: Int) {
    fun distanceTo(anchorStartMin: Int): Int = when {
        anchorStartMin < startMin -> startMin - anchorStartMin
        anchorStartMin > endMin -> anchorStartMin - endMin
        else -> 0
    }
}

private fun ProgramPlacement.isCatchupSupported(channel: EnrichedChannel, nowMillis: Long): Boolean {
    val days = effectiveCatchupDays(channel)
    return days > 0 &&
        !isPlaceholder &&
        program.startUtcMillis >= nowMillis - days * 24L * 60L * 60_000L
}

internal fun effectiveCatchupDays(channel: EnrichedChannel): Int {
    val explicitDays = channel.catchupDays.coerceIn(0, 7)
    if (explicitDays > 0) return explicitDays
    val source = channel.source
    val hasCatchupMetadata = !source.catchupType.isNullOrBlank() || !source.catchupSource.isNullOrBlank()
    if (hasCatchupMetadata) return 7
    val pathId = source.streamUrl.substringBefore('?')
        .trimEnd('/')
        .substringAfterLast('/')
        .substringBefore('.')
        .toIntOrNull()
    val looksLikeXtream = source.xtreamStreamId != null ||
        (pathId != null && source.streamUrl.contains("/live/", ignoreCase = true))
    return if (looksLikeXtream) 7 else 0
}

private fun ProgramPlacement.canFocus(channel: EnrichedChannel, nowMillis: Long): Boolean =
    !isPast || isCatchupSupported(channel, nowMillis)

private fun buildProgramPlacements(
    programs: List<IptvProgram>,
    windowStartMillis: Long,
    windowEndMillis: Long,
    nowMillis: Long,
    placeholderText: String = "No Information",
): List<ProgramPlacement> {
    val placements = mutableListOf<ProgramPlacement>()
    var cursor = windowStartMillis

    programs.forEach { program ->
        // 1. Fill gap before this program
        if (program.startUtcMillis > cursor) {
            val gapEnd = minOf(program.startUtcMillis, windowEndMillis)
            if (gapEnd > cursor) {
                // Clamp placeholder start to at most 60 mins before now to avoid horizontal scroll jumps
                var placeholderStart = maxOf(cursor, nowMillis - 60 * 60_000L)
                while (placeholderStart < gapEnd) {
                    val blockEnd = minOf(placeholderStart + 60 * 60_000L, gapEnd)
                    placements += ProgramPlacement(
                        program = IptvProgram(placeholderText, startUtcMillis = placeholderStart, endUtcMillis = blockEnd),
                        startMin = ((placeholderStart - windowStartMillis) / 60_000L).toInt(),
                        durationMin = ((blockEnd - placeholderStart) / 60_000L).toInt().coerceAtLeast(1),
                        isNow = nowMillis in placeholderStart until blockEnd,
                        isPast = blockEnd <= nowMillis,
                        isPlaceholder = true,
                    )
                    placeholderStart = blockEnd
                }
                cursor = gapEnd
            }
        }

        if (cursor >= windowEndMillis) return@forEach

        // 2. Add the actual program
        val clampedStart = maxOf(program.startUtcMillis, windowStartMillis, cursor)
        val clampedEnd = minOf(program.endUtcMillis, windowEndMillis)
        if (clampedEnd > clampedStart) {
            placements += ProgramPlacement(
                program = program,
                startMin = ((clampedStart - windowStartMillis) / 60_000L).toInt(),
                durationMin = ((clampedEnd - clampedStart) / 60_000L).toInt().coerceAtLeast(1),
                isNow = nowMillis in clampedStart until clampedEnd,
                isPast = clampedEnd <= nowMillis
            )
            cursor = clampedEnd
        }
    }

    // 3. Fill trailing gap
    if (cursor < windowEndMillis) {
        // Clamp placeholder start to at most 60 mins before now to avoid horizontal scroll jumps
        var placeholderStart = maxOf(cursor, nowMillis - 60 * 60_000L)
        while (placeholderStart < windowEndMillis) {
            val blockEnd = minOf(placeholderStart + 60 * 60_000L, windowEndMillis)
            placements += ProgramPlacement(
                program = IptvProgram(placeholderText, startUtcMillis = placeholderStart, endUtcMillis = blockEnd),
                startMin = ((placeholderStart - windowStartMillis) / 60_000L).toInt(),
                durationMin = ((blockEnd - placeholderStart) / 60_000L).toInt().coerceAtLeast(1),
                isNow = nowMillis in placeholderStart until blockEnd,
                isPast = blockEnd <= nowMillis,
                isPlaceholder = true,
            )
            placeholderStart = blockEnd
        }
    }

    return placements
}
