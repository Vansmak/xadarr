package com.arflix.tv.ui.screens.tv.live

import com.arflix.tv.data.model.IptvChannel
import com.arflix.tv.data.model.MediaItem
import com.arflix.tv.data.model.MediaType
import com.arflix.tv.data.repository.LibraryMovie
import com.arflix.tv.data.repository.MovieGuide
import com.arflix.tv.data.repository.ShowGuideEntry
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WatchlistGuideTest {
    private val movies = MovieGuide(movies = listOf(LibraryMovie(1, 10, "Owned", 2025, "", null, 100, false)))
    private val shows = listOf(ShowGuideEntry(seriesId = 7, tvdbId = 70, title = "Show", now = null, next = null, lastPlayed = null, tmdbId = 20))
    private val guide = WatchlistGuide(
        listOf(item(10, MediaType.MOVIE), item(20, MediaType.TV), item(20, MediaType.MOVIE), item(30, MediaType.TV)), shows, movies,
    )

    private fun item(id: Int, type: MediaType) = MediaItem(id = id, title = "T$id", mediaType = type)

    @Test
    fun rowsStandInForTheirLibraryRows() {
        assertThat(guide.libraryId("watch:movie:10")).isEqualTo("movie:10")
        assertThat(guide.libraryId("watch:tv:20")).isEqualTo("show:7")
        // Same TMDB number, different type: must not borrow the show.
        assertThat(guide.libraryId("watch:movie:20")).isNull()
        assertThat(guide.libraryId("watch:tv:30")).isNull()
        assertThat(guide.libraryId("show:7")).isEqualTo("show:7")
    }

    @Test
    fun everyRowHasAChannelAndACell() {
        val ids = guide.toIptvChannels().map { it.id }
        assertThat(ids).containsExactly("watch:movie:10", "watch:tv:20", "watch:movie:20", "watch:tv:30").inOrder()
        assertThat(guide.toIptvNowNext(0L).keys).containsExactlyElementsIn(ids)
        assertThat(ids.all { isLibraryChannelId(it) }).isTrue()
    }

    @Test
    fun watchlistSitsAfterMoviesWhenGroupsWereAlreadyOrdered() {
        val channels = (listOf("US | News", MusicChannelGroup, ShowsChannelGroup, MoviesChannelGroup).mapIndexed { i, g ->
            IptvChannel(id = "c$i", name = "c$i", streamUrl = "", group = g)
        } + guide.toIptvChannels()).mapIndexed { i, c -> c.enrich(100 + i) }
        val tree = buildCategoryTree(channels, favoritesCount = 0, recentCount = 0, groupOrder = listOf("US | News", ShowsChannelGroup, MoviesChannelGroup))
        assertThat(tree.global.categories.mapNotNull { it.playlistGroupName })
            .containsExactly("US | News", ShowsChannelGroup, MoviesChannelGroup, WatchlistChannelGroup, MusicChannelGroup).inOrder()
    }
}
