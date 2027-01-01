package com.arflix.tv.ui.screens.tv.live

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.arflix.tv.data.model.IptvChannel
import com.arflix.tv.data.model.IptvNowNext
import com.arflix.tv.data.model.IptvProgram
import com.arflix.tv.data.model.MediaItem
import com.arflix.tv.data.model.MediaType
import com.arflix.tv.data.repository.MovieGuide
import com.arflix.tv.data.repository.ShowGuideEntry
import com.arflix.tv.ui.components.ContextAction
import com.arflix.tv.ui.components.ContextMenu

/**
 * The guide's "Watchlist" group (Joe, 2026-12-31: "add watchlist as a group on the guide, just
 * like shows and movies"): one row per watchlist title, movies and shows together, in watchlist
 * order. A title that's also a Shows/Movies row borrows that row's schedule, art and actions; any
 * other title opens Details, where + adds it.
 *
 * Kept out of LiveTvScreen() on purpose: that composable is at the size limit of Android 11's
 * verifier, and growing it crashes the Shield on launch.
 */
const val WatchlistChannelGroup = "Watchlist"
private const val WatchlistChannelIdPrefix = "watch:"

fun isWatchlistChannelId(id: String?): Boolean = id != null && id.startsWith(WatchlistChannelIdPrefix)

fun watchlistChannelId(item: MediaItem): String =
    WatchlistChannelIdPrefix + (if (item.mediaType == MediaType.TV) "tv:" else "movie:") + item.id

class WatchlistGuide(
    val items: List<MediaItem>,
    private val shows: List<ShowGuideEntry>,
    private val movieGuide: MovieGuide,
) {
    private val byChannelId = items.associateBy(::watchlistChannelId)

    fun itemFor(channelId: String?): MediaItem? = channelId?.let { byChannelId[it] }

    /** The Shows/Movies row a watchlist row stands for; null if it's only on the watchlist. Other ids pass through. */
    fun libraryId(channelId: String?): String? {
        if (!isWatchlistChannelId(channelId)) return channelId
        val item = itemFor(channelId) ?: return null
        return if (item.mediaType == MediaType.TV) {
            shows.firstOrNull { it.tmdbId == item.id }?.let { "$ShowsChannelIdPrefix${it.seriesId}" }
        } else when {
            movieGuide.movies.any { it.tmdbId == item.id } -> "$MovieChannelIdPrefix${item.id}"
            movieGuide.premiering.any { it.tmdbId == item.id } -> "$PremiereChannelIdPrefix${item.id}"
            else -> null
        }
    }

    fun showFor(channelId: String?): ShowGuideEntry? =
        itemFor(channelId)?.takeIf { it.mediaType == MediaType.TV }?.let { item -> shows.firstOrNull { it.tmdbId == item.id } }

    fun toIptvChannels(): List<IptvChannel> = byChannelId.map { (id, item) ->
        IptvChannel(id = id, name = item.title, streamUrl = "", group = WatchlistChannelGroup)
    }

    fun toIptvNowNext(clockMillis: Long): Map<String, IptvNowNext> {
        if (byChannelId.isEmpty()) return emptyMap()
        val hour = 60 * 60 * 1000L
        val movieRows = movieGuide.toIptvNowNext(clockMillis)
        return byChannelId.mapValues { (id, item) ->
            showFor(id)?.toIptvNowNext(clockMillis)
                ?: libraryId(id)?.let { movieRows[it] }
                ?: IptvNowNext(now = IptvProgram(
                    title = if (item.mediaType == MediaType.TV) "TV show · Select for details" else "Movie · Select for details",
                    description = item.overview.ifBlank { null },
                    startUtcMillis = clockMillis - hour,
                    endUtcMillis = clockMillis + 12 * hour,
                ))
        }
    }
}

/** A watchlist row's menu (and its cell's, when the title has no Shows/Movies row to borrow from). */
@Composable
fun WatchlistItemMenu(
    channelId: String,
    watchlist: WatchlistGuide,
    onDetails: (MediaItem) -> Unit,
    onChangeRule: (ShowGuideEntry) -> Unit,
    onRemove: (MediaItem) -> Unit,
    /** [refocus] false when another panel takes over. */
    onClose: (refocus: Boolean) -> Unit,
) {
    val item = watchlist.itemFor(channelId)
    if (item == null) {
        LaunchedEffect(channelId) { onClose(true) }
        return
    }
    val show = watchlist.showFor(channelId)
    val inLibrary = watchlist.libraryId(channelId) != null
    ContextMenu(
        isVisible = true,
        title = item.title,
        subtitle = show?.rule?.let { "Rule: ${it.replace('_', ' ')}" }.orEmpty(),
        actions = buildList {
            add(ContextAction("info", when {
                !inLibrary -> "Details & Add"
                show != null -> "Episodes & Info"
                else -> "Movie Info"
            }, Icons.Default.Info))
            if (show != null) add(ContextAction("rule", "Change Rule", Icons.Default.Tune))
            add(ContextAction("remove", "Remove from Watchlist", Icons.Default.Remove))
        },
        onAction = { action ->
            when (action.id) {
                "info" -> { onDetails(item); onClose(true) }
                "rule" -> { onClose(false); show?.let(onChangeRule) }
                "remove" -> { onRemove(item); onClose(true) }
                else -> onClose(true)
            }
        },
        onDismiss = { onClose(true) },
    )
}

/**
 * When the highlighted watchlist row is removed (here, in Details, or in Plex), hand the guide the
 * row that took its place -- or null when the group is now empty -- so it never sits on a row that
 * no longer exists.
 */
@Composable
fun WatchlistRowGuard(
    watchlist: WatchlistGuide,
    loaded: Boolean,
    currentId: String?,
    channelsById: Map<String, EnrichedChannel>,
    onRowGone: (nextId: String?) -> Unit,
) {
    var lastPosition by remember { mutableIntStateOf(0) }
    LaunchedEffect(watchlist, loaded, currentId, channelsById) {
        if (!isWatchlistChannelId(currentId)) return@LaunchedEffect
        val position = watchlist.items.indexOfFirst { watchlistChannelId(it) == currentId }
        when {
            position >= 0 -> lastPosition = position
            // Not loaded yet, or the grid hasn't dropped the row yet: wait for the next pass.
            !loaded || channelsById.isEmpty() || currentId in channelsById -> Unit
            else -> onRowGone(
                watchlist.items.getOrNull(lastPosition.coerceAtMost(watchlist.items.lastIndex))?.let(::watchlistChannelId),
            )
        }
    }
}
