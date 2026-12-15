package com.arflix.tv.data.model

import java.time.Instant

/**
 * IPTV channel parsed from an M3U playlist.
 */
data class IptvChannel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val group: String,
    val logo: String? = null,
    val epgId: String? = null,
    val rawTitle: String = name,
    val xtreamStreamId: Int? = null,
    val catchupDays: Int = 0,
    val catchupType: String? = null,
    val catchupSource: String? = null,
    // Playlist channel number (tvg-chno), e.g. Dispatcharr's DirecTV-numbered lineup. May be a
    // decimal ("2.1"); null when the playlist doesn't carry one.
    val chno: String? = null
)

/**
 * Compact now/next program slice for a channel.
 */
data class IptvNowNext(
    val now: IptvProgram? = null,
    val next: IptvProgram? = null,
    val later: IptvProgram? = null,
    val upcoming: List<IptvProgram> = emptyList(),
    val recent: List<IptvProgram> = emptyList()  // Programs that ended within the past ~60-90 min
)

/**
 * EPG program row.
 */
data class IptvProgram(
    val title: String,
    val description: String? = null,
    val startUtcMillis: Long,
    val endUtcMillis: Long,
    /** 0..1 while this (library) program is downloading; the guide cell fills like a progress bar. */
    val downloadProgress: Float? = null,
    /**
     * Library programmes only: replaces the made-up "21:00 · 60min" line in the guide cell and the
     * NOW/NEXT header with real dates ("Aired Jun 5, 2025 · Downloaded today").
     */
    val subLabel: String? = null,
) {
    fun isLive(atUtcMillis: Long): Boolean = atUtcMillis in startUtcMillis until endUtcMillis
    fun startsInMinutes(atUtcMillis: Long): Long = ((startUtcMillis - atUtcMillis) / 60_000L).coerceAtLeast(0L)
}

/** Three-state visibility for M3U provider groups. */
enum class GroupState { Show, Hide, Remove }

/**
 * Loaded IPTV snapshot used by UI.
 */
data class IptvSnapshot(
    val channels: List<IptvChannel> = emptyList(),
    val grouped: Map<String, List<IptvChannel>> = emptyMap(),
    val nowNext: Map<String, IptvNowNext> = emptyMap(),
    val favoriteGroups: List<String> = emptyList(),
    val favoriteChannels: List<String> = emptyList(),
    val hiddenGroups: List<String> = emptyList(),
    val newGroups: List<String> = emptyList(),      // auto-hidden on first appearance
    val removedGroups: List<String> = emptyList(),  // marked for Dispatcharr blacklist
    val groupOrder: List<String> = emptyList(),
    val epgWarning: String? = null,
    val loadedAt: Instant = Instant.now()
)
