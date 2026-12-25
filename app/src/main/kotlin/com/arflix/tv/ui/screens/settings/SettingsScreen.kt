package com.arflix.tv.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.arflix.tv.BuildConfig
import androidx.compose.foundation.background
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.PermDeviceInformation
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ShortText
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.compose.foundation.layout.PaddingValues
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Icon
import com.arflix.tv.ui.components.LoadingIndicator
import com.arflix.tv.ui.components.QrCodeImage
import com.arflix.tv.ui.components.Toast
import com.arflix.tv.ui.components.ToastType as ComponentToastType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.widget.doAfterTextChanged
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.arflix.tv.data.model.CatalogConfig
import com.arflix.tv.data.model.CatalogDiscoveryResult
import com.arflix.tv.data.model.CatalogKind
import com.arflix.tv.data.model.CatalogSourceType
import com.arflix.tv.data.model.QualityFilterConfig
import com.arflix.tv.data.model.RuntimeKind
import com.arflix.tv.data.repository.HomeServerConnection
import com.arflix.tv.data.repository.HomeServerKind
import com.arflix.tv.data.repository.IptvPlaylistEntry
import com.arflix.tv.ui.components.AppTopBar
import com.arflix.tv.ui.components.AppTopBarContentTopInset
import com.arflix.tv.ui.components.CatalogueRowLayoutToggleButton
import com.arflix.tv.util.LocalDeviceType
import com.arflix.tv.util.tr
import com.arflix.tv.util.trUpper
import com.arflix.tv.ui.components.SidebarItem
import com.arflix.tv.ui.components.toggleCatalogueRowLayoutMode
import com.arflix.tv.ui.components.CardLayoutMode
import com.arflix.tv.ui.components.rememberCatalogueRowLayoutMode
import androidx.compose.material.icons.filled.CropLandscape
import androidx.compose.material.icons.filled.CropPortrait
import com.arflix.tv.ui.components.toSidebarItem
import com.arflix.tv.util.LocalNeolinkConfigured
import com.arflix.tv.ui.focus.xadarrDpadFocusGroup
import com.arflix.tv.ui.skin.resolveFocusBorderColor
import com.arflix.tv.ui.theme.ArflixTypography
import com.arflix.tv.ui.theme.appBackgroundDark
import com.arflix.tv.ui.theme.BackgroundElevated as ThemeBackgroundElevated
import com.arflix.tv.ui.theme.Pink as ThemePink
import com.arflix.tv.ui.theme.SuccessGreen
import com.arflix.tv.ui.theme.TextPrimary as ThemeTextPrimary
import com.arflix.tv.ui.theme.TextSecondary as ThemeTextSecondary
import com.arflix.tv.ui.glass.GlassFocusInk
import com.arflix.tv.ui.glass.LocalGlass
import com.arflix.tv.ui.glass.glassFocusPill
import com.arflix.tv.ui.glass.glassOr
import com.arflix.tv.ui.glass.glassSky
import com.arflix.tv.ui.glass.sheet
import kotlin.math.abs
import androidx.compose.ui.res.stringResource
import com.arflix.tv.R
import com.arflix.tv.network.OkHttpProvider

/**
 * Per-section registry of [BringIntoViewRequester]s keyed by the row's
 * `contentFocusIndex`. Rows register via [settingsFocusSlot]; the scroll
 * effect invokes `bringIntoView()` on the requester for the focused index.
 *
 * This is Compose's native mechanism for nested-scroll focus-follow; it
 * correctly handles variable-height rows and arbitrary nesting depth
 * between the slot and the scrollable ancestor, replacing the old ratio
 * heuristic which failed on variable heights (the root cause of the
 * "focus moves but screen doesn't scroll" bug, e.g. reaching "Account").
 */
@OptIn(ExperimentalFoundationApi::class)
private class SettingsFocusTracker {
    val requesters = mutableStateMapOf<Int, BringIntoViewRequester>()
    fun clear() = requesters.clear()
}

private val LocalSettingsFocusTracker = compositionLocalOf<SettingsFocusTracker?> { null }

private const val ACCOUNT_DELETION_URL = "https://auth.xadarr.local/delete"

private val tvGeneralSectionIds = setOf(
    "android_settings",
    "language",
    "subtitles",
    "playback",
    "appearance",
    "profiles",
    "network"
)

// ── Glass (phase 2, 2026-10-25) ──
// Settings was drawn for a dark page with the fixed theme constants. These file-level stand-ins
// return exactly those values on every other theme and follow the glass look's day/night on
// Glass: white text and white tints become ink, dark wells become glass chips.
private val TextPrimary: Color @Composable @ReadOnlyComposable get() = glassOr(ThemeTextPrimary) { ink }
private val TextSecondary: Color @Composable @ReadOnlyComposable get() = glassOr(ThemeTextSecondary) { dim }
private val Pink: Color @Composable @ReadOnlyComposable get() = glassOr(ThemePink) { ink }
private val BackgroundElevated: Color @Composable @ReadOnlyComposable get() = glassOr(ThemeBackgroundElevated) { glass }
/** White foreground drawn on the dark page. */
private val Ink: Color @Composable @ReadOnlyComposable get() = glassOr(Color.White) { ink }
/** Black text on a [Pink] fill. */
private val OnInk: Color @Composable @ReadOnlyComposable get() = glassOr(Color.Black) { bgBase }
/** A dark well (black at [alpha]) on the dark page; a glass chip on Glass. */
@Composable
@ReadOnlyComposable
private fun shade(alpha: Float): Color = glassOr(Color.Black.copy(alpha = alpha)) { chip }
/**
 * A settings row's surface: a glass chip at rest and the white pill on focus on Glass (wrap the
 * row in GlassFocusInk so its text turns dark on the pill); the tinted ring otherwise.
 */
@Composable
private fun Modifier.settingsRowSurface(isFocused: Boolean, focusRingColor: Color, shape: Shape = RoundedCornerShape(10.dp)): Modifier {
    val g = LocalGlass.current
    return if (g != null) glassFocusPill(g, isFocused, shape, rest = g.glass)
    else background(if (isFocused) focusRingColor.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.055f), shape)
        .border(width = if (isFocused) 2.dp else 0.dp, color = if (isFocused) focusRingColor else Color.Transparent, shape = shape)
}

/** Like [settingsRowSurface] for the larger card rows (accounts, addons): elevated fill and ring otherwise. */
@Composable
private fun Modifier.settingsCardSurface(isFocused: Boolean, focusRingColor: Color): Modifier {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(12.dp)
    return if (g != null) glassFocusPill(g, isFocused, shape, rest = g.glass)
    else background(if (isFocused) Color.White.copy(alpha = 0.1f) else ThemeBackgroundElevated, shape)
        .border(width = if (isFocused) 2.dp else 0.dp, color = if (isFocused) focusRingColor else Color.Transparent, shape = shape)
}

/** The page: the launcher's frosted gradient / night sky on Glass. */
@Composable
private fun Modifier.settingsPage(): Modifier = LocalGlass.current?.let { glassSky(it) } ?: background(appBackgroundDark())

private fun tvGeneralRowsForSection(section: String): List<Int> {
    return when (section) {
        "language" -> listOf(0, 3)
        "subtitles" -> listOf(1, 2, 4, 5, 6, 7, 8, 9)
        "playback" -> listOf(10, 11, 12, 13, 14, 34, 15, 27, 43, 44, 47, 48, 49)
        "appearance" -> listOf(28, 46, 17, 18, 20, 21, 24, 23, 22, 36, 41, 42)
        "profiles" -> listOf(19)
        "android_settings" -> listOf(37)
        "network" -> listOf(25, 26, 35, 38, 39, 40, 45)
        else -> emptyList()
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun formatUserAgentPreview(value: String, maxLength: Int): String {
    val displayValue = value.ifBlank { "Default" }
    val preview = displayValue.take(maxLength)
    return if (displayValue.length > maxLength) "$preview..." else preview
}

/**
 * Attach to the outermost modifier of a focusable settings row so that when
 * it gains focus the scroll container brings it fully into view. Pass the
 * same [index] the parent uses as its `focusedIndex == N` comparator.
 *
 * Sections that don't adopt this modifier fall back to the legacy ratio
 * scroll — this modifier is purely additive, non-regressive.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.settingsFocusSlot(index: Int): Modifier {
    val tracker = LocalSettingsFocusTracker.current ?: return this
    val requester = remember(index) { BringIntoViewRequester() }
    DisposableEffect(tracker, index, requester) {
        tracker.requesters[index] = requester
        onDispose {
            if (tracker.requesters[index] === requester) {
                tracker.requesters.remove(index)
            }
        }
    }
    return this.bringIntoViewRequester(requester)
}

/**
 * Settings screen
 */
@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    currentProfile: com.arflix.tv.data.model.Profile? = null,
    autoStartCloudAuth: Boolean = false,
    onNavigateToHome: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateToTv: () -> Unit = {},
    onNavigateToWatchlist: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToCameras: () -> Unit = {},
    onNavigateToSmartHome: () -> Unit = {},
    onNavigateToAllApps: () -> Unit = {},
    onNavigateToMovies: () -> Unit = {},
    onNavigateToShows: () -> Unit = {},
    onSwitchProfile: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isTouchDevice = LocalDeviceType.current.isTouchDevice()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Auto-start cloud auth if requested (e.g. from profile selection page)
    LaunchedEffect(autoStartCloudAuth) {
        if (autoStartCloudAuth && !uiState.isLoggedIn) {
            if (isTouchDevice) {
                viewModel.openCloudEmailPasswordDialog()
            } else {
                viewModel.startCloudAuth()
            }
        }
    }

    val isNavRailOpen = com.arflix.tv.ui.components.rememberNavRailOpen()
    // Driven directly by this screen's own key handler below rather than NavRail's
    // internal FocusRequester — see NavRail.kt's doc comment (HomeScreen.kt fixed
    // this same latent bug first: real Compose focus never reliably lands inside
    // NavRail because a screen's other focus effects keep winning it back).
    val navRailFocusedIndex = remember { androidx.compose.runtime.mutableStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(isNavRailOpen.value) {
        if (isNavRailOpen.value) navRailFocusedIndex.value = 0
    }
    // A KeyDown consumed by the rail block below still has a matching KeyUp on
    // the way, arriving after isNavRailOpen.value has already flipped back to
    // false — swallow it explicitly so it can't leak through to a background
    // row's own click (Joe, 2026-07-11: activating a NavRail entry was landing
    // on whatever card/row had focus before the rail opened).
    var pendingRailKeyUp by remember { mutableStateOf<Key?>(null) }
    val hasProfile = currentProfile != null
    val neolinkConfigured = LocalNeolinkConfigured.current
    val navSections = com.arflix.tv.util.LocalNavSections.current
    // Rows shown in the "Navigation" settings section: every customizable nav
    // destination except Settings, which is never hideable/reorderable (it's
    // always the standalone gear icon). Falls back to declaration order when
    // no per-profile customization has been saved yet, matching NavSectionRepository.defaultSections().
    val orderableNavSections = remember(navSections) {
        // TiviMate-clone redesign retired Home/Search/Discover from the nav model —
        // excluded here too so the empty-navSections fallback below (should be rare;
        // NavSectionRepository.defaultSections() always seeds real entries) can't
        // resurrect them into this list.
        val retiredKinds = setOf(
            com.arflix.tv.data.model.NavSectionKind.HOME,
            com.arflix.tv.data.model.NavSectionKind.SEARCH,
            com.arflix.tv.data.model.NavSectionKind.DISCOVER,
        )
        val fixedKinds = com.arflix.tv.data.model.NavSectionKind.entries
            .filter { it != com.arflix.tv.data.model.NavSectionKind.CUSTOM && it !in retiredKinds }
        val effective = navSections.ifEmpty {
            fixedKinds.mapIndexed { index, kind ->
                com.arflix.tv.data.model.NavSectionConfig(kind = kind, order = index)
            }
        }
        // CUSTOM entries (open-ended targets) have no dedicated Settings UI yet —
        // config-blob-only for now, per phasing. Exclude them from this list so the
        // per-kind update helpers (keyed on kind, not identity) are never invoked on them.
        effective.sortedBy { it.order }
            .filter { it.kind != com.arflix.tv.data.model.NavSectionKind.SETTINGS }
            .filter { it.kind != com.arflix.tv.data.model.NavSectionKind.CUSTOM }
    }
    var sectionIndex by remember { mutableIntStateOf(0) }
    var mobilePage by remember { mutableStateOf("MAIN") }
    var contentFocusIndex by remember { mutableIntStateOf(0) }
    var activeZone by remember { mutableStateOf(Zone.CONTENT) }
    var suppressSelectUntilMs by remember { mutableLongStateOf(0L) }

    // Sub-focus for addon rows: 0 = toggle, 1 = delete
    var addonActionIndex by remember { mutableIntStateOf(0) }
    // Sub-focus for catalog rows: 0 = edit, 1 = up, 2 = down, 3 = layout, 4 = delete
    var catalogActionIndex by remember { mutableIntStateOf(0) }
    // Navigation Bar customization modal (opened from a row in Appearance)
    var showNavCustomizationModal by remember { mutableStateOf(false) }
    // Sub-focus for IPTV rows: 0 = enable, 1 = edit, 2 = up, 3 = down, 4 = delete
    var iptvActionIndex by remember { mutableIntStateOf(0) }
    // Rename dialog state
    var showCatalogRename by remember { mutableStateOf(false) }
    var renameCatalogId by remember { mutableStateOf("") }
    var renameCatalogTitle by remember { mutableStateOf("") }
    var showManageAppsDialog by remember { mutableStateOf(false) }
    var showServicesPickerCatalog by remember { mutableStateOf<com.arflix.tv.data.model.CatalogConfig?>(null) }

    // Input modal states
    var showCustomAddonInput by remember { mutableStateOf(false) }
    var customAddonUrl by remember { mutableStateOf("") }
    var showIptvInput by remember { mutableStateOf(false) }
    var showChannelGroups by remember { mutableStateOf(false) }
    var showChannels by remember { mutableStateOf(false) }
    var editingIptvIndex by remember { mutableIntStateOf(-1) }
    var iptvEditName by remember { mutableStateOf("") }
    var iptvEditUrl by remember { mutableStateOf("") }
    var iptvEditEpg by remember { mutableStateOf("") }
    var iptvEditEnabled by remember { mutableStateOf(true) }
    var iptvEditXtreamUser by remember { mutableStateOf("") }
    var iptvEditXtreamPass by remember { mutableStateOf("") }
    var showCatalogInput by remember { mutableStateOf(false) }
    var catalogInputUrl by remember { mutableStateOf("") }
    var showSubtitlePicker by remember { mutableStateOf(false) }
    var subtitlePickerIndex by remember { mutableIntStateOf(0) }
    var showSecondarySubtitlePicker by remember { mutableStateOf(false) }
    var secondarySubtitlePickerIndex by remember { mutableIntStateOf(0) }
    var showAudioLanguagePicker by remember { mutableStateOf(false) }
    var audioLanguagePickerIndex by remember { mutableIntStateOf(0) }
    var showDnsProviderPicker by remember { mutableStateOf(false) }
    var dnsProviderPickerIndex by remember { mutableIntStateOf(0) }
    var showContentLanguagePicker by remember { mutableStateOf(false) }
    var contentLanguagePickerIndex by remember { mutableIntStateOf(0) }
    var showUiModeWarningDialog by remember { mutableStateOf(false) }
    var nextUiMode by remember { mutableStateOf("") }
    var showQualityFiltersModal by remember { mutableStateOf(false) }
    var showQualityFilterEditor by remember { mutableStateOf(false) }
    var editingQualityFilterId by remember { mutableStateOf<String?>(null) }
    var qualityFilterDeviceName by remember { mutableStateOf("") }
    var showCustomUserAgentDialog by remember { mutableStateOf(false) }
    var webhookUrlDialogIndex by remember { mutableStateOf<Int?>(null) }
    var bookmarkDialogIndex by remember { mutableStateOf<Int?>(null) }
    var showWatchlistApiPortDialog by remember { mutableStateOf(false) }
    var showWebhookCompletionDialog by remember { mutableStateOf(false) }
    var showSyncServerUrlDialog by remember { mutableStateOf(false) }
    var showEpiseerrUrlDialog by remember { mutableStateOf(false) }
    var showNeolinkUrlDialog by remember { mutableStateOf(false) }
    var showDeviceNameDialog by remember { mutableStateOf(false) }
    var showBacklightHostDialog by remember { mutableStateOf(false) }
    var showBacklightLedsDialog by remember { mutableStateOf(false) }
    var showHaUrlDialog by remember { mutableStateOf(false) }
    var showHaTokenDialog by remember { mutableStateOf(false) }
    var showMaUrlDialog by remember { mutableStateOf(false) }
    var showMaUserDialog by remember { mutableStateOf(false) }
    var showMaPasswordDialog by remember { mutableStateOf(false) }
    var maPendingUsername by remember { mutableStateOf("") }
    var showBlacklistPathDialog by remember { mutableStateOf(false) }
    var showTmdbApiKeyDialog by remember { mutableStateOf(false) }
    var showTraktClientIdDialog by remember { mutableStateOf(false) }
    var showTraktClientSecretDialog by remember { mutableStateOf(false) }
    var showDriveAccountPickerDialog by remember { mutableStateOf(false) }
    var qualityFilterRegexPattern by remember { mutableStateOf("") }
    var showHomeServerInput by remember { mutableStateOf(false) }
    var showPlexHomeServerInput by remember { mutableStateOf(false) }
    var homeServerUrl by remember { mutableStateOf("") }
    var homeServerDisplayName by remember { mutableStateOf("") }
    var homeServerUsername by remember { mutableStateOf("") }
    var homeServerPassword by remember { mutableStateOf("") }
    var plexHomeServerDisplayName by remember { mutableStateOf("") }
    var plexHomeServerUrl by remember { mutableStateOf("") }

    val stremioAddons = remember(uiState.addons) {
        uiState.addons.filter { it.runtimeKind == RuntimeKind.STREMIO }
    }
    val sections = remember {
        buildList {
            add("android_settings")
            add("accounts")
            add("profiles")
            add("playback")
            add("language")
            add("subtitles")
            add("iptv")
            add("stremio")
            add("catalogs")
            add("home_server")
            add("appearance")
            add("network")
        }
    }
    val sectionMaxIndex: (String) -> Int = { section ->
        when (section) {
            in tvGeneralSectionIds -> (tvGeneralRowsForSection(section).size - 1).coerceAtLeast(0)
            "iptv" -> 4 + uiState.iptvPlaylists.size // Add + rows + channel groups + channels + refresh + clear
            "home_server" -> uiState.homeServerConnections.size + 3
            "catalogs" -> uiState.catalogs.size + 2 // Add + Watchlist + CW + catalog rows
            "stremio" -> stremioAddons.size + 11 + (if (uiState.groupBlacklistEnabled) 1 else 0) + uiState.webhookUrls.size // addons + add button + URL rows + 4 integration settings + Neolink + HA url/token + Smart Home link + Music Assistant url/login/open + optional blacklist path
            "accounts" -> 6
            else -> 0
        }
    }

    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    val sectionScrollState = rememberScrollState()
    val focusTracker = remember { SettingsFocusTracker() }
    val openSubtitlePicker = {
        viewModel.refreshSubtitleOptions()
        val options = uiState.subtitleOptions
        subtitlePickerIndex = options.indexOfFirst { it.equals(uiState.defaultSubtitle, ignoreCase = true) }
            .coerceAtLeast(0)
        showSubtitlePicker = true
    }
    val openSecondarySubtitlePicker = {
        viewModel.refreshSubtitleOptions()
        val options = uiState.subtitleOptions
        secondarySubtitlePickerIndex = options.indexOfFirst { it.equals(uiState.secondarySubtitle, ignoreCase = true) }
            .coerceAtLeast(0)
        showSecondarySubtitlePicker = true
    }
    val openAudioLanguagePicker = {
        viewModel.refreshAudioLanguageOptions()
        val options = uiState.audioLanguageOptions
        audioLanguagePickerIndex = options.indexOfFirst { it.equals(uiState.defaultAudioLanguage, ignoreCase = true) }
            .coerceAtLeast(0)
        showAudioLanguagePicker = true
    }
    val openDnsProviderPicker = {
        val options = uiState.dnsProviderOptions
        dnsProviderPickerIndex = options.indexOfFirst { it.equals(uiState.dnsProvider, ignoreCase = true) }
            .coerceAtLeast(0)
        showDnsProviderPicker = true
    }
    val openContentLanguagePicker = {
        contentLanguagePickerIndex = TMDB_LANGUAGES.indexOfFirst { it.first == uiState.contentLanguage }.coerceAtLeast(0)
        showContentLanguagePicker = true
    }
    val openUiModeWarningDialog = {
        nextUiMode = when (uiState.deviceModeOverride) {
            "auto" -> "tv"
            "tv" -> "tablet"
            "tablet" -> "phone"
            else -> "auto"
        }
        showUiModeWarningDialog = true
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        suppressSelectUntilMs = SystemClock.elapsedRealtime() + 150L
    }

    LaunchedEffect(sections.size) {
        if (sectionIndex > sections.lastIndex) {
            sectionIndex = sections.lastIndex.coerceAtLeast(0)
            contentFocusIndex = 0
        }
    }

    LaunchedEffect(showSubtitlePicker, uiState.subtitleOptions) {
        if (showSubtitlePicker) {
            val options = uiState.subtitleOptions
            val maxIndex = (options.size - 1).coerceAtLeast(0)
            val targetIndex = options.indexOfFirst { it.equals(uiState.defaultSubtitle, ignoreCase = true) }
            subtitlePickerIndex = if (targetIndex >= 0) targetIndex else subtitlePickerIndex.coerceIn(0, maxIndex)
        }
    }

    LaunchedEffect(showSecondarySubtitlePicker, uiState.subtitleOptions) {
        if (showSecondarySubtitlePicker) {
            val options = uiState.subtitleOptions
            val maxIndex = (options.size - 1).coerceAtLeast(0)
            val targetIndex = options.indexOfFirst { it.equals(uiState.secondarySubtitle, ignoreCase = true) }
            secondarySubtitlePickerIndex = if (targetIndex >= 0) targetIndex else secondarySubtitlePickerIndex.coerceIn(0, maxIndex)
        }
    }

    LaunchedEffect(showAudioLanguagePicker, uiState.audioLanguageOptions) {
        if (showAudioLanguagePicker) {
            val options = uiState.audioLanguageOptions
            val maxIndex = (options.size - 1).coerceAtLeast(0)
            val targetIndex = options.indexOfFirst { it.equals(uiState.defaultAudioLanguage, ignoreCase = true) }
            audioLanguagePickerIndex = if (targetIndex >= 0) targetIndex else audioLanguagePickerIndex.coerceIn(0, maxIndex)
        }
    }

    LaunchedEffect(showDnsProviderPicker, uiState.dnsProviderOptions) {
        if (showDnsProviderPicker) {
            val options = uiState.dnsProviderOptions
            val maxIndex = (options.size - 1).coerceAtLeast(0)
            val targetIndex = options.indexOfFirst { it.equals(uiState.dnsProvider, ignoreCase = true) }
            dnsProviderPickerIndex = if (targetIndex >= 0) targetIndex else dnsProviderPickerIndex.coerceIn(0, maxIndex)
        }
    }
    
    // Reset content scroll AND position cache when switching sections.
    LaunchedEffect(sectionIndex) {
        focusTracker.clear()
        if (scrollState.value != 0) {
            scrollState.scrollTo(0)
        }
    }

    LaunchedEffect(sectionIndex, activeZone, sections.size) {
        if (isTouchDevice || activeZone != Zone.SECTION) return@LaunchedEffect
        val maxScroll = sectionScrollState.maxValue
        if (maxScroll <= 0) return@LaunchedEffect
        val maxIndex = sections.lastIndex.coerceAtLeast(1)
        val ratio = sectionIndex.coerceIn(0, maxIndex).toFloat() / maxIndex.toFloat()
        val targetScroll = (maxScroll * ratio).toInt().coerceIn(0, maxScroll)
        if (abs(sectionScrollState.value - targetScroll) > 24) {
            sectionScrollState.animateScrollTo(targetScroll)
        }
    }

    // Auto-scroll content to keep focused item visible in all sections.
    //
    // Strategy: prefer the per-row [BringIntoViewRequester] registered via
    // Modifier.settingsFocusSlot(...) — this is Compose's native mechanism
    // for nested-scroll focus-follow and correctly handles variable-height
    // rows and arbitrary nesting depth. Sections that haven't adopted the
    // modifier fall back to the legacy ratio heuristic, which is imprecise
    // but non-regressive.
    //
    // Triggers on focus/section change AND on the tracker map itself, so late
    // layout registrations (which happen one frame after composition) still
    // produce a correct scroll.
    LaunchedEffect(
        contentFocusIndex,
        sectionIndex,
        activeZone,
        uiState.catalogs.size,
        uiState.addons.size,
        focusTracker.requesters[contentFocusIndex]
    ) {
        if (activeZone != Zone.CONTENT) return@LaunchedEffect

        val requester = focusTracker.requesters[contentFocusIndex]
        if (requester != null) {
            // Native branch — handles all geometry correctly.
            runCatching { requester.bringIntoView() }
            return@LaunchedEffect
        }

        // Fallback: legacy ratio heuristic, only when positions are unknown
        // and scrolling is actually possible.
        val maxScroll = scrollState.maxValue
        val currentScroll = scrollState.value
        if (maxScroll <= 0) return@LaunchedEffect
        val currentSection = sections.getOrNull(sectionIndex).orEmpty()
        val maxIndex = sectionMaxIndex(currentSection).coerceAtLeast(1)
        val clampedFocus = contentFocusIndex.coerceIn(0, maxIndex)
        val ratio = clampedFocus.toFloat() / maxIndex.toFloat()
        val targetScroll = (maxScroll * ratio).toInt().coerceIn(0, maxScroll)
        if (abs(currentScroll - targetScroll) > 24) {
            scrollState.animateScrollTo(targetScroll)
        }
    }

    LaunchedEffect(uiState.iptvPlaylists, showIptvInput, editingIptvIndex) {
        if (!showIptvInput) {
            editingIptvIndex = -1
            iptvEditName = ""
            iptvEditUrl = ""
            iptvEditEpg = ""
            iptvEditEnabled = true
            iptvEditXtreamUser = ""
            iptvEditXtreamPass = ""
        } else {
            val playlist = uiState.iptvPlaylists.getOrNull(editingIptvIndex)
            iptvEditName = playlist?.name ?: "List ${editingIptvIndex + 2}".takeIf { editingIptvIndex >= 0 } ?: "List ${uiState.iptvPlaylists.size + 1}"
            // When editing, try to extract Xtream credentials from the saved URL
            // (normalizeIptvInput converts "host user pass" to a full get.php URL)
            val savedUrl = playlist?.m3uUrl ?: ""
            val xtreamUri = try { android.net.Uri.parse(savedUrl) } catch (_: Exception) { null }
            val xtreamUser = xtreamUri?.getQueryParameter("username") ?: ""
            val xtreamPass = xtreamUri?.getQueryParameter("password") ?: ""
            val isXtreamUrl = savedUrl.contains("get.php") && xtreamUser.isNotBlank() && xtreamPass.isNotBlank()
            if (isXtreamUrl) {
                // Show just the host:port for Xtream URLs
                val baseUrl = "${xtreamUri!!.scheme}://${xtreamUri.host}${if (xtreamUri.port > 0) ":${xtreamUri.port}" else ""}"
                iptvEditUrl = baseUrl
                iptvEditXtreamUser = xtreamUser
                iptvEditXtreamPass = xtreamPass
            } else {
                iptvEditUrl = savedUrl
                iptvEditXtreamUser = ""
                iptvEditXtreamPass = ""
            }
            iptvEditEpg = playlist?.settingsEpgInput().orEmpty()
            iptvEditEnabled = playlist?.enabled ?: true
        }
    }

    var cloudDialogEmail by remember { mutableStateOf("") }
    var cloudDialogPassword by remember { mutableStateOf("") }

    LaunchedEffect(uiState.showCloudEmailPasswordDialog) {
        if (uiState.showCloudEmailPasswordDialog) {
            cloudDialogEmail = ""
            cloudDialogPassword = ""
        }
    }

    LaunchedEffect(uiState.shouldSwitchProfile) {
        if (uiState.shouldSwitchProfile) {
            viewModel.onCloudProfileSwitchHandled()
            onSwitchProfile()
        }
    }

    val hasBlockingModal =
        showCustomAddonInput ||
        showIptvInput ||
        showHomeServerInput ||
        showPlexHomeServerInput ||
        showCatalogInput ||
        showCatalogRename ||
        showSubtitlePicker ||
        showSecondarySubtitlePicker ||
        showAudioLanguagePicker ||
        showDnsProviderPicker ||
        showContentLanguagePicker ||
        showUiModeWarningDialog ||
        showCustomUserAgentDialog ||
        webhookUrlDialogIndex != null ||
        bookmarkDialogIndex != null ||
        showWatchlistApiPortDialog ||
        showWebhookCompletionDialog ||
        showSyncServerUrlDialog ||
        showEpiseerrUrlDialog ||
        showNeolinkUrlDialog ||
        showDeviceNameDialog ||
        showBacklightHostDialog ||
        showBacklightLedsDialog ||
        showHaUrlDialog ||
        showHaTokenDialog ||
        showMaUrlDialog ||
        showMaUserDialog ||
        showMaPasswordDialog ||
        showBlacklistPathDialog ||
        showTmdbApiKeyDialog ||
        showTraktClientIdDialog ||
        showTraktClientSecretDialog ||
        showDriveAccountPickerDialog ||
        uiState.showCloudPairDialog ||
        uiState.showCloudEmailPasswordDialog ||
        uiState.traktCode != null ||
        uiState.plexHomeServerAuth != null ||
        uiState.showAppUpdateDialog ||
        uiState.showUnknownSourcesDialog

    Box(
        modifier = Modifier
            .fillMaxSize()
            .settingsPage()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                    if (isTouchDevice) return@onPreviewKeyEvent false
                    if (hasBlockingModal) return@onPreviewKeyEvent false
                    if (event.type == KeyEventType.KeyUp && event.key == pendingRailKeyUp) {
                        pendingRailKeyUp = null
                        return@onPreviewKeyEvent true
                    }
                    if (isNavRailOpen.value) {
                        if (event.type == KeyEventType.KeyDown) pendingRailKeyUp = event.key
                        val railEntries = com.arflix.tv.ui.components.computeNavRailEntries(
                            currentScreen = com.arflix.tv.data.model.NavSectionKind.SETTINGS,
                            navSections = navSections,
                            neolinkConfigured = neolinkConfigured,
                        )
                        com.arflix.tv.ui.components.navRailHandleKey(
                            event = event,
                            entries = railEntries,
                            focusedIndex = navRailFocusedIndex,
                            onClose = { isNavRailOpen.value = false },
                            context = context,
                            actions = com.arflix.tv.ui.components.NavRailActions(
                                onNavigateToHome = onNavigateToHome,
                                onNavigateToSearch = onNavigateToSearch,
                                onNavigateToDiscover = onNavigateToDiscover,
                                onNavigateToTv = onNavigateToTv,
                                onNavigateToCameras = onNavigateToCameras,
                                onNavigateToWatchlist = onNavigateToWatchlist,
                                onNavigateToAllApps = onNavigateToAllApps,
                                onNavigateToMovies = onNavigateToMovies,
                                onNavigateToShows = onNavigateToShows,
                            ),
                        )
                        return@onPreviewKeyEvent true
                    }
                    if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft && activeZone == Zone.SECTION) {
                        isNavRailOpen.value = true
                        pendingRailKeyUp = Key.DirectionLeft
                        return@onPreviewKeyEvent true
                    }

                if (event.type == KeyEventType.KeyDown) {
                    val currentSection = sections.getOrNull(sectionIndex).orEmpty()
                    val focusedStremioAddon = stremioAddons.getOrNull(contentFocusIndex)
                    val focusedStremioAddonCanDelete = focusedStremioAddon?.let { addon ->
                        !(addon.id == "opensubtitles" && addon.type == com.arflix.tv.data.model.AddonType.SUBTITLE)
                    } ?: false
                    when (event.key) {
                        Key.Back, Key.Escape -> {
                            when (activeZone) {
                                Zone.SECTION -> onBack()
                                Zone.CONTENT -> {
                                    activeZone = Zone.SECTION
                                }
                            }
                            true
                        }
                        Key.DirectionLeft -> {
                            when (activeZone) {
                                Zone.CONTENT -> {
                                    if (currentSection == "stremio" && contentFocusIndex < stremioAddons.size && addonActionIndex > 0) {
                                        addonActionIndex = 0
                                    } else if (currentSection == "iptv" && contentFocusIndex in 1..uiState.iptvPlaylists.size && iptvActionIndex > 0) {
                                        iptvActionIndex--
                                    } else if (currentSection == "catalogs" && contentFocusIndex > 0 && catalogActionIndex > 0) {
                                        catalogActionIndex--
                                    } else {
                                        activeZone = Zone.SECTION
                                        addonActionIndex = 0
                                        iptvActionIndex = 0
                                        catalogActionIndex = 0
                                    }
                                }
                                // SECTION is the leftmost column — LEFT here is handled by
                                // navRailPreviewKey() above (opens the rail) before this
                                // when-block ever runs, so nothing left to do.
                                Zone.SECTION -> Unit
                            }
                            true
                        }
                        Key.DirectionRight -> {
                            when (activeZone) {
                                Zone.SECTION -> {
                                    activeZone = Zone.CONTENT
                                    addonActionIndex = 0
                                    iptvActionIndex = 0
                                    catalogActionIndex = 0
                                }
                                Zone.CONTENT -> {
                                    if (currentSection == "stremio" &&
                                        contentFocusIndex in 0 until stremioAddons.size &&
                                        addonActionIndex < 1 &&
                                        focusedStremioAddonCanDelete
                                    ) {
                                        addonActionIndex = 1
                                    } else if (currentSection == "iptv" && contentFocusIndex in 1..uiState.iptvPlaylists.size && iptvActionIndex < 4) {
                                        iptvActionIndex++
} else if (currentSection == "catalogs" && contentFocusIndex > 0) {
                                        val maxCatalogAction = when {
                                            contentFocusIndex == 1 -> 3 // Watchlist: Up, Placement, Down, Eye
                                            contentFocusIndex == 2 -> 3 // CW: Up, Placement, Down, Eye
                                            uiState.catalogs.getOrNull(contentFocusIndex - 3)?.let {
                                                it.id == "installed_apps" || it.kind == CatalogKind.COLLECTION_RAIL
                                            } == true -> 7
                                            else -> 6
                                        }
                                        if (catalogActionIndex < maxCatalogAction) catalogActionIndex++
                                    }
                                }
                            }
                            true
                        }
                        Key.DirectionUp -> {
                            val isLongPress = event.nativeKeyEvent.repeatCount >= 1
                            when (activeZone) {
                                Zone.SECTION -> {
                                    if (!isLongPress && sectionIndex > 0) {
                                        sectionIndex--
                                        contentFocusIndex = 0
                                        addonActionIndex = 0
                                        iptvActionIndex = 0
                                        catalogActionIndex = 0
                                    }
                                }
                                Zone.CONTENT -> {
                                    if (isLongPress) {
                                        activeZone = Zone.SECTION
                                    } else if (contentFocusIndex > 0) {
                                        contentFocusIndex--
                                        addonActionIndex = 0
                                        iptvActionIndex = 0
                                        catalogActionIndex = 0
                                    } else {
                                        activeZone = Zone.SECTION
                                    }
                                }
                            }
                            true
                        }
                        Key.DirectionDown -> {
                            when (activeZone) {
                                Zone.SECTION -> {
                                    if (sectionIndex < sections.size - 1) {
                                        sectionIndex++
                                        contentFocusIndex = 0 // Reset content focus when changing section
                                        addonActionIndex = 0
                                        iptvActionIndex = 0
                                        catalogActionIndex = 0
                                    }
                                }
                                Zone.CONTENT -> {
                                    val maxIndex = sectionMaxIndex(currentSection)
                                    if (contentFocusIndex < maxIndex) {
                                        contentFocusIndex++
                                        addonActionIndex = 0 // Reset to toggle when changing rows
                                        iptvActionIndex = 0
                                        catalogActionIndex = 0
                                    }
                                }
                            }
                            true
                        }
                        Key.Enter, Key.DirectionCenter -> {
                            when (activeZone) {
                                Zone.SECTION -> activeZone = Zone.CONTENT
                                Zone.CONTENT -> {
                                    when (currentSection) {
                                        in tvGeneralSectionIds -> {
                                            when (tvGeneralRowsForSection(currentSection).getOrNull(contentFocusIndex)) {
                                                0 -> openContentLanguagePicker()
                                                1 -> openSubtitlePicker()
                                                2 -> openSecondarySubtitlePicker()
                                                3 -> openAudioLanguagePicker()
                                                4 -> viewModel.cycleSubtitleSize()
                                                5 -> viewModel.cycleSubtitleColor()
                                                6 -> viewModel.cycleSubtitleOffset()
                                                7 -> viewModel.cycleSubtitleStyle()
                                                8 -> viewModel.toggleSubtitleStylized()
                                                9 -> viewModel.setFilterSubtitlesByLanguage(!uiState.filterSubtitlesByLanguage)
                                                10 -> viewModel.setAutoPlayNext(!uiState.autoPlayNext)
                                                11 -> viewModel.setAutoPlaySingleSource(!uiState.autoPlaySingleSource)
                                                12 -> viewModel.cycleAutoPlayMinQuality()
                                                13 -> viewModel.setTrailerAutoPlay(!uiState.trailerAutoPlay)
                                                14 -> viewModel.setTrailerSoundEnabled(!uiState.trailerSoundEnabled)
                                                15 -> viewModel.cycleFrameRateMatchingMode()
                                                16 -> showQualityFiltersModal = true
                                                17 -> viewModel.toggleCardLayoutMode()
                                                18 -> openUiModeWarningDialog()
                                                19 -> viewModel.setSkipProfileSelection(!uiState.skipProfileSelection)
                                                20 -> viewModel.setOledBlackBackground(!uiState.oledBlackBackground)
                                                21 -> viewModel.cycleClockFormat()
                                                22 -> viewModel.setShowBudget(!uiState.showBudget)
                                                23 -> viewModel.setSpoilerBlurEnabled(!uiState.spoilerBlurEnabled)
                                                24 -> viewModel.cycleFocusBorderColor()
                                                28 -> viewModel.cycleTheme()
                                                46 -> viewModel.cycleGlassMode()
                                                25 -> openDnsProviderPicker()
                                                26 -> viewModel.setShowLoadingStats(!uiState.showLoadingStats)
                                                35 -> showCustomUserAgentDialog = true
                                                38 -> viewModel.setWatchlistApiEnabled(!uiState.watchlistApiEnabled)
                                                39 -> viewModel.setLanSyncMaster(!uiState.lanSyncMaster)
                                                40 -> showWatchlistApiPortDialog = true
                                                45 -> showDeviceNameDialog = true
                                                47 -> com.arflix.tv.backlight.BacklightCapture.toggle(context)
                                                48 -> showBacklightHostDialog = true
                                                49 -> showBacklightLedsDialog = true
                                                37 -> context.startActivity(
                                                    android.content.Intent(android.provider.Settings.ACTION_SETTINGS)
                                                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                                27 -> viewModel.cycleVolumeBoost()
                                                34 -> viewModel.cycleTrailerDelay()
                                                36 -> viewModel.setLauncherMode(!uiState.launcherModeEnabled)
                                                41 -> showNavCustomizationModal = true
                                                42 -> viewModel.cycleHomeRowSelection()
                                                43 -> viewModel.setPlayVodViaPlex(!uiState.playVodViaPlex)
                                                44 -> viewModel.setPlayLivetvViaTivimate(!uiState.playLivetvViaTivimate)
                                            }
                                        }
                                        "iptv" -> {
                                            when {
                                                contentFocusIndex == 0 -> {
                                                    editingIptvIndex = -1
                                                    showIptvInput = true
                                                }
                                                contentFocusIndex in 1..uiState.iptvPlaylists.size -> {
                                                    val idx = contentFocusIndex - 1
                                                    val updated = uiState.iptvPlaylists.toMutableList()
                                                    val playlist = updated.getOrNull(idx)
                                                    if (playlist != null) {
                                                        when (iptvActionIndex) {
                                                            0 -> {
                                                                updated[idx] = playlist.copy(enabled = !playlist.enabled)
                                                                viewModel.saveIptvPlaylists(updated)
                                                            }
                                                            1 -> {
                                                                editingIptvIndex = idx
                                                                showIptvInput = true
                                                            }
                                                            2 -> {
                                                                if (idx > 0) {
                                                                    val item = updated.removeAt(idx)
                                                                    updated.add(idx - 1, item)
                                                                    viewModel.saveIptvPlaylists(updated)
                                                                }
                                                            }
                                                            3 -> {
                                                                if (idx < updated.lastIndex) {
                                                                    val item = updated.removeAt(idx)
                                                                    updated.add(idx + 1, item)
                                                                    viewModel.saveIptvPlaylists(updated)
                                                                }
                                                            }
                                                            else -> {
                                                                updated.removeAt(idx)
                                                                viewModel.saveIptvPlaylists(updated)
                                                            }
                                                        }
                                                    }
                                                }
                                                contentFocusIndex == uiState.iptvPlaylists.size + 1 -> {
                                                    showChannelGroups = true
                                                }
                                                contentFocusIndex == uiState.iptvPlaylists.size + 2 -> {
                                                    showChannels = true
                                                }
                                                contentFocusIndex == uiState.iptvPlaylists.size + 3 -> {
                                                    viewModel.refreshIptv(force = true)
                                                }
                                                contentFocusIndex == uiState.iptvPlaylists.size + 4 -> {
                                                    viewModel.clearIptvConfig()
                                                }
                                            }
                                        }
                                        "home_server" -> {
                                            when (contentFocusIndex) {
                                       0 -> {
                                           homeServerUrl = ""
                                           homeServerDisplayName = ""
                                           homeServerUsername = ""
                                           homeServerPassword = ""
                                           showHomeServerInput = true
                                       }
                                       1 -> {
                                           plexHomeServerDisplayName = ""
                                           plexHomeServerUrl = ""
                                           showPlexHomeServerInput = true
                                       }
                                       in 2..(uiState.homeServerConnections.size + 1) -> {
                                           val connection = uiState.homeServerConnections.getOrNull(contentFocusIndex - 2)
                                           homeServerUrl = connection?.serverUrl.orEmpty()
                                           homeServerDisplayName = connection?.displayName.orEmpty()
                                           homeServerUsername = connection?.userName.orEmpty()
                                           homeServerPassword = ""
                                           showHomeServerInput = true
                                       }
                                                uiState.homeServerConnections.size + 2 -> viewModel.testHomeServerConnection()
                                                uiState.homeServerConnections.size + 3 -> viewModel.disconnectHomeServer()
                                            }
                                        }
                                        "catalogs" -> {
                                            if (contentFocusIndex == 0) {
                                                showCatalogInput = true
                                            } else if (contentFocusIndex == 1) {
                                                // Position (Up/Down) only matters for Discover/Search — Home's row
                                                // order is fixed regardless (see HomeScreen.kt's pruneHomeCategories).
                                                val watchlistOnHome = uiState.watchlistPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME
                                                when (catalogActionIndex) {
                                                    0 -> if (!watchlistOnHome) viewModel.moveWatchlistUp()
                                                    1 -> {
                                                        val next = when (uiState.watchlistPlacement) {
                                                            com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                                            com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                                            com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                                                        }
                                                        viewModel.setWatchlistPlacement(next)
                                                    }
                                                    2 -> if (!watchlistOnHome) viewModel.moveWatchlistDown()
                                                    3 -> viewModel.setWatchlistHidden(!uiState.isWatchlistHidden)
                                                }
                                            } else if (contentFocusIndex == 2) {
                                                val cwOnHome = uiState.cwPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME
                                                when (catalogActionIndex) {
                                                    0 -> if (!cwOnHome) viewModel.moveCwUp()
                                                    1 -> {
                                                        val next = when (uiState.cwPlacement) {
                                                            com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                                            com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                                            com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                                                        }
                                                        viewModel.setCwPlacement(next)
                                                    }
                                                    2 -> if (!cwOnHome) viewModel.moveCwDown()
                                                    3 -> viewModel.setCwHidden(!uiState.isCwHidden)
                                                }
                                            } else {
                                                val catalog = uiState.catalogs.getOrNull(contentFocusIndex - 3)
                                                if (catalog != null) {
                                                    val isAppsCatalog = catalog.id == "installed_apps"
                                                    val isRailCatalog = catalog.kind == CatalogKind.COLLECTION_RAIL
                                                    val hasExtraChip = isAppsCatalog || isRailCatalog
                                                    val eyeIdx = if (hasExtraChip) 5 else 4
                                                    val placementIdx = if (hasExtraChip) 6 else 5
                                                    val deleteIdx = if (hasExtraChip) 7 else 6
                                                    when (catalogActionIndex) {
                                                        0 -> {
                                                            renameCatalogId = catalog.id
                                                            renameCatalogTitle = catalog.title
                                                            showCatalogRename = true
                                                        }
                                                        1 -> when {
                                                            isAppsCatalog -> showManageAppsDialog = true
                                                            isRailCatalog -> showServicesPickerCatalog = catalog
                                                            else -> viewModel.moveCatalogUp(catalog.id)
                                                        }
                                                        2 -> if (hasExtraChip) viewModel.moveCatalogUp(catalog.id) else viewModel.moveCatalogDown(catalog.id)
                                                        3 -> if (hasExtraChip) {
                                                            viewModel.moveCatalogDown(catalog.id)
                                                        } else scope.launch {
                                                            if (catalog.kind != CatalogKind.COLLECTION_RAIL) {
                                                                toggleCatalogueRowLayoutMode(context, catalogueLayoutRowKey(catalog))
                                                            }
                                                        }
                                                        4 -> if (hasExtraChip) scope.launch {
                                                            if (catalog.kind != CatalogKind.COLLECTION_RAIL) {
                                                                toggleCatalogueRowLayoutMode(context, catalogueLayoutRowKey(catalog))
                                                            }
                                                        } else viewModel.toggleCatalogVisibility(catalog.id)
                                                        else -> when (catalogActionIndex) {
                                                            eyeIdx -> viewModel.toggleCatalogVisibility(catalog.id)
                                                            // Placement is fixed now: every listed row is on Discover.
                                                            placementIdx -> Unit
                                                            deleteIdx -> viewModel.removeCatalog(catalog.id)
                                                            else -> viewModel.removeCatalog(catalog.id)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        "stremio" -> {
                                            when {
                                                contentFocusIndex in 0 until stremioAddons.size -> {
                                                    val addon = stremioAddons[contentFocusIndex]
                                                    val canDelete = !(addon.id == "opensubtitles" && addon.type == com.arflix.tv.data.model.AddonType.SUBTITLE)
                                                    if (addonActionIndex == 0 || !canDelete) {
                                                        viewModel.toggleAddon(addon.id)
                                                    } else {
                                                        viewModel.removeAddon(addon.id)
                                                        addonActionIndex = 0
                                                        if (contentFocusIndex >= stremioAddons.size && contentFocusIndex > 0) {
                                                            contentFocusIndex--
                                                        }
                                                    }
                                                }
                                                contentFocusIndex == stremioAddons.size -> {
                                                    showCustomAddonInput = true
                                                }
                                                contentFocusIndex == stremioAddons.size + 1 -> viewModel.setWebhookEnabled(!uiState.webhookEnabled)
                                                contentFocusIndex in (stremioAddons.size + 2)..(stremioAddons.size + 1 + uiState.webhookUrls.size) ->
                                                    webhookUrlDialogIndex = contentFocusIndex - (stremioAddons.size + 2)
                                                contentFocusIndex == stremioAddons.size + 2 + uiState.webhookUrls.size -> webhookUrlDialogIndex = -1
                                                contentFocusIndex == stremioAddons.size + 3 + uiState.webhookUrls.size -> viewModel.cycleWebhookInterval()
                                                contentFocusIndex == stremioAddons.size + 4 + uiState.webhookUrls.size -> showWebhookCompletionDialog = true
                                                contentFocusIndex == stremioAddons.size + 5 + uiState.webhookUrls.size -> showNeolinkUrlDialog = true
                                                contentFocusIndex == stremioAddons.size + 6 + uiState.webhookUrls.size -> showHaUrlDialog = true
                                                contentFocusIndex == stremioAddons.size + 7 + uiState.webhookUrls.size -> showHaTokenDialog = true
                                                contentFocusIndex == stremioAddons.size + 8 + uiState.webhookUrls.size -> onNavigateToSmartHome()
                                                contentFocusIndex == stremioAddons.size + 9 + uiState.webhookUrls.size -> showMaUrlDialog = true
                                                contentFocusIndex == stremioAddons.size + 10 + uiState.webhookUrls.size -> showMaUserDialog = true
                                                contentFocusIndex == stremioAddons.size + 11 + uiState.webhookUrls.size && uiState.maLoggedIn -> com.arflix.tv.navigation.PendingAppRoute.value.value = "app:music"
                                                contentFocusIndex == stremioAddons.size + 12 + uiState.webhookUrls.size && uiState.groupBlacklistEnabled -> showBlacklistPathDialog = true
                                            }
                                        }
                                        "accounts" -> {
                                            when (contentFocusIndex) {
                                                0 -> {
                                                    viewModel.forceCloudSyncNow()
                                                }
                                                1 -> {
                                                    if (uiState.updateStatus is com.arflix.tv.updater.UpdateStatus.ReadyToInstall) {
                                                        viewModel.installAppUpdateOrRequestPermission()
                                                    } else {
                                                        viewModel.checkForAppUpdates(force = true, showNoUpdateFeedback = true)
                                                    }
                                                }
                                                2 -> showSyncServerUrlDialog = true
                                                3 -> {
                                                    if (uiState.driveAccountName != null) {
                                                        viewModel.disconnectDrive()
                                                    } else when {
                                                        uiState.driveAvailableAccounts.isEmpty() ->
                                                            viewModel.showSettingsToast("No Google accounts on this device", ToastType.INFO)
                                                        uiState.driveAvailableAccounts.size == 1 ->
                                                            viewModel.connectDrive(uiState.driveAvailableAccounts.first())
                                                        else -> showDriveAccountPickerDialog = true
                                                    }
                                                }
                                                4 -> showEpiseerrUrlDialog = true
                                                5 -> viewModel.clearMediaCache()
                                                6 -> showTmdbApiKeyDialog = true
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                                else -> {}
                            }
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        if (isTouchDevice) {
            MobileSettingsLayout(
                page = mobilePage,
                onNavigate = { mobilePage = it },
                uiState = uiState,
                viewModel = viewModel,
                stremioAddons = stremioAddons,
                onSwitchProfile = onSwitchProfile,
                openContentLanguagePicker = openContentLanguagePicker,
                openSubtitlePicker = openSubtitlePicker,
                openSecondarySubtitlePicker = openSecondarySubtitlePicker,
                openAudioLanguagePicker = openAudioLanguagePicker,
                openDnsProviderPicker = openDnsProviderPicker,
                openUiModeWarningDialog = openUiModeWarningDialog,
                openQualityFiltersModal = { showQualityFiltersModal = true },
                onAddIptvClick = { editingIptvIndex = -1; showIptvInput = true },
                onEditIptvClick = { idx -> editingIptvIndex = idx; showIptvInput = true },
                onAddCatalogClick = { showCatalogInput = true },
                onRenameCatalogClick = { catalog ->
                    renameCatalogId = catalog.id
                    renameCatalogTitle = catalog.title
                    showCatalogRename = true
                },
                onConnectHomeServerClick = {
                    val connection = uiState.homeServerConnection
                    homeServerUrl = connection?.serverUrl.orEmpty()
                    homeServerDisplayName = connection?.displayName.orEmpty()
                    homeServerUsername = connection?.userName.orEmpty()
                    homeServerPassword = ""
                    showHomeServerInput = true
                },
                onConnectPlexHomeServerClick = {
                    plexHomeServerDisplayName = ""
                    plexHomeServerUrl = ""
                    showPlexHomeServerInput = true
                },
                onAddCustomAddonClick = { showCustomAddonInput = true },
                openCustomUserAgentDialog = { showCustomUserAgentDialog = true },
                onShowWebhookUrlDialog = { idx -> webhookUrlDialogIndex = idx },
                onShowBookmarkDialog = { idx -> bookmarkDialogIndex = idx },
                onShowWatchlistApiPortDialog = { showWatchlistApiPortDialog = true },
                onShowDeviceNameDialog = { showDeviceNameDialog = true },
                onShowWebhookCompletionDialog = { showWebhookCompletionDialog = true },
                onShowSyncServerUrlDialog = { showSyncServerUrlDialog = true },
                onShowEpiseerrUrlDialog = { showEpiseerrUrlDialog = true },
                onShowNeolinkUrlDialog = { showNeolinkUrlDialog = true },
                onShowHaUrlDialog = { showHaUrlDialog = true },
                onShowHaTokenDialog = { showHaTokenDialog = true },
                onShowBlacklistPathDialog = { showBlacklistPathDialog = true },
                onShowTmdbApiKeyDialog = { showTmdbApiKeyDialog = true },
                onShowTraktClientIdDialog = { showTraktClientIdDialog = true },
                onShowTraktClientSecretDialog = { showTraktClientSecretDialog = true },
            )
        } else {
            com.arflix.tv.ui.components.MinimalTopChrome(profile = currentProfile)

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = AppTopBarContentTopInset)
                    .padding(start = 34.dp, end = 42.dp, bottom = 28.dp)
            ) {
                // Settings internal sidebar
                Column(
                    modifier = Modifier
                        .width(204.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glassOr(Color(0xFF050505)) { glassStrong })
                        .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
                        .padding(vertical = 18.dp, horizontal = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings),
                        style = ArflixTypography.cardTitle.copy(fontSize = 19.sp),
                        color = TextPrimary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .padding(bottom = 14.dp)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(sectionScrollState)
                    ) {
                        sections.forEachIndexed { index, section ->
                            val group = tvSettingsSidebarGroup(section)
                            val previousGroup = sections.getOrNull(index - 1)?.let { tvSettingsSidebarGroup(it) }
                            if (index == 0 || group != previousGroup) {
                                SettingsSectionGroupLabel(group)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            SettingsSectionItem(
                                icon = when (section) {
                                    "android_settings" -> Icons.Default.Apps
                                    "language" -> Icons.Default.Language
                                    "subtitles" -> Icons.Default.Subtitles
                                    "playback" -> Icons.Default.PlayArrow
                                    "appearance" -> Icons.Default.Palette
                                    "profiles" -> Icons.Default.SwitchAccount
                                    "network" -> Icons.Default.Settings
                                    "iptv" -> Icons.Default.LiveTv
                                    "home_server" -> Icons.Default.Cloud
                                    "catalogs" -> Icons.Default.Widgets
                                    "stremio" -> Icons.Default.Extension
                                    "accounts" -> Icons.Default.Person
                                    else -> Icons.Default.Settings
                                },
                                title = when (section) {
                                    "android_settings" -> "Android Settings"
                                    "language" -> stringResource(R.string.language_and_audio)
                                    "subtitles" -> stringResource(R.string.subtitles)

                                    "playback" -> stringResource(R.string.playback)
                                    "appearance" -> stringResource(R.string.interface_label)
                                    "profiles" -> stringResource(R.string.profiles)
                                    "network" -> stringResource(R.string.network)
                                    "iptv" -> "Live TV"
                                    "home_server" -> "Home Server"
                                    "catalogs" -> "Discover rows"
                                    "stremio" -> stringResource(R.string.addons)
                                    "accounts" -> stringResource(R.string.accounts)
                                    else -> section.replaceFirstChar { it.uppercase() }
                                },
                                isSelected = sectionIndex == index,
                                isFocused = activeZone == Zone.SECTION && sectionIndex == index,
                                onClick = {
                                    sectionIndex = index
                                    contentFocusIndex = 0
                                    activeZone = Zone.SECTION
                                }
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "XADARR V${BuildConfig.VERSION_NAME}",
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                // Content area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 28.dp)
                ) {
                    TvSettingsSectionHeader(
                        section = sections[sectionIndex],
                        uiState = uiState,
                        addonCount = stremioAddons.size
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                  CompositionLocalProvider(LocalSettingsFocusTracker provides focusTracker) {
                    when (sections[sectionIndex]) {
                        in tvGeneralSectionIds -> {
                        TvGeneralSettingsRows(
                            section = sections[sectionIndex],
                            defaultSubtitle = uiState.defaultSubtitle,
                            secondarySubtitle = uiState.secondarySubtitle,
                            defaultAudioLanguage = uiState.defaultAudioLanguage,
                            dnsProvider = uiState.dnsProvider,
                            cardLayoutMode = uiState.cardLayoutMode,
                            frameRateMatchingMode = uiState.frameRateMatchingMode,
                            autoPlayNext = uiState.autoPlayNext,
                            autoPlaySingleSource = uiState.autoPlaySingleSource,
                            autoPlayMinQuality = uiState.autoPlayMinQuality,
                            contentLanguage = uiState.contentLanguage,
                            subtitleSize = uiState.subtitleSize,
                            subtitleColor = uiState.subtitleColor,
                            subtitleOffset = uiState.subtitleOffset,
                            subtitleStyle = uiState.subtitleStyle,
                            subtitleStylized = uiState.subtitleStylized,
                            deviceModeOverride = uiState.deviceModeOverride,
                            skipProfileSelection = uiState.skipProfileSelection,
                            oledBlackBackground = uiState.oledBlackBackground,
                            clockFormat = uiState.clockFormat,
                            homeRowSelection = uiState.homeRowSelection,
                            onHomeRowSelectionClick = { viewModel.cycleHomeRowSelection() },
                            showBudget = uiState.showBudget,
                            volumeBoostDb = uiState.volumeBoostDb,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            onSubtitleClick = openSubtitlePicker,
                            onSecondarySubtitleClick = openSecondarySubtitlePicker,
                            onAudioLanguageClick = openAudioLanguagePicker,
                            onCardLayoutToggle = { viewModel.toggleCardLayoutMode() },
                            onFrameRateMatchingClick = { viewModel.cycleFrameRateMatchingMode() },
                            onDnsProviderClick = openDnsProviderPicker,
                            onAutoPlayToggle = { viewModel.setAutoPlayNext(it) },
                            onAutoPlaySingleSourceToggle = { viewModel.setAutoPlaySingleSource(it) },
                            onAutoPlayMinQualityClick = { viewModel.cycleAutoPlayMinQuality() },
                            trailerAutoPlay = uiState.trailerAutoPlay,
                            onTrailerAutoPlayToggle = { viewModel.setTrailerAutoPlay(it) },
                            trailerSoundEnabled = uiState.trailerSoundEnabled,
                            onTrailerSoundEnabledToggle = { viewModel.setTrailerSoundEnabled(it) },
                            trailerDelaySeconds = uiState.trailerDelaySeconds,
                            onTrailerDelayClick = { viewModel.cycleTrailerDelay() },
                            onDeviceModeClick = openUiModeWarningDialog,
                            onContentLanguageClick = openContentLanguagePicker,
                            onSkipProfileSelectionToggle = { viewModel.setSkipProfileSelection(it) },
                            onOledBlackBackgroundToggle = { viewModel.setOledBlackBackground(it) },
                            onClockFormatClick = { viewModel.cycleClockFormat() },
                            onShowBudgetToggle = { viewModel.setShowBudget(it) },
                            spoilerBlurEnabled = uiState.spoilerBlurEnabled,
                            onSpoilerBlurToggle = { viewModel.setSpoilerBlurEnabled(it) },
                            focusBorderColor = uiState.focusBorderColor,
                            onFocusBorderColorClick = { viewModel.cycleFocusBorderColor() },
                            selectedTheme = uiState.selectedTheme,
                            onThemeClick = { viewModel.cycleTheme() },
                            glassMode = uiState.glassMode,
                            onGlassModeClick = { viewModel.cycleGlassMode() },
                            showLoadingStats = uiState.showLoadingStats,
                            onShowLoadingStatsToggle = { viewModel.setShowLoadingStats(it) },
                            onVolumeBoostClick = { viewModel.cycleVolumeBoost() },
                            onSubtitleSizeClick = { viewModel.cycleSubtitleSize() },
                            onSubtitleColorClick = { viewModel.cycleSubtitleColor() },
                            onSubtitleOffsetClick = { viewModel.cycleSubtitleOffset() },
                            onSubtitleStyleClick = { viewModel.cycleSubtitleStyle() },
                            onSubtitleStylizedToggle = { viewModel.toggleSubtitleStylized() },
                            filterSubtitlesByLanguage = uiState.filterSubtitlesByLanguage,
                            onFilterSubtitlesByLanguageToggle = { viewModel.setFilterSubtitlesByLanguage(it) },
                            qualityFilterValue = uiState.qualityFilterPresetLabel,
                            onQualityFiltersClick = { showQualityFiltersModal = true },
                            customUserAgent = uiState.customUserAgent,
                            onCustomUserAgentClick = { showCustomUserAgentDialog = true },
                            launcherModeEnabled = uiState.launcherModeEnabled,
                            onLauncherModeToggle = { viewModel.setLauncherMode(it) },
                            navSectionsSummary = "${orderableNavSections.count { it.visible }}/${orderableNavSections.size} visible",
                            onNavigationBarClick = { showNavCustomizationModal = true },
                            onAndroidSettingsClick = {
                                context.startActivity(
                                    android.content.Intent(android.provider.Settings.ACTION_SETTINGS)
                                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            },
                            watchlistApiEnabled = uiState.watchlistApiEnabled,
                            watchlistApiPort = uiState.watchlistApiPort,
                            lanSyncMaster = uiState.lanSyncMaster,
                            lanSyncPeerCount = uiState.lanSyncPeerCount,
                            lanSyncLastSyncedAt = uiState.lanSyncLastSyncedAt,
                            onToggleLanSync = { viewModel.setWatchlistApiEnabled(!uiState.watchlistApiEnabled) },
                            onLanSyncPortClick = { showWatchlistApiPortDialog = true },
                            onToggleLanSyncMaster = { viewModel.setLanSyncMaster(!uiState.lanSyncMaster) },
                            playVodViaPlex = uiState.playVodViaPlex,
                            onTogglePlayVodViaPlex = { viewModel.setPlayVodViaPlex(!uiState.playVodViaPlex) },
                            playLivetvViaTivimate = uiState.playLivetvViaTivimate,
                            onTogglePlayLivetvViaTivimate = { viewModel.setPlayLivetvViaTivimate(!uiState.playLivetvViaTivimate) },
                            deviceName = uiState.deviceName,
                            onDeviceNameClick = { showDeviceNameDialog = true },
                            onBacklightHostClick = { showBacklightHostDialog = true },
                            onBacklightLedsClick = { showBacklightLedsDialog = true },
                        )
                        if (showCustomUserAgentDialog) {
                            CustomUserAgentDialog(
                                currentValue = uiState.customUserAgent,
                                onSave = { value ->
                                    viewModel.setCustomUserAgent(value)
                                    showCustomUserAgentDialog = false
                                },
                                onDismiss = { showCustomUserAgentDialog = false }
                            )
                        }
                        } // end "general" block
                        "iptv" -> IptvSettings(
                            onChannelGroups = { showChannelGroups = true },
                            onChannels = { showChannels = true },
                            playlists = uiState.iptvPlaylists,
                            channelCount = uiState.iptvChannelCount,
                            isLoading = uiState.isIptvLoading,
                            error = uiState.iptvError,
                            statusMessage = uiState.iptvStatusMessage,
                            statusType = uiState.iptvStatusType,
                            progressText = uiState.iptvProgressText,
                            progressPercent = uiState.iptvProgressPercent,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            focusedActionIndex = iptvActionIndex,
                            onConfigure = { editingIptvIndex = -1; showIptvInput = true },
                            onEditPlaylist = { idx -> editingIptvIndex = idx; showIptvInput = true },
                            onTogglePlaylist = { idx ->
                                val updated = uiState.iptvPlaylists.toMutableList()
                                val item = updated.getOrNull(idx) ?: return@IptvSettings
                                updated[idx] = item.copy(enabled = !item.enabled)
                                viewModel.saveIptvPlaylists(updated)
                            },
                            onMovePlaylistUp = { idx ->
                                if (idx <= 0) return@IptvSettings
                                val updated = uiState.iptvPlaylists.toMutableList()
                                val item = updated.removeAt(idx)
                                updated.add(idx - 1, item)
                                viewModel.saveIptvPlaylists(updated)
                            },
                            onMovePlaylistDown = { idx ->
                                val updated = uiState.iptvPlaylists.toMutableList()
                                if (idx !in 0 until updated.lastIndex) return@IptvSettings
                                val item = updated.removeAt(idx)
                                updated.add(idx + 1, item)
                                viewModel.saveIptvPlaylists(updated)
                            },
                            onDeletePlaylist = { idx ->
                                val updated = uiState.iptvPlaylists.toMutableList()
                                if (idx in updated.indices) {
                                    updated.removeAt(idx)
                                    viewModel.saveIptvPlaylists(updated)
                                }
                            },
                            onRefresh = { viewModel.refreshIptv() },
                            onDelete = { viewModel.clearIptvConfig() }
                        )
                        "home_server" -> HomeServerSettings(
                            connections = uiState.homeServerConnections,
                            isWorking = uiState.isHomeServerConnecting,
                            isPlexWorking = uiState.isPlexHomeServerPolling || uiState.plexHomeServerAuth != null,
                            error = uiState.homeServerError,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            onConnect = {
                                homeServerUrl = ""
                                homeServerDisplayName = ""
                                homeServerUsername = ""
                                homeServerPassword = ""
                                showHomeServerInput = true
                            },
                            onConnectPlex = {
                                plexHomeServerDisplayName = ""
                                plexHomeServerUrl = ""
                                showPlexHomeServerInput = true
                            },
                            onEditConnection = { connection ->
                                homeServerUrl = connection.serverUrl
                                homeServerDisplayName = connection.displayName
                                homeServerUsername = connection.userName
                                homeServerPassword = ""
                                showHomeServerInput = true
                            },
                            onTest = { viewModel.testHomeServerConnection() },
                            onDisconnect = { viewModel.disconnectHomeServer() }
                        )
                        "catalogs" -> CatalogsSettings(
                            catalogs = uiState.catalogs,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            focusedActionIndex = catalogActionIndex,
                            onAddCatalog = { showCatalogInput = true },
                            onRenameCatalog = { catalog ->
                                renameCatalogId = catalog.id
                                renameCatalogTitle = catalog.title
                                showCatalogRename = true
                            },
                            onMoveCatalogUp = { catalog -> viewModel.moveCatalogUp(catalog.id) },
                            onMoveCatalogDown = { catalog -> viewModel.moveCatalogDown(catalog.id) },
                            onDeleteCatalog = { catalog -> viewModel.removeCatalog(catalog.id) },
                            onToggleVisibility = { catalog -> viewModel.toggleCatalogVisibility(catalog.id) },
                            onSetPlacement = { catalog, placement -> viewModel.setCatalogPlacement(catalog.id, placement) },
                            watchlistPlacement = uiState.watchlistPlacement,
                            onSetWatchlistPlacement = { placement -> viewModel.setWatchlistPlacement(placement) },
                            watchlistSortOrder = uiState.watchlistSortOrder,
                            onMoveWatchlistUp = { viewModel.moveWatchlistUp() },
                            onMoveWatchlistDown = { viewModel.moveWatchlistDown() },
                            cwPlacement = uiState.cwPlacement,
                            onSetCwPlacement = { placement -> viewModel.setCwPlacement(placement) },
                            cwSortOrder = uiState.cwSortOrder,
                            onMoveCwUp = { viewModel.moveCwUp() },
                            onMoveCwDown = { viewModel.moveCwDown() },
                            isCwHidden = uiState.isCwHidden,
                            onSetCwHidden = { viewModel.setCwHidden(it) },
                            isWatchlistHidden = uiState.isWatchlistHidden,
                            onSetWatchlistHidden = { viewModel.setWatchlistHidden(it) },
                            onManageApps = { showManageAppsDialog = true },
                            onManageServices = { catalog -> showServicesPickerCatalog = catalog },
                        )
                        "stremio" -> StremioAddonsSettings(
                            addons = stremioAddons,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            focusedActionIndex = addonActionIndex,
                            onToggleAddon = { viewModel.toggleAddon(it) },
                            onDeleteAddon = { viewModel.removeAddon(it) },
                            onAddCustomAddon = { showCustomAddonInput = true },
                            webhookEnabled = uiState.webhookEnabled,
                            webhookUrls = uiState.webhookUrls,
                            webhookIntervalSeconds = uiState.webhookIntervalSeconds,
                            webhookCompletionPercent = uiState.webhookCompletionPercent,
                            onToggleWebhook = { viewModel.setWebhookEnabled(!uiState.webhookEnabled) },
                            onWebhookUrlClick = { idx -> webhookUrlDialogIndex = idx },
                            onCycleInterval = { viewModel.cycleWebhookInterval() },
                            onCompletionPercentClick = { showWebhookCompletionDialog = true },
                            neolinkUrl = uiState.neolinkUrl,
                            onNeolinkUrlClick = { showNeolinkUrlDialog = true },
                            haUrl = uiState.haUrl,
                            onHaUrlClick = { showHaUrlDialog = true },
                            haToken = uiState.haToken,
                            onHaTokenClick = { showHaTokenDialog = true },
                            onOpenSmartHomeClick = onNavigateToSmartHome,
                            maUrl = uiState.maUrl,
                            maUsername = uiState.maUsername,
                            maLoggedIn = uiState.maLoggedIn,
                            maLoginBusy = uiState.maLoginBusy,
                            maLoginError = uiState.maLoginError,
                            onMaUrlClick = { showMaUrlDialog = true },
                            onMaLoginClick = { showMaUserDialog = true },
                            onOpenMusicClick = { com.arflix.tv.navigation.PendingAppRoute.value.value = "app:music" },
                            groupBlacklistEnabled = uiState.groupBlacklistEnabled,
                            blacklistPath = uiState.blacklistPath,
                            onBlacklistPathClick = { showBlacklistPathDialog = true },
                        )
                        "accounts" -> AccountsSettings(
                            isTraktAuthenticated = uiState.isTraktAuthenticated,
                            traktCode = uiState.traktCode?.userCode,
                            traktUrl = uiState.traktCode?.verificationUrl,
                            isTraktAuthStarting = uiState.isTraktAuthStarting,
                            isTraktPolling = uiState.isTraktPolling,
                            isForceCloudSyncing = uiState.isForceCloudSyncing,
                            isSelfUpdateSupported = uiState.isSelfUpdateSupported,
                            updateStatus = uiState.updateStatus,
                            focusedIndex = if (activeZone == Zone.CONTENT) contentFocusIndex else -1,
                            onConnectTrakt = { viewModel.startTraktAuth() },
                            onCancelTrakt = { viewModel.cancelTraktAuth() },
                            onDisconnectTrakt = { viewModel.disconnectTrakt() },
                            onForceCloudSync = { viewModel.forceCloudSyncNow() },
                            onSwitchProfile = onSwitchProfile,
                            onCheckUpdates = { viewModel.checkForAppUpdates(force = true, showNoUpdateFeedback = true) },
                            onInstallUpdate = { viewModel.installAppUpdateOrRequestPermission() },
                            onClearCache = { viewModel.clearMediaCache() },
                            syncServerUrl = uiState.syncServerUrl,
                            onSyncServerUrlClick = { showSyncServerUrlDialog = true },
                            driveAccountName = uiState.driveAccountName,
                            onDriveClick = {
                                if (uiState.driveAccountName != null) {
                                    viewModel.disconnectDrive()
                                } else when {
                                    uiState.driveAvailableAccounts.isEmpty() ->
                                        viewModel.showSettingsToast("No Google accounts on this device", ToastType.INFO)
                                    uiState.driveAvailableAccounts.size == 1 ->
                                        viewModel.connectDrive(uiState.driveAvailableAccounts.first())
                                    else -> showDriveAccountPickerDialog = true
                                }
                            },
                            episeerrUrl = uiState.episeerrUrl,
                            onEpiseerrUrlClick = { showEpiseerrUrlDialog = true },
                            tmdbApiKey = uiState.tmdbApiKey,
                            onTmdbApiKeyClick = { showTmdbApiKeyDialog = true },
                            traktClientId = uiState.traktClientId,
                            onTraktClientIdClick = { showTraktClientIdDialog = true },
                            traktClientSecret = uiState.traktClientSecret,
                            onTraktClientSecretClick = { showTraktClientSecretDialog = true },
                        )
                    }
                  }
                }
            }
        }

        webhookUrlDialogIndex?.let { idx ->
            val isNew = idx < 0
            val existing = if (isNew) null else uiState.webhookUrls.getOrNull(idx)
            WebhookUrlDialog(
                currentValue = existing?.url ?: "",
                currentEvents = existing?.events ?: com.arflix.tv.data.repository.ALL_WEBHOOK_EVENTS,
                onSave = { url, events ->
                    if (isNew) viewModel.addWebhookUrl(url, events)
                    else viewModel.updateWebhookUrl(idx, url, events)
                    webhookUrlDialogIndex = null
                },
                onDelete = if (isNew) null else ({ viewModel.removeWebhookUrl(idx); webhookUrlDialogIndex = null }),
                onDismiss = { webhookUrlDialogIndex = null }
            )
        }

        if (showWebhookCompletionDialog) {
            WebhookCompletionPercentDialog(
                currentValue = uiState.webhookCompletionPercent,
                onSave = { pct ->
                    viewModel.saveWebhookCompletionPercent(pct)
                    showWebhookCompletionDialog = false
                },
                onDismiss = { showWebhookCompletionDialog = false }
            )
        }

        if (showSyncServerUrlDialog) {
            SyncServerUrlDialog(
                currentValue = uiState.syncServerUrl,
                onSave = { url ->
                    viewModel.saveSyncServerUrl(url)
                    showSyncServerUrlDialog = false
                },
                onDismiss = { showSyncServerUrlDialog = false }
            )
        }

        if (showEpiseerrUrlDialog) {
            EpiseerrUrlDialog(
                currentValue = uiState.episeerrUrl,
                onSave = { url ->
                    viewModel.saveEpiseerrUrl(url)
                    showEpiseerrUrlDialog = false
                },
                onDismiss = { showEpiseerrUrlDialog = false }
            )
        }

        if (showNeolinkUrlDialog) {
            NeolinkUrlDialog(
                currentValue = uiState.neolinkUrl,
                onSave = { url ->
                    viewModel.saveNeolinkUrl(url)
                    showNeolinkUrlDialog = false
                },
                onDismiss = { showNeolinkUrlDialog = false }
            )
        }

        if (showBacklightHostDialog) {
            ApiKeyDialog(
                title = "Backlight (WLED) address",
                currentValue = com.arflix.tv.backlight.BacklightSettings.host,
                onSave = {
                    com.arflix.tv.backlight.BacklightSettings.setHost(context, it)
                    com.arflix.tv.backlight.BacklightCapture.reload(context)
                    showBacklightHostDialog = false
                },
                onDismiss = { showBacklightHostDialog = false }
            )
        }

        if (showBacklightLedsDialog) {
            ApiKeyDialog(
                title = "Backlight LED count",
                currentValue = com.arflix.tv.backlight.BacklightSettings.ledCount.toString(),
                onSave = {
                    com.arflix.tv.backlight.BacklightSettings.setLedCount(context, it)
                    com.arflix.tv.backlight.BacklightCapture.reload(context)
                    showBacklightLedsDialog = false
                },
                onDismiss = { showBacklightLedsDialog = false }
            )
        }

        if (showDeviceNameDialog) {
            ApiKeyDialog(
                title = "Device Name",
                currentValue = uiState.deviceName,
                onSave = { name ->
                    viewModel.saveDeviceName(name)
                    showDeviceNameDialog = false
                },
                onDismiss = { showDeviceNameDialog = false }
            )
        }

        if (showHaUrlDialog) {
            ApiKeyDialog(
                title = "Home Assistant URL",
                currentValue = uiState.haUrl,
                onSave = { url ->
                    viewModel.saveHaUrl(url)
                    showHaUrlDialog = false
                },
                onDismiss = { showHaUrlDialog = false }
            )
        }

        if (showMaUrlDialog) {
            ApiKeyDialog(
                title = "Music Assistant Server",
                currentValue = uiState.maUrl.ifBlank { com.arflix.tv.music.MA_DEFAULT_URL },
                onSave = { url ->
                    viewModel.saveMaUrl(url)
                    showMaUrlDialog = false
                },
                onDismiss = { showMaUrlDialog = false }
            )
        }

        // Login is two dialogs in a row (username, then password) using the same input dialog.
        if (showMaUserDialog) {
            ApiKeyDialog(
                title = "Music Assistant Username",
                currentValue = uiState.maUsername,
                onSave = { user ->
                    maPendingUsername = user
                    showMaUserDialog = false
                    if (user.isNotBlank()) showMaPasswordDialog = true
                },
                onDismiss = { showMaUserDialog = false }
            )
        }

        if (showMaPasswordDialog) {
            ApiKeyDialog(
                title = "Music Assistant Password",
                currentValue = "",
                isPassword = true,
                onSave = { password ->
                    showMaPasswordDialog = false
                    viewModel.loginMusicAssistant(maPendingUsername, password)
                },
                onDismiss = { showMaPasswordDialog = false }
            )
        }

        if (showHaTokenDialog) {
            ApiKeyDialog(
                title = "Home Assistant Token",
                currentValue = uiState.haToken,
                isPassword = true,
                onSave = { token ->
                    viewModel.saveHaToken(token)
                    showHaTokenDialog = false
                },
                onDismiss = { showHaTokenDialog = false }
            )
        }

        if (showBlacklistPathDialog) {
            ApiKeyDialog(
                title = "Dispatcharr Blacklist Path",
                currentValue = uiState.blacklistPath.ifBlank { "/data/dispatcharr_blacklist.txt" },
                onSave = { path ->
                    viewModel.saveBlacklistPath(path)
                    showBlacklistPathDialog = false
                },
                onDismiss = { showBlacklistPathDialog = false }
            )
        }

        if (showTmdbApiKeyDialog) {
            ApiKeyDialog(
                title = "TMDB API Key",
                currentValue = uiState.tmdbApiKey,
                onSave = { key ->
                    viewModel.saveTmdbApiKey(key)
                    showTmdbApiKeyDialog = false
                },
                onDismiss = { showTmdbApiKeyDialog = false }
            )
        }

        if (showTraktClientIdDialog) {
            ApiKeyDialog(
                title = "Trakt Client ID",
                currentValue = uiState.traktClientId,
                onSave = { id ->
                    viewModel.saveTraktClientId(id)
                    showTraktClientIdDialog = false
                },
                onDismiss = { showTraktClientIdDialog = false }
            )
        }

        if (showTraktClientSecretDialog) {
            ApiKeyDialog(
                title = "Trakt Client Secret",
                currentValue = uiState.traktClientSecret,
                isPassword = true,
                onSave = { secret ->
                    viewModel.saveTraktClientSecret(secret)
                    showTraktClientSecretDialog = false
                },
                onDismiss = { showTraktClientSecretDialog = false }
            )
        }

        if (showDriveAccountPickerDialog) {
            DriveAccountPickerDialog(
                accounts = uiState.driveAvailableAccounts,
                onSelect = { accountName ->
                    viewModel.connectDrive(accountName)
                    showDriveAccountPickerDialog = false
                },
                onDismiss = { showDriveAccountPickerDialog = false }
            )
        }

        // Custom Addon Input Modal
        if (showCustomAddonInput) {
            InputModal(
                title = stringResource(R.string.add_addon),
                fields = listOf(
                    InputField(label = "URL", value = customAddonUrl, onValueChange = { customAddonUrl = it })
                ),
                onConfirm = {
                    if (customAddonUrl.isNotBlank()) {
                        viewModel.addCustomAddon(customAddonUrl.trim())
                        customAddonUrl = ""
                        showCustomAddonInput = false
                    }
                },
                onDismiss = {
                    customAddonUrl = ""
                    showCustomAddonInput = false
                }
            )
        }

        if (showHomeServerInput) {
            InputModal(
                title = "Home Server",
                supportingText = "Use HTTPS where possible. HTTP server URLs are allowed for local networks but are not encrypted.",
                fields = listOf(
                    InputField(
                        label = "Server name",
                        value = homeServerDisplayName,
                        placeholder = "Optional, shown in sources",
                        onValueChange = { homeServerDisplayName = it }
                    ),
                    InputField(
                        label = "Server URL",
                        value = homeServerUrl,
                        placeholder = "http://server:8096 or http://server:32400",
                        onValueChange = { homeServerUrl = it }
                    ),
                    InputField(
                        label = "Username",
                        value = homeServerUsername,
                        placeholder = "Optional for token sign-in",
                        onValueChange = { homeServerUsername = it }
                    ),
                    InputField(
                        label = "Password / token",
                        value = homeServerPassword,
                        isSecret = true,
                        onValueChange = { homeServerPassword = it }
                    )
                ),
                onConfirm = {
                    if (homeServerUrl.isNotBlank() && homeServerPassword.isNotBlank()) {
                        viewModel.connectHomeServer(
                            serverUrl = homeServerUrl.trim(),
                            username = homeServerUsername.trim(),
                            password = homeServerPassword,
                            displayName = homeServerDisplayName.trim()
                        )
                        homeServerDisplayName = ""
                        homeServerPassword = ""
                        showHomeServerInput = false
                    }
                },
                onDismiss = {
                    homeServerDisplayName = ""
                    homeServerPassword = ""
                    showHomeServerInput = false
                }
            )
        }
        if (showPlexHomeServerInput) {
            InputModal(
                title = "Connect with code",
                supportingText = "Use HTTPS where possible. HTTP server URLs are allowed for local networks but are not encrypted.",
                fields = listOf(
                    InputField(
                        label = "Server name",
                        value = plexHomeServerDisplayName,
                        placeholder = "Optional, shown in sources",
                        onValueChange = { plexHomeServerDisplayName = it }
                    ),
                    InputField(
                        label = "Server URL (optional)",
                        value = plexHomeServerUrl,
                        placeholder = "Leave empty to discover automatically",
                        onValueChange = { plexHomeServerUrl = it }
                    )
                ),
                onConfirm = {
                    viewModel.startPlexHomeServerAuth(
                        serverUrl = plexHomeServerUrl.trim(),
                        displayName = plexHomeServerDisplayName.trim()
                    )
                    plexHomeServerDisplayName = ""
                    plexHomeServerUrl = ""
                    showPlexHomeServerInput = false
                },
                onDismiss = {
                    plexHomeServerDisplayName = ""
                    plexHomeServerUrl = ""
                    showPlexHomeServerInput = false
                }
            )
        }
        if (showChannelGroups) {
            ChannelGroupsDialog(viewModel = viewModel, onDismiss = { showChannelGroups = false })
        }
        if (showChannels) {
            ChannelsDialog(viewModel = viewModel, onDismiss = { showChannels = false })
        }
        if (showIptvInput) {
            InputModal(
                title = if (editingIptvIndex >= 0) "Edit IPTV Playlist" else "Add IPTV Playlist",
                fields = listOf(
                    InputField(
                        label = "Playlist Name",
                        value = iptvEditName,
                        onValueChange = { iptvEditName = it }
                    ),
                    InputField(
                        label = "M3U URL or Xtream Host",
                        value = iptvEditUrl,
                        placeholder = "https://provider.host:port",
                        onValueChange = { iptvEditUrl = it }
                    ),
                    InputField(
                        label = "Xtream Username (Optional)",
                        value = iptvEditXtreamUser,
                        placeholder = "Leave empty for plain M3U",
                        onValueChange = { iptvEditXtreamUser = it }
                    ),
                    InputField(
                        label = "Xtream Password (Optional)",
                        value = iptvEditXtreamPass,
                        placeholder = "Leave empty for plain M3U",
                        isSecret = true,
                        onValueChange = { iptvEditXtreamPass = it }
                    ),
                    InputField(
                        label = "EPG URLs (Optional)",
                        value = iptvEditEpg,
                        placeholder = "One per line, comma or semicolon separated",
                        singleLine = false,
                        onValueChange = { iptvEditEpg = it }
                    )
                ),
                onConfirm = {
                    // Build the m3uUrl: if Xtream credentials are provided, combine as "host user pass"
                    val hasXtream = iptvEditXtreamUser.isNotBlank() && iptvEditXtreamPass.isNotBlank()
                    val finalM3uUrl = if (hasXtream) {
                        "${iptvEditUrl.trim()} ${iptvEditXtreamUser.trim()} ${iptvEditXtreamPass.trim()}"
                    } else {
                        iptvEditUrl
                    }
                    // Auto-derive EPG for Xtream if not provided
                    val finalEpgUrl = if (hasXtream && iptvEditEpg.isBlank()) {
                        "${iptvEditUrl.trim()} ${iptvEditXtreamUser.trim()} ${iptvEditXtreamPass.trim()}"
                    } else {
                        iptvEditEpg
                    }
                    val updated = uiState.iptvPlaylists.toMutableList()
                    val entry = com.arflix.tv.data.repository.IptvPlaylistEntry(
                        id = updated.getOrNull(editingIptvIndex)?.id ?: "list_${editingIptvIndex + 2}".takeIf { editingIptvIndex >= 0 } ?: "list_${updated.size + 1}",
                        name = iptvEditName,
                        m3uUrl = finalM3uUrl,
                        epgUrl = finalEpgUrl,
                        enabled = iptvEditEnabled,
                        epgUrls = splitSettingsEpgInput(finalEpgUrl)
                    )
                    if (editingIptvIndex in updated.indices) updated[editingIptvIndex] = entry else updated.add(entry)
                    viewModel.saveIptvPlaylists(updated)
                    showIptvInput = false
                },
                onDismiss = {
                    showIptvInput = false
                }
            )
        }

        

        if (showCatalogInput) {
            CatalogDiscoveryModal(
                query = uiState.catalogSearchQuery,
                results = uiState.catalogSearchResults,
                isSearching = uiState.isCatalogSearching,
                error = uiState.catalogSearchError,
                manualUrl = catalogInputUrl,
                addedCatalogUrls = uiState.catalogs.mapNotNull { it.sourceUrl }.toSet(),
                onQueryChange = viewModel::setCatalogSearchQuery,
                onSearch = { viewModel.searchCatalogLists() },
                onAddResult = viewModel::addDiscoveredCatalog,
                onManualUrlChange = { catalogInputUrl = it },
                onManualAdd = {
                    if (catalogInputUrl.isNotBlank()) {
                        viewModel.addCatalog(catalogInputUrl)
                        catalogInputUrl = ""
                        showCatalogInput = false
                    }
                },
                onDismiss = {
                    catalogInputUrl = ""
                    viewModel.clearCatalogDiscovery()
                    showCatalogInput = false
                }
            )
        }

        if (showCatalogRename) {
            InputModal(
                title = stringResource(R.string.rename_catalog),
                fields = listOf(
                    InputField(label = "Title", value = renameCatalogTitle, onValueChange = { renameCatalogTitle = it })
                ),
                onConfirm = {
                    if (renameCatalogTitle.isNotBlank()) {
                        viewModel.renameCatalog(renameCatalogId, renameCatalogTitle)
                        showCatalogRename = false
                    }
                },
                onDismiss = {
                    showCatalogRename = false
                }
            )
        }

        if (showNavCustomizationModal) {
            NavigationCustomizationModal(
                sections = orderableNavSections,
                onMoveUp = { kind -> viewModel.moveNavSectionUp(kind) },
                onMoveDown = { kind -> viewModel.moveNavSectionDown(kind) },
                onRename = { kind, label -> viewModel.renameNavSection(kind, label) },
                onToggleIconOnly = { kind -> viewModel.toggleNavSectionIconOnly(kind) },
                onToggleVisibility = { kind -> viewModel.toggleNavSectionVisibility(kind) },
                onDismiss = { showNavCustomizationModal = false }
            )
        }

        if (showManageAppsDialog) {
            ManageAppsModal(
                pinnedApps = uiState.pinnedApps,
                onSave = { packages ->
                    viewModel.setPinnedApps(packages)
                    showManageAppsDialog = false
                },
                onDismiss = { showManageAppsDialog = false }
            )
        }

        showServicesPickerCatalog?.let { railCatalog ->
            ManageServicesModal(
                railCatalog = railCatalog,
                allCatalogs = uiState.allCatalogsForPicker,
                onToggle = { catalogId -> viewModel.toggleCatalogVisibility(catalogId) },
                onDismiss = { showServicesPickerCatalog = null }
            )
        }

        if (showQualityFiltersModal) {
            QualityFiltersModal(
                filters = uiState.qualityFilters,
                onDismiss = { showQualityFiltersModal = false },
                onAdd = {
                    editingQualityFilterId = null
                    qualityFilterDeviceName = ""
                    qualityFilterRegexPattern = ""
                    showQualityFilterEditor = true
                },
                onEdit = { filter ->
                    editingQualityFilterId = filter.id
                    qualityFilterDeviceName = filter.deviceName
                    qualityFilterRegexPattern = filter.regexPattern
                    showQualityFilterEditor = true
                },
                onToggle = { viewModel.toggleQualityFilter(it) },
                onDelete = { viewModel.deleteQualityFilter(it) }
            )
        }

        if (showQualityFilterEditor) {
            QualityFilterEditorModal(
                title = if (editingQualityFilterId == null) "Add Quality Filter" else "Edit Quality Filter",
                deviceName = qualityFilterDeviceName,
                regexPattern = qualityFilterRegexPattern,
                onDeviceNameChange = { qualityFilterDeviceName = it },
                onRegexPatternChange = { qualityFilterRegexPattern = it },
                onDismiss = { showQualityFilterEditor = false },
                onSave = {
                    val id = editingQualityFilterId
                    if (id == null) {
                        viewModel.addQualityFilter(qualityFilterDeviceName, qualityFilterRegexPattern)
                    } else {
                        viewModel.updateQualityFilter(id, qualityFilterDeviceName, qualityFilterRegexPattern)
                    }
                    showQualityFilterEditor = false
                }
            )
        }

        if (showSubtitlePicker) {
            SubtitlePickerModal(
                title = stringResource(R.string.default_subtitle),
                options = uiState.subtitleOptions,
                selected = uiState.defaultSubtitle,
                focusedIndex = subtitlePickerIndex,
                onFocusChange = { subtitlePickerIndex = it },
                onSelect = {
                    viewModel.setDefaultSubtitle(it)
                    showSubtitlePicker = false
                },
                onDismiss = { showSubtitlePicker = false }
            )
        }

        if (showSecondarySubtitlePicker) {
            SubtitlePickerModal(
                title = stringResource(R.string.secondary_subtitle),
                options = uiState.subtitleOptions,
                selected = uiState.secondarySubtitle,
                focusedIndex = secondarySubtitlePickerIndex,
                onFocusChange = { secondarySubtitlePickerIndex = it },
                onSelect = {
                    viewModel.setSecondarySubtitle(it)
                    showSecondarySubtitlePicker = false
                },
                onDismiss = { showSecondarySubtitlePicker = false }
            )
        }

        if (showAudioLanguagePicker) {
            SubtitlePickerModal(
                title = stringResource(R.string.default_audio),
                options = uiState.audioLanguageOptions,
                selected = uiState.defaultAudioLanguage,
                focusedIndex = audioLanguagePickerIndex,
                onFocusChange = { audioLanguagePickerIndex = it },
                onSelect = {
                    viewModel.setDefaultAudioLanguage(it)
                    showAudioLanguagePicker = false
                },
                onDismiss = { showAudioLanguagePicker = false }
            )
        }

        if (showDnsProviderPicker) {
            SubtitlePickerModal(
                title = stringResource(R.string.dns_provider),
                options = uiState.dnsProviderOptions,
                selected = uiState.dnsProvider,
                focusedIndex = dnsProviderPickerIndex,
                onFocusChange = { dnsProviderPickerIndex = it },
                onSelect = {
                    showDnsProviderPicker = false
                    viewModel.setDnsProvider(it)
                },
                onDismiss = { showDnsProviderPicker = false }
            )
        }

        if (showContentLanguagePicker) {
            SubtitlePickerModal(
                title = stringResource(R.string.app_language),
                options = TMDB_LANGUAGES.map { it.second },
                selected = TMDB_LANGUAGES.firstOrNull { it.first == uiState.contentLanguage }?.second ?: "English",
                focusedIndex = contentLanguagePickerIndex,
                onFocusChange = { contentLanguagePickerIndex = it },
                onSelect = { displayName ->
                    val code = TMDB_LANGUAGES.firstOrNull { it.second == displayName }?.first ?: "en-US"
                    viewModel.setContentLanguage(code)
                    showContentLanguagePicker = false
                },
                onDismiss = { showContentLanguagePicker = false }
            )
        }



        if (isTouchDevice && showCustomUserAgentDialog) {
            CustomUserAgentDialog(
                currentValue = uiState.customUserAgent,
                onSave = { value ->
                    viewModel.setCustomUserAgent(value)
                    showCustomUserAgentDialog = false
                },
                onDismiss = { showCustomUserAgentDialog = false }
            )
        }

        if (isTouchDevice) {
            webhookUrlDialogIndex?.let { idx ->
                val isNew = idx < 0
                val existing = if (isNew) null else uiState.webhookUrls.getOrNull(idx)
                WebhookUrlDialog(
                    currentValue = existing?.url ?: "",
                    currentEvents = existing?.events ?: com.arflix.tv.data.repository.ALL_WEBHOOK_EVENTS,
                    onSave = { url, events ->
                        if (isNew) viewModel.addWebhookUrl(url, events)
                        else viewModel.updateWebhookUrl(idx, url, events)
                        webhookUrlDialogIndex = null
                    },
                    onDelete = if (isNew) null else ({ viewModel.removeWebhookUrl(idx); webhookUrlDialogIndex = null }),
                    onDismiss = { webhookUrlDialogIndex = null }
                )
            }
        }

        if (isTouchDevice) {
            bookmarkDialogIndex?.let { idx ->
                val isNew = idx < 0
                val existing = if (isNew) null else uiState.bookmarks.getOrNull(idx)
                BookmarkDialog(
                    currentName = existing?.name ?: "",
                    currentUrl = existing?.url ?: "",
                    currentIcon = existing?.icon ?: "",
                    onSave = { name, url, icon ->
                        if (isNew) viewModel.addBookmark(name, url, icon)
                        else viewModel.updateBookmark(idx, name, url, icon)
                        bookmarkDialogIndex = null
                    },
                    onDelete = if (isNew) null else ({ viewModel.removeBookmark(idx); bookmarkDialogIndex = null }),
                    onDismiss = { bookmarkDialogIndex = null }
                )
            }
        }

        if (isTouchDevice && showWatchlistApiPortDialog) {
            WatchlistApiPortDialog(
                currentPort = uiState.watchlistApiPort,
                onSave = { port ->
                    viewModel.saveWatchlistApiPort(port)
                    showWatchlistApiPortDialog = false
                },
                onDismiss = { showWatchlistApiPortDialog = false }
            )
        }

        if (isTouchDevice && showWebhookCompletionDialog) {
            WebhookCompletionPercentDialog(
                currentValue = uiState.webhookCompletionPercent,
                onSave = { pct ->
                    viewModel.saveWebhookCompletionPercent(pct)
                    showWebhookCompletionDialog = false
                },
                onDismiss = { showWebhookCompletionDialog = false }
            )
        }

        if (isTouchDevice && showSyncServerUrlDialog) {
            SyncServerUrlDialog(
                currentValue = uiState.syncServerUrl,
                onSave = { url ->
                    viewModel.saveSyncServerUrl(url)
                    showSyncServerUrlDialog = false
                },
                onDismiss = { showSyncServerUrlDialog = false }
            )
        }

        if (isTouchDevice && showEpiseerrUrlDialog) {
            EpiseerrUrlDialog(
                currentValue = uiState.episeerrUrl,
                onSave = { url ->
                    viewModel.saveEpiseerrUrl(url)
                    showEpiseerrUrlDialog = false
                },
                onDismiss = { showEpiseerrUrlDialog = false }
            )
        }

        if (isTouchDevice && showNeolinkUrlDialog) {
            NeolinkUrlDialog(
                currentValue = uiState.neolinkUrl,
                onSave = { url ->
                    viewModel.saveNeolinkUrl(url)
                    showNeolinkUrlDialog = false
                },
                onDismiss = { showNeolinkUrlDialog = false }
            )
        }

        if (isTouchDevice && showDeviceNameDialog) {
            ApiKeyDialog(
                title = "Device Name",
                currentValue = uiState.deviceName,
                onSave = { name ->
                    viewModel.saveDeviceName(name)
                    showDeviceNameDialog = false
                },
                onDismiss = { showDeviceNameDialog = false }
            )
        }

        if (isTouchDevice && showHaUrlDialog) {
            ApiKeyDialog(
                title = "Home Assistant URL",
                currentValue = uiState.haUrl,
                onSave = { url ->
                    viewModel.saveHaUrl(url)
                    showHaUrlDialog = false
                },
                onDismiss = { showHaUrlDialog = false }
            )
        }

        if (isTouchDevice && showHaTokenDialog) {
            ApiKeyDialog(
                title = "Home Assistant Token",
                currentValue = uiState.haToken,
                isPassword = true,
                onSave = { token ->
                    viewModel.saveHaToken(token)
                    showHaTokenDialog = false
                },
                onDismiss = { showHaTokenDialog = false }
            )
        }

        if (isTouchDevice && showBlacklistPathDialog) {
            ApiKeyDialog(
                title = "Dispatcharr Blacklist Path",
                currentValue = uiState.blacklistPath.ifBlank { "/data/dispatcharr_blacklist.txt" },
                onSave = { path ->
                    viewModel.saveBlacklistPath(path)
                    showBlacklistPathDialog = false
                },
                onDismiss = { showBlacklistPathDialog = false }
            )
        }

        if (isTouchDevice && showTmdbApiKeyDialog) {
            ApiKeyDialog(
                title = "TMDB API Key",
                currentValue = uiState.tmdbApiKey,
                onSave = { key ->
                    viewModel.saveTmdbApiKey(key)
                    showTmdbApiKeyDialog = false
                },
                onDismiss = { showTmdbApiKeyDialog = false }
            )
        }

        if (isTouchDevice && showTraktClientIdDialog) {
            ApiKeyDialog(
                title = "Trakt Client ID",
                currentValue = uiState.traktClientId,
                onSave = { id ->
                    viewModel.saveTraktClientId(id)
                    showTraktClientIdDialog = false
                },
                onDismiss = { showTraktClientIdDialog = false }
            )
        }

        if (isTouchDevice && showTraktClientSecretDialog) {
            ApiKeyDialog(
                title = "Trakt Client Secret",
                currentValue = uiState.traktClientSecret,
                isPassword = true,
                onSave = { secret ->
                    viewModel.saveTraktClientSecret(secret)
                    showTraktClientSecretDialog = false
                },
                onDismiss = { showTraktClientSecretDialog = false }
            )
        }

        if (uiState.showCloudEmailPasswordDialog) {
            CloudEmailPasswordModal(
                email = cloudDialogEmail,
                password = cloudDialogPassword,
                onEmailChange = { cloudDialogEmail = it },
                onPasswordChange = { cloudDialogPassword = it },
                onDismiss = { viewModel.closeCloudEmailPasswordDialog() },
                onSignIn = { viewModel.completeCloudAuthWithEmailPassword(cloudDialogEmail, cloudDialogPassword, createAccount = false) },
                onCreateAccount = { viewModel.completeCloudAuthWithEmailPassword(cloudDialogEmail, cloudDialogPassword, createAccount = true) }
            )
        }

        if (uiState.showCloudPairDialog) {
            CloudPairModal(
                verificationUrl = uiState.cloudVerificationUrl.orEmpty(),
                userCode = uiState.cloudUserCode.orEmpty(),
                isWorking = uiState.isCloudAuthWorking,
                onDismiss = { viewModel.cancelCloudAuth() },
                onUseEmailPassword = { viewModel.openCloudEmailPasswordDialog() }
            )
        }

        uiState.traktCode?.let { traktCode ->
            TraktActivationModal(
                verificationUrl = traktCode.verificationUrl,
                userCode = traktCode.userCode,
                onDismiss = { viewModel.cancelTraktAuth() }
            )
        }

        uiState.plexHomeServerAuth?.let { plexAuth ->
            TraktActivationModal(
                title = "Connect with code",
                instruction = if (LocalDeviceType.current.isTouchDevice()) {
                    "Open the auth page, sign in, then return to Xadarr. This screen will finish automatically."
                } else {
                    "Scan the QR code or open the auth page and confirm this code"
                },
                verificationUrl = plexAuth.verificationUrl,
                userCode = plexAuth.code,
                onOpenUrl = { openExternalUrl(context, plexAuth.verificationUrl) },
                onDismiss = { viewModel.cancelPlexHomeServerAuth() }
            )
        }

        if (uiState.showAppUpdateDialog) {
            com.arflix.tv.ui.components.AppUpdateModal(
                status = uiState.updateStatus,
                onDownload = { viewModel.downloadAppUpdate() },
                onCancelDownload = { viewModel.cancelDownloadAppUpdate() },
                onInstall = { viewModel.installAppUpdateOrRequestPermission() },
                onDismiss = { viewModel.dismissAppUpdateDialog() },
                onIgnore = { viewModel.ignoreAppUpdate() }
            )
        }

        if (uiState.showUnknownSourcesDialog) {
            UnknownSourcesModal(
                onDismiss = { viewModel.dismissAppUpdateDialog() },
                onOpenSettings = { viewModel.openUnknownSourcesSettings() }
            )
        }

        if (showUiModeWarningDialog) {
            UiModeWarningDialog(
                nextMode = nextUiMode,
                onConfirm = {
                    viewModel.setDeviceModeOverride(nextUiMode)
                    showUiModeWarningDialog = false
                },
                onDismiss = {
                    showUiModeWarningDialog = false
                }
            )
        }

        // Toast notification
        uiState.toastMessage?.let { message ->
            Toast(
                message = message,
                type = when (uiState.toastType) {
                    ToastType.SUCCESS -> ComponentToastType.SUCCESS
                    ToastType.ERROR -> ComponentToastType.ERROR
                    ToastType.INFO -> ComponentToastType.INFO
                },
                isVisible = true,
                onDismiss = { viewModel.dismissToast() }
            )
        }

        if (!isTouchDevice) {
            // zIndex forces this above the sidebar/content Row above regardless of
            // composition order — see HomeScreen.kt's identical fix (HomeHeroLayer's
            // explicit zIndex(3f) was silently beating NavRail there; whatever this
            // screen's sidebar/content Row does apparently has the same effect here).
            Box(modifier = Modifier.zIndex(10f)) {
                com.arflix.tv.ui.components.NavRail(
                    isOpen = isNavRailOpen.value,
                    onClose = {
                        isNavRailOpen.value = false
                        runCatching { focusRequester.requestFocus() }
                    },
                    currentScreen = com.arflix.tv.data.model.NavSectionKind.SETTINGS,
                    navSections = navSections,
                    neolinkConfigured = neolinkConfigured,
                    currentProfile = currentProfile,
                    actions = com.arflix.tv.ui.components.NavRailActions(
                        onNavigateToHome = onNavigateToHome,
                        onNavigateToSearch = onNavigateToSearch,
                        onNavigateToDiscover = onNavigateToDiscover,
                        onNavigateToTv = onNavigateToTv,
                        onNavigateToCameras = onNavigateToCameras,
                        onNavigateToWatchlist = onNavigateToWatchlist,
                        onNavigateToAllApps = onNavigateToAllApps,
                        onNavigateToMovies = onNavigateToMovies,
                        onNavigateToShows = onNavigateToShows,
                    ),
                    focusedIndex = navRailFocusedIndex.value,
                )
            }
        }

    }
}

@Composable
private fun ModalScrim(
    onDismiss: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val scrimInteraction = remember { MutableInteractionSource() }
    val contentInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.clickable(
                interactionSource = contentInteraction,
                indication = null,
                onClick = {}
            ),
            content = content
        )
    }
}

@Composable
private fun QualityFiltersModal(
    filters: List<QualityFilterConfig>,
    onDismiss: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (QualityFilterConfig) -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    focusedFilterIndex: Int = -1,
    onFocusedFilterIndexChange: (Int) -> Unit = {},
    focusedActionIndex: Int = -1,
    onFocusedActionIndexChange: (Int) -> Unit = {}
) {
    val modalFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val hasFilters = filters.isNotEmpty()
    var isFooterFocused by remember(filters) { mutableStateOf(!hasFilters) }
    var selectedFooterAction by remember { mutableIntStateOf(1) } // 0 = Close, 1 = Add
    var selectedFilterIndex by remember(filters, focusedFilterIndex) {
        mutableIntStateOf(
            if (hasFilters) focusedFilterIndex.coerceIn(0, filters.lastIndex).takeIf { it >= 0 } ?: 0 else -1
        )
    }
    var selectedFilterAction by remember(filters, focusedActionIndex) {
        mutableIntStateOf(
            if (hasFilters) focusedActionIndex.coerceIn(0, 2).takeIf { it >= 0 } ?: 0 else 0
        )
    }

    LaunchedEffect(hasFilters) {
        modalFocusRequester.requestFocus()
        if (!hasFilters) {
            isFooterFocused = true
            selectedFilterIndex = -1
        } else if (selectedFilterIndex !in filters.indices) {
            selectedFilterIndex = 0
        }
    }

    LaunchedEffect(selectedFilterIndex, isFooterFocused, hasFilters) {
        if (hasFilters && !isFooterFocused && selectedFilterIndex in filters.indices) {
            listState.animateScrollToItem(selectedFilterIndex)
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .width(760.dp)
                    .heightIn(max = 760.dp)
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(24.dp)
                    .focusRequester(modalFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.Back, Key.Escape -> {
                                onDismiss()
                                true
                            }
                            Key.DirectionUp -> {
                                if (isFooterFocused) {
                                    if (hasFilters) isFooterFocused = false
                                } else if (selectedFilterIndex > 0) {
                                    selectedFilterIndex--
                                }
                                true
                            }
                            Key.DirectionDown -> {
                                if (!isFooterFocused) {
                                    if (selectedFilterIndex < filters.lastIndex) {
                                        selectedFilterIndex++
                                    } else {
                                        isFooterFocused = true
                                    }
                                }
                                true
                            }
                            Key.DirectionLeft -> {
                                if (isFooterFocused) {
                                    if (selectedFooterAction > 0) selectedFooterAction--
                                } else if (selectedFilterAction > 0) {
                                    selectedFilterAction--
                                }
                                true
                            }
                            Key.DirectionRight -> {
                                if (isFooterFocused) {
                                    if (selectedFooterAction < 1) selectedFooterAction++
                                } else if (selectedFilterAction < 2) {
                                    selectedFilterAction++
                                }
                                true
                            }
                            Key.Enter, Key.DirectionCenter -> {
                                if (isFooterFocused || !hasFilters) {
                                    if (selectedFooterAction == 0) onDismiss() else onAdd()
                                } else {
                                    val selectedFilter = filters.getOrNull(selectedFilterIndex)
                                    if (selectedFilter != null) {
                                        when (selectedFilterAction) {
                                            0 -> onToggle(selectedFilter.id)
                                            1 -> onEdit(selectedFilter)
                                            2 -> onDelete(selectedFilter.id)
                                        }
                                    }
                                }
                                true
                            }
                            else -> false
                        }
                    }
            ) {
                Text(
                    text = "Quality Regex Filters",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Device-local filters. Matching streams are excluded.",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (filters.isEmpty()) {
                    Text(
                        text = "No filters configured yet.",
                        style = ArflixTypography.body,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                    ) {
                        itemsIndexed(filters) { index, filter ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Ink.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = filter.deviceName.ifBlank { "Unnamed Device" },
                                        style = ArflixTypography.body,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = filter.regexPattern,
                                        style = ArflixTypography.caption,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                CatalogActionChip(
                                    icon = if (filter.enabled) Icons.Default.Check else Icons.Default.VisibilityOff,
                                    isFocused = !isFooterFocused && selectedFilterIndex == index && selectedFilterAction == 0,
                                    onClick = { onToggle(filter.id) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                CatalogActionChip(
                                    icon = Icons.Default.Edit,
                                    isFocused = !isFooterFocused && selectedFilterIndex == index && selectedFilterAction == 1,
                                    onClick = { onEdit(filter) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                CatalogActionChip(
                                    icon = Icons.Default.Delete,
                                    isFocused = !isFooterFocused && selectedFilterIndex == index && selectedFilterAction == 2,
                                    isDestructive = true,
                                    onClick = { onDelete(filter.id) }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsChip(
                        label = "Close",
                        enabled = true,
                        onClick = onDismiss,
                        isFocused = isFooterFocused && selectedFooterAction == 0,
                        modifier = Modifier.weight(1f)
                    )
                    SettingsChip(
                        label = "Add Filter",
                        enabled = true,
                        onClick = onAdd,
                        isFocused = isFooterFocused && selectedFooterAction == 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isFocused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val chipFocusColor = resolveFocusBorderColor(fallback = Color.White)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    !enabled -> Ink.copy(alpha = 0.06f)
                    isFocused -> Color.White
                    else -> Ink.copy(alpha = 0.12f)
                }
            )
            .border(
                width = if (isFocused) 1.dp else 0.dp,
                color = if (isFocused) chipFocusColor else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = ArflixTypography.button,
            color = when {
                !enabled -> TextSecondary
                isFocused -> Color.Black
                else -> TextPrimary
            }
        )
    }
}

@Composable
private fun QualityFilterEditorModal(
    title: String,
    deviceName: String,
    regexPattern: String,
    onDeviceNameChange: (String) -> Unit,
    onRegexPatternChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    // Focus order: 0 device name, 1 regex, 2 cancel, 3 save
    var focusedIndex by remember { mutableIntStateOf(0) }
    val totalItems = 4
    val modalFocusRequester = remember { FocusRequester() }
    val deviceNameRequester = remember { FocusRequester() }
    val regexPatternRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { modalFocusRequester.requestFocus() }
    LaunchedEffect(focusedIndex) {
        when (focusedIndex) {
            0 -> deviceNameRequester.requestFocus()
            1 -> regexPatternRequester.requestFocus()
            else -> modalFocusRequester.requestFocus()
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(if (LocalDeviceType.current.isTouchDevice()) 0.92f else 1f)
                    .widthIn(max = 760.dp)
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(if (LocalDeviceType.current.isTouchDevice()) 20.dp else 24.dp)
                    .focusRequester(modalFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (focusedIndex > 0) focusedIndex--
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (focusedIndex < totalItems - 1) focusedIndex++
                                    true
                                }
                                Key.DirectionLeft -> {
                                    if (focusedIndex == 3) focusedIndex = 2
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (focusedIndex == 2) focusedIndex = 3
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    when (focusedIndex) {
                                        0 -> deviceNameRequester.requestFocus()
                                        1 -> regexPatternRequester.requestFocus()
                                        2 -> onDismiss()
                                        3 -> if (regexPattern.trim().isNotBlank()) onSave()
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
            ) {
                Text(
                    text = title,
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                androidx.compose.material3.TextField(
                    value = deviceName,
                    onValueChange = onDeviceNameChange,
                    singleLine = true,
                    label = { Text("Device / Preset Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(deviceNameRequester)
                        .onFocusChanged {
                            if (it.hasFocus) focusedIndex = 0
                        }
                )
                Spacer(modifier = Modifier.height(12.dp))
                androidx.compose.material3.TextField(
                    value = regexPattern,
                    onValueChange = onRegexPatternChange,
                    singleLine = false,
                    minLines = 3,
                    label = { Text("Regex Pattern") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(regexPatternRequester)
                        .onFocusChanged {
                            if (it.hasFocus) focusedIndex = 1
                        }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsChip(
                        label = "Cancel",
                        enabled = true,
                        onClick = onDismiss,
                        isFocused = focusedIndex == 2,
                        modifier = Modifier.weight(1f)
                    )
                    SettingsChip(
                        label = "Save",
                        enabled = regexPattern.trim().isNotBlank(),
                        onClick = onSave,
                        isFocused = focusedIndex == 3,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CloudEmailPasswordModal(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit
) {
    // Focus order: 0 email, 1 password, 2 cancel, 3 sign in, 4 create
    var focusedIndex by remember { mutableIntStateOf(0) }
    val emailRequester = remember { FocusRequester() }
    val passwordRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { emailRequester.requestFocus() }
    LaunchedEffect(focusedIndex) {
        when (focusedIndex) {
            0 -> emailRequester.requestFocus()
            1 -> passwordRequester.requestFocus()
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(if (LocalDeviceType.current.isTouchDevice()) 0.92f else 1f)
                    .widthIn(max = 600.dp)
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(if (LocalDeviceType.current.isTouchDevice()) 20.dp else 32.dp)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionUp -> {
                                    focusedIndex = when (focusedIndex) {
                                        1 -> 0
                                        2, 3, 4 -> 1
                                        else -> focusedIndex
                                    }
                                    true
                                }
                                Key.DirectionDown -> {
                                    focusedIndex = when (focusedIndex) {
                                        0 -> 1
                                        1 -> 2
                                        2 -> 3
                                        else -> focusedIndex
                                    }
                                    true
                                }
                                Key.DirectionLeft -> {
                                    focusedIndex = when (focusedIndex) {
                                        4 -> 3
                                        3 -> 2
                                        else -> focusedIndex
                                    }
                                    true
                                }
                                Key.DirectionRight -> {
                                    focusedIndex = when (focusedIndex) {
                                        2 -> 3
                                        3 -> 4
                                        else -> focusedIndex
                                    }
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    when (focusedIndex) {
                                        2 -> { onDismiss(); true }
                                        3 -> { onSignIn(); true }
                                        4 -> { onCreateAccount(); true }
                                        else -> false
                                    }
                                }
                                else -> false
                            }
                        } else false
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Xadarr Cloud Sign-in",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Email",
                        style = ArflixTypography.caption,
                        color = if (focusedIndex == 0) Pink else TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    androidx.compose.material3.TextField(
                        value = email,
                        onValueChange = onEmailChange,
                        singleLine = true,
                        textStyle = ArflixTypography.body.copy(color = TextPrimary),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Ink.copy(alpha = 0.1f),
                            unfocusedContainerColor = Ink.copy(alpha = 0.05f),
                            focusedIndicatorColor = Pink,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Pink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(emailRequester)
                            .border(
                                width = if (focusedIndex == 0) 2.dp else 1.dp,
                                color = if (focusedIndex == 0) Pink else Ink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Password",
                        style = ArflixTypography.caption,
                        color = if (focusedIndex == 1) Pink else TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    androidx.compose.material3.TextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        textStyle = ArflixTypography.body.copy(color = TextPrimary),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Ink.copy(alpha = 0.1f),
                            unfocusedContainerColor = Ink.copy(alpha = 0.05f),
                            focusedIndicatorColor = Pink,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Pink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(passwordRequester)
                            .border(
                                width = if (focusedIndex == 1) 2.dp else 1.dp,
                                color = if (focusedIndex == 1) Pink else Ink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val isCancelFocused = focusedIndex == 2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isCancelFocused) Ink.copy(alpha = 0.2f) else Ink.copy(alpha = 0.1f)
                            )
                            .clickable { onDismiss() }
                            .border(
                                width = if (isCancelFocused) 2.dp else 0.dp,
                                color = if (isCancelFocused) Pink else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancel",
                            style = ArflixTypography.button,
                            color = if (isCancelFocused) TextPrimary else TextSecondary
                        )
                    }

                    val isSignInFocused = focusedIndex == 3
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isSignInFocused) SuccessGreen else Pink.copy(alpha = 0.6f)
                            )
                            .clickable { onSignIn() }
                            .border(
                                width = if (isSignInFocused) 2.dp else 0.dp,
                                color = if (isSignInFocused) SuccessGreen.copy(alpha = 0.5f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign In",
                            style = ArflixTypography.button,
                            color = if (isSignInFocused) Color.White else Color.Black
                        )
                    }

                    val isCreateFocused = focusedIndex == 4
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isCreateFocused) SuccessGreen else Ink.copy(alpha = 0.08f)
                            )
                            .clickable { onCreateAccount() }
                            .border(
                                width = if (isCreateFocused) 2.dp else 0.dp,
                                color = if (isCreateFocused) SuccessGreen.copy(alpha = 0.5f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Create",
                            style = ArflixTypography.button,
                            color = Ink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (LocalDeviceType.current.isTouchDevice()) "Enter your email and password to sign in." else "Tip: Use TV keyboard. D-pad to navigate.",
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CloudPairModal(
    verificationUrl: String,
    userCode: String,
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onUseEmailPassword: () -> Unit,
) {
    val effectiveVerificationUrl = remember(verificationUrl, userCode) {
        verificationUrl.ifBlank {
            userCode.takeIf { it.isNotBlank() }?.let { code ->
                "https://auth.xadarr.local/?code=$code"
            }.orEmpty()
        }
    }
    // Focus order: 0 cancel, 1 email/password
    var focusedIndex by remember { mutableIntStateOf(1) }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        val isMobile = LocalDeviceType.current.isTouchDevice()
        ModalScrim(onDismiss = onDismiss) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val modalWidth = if (isMobile) maxWidth else (maxWidth * 0.62f).coerceIn(520.dp, 760.dp)
            val qrContainerSize = (modalWidth * 0.42f).coerceIn(190.dp, 260.dp)
            val qrBitmapSizePx = ((qrContainerSize.value * 3.2f).toInt()).coerceIn(512, 900)

            Column(
                modifier = Modifier
                    .then(
                        if (isMobile) Modifier.fillMaxWidth(0.92f).widthIn(max = 600.dp)
                        else Modifier.widthIn(max = modalWidth).fillMaxWidth(0.62f)
                    )
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(horizontal = if (isMobile) 20.dp else 24.dp, vertical = if (isMobile) 24.dp else 20.dp)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionLeft -> {
                                    focusedIndex = 0
                                    true
                                }
                                Key.DirectionRight -> {
                                    focusedIndex = 1
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    when (focusedIndex) {
                                        0 -> { onDismiss(); true }
                                        1 -> { onUseEmailPassword(); true }
                                        else -> false
                                    }
                                }
                                else -> false
                            }
                        } else false
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Xadarr Cloud Pairing",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                if (isMobile) {
                    // On mobile, skip QR (can't scan own screen) and prompt email/password
                    Text(
                        text = "Sign in with your email and password to link this device.",
                        style = ArflixTypography.body,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else {
                    Text(
                        text = "Scan this QR code to sign in and link this TV.",
                        style = ArflixTypography.body,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // QR code section - only shown on TV (phones can't scan their own screen)
                if (!isMobile && effectiveVerificationUrl.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(qrContainerSize)
                            .background(appBackgroundDark().copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                            .border(1.dp, Ink.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeImage(
                                data = effectiveVerificationUrl,
                                sizePx = qrBitmapSizePx,
                                modifier = Modifier.fillMaxSize(),
                                foreground = android.graphics.Color.BLACK,
                                background = android.graphics.Color.WHITE,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (userCode.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Code: $userCode",
                            style = ArflixTypography.body,
                            color = TextPrimary
                        )
                    }
                }

                if (isWorking) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LoadingIndicator(size = 20.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Waiting for approval...",
                            style = ArflixTypography.body,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isMobile) {
                    // On mobile, show "Use Email/Password" prominently as the primary action
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    color = SuccessGreen,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onUseEmailPassword() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Use Email & Password",
                                    style = ArflixTypography.button,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    color = Ink.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onDismiss() }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                style = ArflixTypography.button,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val isCancelFocused = focusedIndex == 0
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isCancelFocused) Ink.copy(alpha = 0.2f) else Ink.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = if (isCancelFocused) 2.dp else 0.dp,
                                    color = if (isCancelFocused) Pink else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onDismiss() }
                                .padding(vertical = 12.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LinkOff,
                                    contentDescription = null,
                                    tint = if (isCancelFocused) TextPrimary else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cancel",
                                    style = ArflixTypography.button,
                                    color = if (isCancelFocused) TextPrimary else TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        val isFallbackFocused = focusedIndex == 1
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isFallbackFocused) SuccessGreen else Pink.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = if (isFallbackFocused) 2.dp else 0.dp,
                                    color = if (isFallbackFocused) SuccessGreen.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onUseEmailPassword() }
                                .padding(vertical = 12.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Use Email/Password",
                                    style = ArflixTypography.button,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TraktActivationModal(
    verificationUrl: String,
    userCode: String,
    onDismiss: () -> Unit,
    title: String = "Connect Trakt.tv",
    instruction: String = "Go to $verificationUrl and enter this code",
    onOpenUrl: (() -> Unit)? = null
) {
    val focusRequester = remember { FocusRequester() }
    val isMobile = LocalDeviceType.current.isTouchDevice()
    val qrContainerSize = if (isMobile) 0.dp else 172.dp
    val qrBitmapSizePx = if (isMobile) 0 else 512
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(userCode) {
        focusRequester.requestFocus()
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .then(
                        if (isMobile) Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp)
                        else Modifier.width(560.dp)
                    )
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .border(1.dp, Ink.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(if (isMobile) 20.dp else 28.dp)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.Back, Key.Escape -> {
                                onDismiss()
                                true
                            }
                            Key.Enter, Key.DirectionCenter -> {
                                onDismiss()
                                true
                            }
                            else -> false
                        }
                    }
            ) {
                Text(
                    text = title,
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = instruction,
                    style = ArflixTypography.body,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (!isMobile && verificationUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(qrContainerSize)
                                .background(Color.White, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeImage(
                                data = verificationUrl,
                                sizePx = qrBitmapSizePx,
                                modifier = Modifier.fillMaxSize(),
                                foreground = android.graphics.Color.BLACK,
                                background = android.graphics.Color.WHITE
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userCode,
                            style = ArflixTypography.heroTitle.copy(fontSize = 42.sp),
                            color = Pink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Waiting for authorization",
                            style = ArflixTypography.caption,
                            color = TextSecondary.copy(alpha = 0.78f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                if (isMobile && onOpenUrl != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Pink, RoundedCornerShape(10.dp))
                            .clickable { onOpenUrl() }
                            .padding(vertical = 13.dp, horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Open auth page",
                            style = ArflixTypography.button,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .border(1.dp, Ink.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable { clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(userCode)) }
                            .padding(vertical = 12.dp, horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Copy code",
                            style = ArflixTypography.button,
                            color = Ink
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (isMobile && onOpenUrl != null) Ink.copy(alpha = 0.08f) else Pink,
                            RoundedCornerShape(10.dp)
                        )
                        .then(if (isMobile && onOpenUrl != null) Modifier.fillMaxWidth() else Modifier)
                        .clickable { onDismiss() }
                        .padding(vertical = 12.dp, horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        style = ArflixTypography.button,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MobileSettingsLayout(
    page: String,
    onNavigate: (String) -> Unit,
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    stremioAddons: List<com.arflix.tv.data.model.Addon>,
    onSwitchProfile: () -> Unit,
    openContentLanguagePicker: () -> Unit,
    openSubtitlePicker: () -> Unit,
    openSecondarySubtitlePicker: () -> Unit = {},
    openAudioLanguagePicker: () -> Unit,
    openDnsProviderPicker: () -> Unit,
    openUiModeWarningDialog: () -> Unit,
    openQualityFiltersModal: () -> Unit,
    onAddIptvClick: () -> Unit,
    onEditIptvClick: (Int) -> Unit,
    onAddCatalogClick: () -> Unit,
    onRenameCatalogClick: (CatalogConfig) -> Unit,
    onConnectHomeServerClick: () -> Unit,
    onConnectPlexHomeServerClick: () -> Unit,
    onAddCustomAddonClick: () -> Unit,
    openCustomUserAgentDialog: () -> Unit = {},
    onShowWebhookUrlDialog: (Int?) -> Unit = {},
    onShowBookmarkDialog: (Int?) -> Unit = {},
    onShowWatchlistApiPortDialog: () -> Unit = {},
    onShowDeviceNameDialog: () -> Unit = {},
    onShowWebhookCompletionDialog: () -> Unit = {},
    onShowSyncServerUrlDialog: () -> Unit = {},
    onShowEpiseerrUrlDialog: () -> Unit = {},
    onShowNeolinkUrlDialog: () -> Unit = {},
    onShowHaUrlDialog: () -> Unit = {},
    onShowHaTokenDialog: () -> Unit = {},
    onShowBlacklistPathDialog: () -> Unit = {},
    onShowTmdbApiKeyDialog: () -> Unit = {},
    onShowTraktClientIdDialog: () -> Unit = {},
    onShowTraktClientSecretDialog: () -> Unit = {},
) {
    BackHandler(enabled = page != "MAIN") {
        onNavigate("MAIN")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .settingsPage()
    ) {
        if (page == "MAIN") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings),
                    style = ArflixTypography.heroTitle.copy(fontSize = 28.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.isLoggedIn) {
                    Text(
                        text = stringResource(R.string.log_out),
                        style = ArflixTypography.button,
                        color = Pink,
                        modifier = Modifier.clickable { viewModel.logout() }.padding(8.dp)
                    )
                }
            }
            MobileSettingsMainPage(
                uiState = uiState,
                viewModel = viewModel,
                onNavigate = onNavigate,
                openContentLanguagePicker = openContentLanguagePicker,
                openSubtitlePicker = openSubtitlePicker,
                openSecondarySubtitlePicker = openSecondarySubtitlePicker,
                openAudioLanguagePicker = openAudioLanguagePicker,
                onSwitchProfile = onSwitchProfile,
                onShowSyncServerUrlDialog = onShowSyncServerUrlDialog,
                onShowEpiseerrUrlDialog = onShowEpiseerrUrlDialog,
                onShowTmdbApiKeyDialog = onShowTmdbApiKeyDialog,
                onShowTraktClientIdDialog = onShowTraktClientIdDialog,
                onShowTraktClientSecretDialog = onShowTraktClientSecretDialog,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = TextPrimary,
                    modifier = Modifier
                        .clickable { onNavigate("MAIN") }
                        .padding(end = 16.dp)
                        .size(28.dp)
                )
                Text(
                    text = page,
                    style = ArflixTypography.heroTitle.copy(fontSize = 24.sp),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            MobileSettingsSubPage(
                page = page,
                uiState = uiState,
                viewModel = viewModel,
                stremioAddons = stremioAddons,
                openDnsProviderPicker = openDnsProviderPicker,
                openUiModeWarningDialog = openUiModeWarningDialog,
                openQualityFiltersModal = openQualityFiltersModal,
                onAddIptvClick = onAddIptvClick,
                onEditIptvClick = onEditIptvClick,
                onAddCatalogClick = onAddCatalogClick,
                onRenameCatalogClick = onRenameCatalogClick,
                onConnectHomeServerClick = onConnectHomeServerClick,
                onConnectPlexHomeServerClick = onConnectPlexHomeServerClick,
                onAddCustomAddonClick = onAddCustomAddonClick,
                openCustomUserAgentDialog = openCustomUserAgentDialog,
                onShowWebhookUrlDialog = onShowWebhookUrlDialog,
                onShowBookmarkDialog = onShowBookmarkDialog,
                onShowWatchlistApiPortDialog = onShowWatchlistApiPortDialog,
                onShowDeviceNameDialog = onShowDeviceNameDialog,
                onShowWebhookCompletionDialog = onShowWebhookCompletionDialog,
                onShowNeolinkUrlDialog = onShowNeolinkUrlDialog,
                onShowHaUrlDialog = onShowHaUrlDialog,
                onShowHaTokenDialog = onShowHaTokenDialog,
                onShowBlacklistPathDialog = onShowBlacklistPathDialog,
            )
        }
    }
}

@Composable
private fun MobileSettingsMainPage(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigate: (String) -> Unit,
    openContentLanguagePicker: () -> Unit,
    openSubtitlePicker: () -> Unit,
    openSecondarySubtitlePicker: () -> Unit = {},
    openAudioLanguagePicker: () -> Unit,
    onSwitchProfile: () -> Unit,
    onShowSyncServerUrlDialog: () -> Unit = {},
    onShowEpiseerrUrlDialog: () -> Unit = {},
    onShowTmdbApiKeyDialog: () -> Unit = {},
    onShowTraktClientIdDialog: () -> Unit = {},
    onShowTraktClientSecretDialog: () -> Unit = {},
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        item {
            MobileSettingsCategory(title = "LANGUAGES") {
                MobileSettingsRow(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.content_language),
                    value = TMDB_LANGUAGES.firstOrNull { it.first == uiState.contentLanguage }?.second ?: uiState.contentLanguage,
                    isFocused = false,
                    onClick = openContentLanguagePicker
                )
                MobileSettingsRow(
                    icon = Icons.Default.Subtitles,
                    title = stringResource(R.string.default_subtitle),
                    value = uiState.defaultSubtitle,
                    isFocused = false,
                    onClick = openSubtitlePicker
                )
                MobileSettingsRow(
                    icon = Icons.Default.Subtitles,
                    title = stringResource(R.string.secondary_subtitle),
                    value = uiState.secondarySubtitle,
                    isFocused = false,
                    onClick = openSecondarySubtitlePicker
                )
                MobileSettingsRow(
                    icon = Icons.Default.Subtitles,
                    title = stringResource(R.string.filter_subtitles),
                    value = if (uiState.filterSubtitlesByLanguage) "On" else "Off",
                    isFocused = false,
                    onClick = { viewModel.setFilterSubtitlesByLanguage(!uiState.filterSubtitlesByLanguage) }
                )
                MobileSettingsRow(
                    icon = Icons.Default.VolumeUp,
                    title = stringResource(R.string.default_audio),
                    value = uiState.defaultAudioLanguage,
                    isFocused = false,
                    showDivider = false,
                    onClick = openAudioLanguagePicker
                )
            }
        }

        item {
            MobileSettingsCategory(title = "CATEGORIES") {
                val categories = listOf(
                    "Playback & Controls" to Icons.Default.PlayArrow,
                    "Audio & Subtitles" to Icons.Default.Speaker,
                    "Appearance" to Icons.Default.Palette,
                    "Plugins & Extensions" to Icons.Default.Extension,
                    "Catalogs" to Icons.Default.Widgets,
                    "IPTV" to Icons.Default.LiveTv,
                    "Home Server" to Icons.Default.Cloud,
                    "Bookmarks" to Icons.Default.Bookmark,
                    "Network" to Icons.Default.Settings
                )
                categories.forEachIndexed { index, (name, icon) ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(name) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = name, style = ArflixTypography.body, color = TextPrimary, modifier = Modifier.weight(1f))
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        if (index < categories.lastIndex) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp).background(Ink.copy(alpha = 0.05f)))
                        }
                    }
                }
            }
        }

        item {
            MobileSettingsCategory(title = "USER INFO & ACCOUNT") {
                MobileSettingsRow(
                    icon = Icons.Default.SwitchAccount,
                    title = stringResource(R.string.switch_profile),
                    value = "",
                    isFocused = false,
                    onClick = onSwitchProfile
                )
                MobileSettingsRow(
                    icon = Icons.Default.Sync,
                    title = stringResource(R.string.force_cloud_sync),
                    subtitle = "Push/pull latest with sync server",
                    value = if (uiState.isForceCloudSyncing) "…" else "SYNC",
                    isFocused = false,
                    onClick = { viewModel.forceCloudSyncNow() }
                )
                MobileSettingsRow(
                    icon = Icons.Default.Cloud,
                    title = "Sync Server",
                    subtitle = "Xadarr setup server for settings sync",
                    value = if (uiState.syncServerUrl.isBlank()) "Not set" else "Set",
                    isFocused = false,
                    onClick = onShowSyncServerUrlDialog
                )
                MobileSettingsRow(
                    icon = Icons.Default.Cloud,
                    title = "Episeerr URL",
                    subtitle = "Direct URL to your Episeerr instance",
                    value = if (uiState.episeerrUrl.isBlank()) "Not set" else "Set",
                    isFocused = false,
                    onClick = onShowEpiseerrUrlDialog
                )
                MobileSettingsRow(
                    icon = Icons.Default.VpnKey,
                    title = "TMDB API Key",
                    subtitle = "Can also be set via the xadarr-server web UI",
                    value = if (uiState.tmdbApiKey.isBlank()) "Not set" else "Set",
                    isFocused = false,
                    onClick = onShowTmdbApiKeyDialog
                )
                MobileSettingsRow(
                    icon = Icons.Default.SystemUpdate,
                    title = stringResource(R.string.app_version),
                    subtitle = "V${BuildConfig.VERSION_NAME}",
                    value = if (uiState.updateStatus is com.arflix.tv.updater.UpdateStatus.UpdateAvailable) "Update Available" else "Check Updates",
                    isFocused = false,
                    showDivider = false,
                    onClick = { viewModel.checkForAppUpdates(force = true, showNoUpdateFeedback = true) }
                )
            }
        }
    }
}

@Composable
private fun MobileSettingsSubPage(
    page: String,
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    stremioAddons: List<com.arflix.tv.data.model.Addon>,
    openDnsProviderPicker: () -> Unit,
    openUiModeWarningDialog: () -> Unit,
    openQualityFiltersModal: () -> Unit,
    onAddIptvClick: () -> Unit,
    onEditIptvClick: (Int) -> Unit,
    onAddCatalogClick: () -> Unit,
    onRenameCatalogClick: (CatalogConfig) -> Unit,
    onConnectHomeServerClick: () -> Unit,
    onConnectPlexHomeServerClick: () -> Unit,
    onAddCustomAddonClick: () -> Unit,
    openCustomUserAgentDialog: () -> Unit = {},
    onShowWebhookUrlDialog: (Int?) -> Unit = {},
    onShowBookmarkDialog: (Int?) -> Unit = {},
    onShowWatchlistApiPortDialog: () -> Unit = {},
    onShowDeviceNameDialog: () -> Unit = {},
    onShowWebhookCompletionDialog: () -> Unit = {},
    onShowNeolinkUrlDialog: () -> Unit = {},
    onShowHaUrlDialog: () -> Unit = {},
    onShowHaTokenDialog: () -> Unit = {},
    onShowBlacklistPathDialog: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        when (page) {
            "Playback & Controls" -> {
                MobileSettingsCategory(title = "PLAYBACK") {
                    MobileSettingsRow(
                        icon = Icons.Default.PlayArrow,
                        title = stringResource(R.string.auto_play_next_title),
                        value = if (uiState.autoPlayNext) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setAutoPlayNext(!uiState.autoPlayNext) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.PlayArrow,
                        title = stringResource(R.string.autoplay),
                        value = if (uiState.autoPlaySingleSource) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setAutoPlaySingleSource(!uiState.autoPlaySingleSource) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.HighQuality,
                        title = stringResource(R.string.auto_play_min_quality),
                        value = uiState.autoPlayMinQuality,
                        isFocused = false,
                        onClick = { viewModel.cycleAutoPlayMinQuality() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Movie,
                        title = stringResource(R.string.trailer_auto_play),
                        value = if (uiState.trailerAutoPlay) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setTrailerAutoPlay(!uiState.trailerAutoPlay) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.VolumeUp,
                        title = stringResource(R.string.trailer_sound),
                        value = if (uiState.trailerSoundEnabled) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setTrailerSoundEnabled(!uiState.trailerSoundEnabled) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Schedule,
                        title = stringResource(R.string.trailer_delay),
                        value = "${uiState.trailerDelaySeconds}s",
                        isFocused = false,
                        onClick = { viewModel.cycleTrailerDelay() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.frame_rate),
                        value = uiState.frameRateMatchingMode,
                        isFocused = false,
                        onClick = { viewModel.cycleFrameRateMatchingMode() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.HighQuality,
                        title = stringResource(R.string.quality_filters),
                        value = uiState.qualityFilterPresetLabel,
                        isFocused = false,
                        showDivider = false,
                        onClick = openQualityFiltersModal
                    )
                }
                MobileSettingsCategory(title = "EXTERNAL PLAYBACK") {
                    MobileSettingsRow(
                        icon = Icons.Default.PlayArrow,
                        title = "Play Movies/Shows via Plex",
                        value = if (uiState.playVodViaPlex) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setPlayVodViaPlex(!uiState.playVodViaPlex) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.LiveTv,
                        title = "Play Live TV via TiviMate",
                        value = if (uiState.playLivetvViaTivimate) "On" else "Off",
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.setPlayLivetvViaTivimate(!uiState.playLivetvViaTivimate) }
                    )
                }
                MobileSettingsCategory(title = "CONTROLS") {
                    MobileSettingsRow(
                        icon = Icons.Default.Person,
                        title = stringResource(R.string.skip_profile),
                        value = if (uiState.skipProfileSelection) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setSkipProfileSelection(!uiState.skipProfileSelection) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Language,
                        title = stringResource(R.string.dns_provider),
                        value = uiState.dnsProvider,
                        isFocused = false,
                        onClick = openDnsProviderPicker
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Language,
                        title = stringResource(R.string.custom_user_agent),
                        value = formatUserAgentPreview(uiState.customUserAgent, 20),
                        isFocused = false,
                        showDivider = false,
                        onClick = openCustomUserAgentDialog
                    )
                }
            }
            "Audio & Subtitles" -> {
                MobileSettingsCategory(title = "SUBTITLES") {
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.subtitle_size),
                        value = uiState.subtitleSize,
                        isFocused = false,
                        onClick = { viewModel.cycleSubtitleSize() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.subtitle_color),
                        value = uiState.subtitleColor,
                        isFocused = false,
                        onClick = { viewModel.cycleSubtitleColor() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.subtitle_offset),
                        value = uiState.subtitleOffset,
                        isFocused = false,
                        onClick = { viewModel.cycleSubtitleOffset() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.subtitle_style),
                        value = uiState.subtitleStyle,
                        isFocused = false,
                        onClick = { viewModel.cycleSubtitleStyle() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.subtitle_stylized),
                        subtitle = stringResource(R.string.subtitle_stylized_desc),
                        value = if (uiState.subtitleStylized) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.toggleSubtitleStylized() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Subtitles,
                        title = stringResource(R.string.filter_subtitles),
                        subtitle = stringResource(R.string.filter_subtitles_desc),
                        value = if (uiState.filterSubtitlesByLanguage) "On" else "Off",
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.setFilterSubtitlesByLanguage(!uiState.filterSubtitlesByLanguage) }
                    )
                }
                MobileSettingsCategory(title = "AUDIO") {
                    MobileSettingsRow(
                        icon = Icons.Default.VolumeUp,
                        title = stringResource(R.string.volume_boost),
                        value = if (uiState.volumeBoostDb > 0) "+${uiState.volumeBoostDb} dB" else "Off",
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.cycleVolumeBoost() }
                    )
                }
            }
            "Appearance" -> {
                MobileSettingsCategory(title = "APPEARANCE") {
                    MobileSettingsRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.ui_mode),
                        value = uiState.deviceModeOverride.replaceFirstChar { it.uppercase() },
                        isFocused = false,
                        onClick = openUiModeWarningDialog
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Widgets,
                        title = stringResource(R.string.card_layout),
                        value = uiState.cardLayoutMode,
                        isFocused = false,
                        onClick = { viewModel.toggleCardLayoutMode() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.oled_black_background),
                        subtitle = stringResource(R.string.oled_black_background_desc),
                        value = if (uiState.oledBlackBackground) "On" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setOledBlackBackground(!uiState.oledBlackBackground) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Schedule,
                        title = stringResource(R.string.clock_format),
                        value = uiState.clockFormat,
                        isFocused = false,
                        onClick = { viewModel.cycleClockFormat() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Movie,
                        title = stringResource(R.string.show_budget),
                        value = if (uiState.showBudget) "On" else "Off",
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.setShowBudget(!uiState.showBudget) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.VisibilityOff,
                        title = stringResource(R.string.spoiler_blur),
                        value = if (uiState.spoilerBlurEnabled) "On" else "Off",
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.setSpoilerBlurEnabled(!uiState.spoilerBlurEnabled) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.focus_border_color),
                        value = uiState.focusBorderColor,
                        isFocused = false,
                        onClick = { viewModel.cycleFocusBorderColor() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.app_theme),
                        value = uiState.selectedTheme,
                        isFocused = false,
                        onClick = { viewModel.cycleTheme() }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Schedule,
                        title = "Day / Night",
                        value = com.arflix.tv.ui.glass.GlassMode.label(uiState.glassMode),
                        isFocused = false,
                        showDivider = false,
                        onClick = { viewModel.cycleGlassMode() }
                    )
                }
            }
            "Plugins & Extensions" -> {
                StremioAddonsSettings(
                    addons = stremioAddons,
                    focusedIndex = -1,
                    focusedActionIndex = 0,
                    onToggleAddon = { viewModel.toggleAddon(it) },
                    onDeleteAddon = { viewModel.removeAddon(it) },
                    onAddCustomAddon = onAddCustomAddonClick,
                    webhookEnabled = uiState.webhookEnabled,
                    webhookUrls = uiState.webhookUrls,
                    webhookIntervalSeconds = uiState.webhookIntervalSeconds,
                    webhookCompletionPercent = uiState.webhookCompletionPercent,
                    onToggleWebhook = { viewModel.setWebhookEnabled(!uiState.webhookEnabled) },
                    onWebhookUrlClick = onShowWebhookUrlDialog,
                    onCycleInterval = { viewModel.cycleWebhookInterval() },
                    onCompletionPercentClick = onShowWebhookCompletionDialog,
                    neolinkUrl = uiState.neolinkUrl,
                    onNeolinkUrlClick = onShowNeolinkUrlDialog,
                    haUrl = uiState.haUrl,
                    onHaUrlClick = onShowHaUrlDialog,
                    haToken = uiState.haToken,
                    onHaTokenClick = onShowHaTokenDialog,
                    groupBlacklistEnabled = uiState.groupBlacklistEnabled,
                    blacklistPath = uiState.blacklistPath,
                    onBlacklistPathClick = onShowBlacklistPathDialog,
                )
            }
            "Bookmarks" -> {
                LaunchedEffect(Unit) { viewModel.loadEpiseerrQuickLinks() }
                MobileSettingsCategory(title = "BOOKMARKS") {
                    Text(
                        text = "Web shortcuts for services with no Android app of their own — " +
                            "Sonarr, Radarr, Prowlarr, Dispatcharr, etc. Shown in the Apps tab, " +
                            "open in an in-app browser.",
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                    )
                    uiState.bookmarks.forEachIndexed { index, bookmark ->
                        MobileBookmarkRow(
                            bookmark = bookmark,
                            canMoveUp = index > 0,
                            canMoveDown = index < uiState.bookmarks.lastIndex,
                            onClick = { onShowBookmarkDialog(index) },
                            onMoveUp = { viewModel.moveBookmark(index, -1) },
                            onMoveDown = { viewModel.moveBookmark(index, 1) },
                        )
                    }
                    MobileSettingsRow(
                        icon = Icons.Default.Add,
                        title = "Add Bookmark",
                        value = "",
                        isFocused = false,
                        showDivider = false,
                        onClick = { onShowBookmarkDialog(-1) }
                    )
                }
                val manualNames = uiState.bookmarks.mapTo(mutableSetOf()) { it.name.lowercase() }
                val episeerrOnly = uiState.episeerrQuickLinks.filterNot { it.name.lowercase() in manualNames }
                if (episeerrOnly.isNotEmpty()) {
                    MobileSettingsCategory(title = "FROM EPISEERR") {
                        Text(
                            text = "Pulled from Episeerr's own Quick Links. Managed there — " +
                                "hide the ones you don't want showing in Xadarr's Apps tab.",
                            style = ArflixTypography.caption,
                            color = TextSecondary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                        )
                        episeerrOnly.forEachIndexed { index, link ->
                            val isHidden = link.name.trim().lowercase() in uiState.hiddenQuickLinkNames
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleQuickLinkHidden(link.name) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = null,
                                        tint = if (isHidden) TextSecondary.copy(alpha = 0.4f) else TextSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = link.name,
                                            style = ArflixTypography.body,
                                            color = if (isHidden) TextSecondary else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = link.url,
                                            style = ArflixTypography.caption,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (isHidden) "Hidden — tap to show" else "Visible — tap to hide",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (index < episeerrOnly.lastIndex) {
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp).background(Ink.copy(alpha = 0.05f)))
                            }
                        }
                    }
                }
            }
            "Catalogs" -> {
                CatalogsSettings(
                    catalogs = uiState.catalogs,
                    focusedIndex = -1,
                    focusedActionIndex = 0,
                    onAddCatalog = onAddCatalogClick,
                    onRenameCatalog = onRenameCatalogClick,
                    onMoveCatalogUp = { viewModel.moveCatalogUp(it.id) },
                    onMoveCatalogDown = { viewModel.moveCatalogDown(it.id) },
                    onDeleteCatalog = { viewModel.removeCatalog(it.id) },
                    onToggleVisibility = { viewModel.toggleCatalogVisibility(it.id) },
                    onSetPlacement = { catalog, placement -> viewModel.setCatalogPlacement(catalog.id, placement) },
                    watchlistPlacement = uiState.watchlistPlacement,
                    onSetWatchlistPlacement = { placement -> viewModel.setWatchlistPlacement(placement) },
                    watchlistSortOrder = uiState.watchlistSortOrder,
                    onMoveWatchlistUp = { viewModel.moveWatchlistUp() },
                    onMoveWatchlistDown = { viewModel.moveWatchlistDown() },
                    cwPlacement = uiState.cwPlacement,
                    onSetCwPlacement = { placement -> viewModel.setCwPlacement(placement) },
                    cwSortOrder = uiState.cwSortOrder,
                    onMoveCwUp = { viewModel.moveCwUp() },
                    onMoveCwDown = { viewModel.moveCwDown() },
                    isCwHidden = uiState.isCwHidden,
                    onSetCwHidden = { viewModel.setCwHidden(it) },
                    isWatchlistHidden = uiState.isWatchlistHidden,
                    onSetWatchlistHidden = { viewModel.setWatchlistHidden(it) },
                )
            }
            "IPTV" -> {
                var showChannelGroups by remember { mutableStateOf(false) }
                if (showChannelGroups) {
                    ChannelGroupsDialog(viewModel = viewModel, onDismiss = { showChannelGroups = false })
                }
                var showChannels by remember { mutableStateOf(false) }
                if (showChannels) {
                    ChannelsDialog(viewModel = viewModel, onDismiss = { showChannels = false })
                }
                IptvSettings(
                    onChannelGroups = { showChannelGroups = true },
                    onChannels = { showChannels = true },
                    playlists = uiState.iptvPlaylists,
                    channelCount = uiState.iptvChannelCount,
                    isLoading = uiState.isIptvLoading,
                    error = uiState.iptvError,
                    statusMessage = uiState.iptvStatusMessage,
                    statusType = uiState.iptvStatusType,
                    progressText = uiState.iptvProgressText,
                    progressPercent = uiState.iptvProgressPercent,
                    focusedIndex = -1,
                    focusedActionIndex = 0,
                    onConfigure = onAddIptvClick,
                    onEditPlaylist = onEditIptvClick,
                    onTogglePlaylist = { idx ->
                        val updated = uiState.iptvPlaylists.toMutableList()
                        val item = updated.getOrNull(idx) ?: return@IptvSettings
                        updated[idx] = item.copy(enabled = !item.enabled)
                        viewModel.saveIptvPlaylists(updated)
                    },
                    onMovePlaylistUp = { idx ->
                        if (idx <= 0) return@IptvSettings
                        val updated = uiState.iptvPlaylists.toMutableList()
                        val item = updated.removeAt(idx)
                        updated.add(idx - 1, item)
                        viewModel.saveIptvPlaylists(updated)
                    },
                    onMovePlaylistDown = { idx ->
                        val updated = uiState.iptvPlaylists.toMutableList()
                        if (idx !in 0 until updated.lastIndex) return@IptvSettings
                        val item = updated.removeAt(idx)
                        updated.add(idx + 1, item)
                        viewModel.saveIptvPlaylists(updated)
                    },
                    onDeletePlaylist = { idx ->
                        val updated = uiState.iptvPlaylists.toMutableList()
                        if (idx in updated.indices) {
                            updated.removeAt(idx)
                            viewModel.saveIptvPlaylists(updated)
                        }
                    },
                    onRefresh = { viewModel.refreshIptv() },
                    onDelete = { viewModel.clearIptvConfig() }
                )
            }
            "Home Server" -> {
                HomeServerSettings(
                    connections = uiState.homeServerConnections,
                    isWorking = uiState.isHomeServerConnecting,
                    isPlexWorking = uiState.isPlexHomeServerPolling || uiState.plexHomeServerAuth != null,
                    error = uiState.homeServerError,
                    focusedIndex = -1,
                    onConnect = onConnectHomeServerClick,
                    onConnectPlex = onConnectPlexHomeServerClick,
                    onEditConnection = { connection ->
                        onConnectHomeServerClick()
                    },
                    onTest = { viewModel.testHomeServerConnection() },
                    onDisconnect = { viewModel.disconnectHomeServer() }
                )
            }
            "Network" -> {
                val lanSubtitle = when {
                    !uiState.watchlistApiEnabled -> "Off — this device won't sync with others on the network"
                    uiState.lanSyncPeerCount > 0 && uiState.lanSyncLastSyncedAt > 0L ->
                        "${uiState.lanSyncPeerCount} peer${if (uiState.lanSyncPeerCount == 1) "" else "s"} · synced ${lanSyncRelativeTime(uiState.lanSyncLastSyncedAt)}"
                    uiState.lanSyncPeerCount > 0 -> "${uiState.lanSyncPeerCount} peer${if (uiState.lanSyncPeerCount == 1) "" else "s"} found · not yet synced"
                    else -> "Searching for peers on the network…"
                }
                MobileSettingsCategory(title = "LAN SYNC & REMOTE CONTROL") {
                    MobileSettingsRow(
                        icon = Icons.Default.Cloud,
                        title = "LAN Sync & Remote Control",
                        subtitle = lanSubtitle,
                        value = if (uiState.watchlistApiEnabled) "On :${uiState.watchlistApiPort}" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setWatchlistApiEnabled(!uiState.watchlistApiEnabled) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.CloudSync,
                        title = "LAN Sync Master",
                        subtitle = "This device always wins. Without a master, last change wins.",
                        value = if (uiState.lanSyncMaster) "Master" else "Off",
                        isFocused = false,
                        onClick = { viewModel.setLanSyncMaster(!uiState.lanSyncMaster) }
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.Settings,
                        title = "Local Server Port",
                        subtitle = "Port for the local API server — used by xadarr-server and LAN sync peers",
                        value = uiState.watchlistApiPort.toString(),
                        isFocused = false,
                        onClick = onShowWatchlistApiPortDialog
                    )
                    MobileSettingsRow(
                        icon = Icons.Default.PermDeviceInformation,
                        title = "Device Name",
                        subtitle = "Shown to other Xadarr devices picking a Remote Mode target",
                        value = uiState.deviceName,
                        isFocused = false,
                        showDivider = false,
                        onClick = onShowDeviceNameDialog
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileSettingsCategory(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BackgroundElevated)
        ) {
            content()
        }
    }
}

@Composable
private fun MobileSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    value: String,
    isFocused: Boolean = false,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    // Dimmed theme accent instead of plain gray — Joe, 2026-09-14: "the themes
                    // [should] actually change the look" beyond just the focus border. tertiary
                    // is already palette.accent at 70% alpha (see Theme.kt), so this stays subtle
                    // rather than as loud as an actively-focused element.
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        style = ArflixTypography.body,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = ArflixTypography.caption,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (value.isNotEmpty()) {
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = value,
                    style = ArflixTypography.caption.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (showDivider) {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp).background(Ink.copy(alpha = 0.05f)))
        }
    }
}

// Same layout as MobileSettingsRow plus a pair of up/down reorder buttons — not folded into
// that shared component since every other caller has no need for per-row reordering.
@Composable
private fun MobileBookmarkRow(
    bookmark: com.arflix.tv.data.repository.Bookmark,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bookmark.name,
                        style = ArflixTypography.body,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = bookmark.url,
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Move up",
                        tint = if (canMoveUp) TextSecondary else TextSecondary.copy(alpha = 0.25f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                androidx.compose.material3.IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Move down",
                        tint = if (canMoveDown) TextSecondary else TextSecondary.copy(alpha = 0.25f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp).background(Ink.copy(alpha = 0.05f)))
    }
}

// SIDEBAR (the old persistent top nav bar zone) is gone — replaced by NavRail,
// opened via LEFT at SECTION (this screen's leftmost column) instead of a
// dedicated zone. See navRailPreviewKey() in the key handler below.
private enum class Zone {
    SECTION, CONTENT
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun UnknownSourcesModal(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var focusedIndex by remember { mutableIntStateOf(1) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .then(
                        if (LocalDeviceType.current.isTouchDevice()) Modifier.fillMaxWidth(0.92f).widthIn(max = 600.dp)
                        else Modifier.width(620.dp)
                    )
                    .background(BackgroundElevated, RoundedCornerShape(18.dp))
                    .padding(if (LocalDeviceType.current.isTouchDevice()) 20.dp else 28.dp)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.Back, Key.Escape -> { onDismiss(); true }
                            Key.DirectionLeft -> { focusedIndex = 0; true }
                            Key.DirectionRight -> { focusedIndex = 1; true }
                            Key.Enter, Key.DirectionCenter -> {
                                if (focusedIndex == 0) onDismiss() else onOpenSettings()
                                true
                            }
                            else -> false
                        }
                    }
            ) {
                Text("Allow Unknown Sources", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Allow installs from unknown sources for Xadarr so the downloaded update APK can be installed.",
                    style = ArflixTypography.body,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    UpdateActionButton("Close", focusedIndex == 0, onDismiss)
                    UpdateActionButton("Open Settings", focusedIndex == 1, onOpenSettings, highlighted = true)
                }
            }
        }
    }
}

@Composable
private fun UpdateActionButton(
    label: String,
    isFocused: Boolean,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    enabled: Boolean = true
) {
    val background = when {
        !enabled -> Ink.copy(alpha = 0.06f)
        highlighted && isFocused -> Pink
        isFocused -> Ink.copy(alpha = 0.16f)
        highlighted -> Pink.copy(alpha = 0.18f)
        else -> Ink.copy(alpha = 0.08f)
    }
    val textColor = when {
        !enabled -> TextSecondary.copy(alpha = 0.6f)
        highlighted && isFocused -> OnInk
        highlighted -> Ink
        isFocused -> TextPrimary
        else -> TextSecondary
    }
    val borderColor = when {
        !enabled -> Ink.copy(alpha = 0.1f)
        highlighted && isFocused -> Pink.copy(alpha = 0.95f)
        highlighted -> Pink.copy(alpha = 0.4f)
        isFocused -> Ink.copy(alpha = 0.75f)
        else -> Ink.copy(alpha = 0.12f)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(background, RoundedCornerShape(10.dp))
            .border(
                width = if (isFocused || highlighted) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = ArflixTypography.button,
            color = textColor
        )
    }
}

private fun tvSettingsSidebarGroup(section: String): String {
    return when (section) {
        "android_settings" -> "Device"
        "accounts", "profiles" -> "Profile"
        "playback", "language", "subtitles" -> "Playback"
        "iptv", "stremio", "catalogs", "home_server" -> "Sources"
        else -> "System"
    }
}

@Composable
private fun SettingsSectionGroupLabel(label: String) {
    Text(
        text = label.uppercase(),
        style = ArflixTypography.caption.copy(fontSize = 10.sp),
        color = TextSecondary.copy(alpha = 0.46f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 9.dp, top = 8.dp)
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsSectionItem(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    isFocused: Boolean,
    onClick: () -> Unit = {}
) {
    val accentColor = resolveFocusBorderColor(fallback = Pink)
    val bgColor = when {
        isFocused -> accentColor.copy(alpha = 0.10f)
        isSelected -> Ink.copy(alpha = 0.07f)
        else -> Color.Transparent
    }
    val textColor = when {
        isFocused -> glassOr(ThemeTextPrimary) { focusInk }
        isSelected -> TextPrimary
        else -> TextSecondary
    }
    
    // Glass: the white pill on focus, a soft chip for the open section.
    val glass = LocalGlass.current
    GlassFocusInk(isFocused) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .then(
                    if (glass != null) Modifier.glassFocusPill(glass, isFocused, RoundedCornerShape(12.dp), rest = if (isSelected) glass.chip else Color.Transparent)
                    else Modifier
                        .background(bgColor, RoundedCornerShape(12.dp))
                        .border(
                            width = if (isFocused) 1.dp else 0.dp,
                            color = if (isFocused) accentColor else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                )
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        if (isSelected || isFocused) accentColor.copy(alpha = 0.14f) else Ink.copy(alpha = 0.05f),
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isFocused || isSelected) accentColor else textColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = ArflixTypography.body.copy(fontSize = 16.sp),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(20.dp)
                        .background(accentColor, RoundedCornerShape(99.dp))
                )
            }
        }
    }
}

@Composable
private fun TvSettingsSectionHeader(
    section: String,
    uiState: SettingsUiState,
    addonCount: Int
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tvSettingsSectionTitle(section),
                    style = ArflixTypography.sectionTitle.copy(fontSize = 24.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tvSettingsSectionDescription(section),
                    style = ArflixTypography.caption.copy(fontSize = 13.sp),
                    color = TextSecondary.copy(alpha = 0.74f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tvSettingsSectionPills(section, uiState, addonCount).take(2).forEach { pill ->
                    TvSettingsStatusPill(label = pill)
                }
            }
        }
    }
}

@Composable
private fun TvSettingsStatusPill(label: String) {
    Row(
        modifier = Modifier
            .height(26.dp)
            .background(Ink.copy(alpha = 0.065f), RoundedCornerShape(999.dp))
            .border(1.dp, Ink.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(resolveFocusBorderColor(fallback = Pink), RoundedCornerShape(99.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = ArflixTypography.caption.copy(fontSize = 11.sp),
            color = TextSecondary.copy(alpha = 0.86f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TvSettingsInsightPanel(
    section: String,
    focusedIndex: Int,
    uiState: SettingsUiState,
    addonCount: Int,
    modifier: Modifier = Modifier
) {
    val help = tvSettingsFocusedHelp(section, focusedIndex)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(glassOr(Color(0xFF050505)) { glassStrong })
            .border(1.dp, Ink.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .padding(22.dp)
    ) {
        Text(
            text = "Overview",
            style = ArflixTypography.sectionTitle.copy(fontSize = 22.sp),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = tvSettingsSectionDescription(section),
            style = ArflixTypography.caption,
            color = TextSecondary.copy(alpha = 0.7f),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Ink.copy(alpha = 0.055f), RoundedCornerShape(16.dp))
                .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = if (focusedIndex >= 0) "Focused setting" else "Section",
                    style = ArflixTypography.caption,
                    color = resolveFocusBorderColor(fallback = Pink),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = help.title,
                    style = ArflixTypography.cardTitle,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = help.description,
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.76f),
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Status",
            style = ArflixTypography.caption.copy(fontSize = 11.sp),
            color = TextSecondary.copy(alpha = 0.54f),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(10.dp))
        tvSettingsPanelFacts(section, uiState, addonCount).forEach { fact ->
            TvSettingsFactRow(fact.first, fact.second)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TvSettingsFactRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = ArflixTypography.caption,
            color = TextSecondary.copy(alpha = 0.62f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = ArflixTypography.caption,
            color = TextPrimary.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 132.dp)
        )
    }
}

private data class TvSettingsHelp(
    val title: String,
    val description: String
)

@Composable
private fun tvSettingsSectionTitle(section: String): String {
    return when (section) {
        "android_settings" -> "Android Settings"
        "language" -> stringResource(R.string.language_and_audio)
        "subtitles" -> stringResource(R.string.subtitles)

        "playback" -> stringResource(R.string.playback)
        "appearance" -> stringResource(R.string.interface_label)
        "profiles" -> stringResource(R.string.profiles)
        "network" -> stringResource(R.string.network)
        "iptv" -> "Live TV"
        "home_server" -> "Home Server"
        "catalogs" -> "Discover rows"
        "stremio" -> stringResource(R.string.addons)
        "accounts" -> stringResource(R.string.accounts)
        else -> section.replaceFirstChar { it.uppercase() }
    }
}

private fun tvSettingsSectionDescription(section: String): String {
    return when (section) {
        "android_settings" -> "Open the Android TV system settings panel."
        "language" -> "App text and preferred audio track."
        "subtitles" -> "Subtitle language defaults, display style and filtering."

        "playback" -> "Autoplay, trailers, source quality, frame-rate matching and audio boost."
        "appearance" -> "Layout, OLED mode, focus styling, hero metadata and navigation bar customization."
        "profiles" -> "Profile startup behavior for this device."
        "network" -> "DNS and loading diagnostic preferences."
        "iptv" -> "Live TV playlists, EPG refresh, channel loading and playlist management."
        "home_server" -> "Connect personal media servers and use their libraries as sources."
        "catalogs" -> "Rows on the Discover screen: show/hide, order, rename, and add Trakt or MDBList lists. Apps opens Manage Apps."
        "stremio" -> "Manage third-party addon sources."
        "accounts" -> "Cloud sync, app updates and account controls."
        else -> "Configure Xadarr for this profile."
    }
}

private fun tvSettingsSectionPills(
    section: String,
    uiState: SettingsUiState,
    addonCount: Int
): List<String> {
    return when (section) {
        "language" -> listOf(
            "App ${uiState.contentLanguage.uppercase()}",
            "Audio ${uiState.defaultAudioLanguage}"
        )
        "subtitles" -> listOf(
            "Default ${uiState.defaultSubtitle}",
            "Size ${uiState.subtitleSize}"
        )

        "playback" -> listOf(
            "Autoplay ${if (uiState.autoPlaySingleSource) "on" else "off"}",
            "Trailers ${if (uiState.trailerAutoPlay) "on" else "off"}",
            "Min ${uiState.autoPlayMinQuality}",
        )
        "appearance" -> listOf(
            "OLED ${if (uiState.oledBlackBackground) "on" else "off"}"
        )
        "profiles" -> listOf(if (uiState.skipProfileSelection) "Skip on" else "Picker on")
        "network" -> listOf("DNS ${uiState.dnsProvider}", if (uiState.showLoadingStats) "Stats on" else "Stats off", if (uiState.watchlistApiEnabled) "LAN Sync on" else "LAN Sync off")
        "iptv" -> listOf(
            "${uiState.iptvPlaylists.size}/3 playlists",
            "${formatCompactCount(uiState.iptvChannelCount)} channels",
            if (uiState.isIptvLoading) "Refreshing" else "Ready"
        )
        "home_server" -> listOf(
            "${uiState.homeServerConnections.size} connected",
            if (uiState.isHomeServerConnecting || uiState.isPlexHomeServerPolling) "Working" else "Idle"
        )
        "catalogs" -> listOf("${uiState.catalogs.size} catalogs", "Cloud synced")
        "stremio" -> listOf(
            "$addonCount installed",
            if (uiState.webhookEnabled) "Webhook on" else "Webhook off"
        )
        "accounts" -> listOf(
            if (uiState.driveAccountName != null) "Drive connected" else "Drive off"
        )
        else -> emptyList()
    }
}

private fun tvSettingsPanelFacts(
    section: String,
    uiState: SettingsUiState,
    addonCount: Int
): List<Pair<String, String>> {
    return when (section) {
        "language" -> listOf(
            "App language" to uiState.contentLanguage.uppercase(),
            "Audio" to uiState.defaultAudioLanguage
        )
        "subtitles" -> listOf(
            "Default" to uiState.defaultSubtitle,
            "Secondary" to uiState.secondarySubtitle,
            "Style" to uiState.subtitleStyle
        )

        "playback" -> listOf(
            "Autoplay" to if (uiState.autoPlaySingleSource) "On" else "Off",
            "Trailers" to if (uiState.trailerAutoPlay) "On" else "Off",
            "Frame rate" to uiState.frameRateMatchingMode
        )
        "appearance" -> listOf(
            "Theme" to uiState.selectedTheme,
            "Day / Night" to com.arflix.tv.ui.glass.GlassMode.label(uiState.glassMode),
            "OLED" to if (uiState.oledBlackBackground) "On" else "Off",
            "Focus border" to uiState.focusBorderColor
        )
        "profiles" -> listOf(
            "Startup" to if (uiState.skipProfileSelection) "Skip picker" else "Show picker"
        )
        "network" -> listOf(
            "DNS" to uiState.dnsProvider,
            "Loading stats" to if (uiState.showLoadingStats) "On" else "Off",
            "User-Agent" to formatUserAgentPreview(uiState.customUserAgent, 40),
            "LAN Sync" to if (uiState.watchlistApiEnabled) "On · port ${uiState.watchlistApiPort}" else "Off"
        )
        "iptv" -> listOf(
            "Playlists" to "${uiState.iptvPlaylists.size}/3",
            "Channels" to formatCompactCount(uiState.iptvChannelCount),
            "EPG" to if (uiState.iptvPlaylists.any { it.epgUrl.isNotBlank() || it.epgUrls.orEmpty().isNotEmpty() }) "Configured" else "Optional",
            "State" to if (uiState.isIptvLoading) "Refreshing" else "Ready"
        )
        "home_server" -> listOf(
            "Servers" to uiState.homeServerConnections.size.toString(),
            "Status" to if (uiState.isHomeServerConnecting || uiState.isPlexHomeServerPolling) "Working" else "Ready"
        )
        "catalogs" -> listOf(
            "Catalogs" to uiState.catalogs.size.toString(),
            "Discovery" to if (uiState.isCatalogSearching) "Searching" else "Ready"
        )
        "stremio" -> listOf(
            "Addons" to addonCount.toString(),
            "Webhook" to if (uiState.webhookEnabled) "On" else "Off"
        )
        "accounts" -> listOf(
            "Drive" to if (uiState.driveAccountName != null) "Connected" else "Off"
        )
        else -> emptyList()
    }
}

private fun tvSettingsFocusedHelp(section: String, focusedIndex: Int): TvSettingsHelp {
    if (focusedIndex < 0) {
        return TvSettingsHelp(
            title = "Choose a setting",
            description = "Move into the center panel to edit the selected section."
        )
    }
    return when (section) {
        "language" -> when (focusedIndex) {
            0 -> TvSettingsHelp("App language", "Changes the interface and metadata language used by Xadarr.")
            else -> TvSettingsHelp("Default audio", "Preferred audio language when multiple tracks exist.")
        }
        "subtitles" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Default subtitle", "Preferred subtitle language when playback starts.")
            1 -> TvSettingsHelp("Secondary subtitle", "Optional second subtitle preference where available.")
            else -> TvSettingsHelp("Subtitle preference", "Adjust subtitle size, color, position, style and filtering.")
        }

        "playback" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Next episode autoplay", "Controls whether episodes continue automatically.")
            1 -> TvSettingsHelp("Source autoplay", "Controls whether a single source starts immediately or opens the picker.")
            in 3..4 -> TvSettingsHelp("Trailers", "Tune trailer autoplay and sound behavior on hero banners.")
            7 -> TvSettingsHelp("Volume boost", "Boosts playback audio output when enabled.")
            else -> TvSettingsHelp("Playback", "Tune source quality, frame-rate matching and playback behavior.")
        }
        "appearance" -> when (tvGeneralRowsForSection("appearance").getOrNull(focusedIndex)) {
            41 -> TvSettingsHelp("Navigation Bar", "Reorder, rename, icon-only or hide items in the top navigation bar.")
            42 -> TvSettingsHelp("Home Row", "Choose what fills Home's one configurable row: Watchlist, Up Next, or Continue Watching.")
            else -> TvSettingsHelp("Interface", "Control layout, OLED mode, clock and focus styling.")
        }
        "profiles" -> TvSettingsHelp("Profiles", "Control whether this device opens the profile picker on startup.")
        "android_settings" -> TvSettingsHelp("Android Settings", "Opens Android TV system settings — Wi-Fi, apps, display and device options.")
        "network" -> TvSettingsHelp("Network", "DNS and loading diagnostic preferences.")
        "iptv" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Add playlist", "Add another IPTV playlist with M3U or Xtream details.")
            else -> TvSettingsHelp("IPTV playlist", "Enable, edit, reorder, refresh or remove IPTV data.")
        }
        "home_server" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Add server", "Connect a personal media server with URL and credentials.")
            1 -> TvSettingsHelp("Connect with code", "Use device-code auth for supported personal servers.")
            else -> TvSettingsHelp("Server connection", "Edit, test or remove connected personal media servers.")
        }
        "catalogs" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Discover catalog", "Search public list catalogs or add a direct URL.")
            else -> TvSettingsHelp("Catalog row", "Rename, reorder, change layout or remove this catalog.")
        }
        "stremio" -> when {
            focusedIndex < 0 -> TvSettingsHelp("Addon", "Enable, disable, add or remove third-party addon sources.")
            else -> TvSettingsHelp("Plugins & Extensions", "Manage addons and configure the progress webhook.")
        }
        "accounts" -> when (focusedIndex) {
            0 -> TvSettingsHelp("Force sync", "Push/pull the latest synced profile data with the sync server.")
            1 -> TvSettingsHelp("App updates", "Check for sideload app updates or install a downloaded update.")
            2 -> TvSettingsHelp("Sync Server URL", "Base URL of your Xadarr sync server for settings backup and restore.")
            3 -> TvSettingsHelp("Google Drive Sync", "Back up and restore settings across devices via Google Drive app data.")
            4 -> TvSettingsHelp("Episeerr URL", "Direct URL to your Episeerr instance for the rule picker web UI.")
            5 -> TvSettingsHelp("Clear cache", "Wipe cached artwork and category data so everything reloads fresh.")
            6 -> TvSettingsHelp("TMDB API key", "Your own TMDB key, if you don't want the built-in one.")
            else -> TvSettingsHelp("Account data", "Cloud sync, updates and account controls.")
        }
        else -> TvSettingsHelp("Setting", "Use OK to change this option.")
    }
}

private fun formatCompactCount(value: Int): String {
    return when {
        value >= 1_000_000 -> "${value / 1_000_000}M"
        value >= 1_000 -> "${value / 1_000}k"
        else -> value.toString()
    }
}

@Composable
private fun TvGeneralSettingsRows(
    section: String,
    defaultSubtitle: String,
    secondarySubtitle: String = "Off",
    defaultAudioLanguage: String,
    contentLanguage: String = "en-US",
    dnsProvider: String,
    cardLayoutMode: String,
    frameRateMatchingMode: String,
    autoPlayNext: Boolean,
    autoPlaySingleSource: Boolean,
    autoPlayMinQuality: String,
    subtitleSize: String = "Medium",
    subtitleColor: String = "White",
    subtitleOffset: String = "Low",
    subtitleStyle: String = "Bold",
    deviceModeOverride: String = "auto",
    skipProfileSelection: Boolean = false,
    oledBlackBackground: Boolean = false,
    clockFormat: String = "24h",
    homeRowSelection: String = "continue_watching",
    onHomeRowSelectionClick: () -> Unit = {},
    showBudget: Boolean = true,
    spoilerBlurEnabled: Boolean = false,
    focusBorderColor: String = "Auto",
    selectedTheme: String = "Midnight",
    volumeBoostDb: Int = 0,
    focusedIndex: Int,
    onSubtitleClick: () -> Unit,
    onSecondarySubtitleClick: () -> Unit = {},
    onAudioLanguageClick: () -> Unit,
    onCardLayoutToggle: () -> Unit,
    onFrameRateMatchingClick: () -> Unit,
    onDnsProviderClick: () -> Unit,
    onAutoPlayToggle: (Boolean) -> Unit,
    onAutoPlaySingleSourceToggle: (Boolean) -> Unit,
    onAutoPlayMinQualityClick: () -> Unit,
    onDeviceModeClick: () -> Unit = {},
    onContentLanguageClick: () -> Unit = {},
    onSkipProfileSelectionToggle: (Boolean) -> Unit = {},
    onOledBlackBackgroundToggle: (Boolean) -> Unit = {},
    onClockFormatClick: () -> Unit = {},
    onShowBudgetToggle: (Boolean) -> Unit = {},
    onSpoilerBlurToggle: (Boolean) -> Unit = {},
    onFocusBorderColorClick: () -> Unit = {},
    onThemeClick: () -> Unit = {},
    glassMode: String = "auto",
    onGlassModeClick: () -> Unit = {},
    showLoadingStats: Boolean = true,
    onShowLoadingStatsToggle: (Boolean) -> Unit = {},
    onVolumeBoostClick: () -> Unit = {},
    trailerAutoPlay: Boolean = false,
    trailerSoundEnabled: Boolean = false,
    onSubtitleSizeClick: () -> Unit = {},
    onSubtitleColorClick: () -> Unit = {},
    onSubtitleOffsetClick: () -> Unit = {},
    onSubtitleStyleClick: () -> Unit = {},
    subtitleStylized: Boolean = true,
    onSubtitleStylizedToggle: () -> Unit = {},
    filterSubtitlesByLanguage: Boolean = true,
    onFilterSubtitlesByLanguageToggle: (Boolean) -> Unit = {},
    onTrailerAutoPlayToggle: (Boolean) -> Unit = {},
    onTrailerSoundEnabledToggle: (Boolean) -> Unit = {},
    trailerDelaySeconds: Int = 1,
    onTrailerDelayClick: () -> Unit = {},
    qualityFilterValue: String = "OFF",
    onQualityFiltersClick: () -> Unit = {},
    customUserAgent: String = "",
    onCustomUserAgentClick: () -> Unit = {},
    launcherModeEnabled: Boolean = false,
    onLauncherModeToggle: (Boolean) -> Unit = {},
    navSectionsSummary: String = "",
    onNavigationBarClick: () -> Unit = {},
    onAndroidSettingsClick: () -> Unit = {},
    watchlistApiEnabled: Boolean = false,
    watchlistApiPort: Int = com.arflix.tv.server.WebAppServer.DEFAULT_PORT,
    lanSyncMaster: Boolean = false,
    lanSyncPeerCount: Int = 0,
    lanSyncLastSyncedAt: Long = 0L,
    onToggleLanSync: () -> Unit = {},
    onLanSyncPortClick: () -> Unit = {},
    onToggleLanSyncMaster: () -> Unit = {},
    playVodViaPlex: Boolean = false,
    onTogglePlayVodViaPlex: () -> Unit = {},
    playLivetvViaTivimate: Boolean = false,
    onTogglePlayLivetvViaTivimate: () -> Unit = {},
    deviceName: String = "",
    onDeviceNameClick: () -> Unit = {},
    onBacklightHostClick: () -> Unit = {},
    onBacklightLedsClick: () -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column {
        tvGeneralRowsForSection(section).forEachIndexed { localIndex, rowId ->
            if (localIndex > 0) Spacer(modifier = Modifier.height(10.dp))
            when (rowId) {
                0 -> SettingsRow(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.app_language),
                    subtitle = stringResource(R.string.app_language_desc),
                    value = TMDB_LANGUAGES.firstOrNull { it.first == contentLanguage }?.second ?: contentLanguage,
                    isFocused = focusedIndex == localIndex,
                    onClick = onContentLanguageClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                1 -> SettingsRow(
                    icon = Icons.Default.Subtitles,
                    title = stringResource(R.string.default_subtitle),
                    subtitle = stringResource(R.string.subtitle_desc),
                    value = defaultSubtitle,
                    isFocused = focusedIndex == localIndex,
                    onClick = onSubtitleClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                2 -> SettingsRow(
                    icon = Icons.Default.Subtitles,
                    title = stringResource(R.string.secondary_subtitle),
                    subtitle = stringResource(R.string.secondary_subtitle_desc),
                    value = secondarySubtitle,
                    isFocused = focusedIndex == localIndex,
                    onClick = onSecondarySubtitleClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                3 -> SettingsRow(
                    icon = Icons.Default.VolumeUp,
                    title = stringResource(R.string.default_audio),
                    subtitle = stringResource(R.string.audio_desc),
                    value = defaultAudioLanguage,
                    isFocused = focusedIndex == localIndex,
                    onClick = onAudioLanguageClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                4 -> SettingsRow(Icons.Default.Subtitles, stringResource(R.string.subtitle_size), stringResource(R.string.subtitle_size_desc), subtitleSize, focusedIndex == localIndex, onSubtitleSizeClick, Modifier.settingsFocusSlot(localIndex))
                5 -> SettingsRow(Icons.Default.Subtitles, stringResource(R.string.subtitle_color), stringResource(R.string.subtitle_color_desc), subtitleColor, focusedIndex == localIndex, onSubtitleColorClick, Modifier.settingsFocusSlot(localIndex))
                6 -> SettingsRow(Icons.Default.Subtitles, stringResource(R.string.subtitle_offset), stringResource(R.string.subtitle_offset_desc), subtitleOffset, focusedIndex == localIndex, onSubtitleOffsetClick, Modifier.settingsFocusSlot(localIndex))
                7 -> SettingsRow(Icons.Default.Subtitles, stringResource(R.string.subtitle_style), stringResource(R.string.subtitle_style_desc), subtitleStyle, focusedIndex == localIndex, onSubtitleStyleClick, Modifier.settingsFocusSlot(localIndex))
                8 -> SettingsToggleRow(stringResource(R.string.subtitle_stylized), stringResource(R.string.subtitle_stylized_desc), subtitleStylized, focusedIndex == localIndex, { onSubtitleStylizedToggle() }, Modifier.settingsFocusSlot(localIndex))
                9 -> SettingsToggleRow(stringResource(R.string.filter_subtitles), stringResource(R.string.filter_subtitles_desc), filterSubtitlesByLanguage, focusedIndex == localIndex, onFilterSubtitlesByLanguageToggle, Modifier.settingsFocusSlot(localIndex))
                10 -> SettingsToggleRow(stringResource(R.string.auto_play_next_title), stringResource(R.string.auto_play_desc), autoPlayNext, focusedIndex == localIndex, onAutoPlayToggle, Modifier.settingsFocusSlot(localIndex))
                11 -> SettingsToggleRow(stringResource(R.string.autoplay), stringResource(R.string.autoplay_desc), autoPlaySingleSource, focusedIndex == localIndex, onAutoPlaySingleSourceToggle, Modifier.settingsFocusSlot(localIndex))
                12 -> SettingsRow(Icons.Default.HighQuality, stringResource(R.string.auto_play_min_quality), stringResource(R.string.auto_play_quality_desc), autoPlayMinQuality, focusedIndex == localIndex, onAutoPlayMinQualityClick, Modifier.settingsFocusSlot(localIndex))
                13 -> SettingsToggleRow(stringResource(R.string.trailer_auto_play), stringResource(R.string.trailer_desc), trailerAutoPlay, focusedIndex == localIndex, onTrailerAutoPlayToggle, Modifier.settingsFocusSlot(localIndex))
                14 -> SettingsToggleRow(stringResource(R.string.trailer_sound), stringResource(R.string.trailer_sound_desc), trailerSoundEnabled, focusedIndex == localIndex, onTrailerSoundEnabledToggle, Modifier.settingsFocusSlot(localIndex))
                15 -> SettingsRow(Icons.Default.Movie, stringResource(R.string.frame_rate), stringResource(R.string.frame_rate_desc), frameRateMatchingMode, focusedIndex == localIndex, onFrameRateMatchingClick, Modifier.settingsFocusSlot(localIndex))
                16 -> SettingsRow(Icons.Default.HighQuality, stringResource(R.string.quality_filters), stringResource(R.string.quality_filters_desc), qualityFilterValue, focusedIndex == localIndex, onQualityFiltersClick, Modifier.settingsFocusSlot(localIndex))
                17 -> SettingsRow(Icons.Default.Widgets, stringResource(R.string.card_layout), stringResource(R.string.card_layout_desc), cardLayoutMode, focusedIndex == localIndex, onCardLayoutToggle, Modifier.settingsFocusSlot(localIndex))
                18 -> SettingsRow(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.ui_mode),
                    subtitle = stringResource(R.string.ui_mode_desc),
                    value = when (deviceModeOverride) {
                        "tv" -> "TV"
                        "tablet" -> "Tablet"
                        "phone" -> "Phone"
                        else -> "Auto"
                    },
                    isFocused = focusedIndex == localIndex,
                    onClick = onDeviceModeClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                19 -> SettingsToggleRow(stringResource(R.string.skip_profile), stringResource(R.string.skip_profile_desc), skipProfileSelection, focusedIndex == localIndex, onSkipProfileSelectionToggle, Modifier.settingsFocusSlot(localIndex))
                20 -> SettingsToggleRow(stringResource(R.string.oled_black_background), stringResource(R.string.oled_black_background_desc), oledBlackBackground, focusedIndex == localIndex, onOledBlackBackgroundToggle, Modifier.settingsFocusSlot(localIndex))
                21 -> SettingsRow(Icons.Default.Schedule, stringResource(R.string.clock_format), stringResource(R.string.clock_format_desc), if (clockFormat == "12h") "12-hour" else "24-hour", focusedIndex == localIndex, onClockFormatClick, Modifier.settingsFocusSlot(localIndex))
                22 -> SettingsToggleRow(stringResource(R.string.show_budget), stringResource(R.string.show_budget_desc), showBudget, focusedIndex == localIndex, onShowBudgetToggle, Modifier.settingsFocusSlot(localIndex))
                23 -> SettingsToggleRow(stringResource(R.string.spoiler_blur), stringResource(R.string.spoiler_blur_desc), spoilerBlurEnabled, focusedIndex == localIndex, onSpoilerBlurToggle, Modifier.settingsFocusSlot(localIndex))
                24 -> SettingsRow(Icons.Default.Palette, stringResource(R.string.focus_border_color), stringResource(R.string.focus_border_color_desc), focusBorderColor, focusedIndex == localIndex, onFocusBorderColorClick, Modifier.settingsFocusSlot(localIndex))
                28 -> SettingsRow(Icons.Default.Palette, stringResource(R.string.app_theme), stringResource(R.string.app_theme_desc), selectedTheme, focusedIndex == localIndex, onThemeClick, Modifier.settingsFocusSlot(localIndex))
                46 -> SettingsRow(Icons.Default.Schedule, "Day / Night", "Glass theme: Auto is light by day and dark from sunset to sunrise", com.arflix.tv.ui.glass.GlassMode.label(glassMode), focusedIndex == localIndex, onGlassModeClick, Modifier.settingsFocusSlot(localIndex))
                25 -> SettingsRow(Icons.Default.Language, stringResource(R.string.dns_provider), stringResource(R.string.dns_desc), dnsProvider, focusedIndex == localIndex, onDnsProviderClick, Modifier.settingsFocusSlot(localIndex))
                26 -> SettingsToggleRow(stringResource(R.string.show_loading_stats), stringResource(R.string.show_loading_stats_desc), showLoadingStats, focusedIndex == localIndex, onShowLoadingStatsToggle, Modifier.settingsFocusSlot(localIndex))
                27 -> SettingsRow(
                    icon = Icons.Default.VolumeUp,
                    title = stringResource(R.string.volume_boost),
                    subtitle = stringResource(R.string.volume_boost_desc),
                    value = if (volumeBoostDb == 0) "Off" else "+${volumeBoostDb} dB",
                    isFocused = focusedIndex == localIndex,
                    onClick = onVolumeBoostClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                34 -> SettingsRow(Icons.Default.Schedule, stringResource(R.string.trailer_delay), stringResource(R.string.trailer_delay_desc), "${trailerDelaySeconds}s", focusedIndex == localIndex, onTrailerDelayClick, Modifier.settingsFocusSlot(localIndex))
                35 -> SettingsRow(Icons.Default.Language, stringResource(R.string.custom_user_agent), stringResource(R.string.custom_user_agent_desc), formatUserAgentPreview(customUserAgent, 30), focusedIndex == localIndex, onCustomUserAgentClick, Modifier.settingsFocusSlot(localIndex))
                36 -> SettingsToggleRow("Launcher Mode", "Set Xadarr as the Android TV home screen", launcherModeEnabled, focusedIndex == localIndex, onLauncherModeToggle, Modifier.settingsFocusSlot(localIndex))
                41 -> SettingsRow(
                    icon = Icons.Default.ViewSidebar,
                    title = stringResource(R.string.nav_customization),
                    subtitle = stringResource(R.string.nav_customization_hint),
                    value = navSectionsSummary,
                    isFocused = focusedIndex == localIndex,
                    onClick = onNavigationBarClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                42 -> SettingsRow(
                    icon = Icons.Default.Home,
                    title = "Home Row",
                    subtitle = "Choose what fills Home's one configurable row",
                    value = when (homeRowSelection) {
                        "watchlist" -> "Watchlist"
                        "up_next" -> "Up Next"
                        else -> "Continue Watching"
                    },
                    isFocused = focusedIndex == localIndex,
                    onClick = onHomeRowSelectionClick,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                37 -> SettingsRow(Icons.Default.Settings, "Android Settings", "Open Android TV system settings", "", focusedIndex == localIndex, onAndroidSettingsClick, Modifier.settingsFocusSlot(localIndex))
                38 -> {
                    val lanSubtitle = when {
                        !watchlistApiEnabled -> "Off — this device won't sync with others on the network"
                        lanSyncPeerCount > 0 && lanSyncLastSyncedAt > 0L ->
                            "$lanSyncPeerCount peer${if (lanSyncPeerCount == 1) "" else "s"} · synced ${lanSyncRelativeTime(lanSyncLastSyncedAt)}"
                        lanSyncPeerCount > 0 -> "$lanSyncPeerCount peer${if (lanSyncPeerCount == 1) "" else "s"} found · not yet synced"
                        else -> "Searching for peers on the network…"
                    }
                    SettingsRow(Icons.Default.Cloud, "LAN Sync & Remote Control", lanSubtitle, if (watchlistApiEnabled) "On :$watchlistApiPort" else "Off", focusedIndex == localIndex, onToggleLanSync, Modifier.settingsFocusSlot(localIndex))
                }
                39 -> SettingsRow(Icons.Default.CloudSync, "LAN Sync Master", "This device always wins. Without a master, last change wins.", if (lanSyncMaster) "Master" else "Off", focusedIndex == localIndex, onToggleLanSyncMaster, Modifier.settingsFocusSlot(localIndex))
                40 -> SettingsRow(Icons.Default.Settings, "Local Server Port", "Port for the local API server — used by xadarr-server and LAN sync peers", watchlistApiPort.toString(), focusedIndex == localIndex, onLanSyncPortClick, Modifier.settingsFocusSlot(localIndex))
                47 -> {
                    androidx.compose.runtime.remember { com.arflix.tv.backlight.BacklightSettings.load(context) }
                    SettingsRow(Icons.Default.Palette, "TV Backlight Sync", "WLED strip follows the screen. This device only, never synced", com.arflix.tv.backlight.BacklightSettings.summary(), focusedIndex == localIndex, { com.arflix.tv.backlight.BacklightCapture.toggle(context) }, Modifier.settingsFocusSlot(localIndex))
                }
                48 -> SettingsRow(Icons.Default.Language, "Backlight Address", "WLED IP address, e.g. 192.168.1.50", com.arflix.tv.backlight.BacklightSettings.host.ifBlank { "Not set" }, focusedIndex == localIndex, onBacklightHostClick, Modifier.settingsFocusSlot(localIndex))
                49 -> SettingsRow(Icons.Default.Settings, "Backlight LEDs", "LEDs on the strip: up the left, across the top, down the right", com.arflix.tv.backlight.BacklightSettings.ledCount.toString(), focusedIndex == localIndex, onBacklightLedsClick, Modifier.settingsFocusSlot(localIndex))
                45 -> SettingsRow(Icons.Default.PermDeviceInformation, "Device Name", "Shown to other Xadarr devices picking a Remote Mode target", deviceName, focusedIndex == localIndex, onDeviceNameClick, Modifier.settingsFocusSlot(localIndex))
                43 -> SettingsRow(
                    icon = Icons.Default.PlayArrow,
                    title = "Play Movies/Shows via Plex",
                    subtitle = "Hand off Plex-backed playback to the native Plex app",
                    value = if (playVodViaPlex) "On" else "Off",
                    isFocused = focusedIndex == localIndex,
                    onClick = onTogglePlayVodViaPlex,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
                44 -> SettingsRow(
                    icon = Icons.Default.LiveTv,
                    title = "Play Live TV via TiviMate",
                    subtitle = "Full-screen guide opens TiviMate; mini-player stays native",
                    value = if (playLivetvViaTivimate) "On" else "Off",
                    isFocused = focusedIndex == localIndex,
                    onClick = onTogglePlayLivetvViaTivimate,
                    modifier = Modifier.settingsFocusSlot(localIndex)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun GeneralSettings(
    defaultSubtitle: String,
    secondarySubtitle: String = "Off",
    defaultAudioLanguage: String,
    contentLanguage: String = "en-US",
    dnsProvider: String,
    cardLayoutMode: String,
    frameRateMatchingMode: String,
    autoPlayNext: Boolean,
    autoPlaySingleSource: Boolean,
    autoPlayMinQuality: String,
    subtitleSize: String = "Medium",
    subtitleColor: String = "White",
    subtitleOffset: String = "Low",
    subtitleStyle: String = "Bold",
    deviceModeOverride: String = "auto",
    skipProfileSelection: Boolean = false,
    oledBlackBackground: Boolean = false,
    clockFormat: String = "24h",
    showBudget: Boolean = true,
    spoilerBlurEnabled: Boolean = false,
    focusBorderColor: String = "Auto",
    volumeBoostDb: Int = 0,
    focusedIndex: Int,
    onSubtitleClick: () -> Unit,
    onSecondarySubtitleClick: () -> Unit = {},
    onAudioLanguageClick: () -> Unit,
    onCardLayoutToggle: () -> Unit,
    onFrameRateMatchingClick: () -> Unit,
    onDnsProviderClick: () -> Unit,
    onAutoPlayToggle: (Boolean) -> Unit,
    onAutoPlaySingleSourceToggle: (Boolean) -> Unit,
    onAutoPlayMinQualityClick: () -> Unit,
    onDeviceModeClick: () -> Unit = {},
    onContentLanguageClick: () -> Unit = {},
    onSkipProfileSelectionToggle: (Boolean) -> Unit = {},
    onOledBlackBackgroundToggle: (Boolean) -> Unit = {},
    onClockFormatClick: () -> Unit = {},
    onShowBudgetToggle: (Boolean) -> Unit = {},
    onSpoilerBlurToggle: (Boolean) -> Unit = {},
    onFocusBorderColorClick: () -> Unit = {},
    showLoadingStats: Boolean = true,
    onShowLoadingStatsToggle: (Boolean) -> Unit = {},
    onVolumeBoostClick: () -> Unit = {},
    trailerAutoPlay: Boolean = false,
    trailerSoundEnabled: Boolean = false,
    onSubtitleSizeClick: () -> Unit = {},
    onSubtitleColorClick: () -> Unit = {},
    onSubtitleOffsetClick: () -> Unit = {},
    onSubtitleStyleClick: () -> Unit = {},
    subtitleStylized: Boolean = true,
    onSubtitleStylizedToggle: () -> Unit = {},
    filterSubtitlesByLanguage: Boolean = true,
    onFilterSubtitlesByLanguageToggle: (Boolean) -> Unit = {},
    onTrailerAutoPlayToggle: (Boolean) -> Unit = {},
    onTrailerSoundEnabledToggle: (Boolean) -> Unit = {},
    qualityFilterValue: String = "OFF",
    onQualityFiltersClick: () -> Unit = {},
    customUserAgent: String = "",
    onCustomUserAgentClick: () -> Unit = {}
) {
    Column {
        // ── Language & Subtitles ──
        Text(
            text = stringResource(R.string.language_and_subtitles),
            style = ArflixTypography.caption.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.app_language),
            subtitle = stringResource(R.string.app_language_desc),
            value = TMDB_LANGUAGES.firstOrNull { it.first == contentLanguage }?.second ?: contentLanguage,
            isFocused = focusedIndex == 0,
            onClick = onContentLanguageClick,
            modifier = Modifier.settingsFocusSlot(0)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.default_subtitle),
            subtitle = stringResource(R.string.subtitle_desc),
            value = defaultSubtitle,
            isFocused = focusedIndex == 1,
            onClick = onSubtitleClick,
            modifier = Modifier.settingsFocusSlot(1)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.secondary_subtitle),
            subtitle = stringResource(R.string.secondary_subtitle_desc),
            value = secondarySubtitle,
            isFocused = focusedIndex == 2,
            onClick = onSecondarySubtitleClick,
            modifier = Modifier.settingsFocusSlot(2)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.VolumeUp,
            title = stringResource(R.string.default_audio),
            subtitle = stringResource(R.string.audio_desc),
            value = defaultAudioLanguage,
            isFocused = focusedIndex == 3,
            onClick = onAudioLanguageClick,
            modifier = Modifier.settingsFocusSlot(3)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.subtitle_size),
            subtitle = stringResource(R.string.subtitle_size_desc),
            value = subtitleSize,
            isFocused = focusedIndex == 4,
            onClick = onSubtitleSizeClick,
            modifier = Modifier.settingsFocusSlot(4)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.subtitle_color),
            subtitle = stringResource(R.string.subtitle_color_desc),
            value = subtitleColor,
            isFocused = focusedIndex == 5,
            onClick = onSubtitleColorClick,
            modifier = Modifier.settingsFocusSlot(5)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.subtitle_offset),
            subtitle = stringResource(R.string.subtitle_offset_desc),
            value = subtitleOffset,
            isFocused = focusedIndex == 6,
            onClick = onSubtitleOffsetClick,
            modifier = Modifier.settingsFocusSlot(6)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Subtitles,
            title = stringResource(R.string.subtitle_style),
            subtitle = stringResource(R.string.subtitle_style_desc),
            value = subtitleStyle,
            isFocused = focusedIndex == 7,
            onClick = onSubtitleStyleClick,
            modifier = Modifier.settingsFocusSlot(7)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.subtitle_stylized),
            subtitle = stringResource(R.string.subtitle_stylized_desc),
            isEnabled = subtitleStylized,
            isFocused = focusedIndex == 8,
            onToggle = { onSubtitleStylizedToggle() },
            modifier = Modifier.settingsFocusSlot(8)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.filter_subtitles),
            subtitle = stringResource(R.string.filter_subtitles_desc),
            isEnabled = filterSubtitlesByLanguage,
            isFocused = focusedIndex == 9,
            onToggle = onFilterSubtitlesByLanguageToggle,
            modifier = Modifier.settingsFocusSlot(9)
        )

        // ── Playback ──
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.playback),
            style = ArflixTypography.caption.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        SettingsToggleRow(
            title = stringResource(R.string.auto_play_next_title),
            subtitle = stringResource(R.string.auto_play_desc),
            isEnabled = autoPlayNext,
            isFocused = focusedIndex == 10,
            onToggle = onAutoPlayToggle,
            modifier = Modifier.settingsFocusSlot(10)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.autoplay),
            subtitle = stringResource(R.string.autoplay_desc),
            isEnabled = autoPlaySingleSource,
            isFocused = focusedIndex == 11,
            onToggle = onAutoPlaySingleSourceToggle,
            modifier = Modifier.settingsFocusSlot(11)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.HighQuality,
            title = stringResource(R.string.auto_play_min_quality),
            subtitle = stringResource(R.string.auto_play_quality_desc),
            value = autoPlayMinQuality,
            isFocused = focusedIndex == 12,
            onClick = onAutoPlayMinQualityClick,
            modifier = Modifier.settingsFocusSlot(12)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.trailer_auto_play),
            subtitle = stringResource(R.string.trailer_desc),
            isEnabled = trailerAutoPlay,
            isFocused = focusedIndex == 13,
            onToggle = onTrailerAutoPlayToggle,
            modifier = Modifier.settingsFocusSlot(13)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.trailer_sound),
            subtitle = stringResource(R.string.trailer_sound_desc),
            isEnabled = trailerSoundEnabled,
            isFocused = focusedIndex == 14,
            onToggle = onTrailerSoundEnabledToggle,
            modifier = Modifier.settingsFocusSlot(14)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Movie,
            title = stringResource(R.string.frame_rate),
            subtitle = stringResource(R.string.frame_rate_desc),
            value = frameRateMatchingMode,
            isFocused = focusedIndex == 15,
            onClick = onFrameRateMatchingClick,
            modifier = Modifier.settingsFocusSlot(15)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.HighQuality,
            title = stringResource(R.string.quality_filters),
            subtitle = stringResource(R.string.quality_filters_desc),
            value = qualityFilterValue,
            isFocused = focusedIndex == 16,
            onClick = onQualityFiltersClick,
            modifier = Modifier.settingsFocusSlot(16)
        )

        // ── Interface ──
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.interface_label),
            style = ArflixTypography.caption.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        SettingsRow(
            icon = Icons.Default.Widgets,
            title = stringResource(R.string.card_layout),
            subtitle = stringResource(R.string.card_layout_desc),
            value = cardLayoutMode,
            isFocused = focusedIndex == 17,
            onClick = onCardLayoutToggle,
            modifier = Modifier.settingsFocusSlot(17)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Settings,
            title = stringResource(R.string.ui_mode),
            subtitle = stringResource(R.string.ui_mode_desc),
            value = when (deviceModeOverride) {
                "tv" -> "TV"
                "tablet" -> "Tablet"
                "phone" -> "Phone"
                else -> "Auto"
            },
            isFocused = focusedIndex == 18,
            onClick = onDeviceModeClick,
            modifier = Modifier.settingsFocusSlot(18)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.skip_profile),
            subtitle = stringResource(R.string.skip_profile_desc),
            isEnabled = skipProfileSelection,
            isFocused = focusedIndex == 19,
            onToggle = onSkipProfileSelectionToggle,
            modifier = Modifier.settingsFocusSlot(19)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.oled_black_background),
            subtitle = stringResource(R.string.oled_black_background_desc),
            isEnabled = oledBlackBackground,
            isFocused = focusedIndex == 20,
            onToggle = onOledBlackBackgroundToggle,
            modifier = Modifier.settingsFocusSlot(20)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Schedule,
            title = stringResource(R.string.clock_format),
            subtitle = stringResource(R.string.clock_format_desc),
            value = if (clockFormat == "12h") "12-hour" else "24-hour",
            isFocused = focusedIndex == 21,
            onClick = onClockFormatClick,
            modifier = Modifier.settingsFocusSlot(21)
        )
        Spacer(modifier = Modifier.height(10.dp))
        // Home hero controls — issue #72. The movie Budget line on the hero banner
        // makes the metadata row noisy on small screens and some users want to hide it.
        SettingsToggleRow(
            title = stringResource(R.string.show_budget),
            subtitle = stringResource(R.string.show_budget_desc),
            isEnabled = showBudget,
            isFocused = focusedIndex == 22,
            onToggle = onShowBudgetToggle,
            modifier = Modifier.settingsFocusSlot(22)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.spoiler_blur),
            subtitle = stringResource(R.string.spoiler_blur_desc),
            isEnabled = spoilerBlurEnabled,
            isFocused = focusedIndex == 23,
            onToggle = onSpoilerBlurToggle,
            modifier = Modifier.settingsFocusSlot(23)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Palette,
            title = stringResource(R.string.focus_border_color),
            subtitle = stringResource(R.string.focus_border_color_desc),
            value = focusBorderColor,
            isFocused = focusedIndex == 24,
            onClick = onFocusBorderColorClick,
            modifier = Modifier.settingsFocusSlot(24)
        )

        // ── Network ──
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.network),
            style = ArflixTypography.caption.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        SettingsRow(
            icon = Icons.Default.Language,
            title = stringResource(R.string.dns_provider),
            subtitle = stringResource(R.string.dns_desc),
            value = dnsProvider,
            isFocused = focusedIndex == 25,
            onClick = onDnsProviderClick,
            modifier = Modifier.settingsFocusSlot(25)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsToggleRow(
            title = stringResource(R.string.show_loading_stats),
            subtitle = stringResource(R.string.show_loading_stats_desc),
            isEnabled = showLoadingStats,
            isFocused = focusedIndex == 26,
            onToggle = onShowLoadingStatsToggle,
            modifier = Modifier.settingsFocusSlot(26)
        )
        Spacer(modifier = Modifier.height(10.dp))
        SettingsRow(
            icon = Icons.Default.Language,
            title = stringResource(R.string.custom_user_agent),
            subtitle = stringResource(R.string.custom_user_agent_desc),
            value = formatUserAgentPreview(customUserAgent, 30),
            isFocused = focusedIndex == 35,
            onClick = onCustomUserAgentClick,
            modifier = Modifier.settingsFocusSlot(35)
        )

        // ── Audio ──
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.audio),
            style = ArflixTypography.caption.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            color = TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        SettingsRow(
            icon = Icons.Default.VolumeUp,
            title = stringResource(R.string.volume_boost),
            subtitle = stringResource(R.string.volume_boost_desc),
            value = when (volumeBoostDb) {
                0 -> "Off"
                else -> "+${volumeBoostDb} dB"
            },
            isFocused = focusedIndex == 27,
            onClick = onVolumeBoostClick,
            modifier = Modifier.settingsFocusSlot(27)
        )

    }
}

@Composable
private fun CustomUserAgentDialog(
    currentValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(520.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = stringResource(R.string.custom_user_agent), style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.custom_user_agent_desc),
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text(OkHttpProvider.DEFAULT_USER_AGENT, color = TextSecondary.copy(alpha = 0.4f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val cancelFocus = remember { FocusRequester() }
                    val saveFocus = remember { FocusRequester() }
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).focusRequester(cancelFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onDismiss() })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = BackgroundElevated,
                            focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { onSave(value) },
                        modifier = Modifier.weight(1f).focusRequester(saveFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onSave(value) })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Pink.copy(alpha = 0.15f),
                            focusedContainerColor = Pink.copy(alpha = 0.25f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Pink.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Pink
                        )
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(150)
                        inputFocusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun HomeServerSettings(
    connections: List<HomeServerConnection>,
    isWorking: Boolean,
    isPlexWorking: Boolean,
    error: String?,
    focusedIndex: Int,
    onConnect: () -> Unit,
    onConnectPlex: () -> Unit,
    onEditConnection: (HomeServerConnection) -> Unit,
    onTest: () -> Unit,
    onDisconnect: () -> Unit
) {
    val hasConnections = connections.isNotEmpty()
    Column {
        if (!LocalDeviceType.current.isTouchDevice()) {
            Text(
                text = "Home Server",
                style = ArflixTypography.sectionTitle,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        SettingsRow(
            icon = Icons.Default.Cloud,
            title = "Add server",
            subtitle = "Personal media libraries as sources",
            value = if (isWorking) "Working" else if (hasConnections) "Add another" else "Connect",
            isFocused = focusedIndex == 0,
            onClick = onConnect,
            modifier = Modifier.settingsFocusSlot(0)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionRow(
            title = "Connect with code",
            description = "Sign in with a server code and use media libraries as sources",
            actionLabel = if (isPlexWorking) "Waiting" else "Code",
            isFocused = focusedIndex == 1,
            onClick = onConnectPlex,
            modifier = Modifier.settingsFocusSlot(1)
        )

        connections.forEachIndexed { index, connection ->
            Spacer(modifier = Modifier.height(16.dp))
            val libraries = connection.collections.count { it.enabled }
            val description = listOfNotNull(
                homeServerKindLabel(connection.serverKind).takeIf { it.isNotBlank() },
                connection.userName.takeIf { it.isNotBlank() },
                if (libraries > 0) "$libraries collections" else null
            ).joinToString("  |  ").ifBlank { connection.serverUrl }

            SettingsActionRow(
                title = connection.displayName.ifBlank { connection.serverName }.ifBlank { connection.serverUrl },
                description = description,
                actionLabel = "Change",
                isFocused = focusedIndex == index + 2,
                onClick = { onEditConnection(connection) },
                modifier = Modifier.settingsFocusSlot(index + 2)
            )
        }

        val testIndex = connections.size + 2
        val disconnectIndex = connections.size + 3

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionRow(
            title = "Test connection",
            description = if (!hasConnections) "Connect a server first" else "Check that this profile can reach every server",
            actionLabel = if (isWorking) "Working" else "Test",
            isFocused = focusedIndex == testIndex,
            onClick = { if (hasConnections) onTest() },
            modifier = Modifier.settingsFocusSlot(testIndex)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionRow(
            title = "Disconnect all",
            description = if (!hasConnections) "No server is connected" else "Remove all servers from the active profile",
            actionLabel = "Remove",
            isFocused = focusedIndex == disconnectIndex,
            onClick = { if (hasConnections) onDisconnect() },
            modifier = Modifier.settingsFocusSlot(disconnectIndex)
        )

        if (!error.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                style = ArflixTypography.caption,
                color = Color(0xFFFF6B6B)
            )
        }
    }
}

private fun homeServerKindLabel(kind: HomeServerKind): String {
    return when (kind) {
        HomeServerKind.JELLYFIN,
        HomeServerKind.EMBY,
        HomeServerKind.PLEX -> "Media Server"
        HomeServerKind.UNKNOWN -> ""
    }
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun IptvSettings(
    playlists: List<com.arflix.tv.data.repository.IptvPlaylistEntry>,
    channelCount: Int,
    isLoading: Boolean,
    error: String?,
    statusMessage: String?,
    statusType: ToastType,
    progressText: String?,
    progressPercent: Int,
    focusedIndex: Int,
    focusedActionIndex: Int,
    onConfigure: () -> Unit,
    onEditPlaylist: (Int) -> Unit,
    onTogglePlaylist: (Int) -> Unit,
    onMovePlaylistUp: (Int) -> Unit,
    onMovePlaylistDown: (Int) -> Unit,
    onDeletePlaylist: (Int) -> Unit,
    onRefresh: () -> Unit,
    onDelete: () -> Unit,
    onChannelGroups: () -> Unit = {},
    onChannels: () -> Unit = {},
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIndices by remember { mutableStateOf(setOf<Int>()) }

    Column {
        if (isMobile && selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedIndices.size} ${stringResource(R.string.selected)}",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                if (selectedIndices.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable {
                                selectedIndices.sortedDescending().forEach { index ->
                                    onDeletePlaylist(index)
                                }
                                selectionMode = false
                                selectedIndices = emptySet()
                            }
                            .background(Color(0xFFDC2626), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable {
                            selectionMode = false
                            selectedIndices = emptySet()
                        }
                        .background(Ink.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        SettingsRow(
            icon = Icons.Default.LiveTv,
            title = stringResource(R.string.add_playlist),
            subtitle = if (playlists.isEmpty()) "Add up to 3 M3U / Xtream IPTV lists with names" else "Create another IPTV list",
            value = if (playlists.size >= 3) "FULL" else "ADD",
            isFocused = focusedIndex == 0,
            onClick = onConfigure,
            modifier = Modifier.settingsFocusSlot(0)
        )

        Spacer(modifier = Modifier.height(16.dp))

        playlists.forEachIndexed { index, playlist ->
            val rowIndex = index + 1
            val isSelected = selectedIndices.contains(index)
            val epgSourceCount = playlist.settingsEpgInput()
                .lineSequence()
                .count { it.isNotBlank() }
            Row(
                modifier = Modifier
                    .settingsFocusSlot(rowIndex)
                    .fillMaxWidth()
                    .background(
                        if (isSelected) Pink.copy(alpha = 0.2f)
                        else if (focusedIndex == rowIndex) Ink.copy(alpha = 0.08f) 
                        else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .then(
                        if (isMobile) {
                            Modifier.combinedClickable(
                                onClick = {
                                    if (selectionMode) {
                                        selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                                        if (selectedIndices.isEmpty()) selectionMode = false
                                    } else {
                                        onEditPlaylist(index)
                                    }
                                },
                                onLongClick = {
                                    if (!selectionMode) {
                                        selectionMode = true
                                        selectedIndices = setOf(index)
                                    }
                                }
                            )
                        } else {
                            Modifier.clickable { onEditPlaylist(index) }
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isMobile && selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected) Pink else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = ArflixTypography.body,
                        color = if (focusedIndex == rowIndex || isSelected) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(playlist.m3uUrl.take(56))
                            when {
                                epgSourceCount > 1 -> append(" • $epgSourceCount EPGs")
                                epgSourceCount == 1 -> append(" • EPG")
                            }
                        },
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isMobile) {
                    if (selectionMode && selectedIndices.size == 1 && isSelected) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = "Drag to reorder",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(24.dp)
                                .pointerInput(index) {
                                    var dragOffset = 0f
                                    val itemHeight = 64.dp.toPx()
                                    detectVerticalDragGestures(
                                        onDragEnd = { dragOffset = 0f },
                                        onDragCancel = { dragOffset = 0f }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        dragOffset += dragAmount
                                        if (dragOffset > itemHeight) {
                                            onMovePlaylistDown(index)
                                            dragOffset -= itemHeight
                                        } else if (dragOffset < -itemHeight) {
                                            onMovePlaylistUp(index)
                                            dragOffset += itemHeight
                                        }
                                    }
                                }
                        )
                    } else if (!selectionMode) {
                        CatalogActionChip(
                            icon = if (playlist.enabled) Icons.Default.Check else Icons.Default.VisibilityOff,
                            isFocused = false,
                            onClick = { onTogglePlaylist(index) }
                        )
                    }
                } else {
                    CatalogActionChip(
                        icon = if (playlist.enabled) Icons.Default.Check else Icons.Default.VisibilityOff,
                        isFocused = focusedIndex == rowIndex && focusedActionIndex == 0,
                        onClick = { onTogglePlaylist(index) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.Edit,
                        isFocused = focusedIndex == rowIndex && focusedActionIndex == 1,
                        onClick = { onEditPlaylist(index) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowUpward,
                        isFocused = focusedIndex == rowIndex && focusedActionIndex == 2,
                        onClick = { onMovePlaylistUp(index) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowDownward,
                        isFocused = focusedIndex == rowIndex && focusedActionIndex == 3,
                        onClick = { onMovePlaylistDown(index) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.Delete,
                        isFocused = focusedIndex == rowIndex && focusedActionIndex == 4,
                        isDestructive = true,
                        onClick = { onDeletePlaylist(index) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        val refreshSubtitle = when {
            isLoading -> "Refreshing channels and EPG..."
            error != null -> error
            playlists.none { it.epgUrl.isNotBlank() || it.epgUrls.orEmpty().isNotEmpty() } -> "Reload playlists now"
            else -> "Reload playlist and EPG now"
        }
        SettingsRow(
            icon = Icons.Default.Visibility,
            title = "Channel groups",
            subtitle = "Choose which groups show in the guide",
            value = "MANAGE",
            isFocused = focusedIndex == playlists.size + 1,
            onClick = onChannelGroups,
            modifier = Modifier.settingsFocusSlot(playlists.size + 1)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.Tv,
            title = "Channels",
            subtitle = "Hide channels you never watch, like TiviMate",
            value = "MANAGE",
            isFocused = focusedIndex == playlists.size + 2,
            onClick = onChannels,
            modifier = Modifier.settingsFocusSlot(playlists.size + 2)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.Link,
            title = stringResource(R.string.refresh_iptv),
            subtitle = refreshSubtitle,
            value = if (isLoading) "LOADING" else "REFRESH",
            isFocused = focusedIndex == playlists.size + 3,
            onClick = onRefresh,
            modifier = Modifier.settingsFocusSlot(playlists.size + 3)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.Delete,
            title = stringResource(R.string.delete_iptv),
            subtitle = if (playlists.isEmpty()) "No playlists configured" else "Remove playlists, EPG and favorites",
            value = if (playlists.isEmpty()) "EMPTY" else "DELETE",
            isFocused = focusedIndex == playlists.size + 4,
            onClick = onDelete,
            modifier = Modifier.settingsFocusSlot(playlists.size + 4)
        )

        if (isLoading && !progressText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
            text = "$progressText (${progressPercent.coerceIn(0, 100)}%)",
                style = ArflixTypography.caption,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Ink.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressPercent.coerceIn(0, 100) / 100f)
                        .background(Pink, RoundedCornerShape(999.dp))
                )
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            val statusColor = when (statusType) {
                ToastType.SUCCESS -> SuccessGreen
                ToastType.ERROR -> Color(0xFFFF8A8A)
                ToastType.INFO -> TextSecondary
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = statusColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = statusColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = statusMessage,
                    style = ArflixTypography.caption,
                    color = statusColor
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    value: String,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)
    GlassFocusInk(isFocused) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .settingsRowSurface(isFocused, focusRingColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = ArflixTypography.cardTitle.copy(fontSize = 18.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = ArflixTypography.caption.copy(fontSize = 13.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        
            if (value.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 80.dp, max = 158.dp)
                        .background(shade(0.22f), RoundedCornerShape(999.dp))
                        .border(1.dp, Ink.copy(alpha = 0.07f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = value.uppercase(),
                        style = ArflixTypography.label.copy(fontSize = 12.sp),
                        color = focusRingColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    isEnabled: Boolean,
    isFocused: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)
    GlassFocusInk(isFocused) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onToggle(!isEnabled) }
                )
                .settingsRowSurface(isFocused, focusRingColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ArflixTypography.cardTitle.copy(fontSize = 18.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = ArflixTypography.caption.copy(fontSize = 13.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        
            // Custom toggle indicator instead of Switch
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(22.dp)
                    .background(
                        color = if (isEnabled) SuccessGreen else Ink.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(13.dp)
                    )
                    .padding(3.dp),
                contentAlignment = if (isEnabled) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp)
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CatalogDiscoveryModal(
    query: String,
    results: List<CatalogDiscoveryResult>,
    isSearching: Boolean,
    error: String?,
    manualUrl: String,
    addedCatalogUrls: Set<String>,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAddResult: (CatalogDiscoveryResult) -> Unit,
    onManualUrlChange: (String) -> Unit,
    onManualAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val view = LocalView.current
    var editingInput by remember { mutableStateOf<CatalogDiscoveryInputTarget?>(null) }
    var optimisticAddedUrls by remember { mutableStateOf(emptySet<String>()) }
    val normalizedAddedCatalogUrls = remember(addedCatalogUrls) {
        addedCatalogUrls.map { normalizeCatalogDiscoveryUrl(it) }.toSet()
    }
    fun addResult(result: CatalogDiscoveryResult) {
        val normalizedUrl = normalizeCatalogDiscoveryUrl(result.sourceUrl)
        if (normalizedUrl in normalizedAddedCatalogUrls || normalizedUrl in optimisticAddedUrls) return
        optimisticAddedUrls = optimisticAddedUrls + normalizedUrl
        onAddResult(result)
    }
    fun submitSearch() {
        focusManager.clearFocus()
        (view.context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(view.windowToken, 0)
        onSearch()
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompact = maxWidth < 720.dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.86f))
                    .padding(
                        horizontal = if (isCompact) 10.dp else 48.dp,
                        vertical = if (isCompact) 10.dp else 34.dp
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(if (isCompact) 12.dp else 18.dp))
                    .background(shade(0.34f), RoundedCornerShape(if (isCompact) 12.dp else 18.dp))
                    .border(1.dp, Ink.copy(alpha = 0.12f), RoundedCornerShape(if (isCompact) 12.dp else 18.dp))
                    .padding(if (isCompact) 10.dp else 18.dp)
            ) {
                if (isCompact) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(shade(0.32f))
                            .border(1.dp, Ink.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        CatalogDiscoveryInputButton(
                            label = "Search Lists",
                            value = query,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Search Lists",
                            onClick = { editingInput = CatalogDiscoveryInputTarget.Search }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DiscoveryActionButton(
                                label = if (isSearching) "Searching" else "Search",
                                onClick = { submitSearch() },
                                highlighted = true,
                                enabled = !isSearching && query.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            )
                            DiscoveryActionButton(
                                label = "Close",
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        CatalogDiscoveryInputButton(
                            label = "Paste URL",
                            value = manualUrl,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = "Trakt or MDBList URL",
                            onClick = { editingInput = CatalogDiscoveryInputTarget.ManualUrl }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DiscoveryActionButton(
                            label = "Add URL",
                            onClick = onManualAdd,
                            enabled = manualUrl.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(shade(0.32f))
                            .border(1.dp, Ink.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CatalogDiscoveryInputButton(
                            label = "Search Lists",
                            value = query,
                            modifier = Modifier.weight(1f),
                            placeholder = "Search Lists",
                            onClick = { editingInput = CatalogDiscoveryInputTarget.Search }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        DiscoveryActionButton(
                            label = if (isSearching) "Searching" else "Search",
                            onClick = { submitSearch() },
                            highlighted = true,
                            enabled = !isSearching && query.isNotBlank()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        CatalogDiscoveryInputButton(
                            label = "Paste URL",
                            value = manualUrl,
                            modifier = Modifier.weight(1f),
                            placeholder = "Trakt or MDBList URL",
                            onClick = { editingInput = CatalogDiscoveryInputTarget.ManualUrl }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        DiscoveryActionButton(
                            label = "Add URL",
                            onClick = onManualAdd,
                            enabled = manualUrl.isNotBlank()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        DiscoveryActionButton(
                            label = "Close",
                            onClick = onDismiss
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isCompact) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = when {
                                isSearching -> "Searching both sources"
                                results.isNotEmpty() -> "${results.size} lists found"
                                else -> "Searches Trakt and MDBList automatically"
                            },
                            style = ArflixTypography.caption,
                            color = TextSecondary
                        )
                        Text(
                            text = "Tap a field to edit",
                            style = ArflixTypography.caption,
                            color = TextSecondary.copy(alpha = 0.75f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    Text(
                        text = when {
                            isSearching -> "Searching both sources"
                            results.isNotEmpty() -> "${results.size} lists found"
                            else -> "Searches Trakt and MDBList automatically"
                        },
                        style = ArflixTypography.caption,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Press Select on a field to edit",
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.75f)
                    )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(shade(0.20f))
                        .border(1.dp, Ink.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(if (isCompact) 8.dp else 12.dp)
                ) {
                    when {
                        isSearching -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                LoadingIndicator(size = 30.dp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Searching lists", color = TextSecondary, style = ArflixTypography.body)
                            }
                        }
                        error != null -> {
                            Text(
                                text = error,
                                color = TextSecondary,
                                style = ArflixTypography.body,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        results.isEmpty() -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Start with a search",
                                    color = TextPrimary,
                                    style = ArflixTypography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Try top trending anime, best horror, Marvel chronological, or 2025 movies.",
                                    color = TextSecondary,
                                    style = ArflixTypography.body,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 28.dp)
                                )
                            }
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(results, key = { _, item -> item.id }) { _, item ->
                                    val isAdded = normalizeCatalogDiscoveryUrl(item.sourceUrl) in normalizedAddedCatalogUrls ||
                                        normalizeCatalogDiscoveryUrl(item.sourceUrl) in optimisticAddedUrls
                                    CatalogDiscoveryResultRow(
                                        result = item,
                                        isAdded = isAdded,
                                        onAdd = { addResult(item) },
                                        compact = isCompact
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    editingInput?.let { target ->
        CatalogDiscoveryTextInputDialog(
            title = if (target == CatalogDiscoveryInputTarget.Search) "Search Lists" else "Paste catalog URL",
            initialValue = if (target == CatalogDiscoveryInputTarget.Search) query else manualUrl,
            placeholder = if (target == CatalogDiscoveryInputTarget.Search) "Search Lists" else "https://trakt.tv/users/...",
            confirmLabel = if (target == CatalogDiscoveryInputTarget.Search) "Use Search" else "Use URL",
            onConfirm = { value ->
                if (target == CatalogDiscoveryInputTarget.Search) {
                    onQueryChange(value)
                } else {
                    onManualUrlChange(value)
                }
                editingInput = null
            },
            onDismiss = { editingInput = null }
        )
    }
}

private enum class CatalogDiscoveryInputTarget {
    Search,
    ManualUrl
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CatalogDiscoveryInputButton(
    label: String,
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val inputFocusColor = resolveFocusBorderColor(fallback = Color.White)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) Color.White else shade(0.36f))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) inputFocusColor else Ink.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = ArflixTypography.caption,
            color = if (isFocused) shade(0.68f) else TextSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value.ifBlank { placeholder },
            style = ArflixTypography.body,
            color = when {
                isFocused -> Color.Black
                value.isBlank() -> TextSecondary.copy(alpha = 0.7f)
                else -> TextPrimary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CatalogDiscoveryTextInputDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val isCompact = maxWidth < 720.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(if (isCompact) 0.92f else 0.76f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(glassOr(Color(0xFF181818)) { sheet }, RoundedCornerShape(16.dp))
                    .border(1.dp, Ink.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                    .padding(if (isCompact) 16.dp else 20.dp)
            ) {
            Text(title, style = ArflixTypography.sectionTitle, color = TextPrimary)
            Spacer(modifier = Modifier.height(14.dp))
            androidx.compose.material3.TextField(
                value = value,
                onValueChange = { value = it },
                placeholder = { androidx.compose.material3.Text(placeholder) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = Ink.copy(alpha = 0.08f),
                    unfocusedContainerColor = Ink.copy(alpha = 0.06f),
                    focusedIndicatorColor = Color.White,
                    unfocusedIndicatorColor = Ink.copy(alpha = 0.18f),
                    focusedPlaceholderColor = TextSecondary,
                    unfocusedPlaceholderColor = TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (isCompact) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiscoveryActionButton(
                        label = confirmLabel,
                        onClick = { onConfirm(value.trim()) },
                        highlighted = true,
                        enabled = value.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DiscoveryActionButton(
                        label = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    DiscoveryActionButton(label = "Cancel", onClick = onDismiss)
                    Spacer(modifier = Modifier.width(10.dp))
                    DiscoveryActionButton(
                        label = confirmLabel,
                        onClick = { onConfirm(value.trim()) },
                        highlighted = true,
                        enabled = value.isNotBlank()
                    )
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CatalogDiscoveryResultRow(
    result: CatalogDiscoveryResult,
    isAdded: Boolean,
    onAdd: () -> Unit,
    compact: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }
    val compactFocusColor = resolveFocusBorderColor(fallback = Color.White)
    val creator = result.creatorName ?: result.creatorHandle
    val creatorMeta = creator?.let { "by $it" }
    val itemCountMeta = result.itemCount?.let { "$it items" }
    val likesMeta = result.likes?.let { "$it likes" } ?: "0 likes"
    val updatedMeta = result.updatedAt?.let { "Updated ${formatCatalogDiscoveryDate(it)}" }

    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
                .clickable(onClick = { if (!isAdded) onAdd() })
                .background(
                    if (isFocused) Ink.copy(alpha = 0.12f) else shade(0.38f),
                    RoundedCornerShape(14.dp)
                )
                .border(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) compactFocusColor else Ink.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val posters = result.previewPosterUrls.take(5)
                if (posters.isEmpty()) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .size(width = 52.dp, height = 78.dp)
                                .background(Ink.copy(alpha = 0.08f), RoundedCornerShape(7.dp))
                        )
                    }
                } else {
                    posters.forEach { posterUrl ->
                        AsyncImage(
                            model = posterUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 52.dp, height = 78.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Ink.copy(alpha = 0.08f))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = result.title,
                style = ArflixTypography.bodyLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                SourceChip(label = sourceLabel(result.sourceType), active = true, compact = true)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = listOfNotNull(itemCountMeta, likesMeta).joinToString("  |  "),
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (!creatorMeta.isNullOrBlank()) {
                Text(
                    text = creatorMeta,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (!updatedMeta.isNullOrBlank()) {
                Text(
                    text = updatedMeta,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (!result.description.isNullOrBlank()) {
                Text(
                    text = result.description,
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            CatalogDiscoveryAddPill(
                isAdded = isAdded,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    val resultFocusColor = resolveFocusBorderColor(fallback = Color.White)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
            .clickable(onClick = { if (!isAdded) onAdd() })
            .background(
                if (isFocused) Ink.copy(alpha = 0.12f) else shade(0.38f),
                RoundedCornerShape(14.dp)
            )
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) resultFocusColor else Ink.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .width(330.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            val posters = result.previewPosterUrls.take(5)
            if (posters.isEmpty()) {
                repeat(5) {
                    Box(
                        modifier = Modifier
                            .size(width = 60.dp, height = 90.dp)
                            .background(Ink.copy(alpha = 0.08f), RoundedCornerShape(7.dp))
                    )
                }
            } else {
                posters.forEach { posterUrl ->
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 60.dp, height = 90.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Ink.copy(alpha = 0.08f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(18.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.title,
                style = ArflixTypography.bodyLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SourceChip(label = sourceLabel(result.sourceType), active = true, compact = true)
                if (!creatorMeta.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = creatorMeta,
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!itemCountMeta.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "|",
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.65f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = itemCountMeta,
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 112.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "|",
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.65f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = likesMeta,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(min = 64.dp, max = 86.dp)
                )
            }

            if (!updatedMeta.isNullOrBlank()) {
                Text(
                    text = updatedMeta,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (!result.description.isNullOrBlank()) {
                Text(
                    text = result.description,
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(18.dp))
        CatalogDiscoveryAddPill(isAdded = isAdded)
    }
}

@Composable
private fun CatalogDiscoveryAddPill(
    isAdded: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .widthIn(min = 112.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(shade(0.46f), RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = Ink.copy(alpha = 0.74f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 22.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isAdded) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = if (isAdded) "Added" else "Add",
                style = ArflixTypography.button,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SourceChip(
    label: String,
    active: Boolean,
    compact: Boolean = false
) {
    Text(
        text = label,
        style = if (compact) ArflixTypography.label else ArflixTypography.body,
        color = if (active) TextPrimary else TextSecondary,
        modifier = Modifier
            .background(
                if (active) shade(0.30f) else Ink.copy(alpha = 0.06f),
                RoundedCornerShape(999.dp)
            )
            .border(
                width = 1.dp,
                color = if (active) Ink.copy(alpha = 0.48f) else Ink.copy(alpha = 0.12f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 3.dp else 5.dp)
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DiscoveryActionButton(
    label: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .widthIn(min = if (label.length <= 5) 112.dp else 132.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    !enabled -> shade(0.18f)
                    isFocused -> Color.White
                    highlighted -> shade(0.46f)
                    else -> shade(0.36f)
                },
                RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = when {
                    !enabled -> Ink.copy(alpha = 0.18f)
                    isFocused -> Color.White
                    highlighted -> Ink.copy(alpha = 0.74f)
                    else -> Ink.copy(alpha = 0.55f)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        val contentColor = when {
            !enabled -> TextSecondary.copy(alpha = 0.72f)
            isFocused -> Color.Black
            else -> TextPrimary
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = ArflixTypography.button,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun normalizeCatalogDiscoveryUrl(url: String): String {
    return url.trim().trimEnd('/').lowercase()
}

private fun sourceLabel(sourceType: CatalogSourceType): String {
    return when (sourceType) {
        CatalogSourceType.TRAKT -> "Trakt"
        CatalogSourceType.MDBLIST -> "MDBList"
        CatalogSourceType.PREINSTALLED -> "Built-in"
        CatalogSourceType.ADDON -> "Addon"
        CatalogSourceType.HOME_SERVER -> "Home Server"
    }
}

private fun formatCatalogDiscoveryDate(raw: String): String {
    return raw.substringBefore('T')
        .takeIf { it.length == 10 }
        ?: raw.replace('T', ' ').substringBefore('.').take(16)
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun CatalogsSettings(
    catalogs: List<CatalogConfig>,
    focusedIndex: Int,
    focusedActionIndex: Int,
    onAddCatalog: () -> Unit,
    onRenameCatalog: (CatalogConfig) -> Unit,
    onMoveCatalogUp: (CatalogConfig) -> Unit,
    onMoveCatalogDown: (CatalogConfig) -> Unit,
    onDeleteCatalog: (CatalogConfig) -> Unit,
    onToggleVisibility: (CatalogConfig) -> Unit = {},
    onSetPlacement: (CatalogConfig, com.arflix.tv.data.model.CatalogPlacement?) -> Unit = { _, _ -> },
    watchlistPlacement: com.arflix.tv.data.model.CatalogPlacement = com.arflix.tv.data.model.CatalogPlacement.HOME,
    onSetWatchlistPlacement: (com.arflix.tv.data.model.CatalogPlacement) -> Unit = {},
    watchlistSortOrder: Int = 0,
    onMoveWatchlistUp: () -> Unit = {},
    onMoveWatchlistDown: () -> Unit = {},
    cwPlacement: com.arflix.tv.data.model.CatalogPlacement = com.arflix.tv.data.model.CatalogPlacement.HOME,
    onSetCwPlacement: (com.arflix.tv.data.model.CatalogPlacement) -> Unit = {},
    cwSortOrder: Int = 0,
    onMoveCwUp: () -> Unit = {},
    onMoveCwDown: () -> Unit = {},
    isCwHidden: Boolean = false,
    onSetCwHidden: (Boolean) -> Unit = {},
    isWatchlistHidden: Boolean = false,
    onSetWatchlistHidden: (Boolean) -> Unit = {},
    onManageApps: () -> Unit = {},
    onManageServices: (com.arflix.tv.data.model.CatalogConfig) -> Unit = {},
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    Column {
        if (!isMobile) {
            Text(
                text = stringResource(R.string.catalogs),
                style = ArflixTypography.sectionTitle,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        } else if (selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedIds.size} ${stringResource(R.string.selected)}",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                if (selectedIds.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable {
                                selectedIds.forEach { id ->
                                    val cat = catalogs.find { it.id == id }
                                    if (cat != null) onDeleteCatalog(cat)
                                }
                                selectionMode = false
                                selectedIds = emptySet()
                            }
                            .background(Color(0xFFDC2626), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable {
                            selectionMode = false
                            selectedIds = emptySet()
                        }
                        .background(Ink.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Text(
            text = stringResource(R.string.catalogs),
            style = ArflixTypography.caption,
            color = TextSecondary.copy(alpha = 0.65f),
            modifier = Modifier.padding(bottom = 20.dp)
        )

        SettingsRow(
            icon = Icons.Default.Add,
            title = stringResource(R.string.add_catalog),
            subtitle = stringResource(R.string.add_catalog_desc),
            value = "ADD",
            isFocused = focusedIndex == 0,
            onClick = onAddCatalog,
            modifier = Modifier.settingsFocusSlot(0)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Watchlist row (built-in, placement only) ──────────────────────────
        run {
            val isRowFocused = focusedIndex == 1
            if (isMobile) {
                Column(
                    modifier = Modifier
                        .settingsFocusSlot(1)
                        .fillMaxWidth()
                        .background(
                            if (isRowFocused) Ink.copy(alpha = 0.08f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Watchlist",
                                style = ArflixTypography.body,
                                color = if (isRowFocused) TextPrimary else TextSecondary,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (watchlistPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME)
                                    "Built-in · fixed position on Home"
                                else "Built-in · position $watchlistSortOrder",
                                style = ArflixTypography.caption,
                                color = TextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MobileCatalogChip(
                            icon = Icons.Default.ArrowUpward,
                            label = "Up",
                            // Position only matters for Discover/Search — Home's row order is
                            // fixed regardless of this value (see HomeScreen.kt's pruneHomeCategories).
                            enabled = watchlistPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME && watchlistSortOrder > 0,
                            onClick = onMoveWatchlistUp,
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = when (watchlistPlacement) {
                                com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> Icons.Outlined.Explore
                                com.arflix.tv.data.model.CatalogPlacement.SEARCH -> Icons.Outlined.Search
                                else -> Icons.Outlined.Home
                            },
                            label = watchlistPlacement.name.lowercase().replaceFirstChar { it.uppercase() },
                            onClick = {
                                val next = when (watchlistPlacement) {
                                    com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                    com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                    com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                                }
                                onSetWatchlistPlacement(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = Icons.Default.ArrowDownward,
                            label = "Down",
                            enabled = watchlistPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME,
                            onClick = onMoveWatchlistDown,
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = if (!isWatchlistHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            label = if (!isWatchlistHidden) "Visible" else "Hidden",
                            onClick = { onSetWatchlistHidden(!isWatchlistHidden) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .settingsFocusSlot(1)
                        .fillMaxWidth()
                        .background(
                            if (isRowFocused) Ink.copy(alpha = 0.08f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Watchlist",
                            style = ArflixTypography.body,
                            color = if (isRowFocused) TextPrimary else TextSecondary,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (watchlistPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME)
                                "Built-in · fixed position on Home"
                            else "Built-in · position $watchlistSortOrder",
                            style = ArflixTypography.caption,
                            color = TextSecondary.copy(alpha = 0.7f),
                            maxLines = 1,
                        )
                    }
                    CatalogActionChip(
                        icon = Icons.Default.ArrowUpward,
                        isFocused = isRowFocused && focusedActionIndex == 0,
                        enabled = watchlistPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME && watchlistSortOrder > 0,
                        onClick = onMoveWatchlistUp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = when (watchlistPlacement) {
                            com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> Icons.Outlined.Explore
                            com.arflix.tv.data.model.CatalogPlacement.SEARCH -> Icons.Outlined.Search
                            else -> Icons.Outlined.Home
                        },
                        label = watchlistPlacement.name.lowercase().replaceFirstChar { it.uppercase() },
                        isFocused = isRowFocused && focusedActionIndex == 1,
                        onClick = {
                            val next = when (watchlistPlacement) {
                                com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                            }
                            onSetWatchlistPlacement(next)
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowDownward,
                        isFocused = isRowFocused && focusedActionIndex == 2,
                        enabled = watchlistPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME,
                        onClick = onMoveWatchlistDown
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = if (!isWatchlistHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        isFocused = isRowFocused && focusedActionIndex == 3,
                        onClick = { onSetWatchlistHidden(!isWatchlistHidden) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // ── Continue Watching row (built-in, position + placement + visibility) ──
        run {
            val isRowFocused = focusedIndex == 2
            if (isMobile) {
                Column(
                    modifier = Modifier
                        .settingsFocusSlot(2)
                        .fillMaxWidth()
                        .background(
                            if (isRowFocused) Ink.copy(alpha = 0.08f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Continue Watching",
                                style = ArflixTypography.body,
                                color = if (isRowFocused) TextPrimary else TextSecondary,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (cwPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME)
                                    "Built-in · fixed position on Home"
                                else "Built-in · position $cwSortOrder",
                                style = ArflixTypography.caption,
                                color = TextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MobileCatalogChip(
                            icon = Icons.Default.ArrowUpward,
                            label = "Up",
                            enabled = cwPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME && cwSortOrder > 0,
                            onClick = onMoveCwUp,
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = when (cwPlacement) {
                                com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> Icons.Outlined.Explore
                                com.arflix.tv.data.model.CatalogPlacement.SEARCH -> Icons.Outlined.Search
                                else -> Icons.Outlined.Home
                            },
                            label = cwPlacement.name.lowercase().replaceFirstChar { it.uppercase() },
                            onClick = {
                                val next = when (cwPlacement) {
                                    com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                    com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                    com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                                }
                                onSetCwPlacement(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = Icons.Default.ArrowDownward,
                            label = "Down",
                            enabled = cwPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME,
                            onClick = onMoveCwDown,
                            modifier = Modifier.weight(1f)
                        )
                        MobileCatalogChip(
                            icon = if (!isCwHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            label = if (!isCwHidden) "Visible" else "Hidden",
                            onClick = { onSetCwHidden(!isCwHidden) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .settingsFocusSlot(2)
                        .fillMaxWidth()
                        .background(
                            if (isRowFocused) Ink.copy(alpha = 0.08f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Continue Watching",
                            style = ArflixTypography.body,
                            color = if (isRowFocused) TextPrimary else TextSecondary,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (cwPlacement == com.arflix.tv.data.model.CatalogPlacement.HOME)
                                "Built-in · fixed position on Home"
                            else "Built-in · position $cwSortOrder",
                            style = ArflixTypography.caption,
                            color = TextSecondary.copy(alpha = 0.7f),
                            maxLines = 1,
                        )
                    }
                    CatalogActionChip(
                        icon = Icons.Default.ArrowUpward,
                        isFocused = isRowFocused && focusedActionIndex == 0,
                        enabled = cwPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME && cwSortOrder > 0,
                        onClick = onMoveCwUp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = when (cwPlacement) {
                            com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> Icons.Outlined.Explore
                            com.arflix.tv.data.model.CatalogPlacement.SEARCH -> Icons.Outlined.Search
                            else -> Icons.Outlined.Home
                        },
                        label = cwPlacement.name.lowercase().replaceFirstChar { it.uppercase() },
                        isFocused = isRowFocused && focusedActionIndex == 1,
                        onClick = {
                            val next = when (cwPlacement) {
                                com.arflix.tv.data.model.CatalogPlacement.HOME -> com.arflix.tv.data.model.CatalogPlacement.DISCOVER
                                com.arflix.tv.data.model.CatalogPlacement.DISCOVER -> com.arflix.tv.data.model.CatalogPlacement.SEARCH
                                com.arflix.tv.data.model.CatalogPlacement.SEARCH -> com.arflix.tv.data.model.CatalogPlacement.HOME
                            }
                            onSetCwPlacement(next)
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowDownward,
                        isFocused = isRowFocused && focusedActionIndex == 2,
                        enabled = cwPlacement != com.arflix.tv.data.model.CatalogPlacement.HOME,
                        onClick = onMoveCwDown
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = if (!isCwHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        isFocused = isRowFocused && focusedActionIndex == 3,
                        onClick = { onSetCwHidden(!isCwHidden) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        catalogs.forEachIndexed { index, catalog ->
            val rowFocusIndex = index + 3   // +1 for Add row, +1 for Watchlist row, +1 for CW row
            val isRowFocused = focusedIndex == rowFocusIndex
            val title = if (catalog.isPreinstalled) {
                when (catalog.kind) {
                    CatalogKind.COLLECTION -> "${catalog.title} (Built-in Collection)"
                    CatalogKind.COLLECTION_RAIL -> "${catalog.title} (Built-in Rail)"
                    else -> "${catalog.title} (Built-in)"
                }
            } else catalog.title
            val subtitle = when {
                catalog.kind == CatalogKind.COLLECTION_RAIL -> {
                    val group = catalog.collectionGroup?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Collection"
                    "$group rail"
                }
                catalog.kind == CatalogKind.COLLECTION -> {
                    val group = catalog.collectionGroup?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Collection"
                    "$group collection"
                }
                catalog.sourceType == CatalogSourceType.PREINSTALLED -> "Preinstalled catalog"
                else -> when (catalog.sourceType) {
                CatalogSourceType.ADDON -> {
                    val addonLabel = catalog.addonName?.takeIf { it.isNotBlank() } ?: "Addon"
                    "From $addonLabel"
                }
                CatalogSourceType.HOME_SERVER -> "From Home Server"
                    else -> catalog.sourceUrl ?: "Custom catalog"
                }
            }

            val isSelected = selectedIds.contains(catalog.id)
            val layoutToggleEnabled = catalog.kind != CatalogKind.COLLECTION_RAIL
            val layoutRowKey = remember(catalog.id, catalog.kind) { catalogueLayoutRowKey(catalog) }
            if (isMobile) {
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
                val layoutMode = rememberCatalogueRowLayoutMode(layoutRowKey)
                val placement = catalog.placement ?: com.arflix.tv.data.model.CatalogPlacement.HOME
                val placementLabel = placement.name.lowercase().replaceFirstChar { it.uppercase() }
                Column(
                    modifier = Modifier
                        .settingsFocusSlot(rowFocusIndex)
                        .fillMaxWidth()
                        .background(
                            if (isSelected) Pink.copy(alpha = 0.2f)
                            else if (isRowFocused) Ink.copy(alpha = 0.08f)
                            else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (selectionMode) {
                                        selectedIds = if (isSelected) selectedIds - catalog.id else selectedIds + catalog.id
                                        if (selectedIds.isEmpty()) selectionMode = false
                                    } else {
                                        onRenameCatalog(catalog)
                                    }
                                },
                                onLongClick = {
                                    if (!selectionMode) {
                                        selectionMode = true
                                        selectedIds = setOf(catalog.id)
                                    }
                                }
                            )
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = if (!selectionMode) 4.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectionMode) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) Pink else TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = ArflixTypography.body,
                                color = if (isRowFocused || isSelected) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = subtitle,
                                style = ArflixTypography.caption,
                                color = TextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selectionMode && selectedIds.size == 1 && isSelected) {
                            Icon(
                                imageVector = Icons.Default.DragHandle,
                                contentDescription = "Drag to reorder",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .pointerInput(catalog.id) {
                                        var dragOffset = 0f
                                        val itemHeight = 64.dp.toPx()
                                        detectVerticalDragGestures(
                                            onDragEnd = { dragOffset = 0f },
                                            onDragCancel = { dragOffset = 0f }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                            if (dragOffset > itemHeight) {
                                                onMoveCatalogDown(catalog)
                                                dragOffset -= itemHeight
                                            } else if (dragOffset < -itemHeight) {
                                                onMoveCatalogUp(catalog)
                                                dragOffset += itemHeight
                                            }
                                        }
                                    }
                            )
                        }
                    }
                    if (!selectionMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (layoutToggleEnabled) {
                                MobileCatalogChip(
                                    icon = if (layoutMode == CardLayoutMode.POSTER) Icons.Default.CropPortrait else Icons.Default.CropLandscape,
                                    label = if (layoutMode == CardLayoutMode.POSTER) "Poster" else "Wide",
                                    onClick = { scope.launch { toggleCatalogueRowLayoutMode(context, layoutRowKey) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MobileCatalogChip(
                                icon = if (!catalog.isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                label = if (!catalog.isHidden) "Visible" else "Hidden",
                                onClick = { onToggleVisibility(catalog) },
                                modifier = Modifier.weight(1f)
                            )
                            MobileCatalogChip(
                                icon = if (catalog.id == "installed_apps") Icons.Outlined.Apps else Icons.Outlined.Explore,
                                label = if (catalog.id == "installed_apps") "Apps" else "Discover",
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                            MobileCatalogChip(
                                icon = Icons.Default.Delete,
                                label = "Delete",
                                isDestructive = true,
                                onClick = { onDeleteCatalog(catalog) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .settingsFocusSlot(rowFocusIndex)
                        .fillMaxWidth()
                        .background(
                            if (isSelected) Pink.copy(alpha = 0.2f)
                            else if (isRowFocused) Ink.copy(alpha = 0.08f)
                            else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onRenameCatalog(catalog) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = ArflixTypography.body,
                            color = if (isRowFocused || isSelected) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = ArflixTypography.caption,
                            color = TextSecondary.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val isApps = catalog.id == "installed_apps"
                    val isRail = catalog.kind == com.arflix.tv.data.model.CatalogKind.COLLECTION_RAIL
                    val hasExtraChip = isApps || isRail
                    val upIdx = if (hasExtraChip) 2 else 1
                    val downIdx = if (hasExtraChip) 3 else 2
                    val layoutIdx = if (hasExtraChip) 4 else 3
                    val eyeIdx = if (hasExtraChip) 5 else 4
                    val placementIdx = if (hasExtraChip) 6 else 5
                    val deleteIdx = if (hasExtraChip) 7 else 6
                    CatalogActionChip(
                        icon = Icons.Default.Edit,
                        isFocused = isRowFocused && focusedActionIndex == 0,
                        onClick = { onRenameCatalog(catalog) }
                    )
                    if (isApps) {
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = Icons.Default.Apps,
                            isFocused = isRowFocused && focusedActionIndex == 1,
                            onClick = onManageApps
                        )
                    } else if (isRail) {
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = Icons.Default.Tune,
                            isFocused = isRowFocused && focusedActionIndex == 1,
                            onClick = { onManageServices(catalog) }
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowUpward,
                        isFocused = isRowFocused && focusedActionIndex == upIdx,
                        onClick = { onMoveCatalogUp(catalog) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.ArrowDownward,
                        isFocused = isRowFocused && focusedActionIndex == downIdx,
                        onClick = { onMoveCatalogDown(catalog) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogueRowLayoutToggleButton(
                        rowKey = layoutRowKey,
                        enabled = layoutToggleEnabled,
                        forceFocused = isRowFocused && focusedActionIndex == layoutIdx
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = if (!catalog.isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        isFocused = isRowFocused && focusedActionIndex == eyeIdx,
                        onClick = { onToggleVisibility(catalog) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Where the row shows -- fixed now (Discover, or the Apps screen for the Apps
                    // entry); the old Home/Discover/Search cycling pointed at screens that no
                    // longer exist (Joe, 2026-09-30).
                    CatalogActionChip(
                        icon = if (isApps) Icons.Outlined.Apps else Icons.Outlined.Explore,
                        label = if (isApps) "Apps" else "Discover",
                        isFocused = isRowFocused && focusedActionIndex == placementIdx,
                        onClick = {}
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CatalogActionChip(
                        icon = Icons.Default.Delete,
                        isFocused = isRowFocused && focusedActionIndex == deleteIdx,
                        isDestructive = true,
                        enabled = true,
                        onClick = { onDeleteCatalog(catalog) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun catalogueLayoutRowKey(catalog: CatalogConfig): String {
    return if (catalog.kind == CatalogKind.COLLECTION) {
        "collection:${catalog.id}"
    } else {
        "home:${catalog.id}"
    }
}

@Composable
private fun defaultNavLabel(kind: com.arflix.tv.data.model.NavSectionKind): String {
    val item = kind.toSidebarItem()
    return if (item == SidebarItem.TV) stringResource(R.string.topbar_tv) else stringResource(item.labelRes)
}

/**
 * Per-profile customization of the top nav bar: reorder, rename, icon-only and
 * hide/show. Settings itself never appears here — it's always the standalone
 * gear icon and NavSectionRepository refuses to hide it.
 *
 * Self-contained modal (own Dialog + focus/key handling), same shape as
 * [ManageAppsModal] — opened from a single row in Appearance rather than
 * owning a permanent sidebar section, since reordering/hiding 5 items is a
 * set-once-and-forget config, not something that needs its own nav slot.
 */
@Composable
private fun NavigationCustomizationModal(
    sections: List<com.arflix.tv.data.model.NavSectionConfig>,
    onMoveUp: (com.arflix.tv.data.model.NavSectionKind) -> Unit,
    onMoveDown: (com.arflix.tv.data.model.NavSectionKind) -> Unit,
    onRename: (com.arflix.tv.data.model.NavSectionKind, String?) -> Unit,
    onToggleIconOnly: (com.arflix.tv.data.model.NavSectionKind) -> Unit,
    onToggleVisibility: (com.arflix.tv.data.model.NavSectionKind) -> Unit,
    onDismiss: () -> Unit,
) {
    var focusedIdx by remember { mutableIntStateOf(0) }
    var actionIndex by remember { mutableIntStateOf(0) }
    var renameKind by remember { mutableStateOf<com.arflix.tv.data.model.NavSectionKind?>(null) }
    var renameLabel by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .clip(RoundedCornerShape(16.dp))
                .background(glassOr(Color(0xFF1A1A2E)) { sheet })
                .padding(24.dp)
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (renameKind != null) return@onPreviewKeyEvent false
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionUp -> { if (focusedIdx > 0) { focusedIdx--; actionIndex = 0 }; true }
                        Key.DirectionDown -> { if (focusedIdx < sections.lastIndex) { focusedIdx++; actionIndex = 0 }; true }
                        Key.DirectionLeft -> { if (actionIndex > 0) actionIndex--; true }
                        Key.DirectionRight -> { if (actionIndex < 4) actionIndex++; true }
                        Key.Enter, Key.DirectionCenter -> {
                            val config = sections.getOrNull(focusedIdx)
                            if (config != null) {
                                when (actionIndex) {
                                    0 -> if (focusedIdx > 0) onMoveUp(config.kind)
                                    1 -> if (focusedIdx < sections.lastIndex) onMoveDown(config.kind)
                                    2 -> {
                                        renameKind = config.kind
                                        renameLabel = config.label.orEmpty()
                                    }
                                    3 -> onToggleIconOnly(config.kind)
                                    4 -> onToggleVisibility(config.kind)
                                }
                            }
                            true
                        }
                        Key.Back -> { onDismiss(); true }
                        else -> false
                    }
                }
        ) {
            Column {
                Text(
                    text = stringResource(R.string.nav_customization),
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = stringResource(R.string.nav_customization_hint),
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                sections.forEachIndexed { index, config ->
                    val isRowFocused = focusedIdx == index
                    val label = config.label?.takeIf { it.isNotBlank() } ?: defaultNavLabel(config.kind)
                    val statusText = when {
                        !config.visible -> "Hidden"
                        config.iconOnly -> "Icon only"
                        else -> "Visible"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isRowFocused) Ink.copy(alpha = 0.08f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = label, style = ArflixTypography.body, color = if (isRowFocused) TextPrimary else TextSecondary, maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = statusText, style = ArflixTypography.caption, color = TextSecondary.copy(alpha = 0.7f), maxLines = 1)
                        }
                        CatalogActionChip(
                            icon = Icons.Default.ArrowUpward,
                            isFocused = isRowFocused && actionIndex == 0,
                            enabled = index > 0,
                            onClick = { onMoveUp(config.kind) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = Icons.Default.ArrowDownward,
                            isFocused = isRowFocused && actionIndex == 1,
                            enabled = index < sections.lastIndex,
                            onClick = { onMoveDown(config.kind) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = Icons.Default.Edit,
                            isFocused = isRowFocused && actionIndex == 2,
                            onClick = { renameKind = config.kind; renameLabel = config.label.orEmpty() }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = if (config.iconOnly) Icons.Default.ShortText else Icons.Default.Abc,
                            label = if (config.iconOnly) "Icon" else "Label",
                            isFocused = isRowFocused && actionIndex == 3,
                            onClick = { onToggleIconOnly(config.kind) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CatalogActionChip(
                            icon = if (config.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            isFocused = isRowFocused && actionIndex == 4,
                            onClick = { onToggleVisibility(config.kind) }
                        )
                    }
                    if (index != sections.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (renameKind != null) {
        val kind = renameKind!!
        InputModal(
            title = stringResource(R.string.rename_nav_section),
            supportingText = stringResource(R.string.rename_nav_section_desc, defaultNavLabel(kind)),
            fields = listOf(
                InputField(label = "Label", value = renameLabel, onValueChange = { renameLabel = it })
            ),
            onConfirm = {
                onRename(kind, renameLabel)
                renameKind = null
            },
            onDismiss = { renameKind = null }
        )
    }
}

@Composable
internal fun ManageAppsModal(
    pinnedApps: List<String>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val installedApps = remember {
        val leanback = android.content.Intent(android.content.Intent.ACTION_MAIN)
            .addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcher = android.content.Intent(android.content.Intent.ACTION_MAIN)
            .addCategory(android.content.Intent.CATEGORY_LAUNCHER)
        (pm.queryIntentActivities(leanback, 0) + pm.queryIntentActivities(launcher, 0))
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != context.packageName }
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .sortedBy { it.second.lowercase() }
    }
    // Ordered list of pinned packages — order matters for the home row
    var pinnedOrder by remember { mutableStateOf(pinnedApps.toMutableList()) }
    var focusedIdx by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    LaunchedEffect(focusedIdx) {
        if (focusedIdx < installedApps.size) listState.animateScrollToItem(focusedIdx)
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .fillMaxHeight(0.85f)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                // Themed like the rest of the app (was hard-coded navy/purple).
                .background(com.arflix.tv.ui.theme.XadarrTheme.colors.backgroundCard)
                .border(
                    1.dp,
                    com.arflix.tv.ui.theme.XadarrTheme.colors.borderLight,
                    androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                )
                .padding(24.dp)
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionUp -> { if (focusedIdx > 0) focusedIdx--; true }
                        Key.DirectionDown -> { if (focusedIdx < installedApps.size) focusedIdx++; true }
                        Key.DirectionLeft -> {
                            val pkg = installedApps.getOrNull(focusedIdx)?.first
                            val pos = if (pkg != null) pinnedOrder.indexOf(pkg) else -1
                            if (pos > 0) {
                                val reordered = pinnedOrder.toMutableList()
                                reordered.removeAt(pos)
                                reordered.add(pos - 1, pkg!!)
                                pinnedOrder = reordered
                            }
                            true
                        }
                        Key.DirectionRight -> {
                            val pkg = installedApps.getOrNull(focusedIdx)?.first
                            val pos = if (pkg != null) pinnedOrder.indexOf(pkg) else -1
                            if (pos in 0 until pinnedOrder.size - 1) {
                                val reordered = pinnedOrder.toMutableList()
                                reordered.removeAt(pos)
                                reordered.add(pos + 1, pkg!!)
                                pinnedOrder = reordered
                            }
                            true
                        }
                        Key.Enter, Key.DirectionCenter -> {
                            if (focusedIdx < installedApps.size) {
                                val pkg = installedApps[focusedIdx].first
                                pinnedOrder = if (pinnedOrder.contains(pkg)) {
                                    (pinnedOrder - pkg).toMutableList()
                                } else {
                                    (pinnedOrder + pkg).toMutableList()
                                }
                            } else {
                                onSave(pinnedOrder)
                            }
                            true
                        }
                        Key.Back -> { onDismiss(); true }
                        else -> false
                    }
                }
        ) {
            Column {
                Text("Manage Apps Row", style = ArflixTypography.sectionTitle, color = TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp))
                Text("Enter to pin/unpin  ·  ◀ ▶ to reorder",
                    style = ArflixTypography.caption, color = TextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp))
                androidx.compose.foundation.lazy.LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).heightIn(min = 200.dp, max = 600.dp)
                ) {
                    itemsIndexed(installedApps) { idx, (pkg, label) ->
                        val pinPos = pinnedOrder.indexOf(pkg)
                        val isPinned = pinPos >= 0
                        val isFocused = idx == focusedIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isFocused) Ink.copy(alpha = 0.12f) else Color.Transparent,
                                    androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Order badge or empty checkbox placeholder
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPinned) {
                                    Text(
                                        text = "${pinPos + 1}",
                                        color = com.arflix.tv.ui.skin.LocalFocusBorderColorOverride.current
                                            ?: com.arflix.tv.ui.theme.XadarrTheme.colors.focusRing,
                                        style = ArflixTypography.caption.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    )
                                } else {
                                    androidx.compose.material3.Checkbox(
                                        checked = false,
                                        onCheckedChange = null,
                                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                                            uncheckedColor = TextSecondary.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label,
                                color = if (isPinned) TextPrimary else if (isFocused) TextPrimary else TextSecondary,
                                style = ArflixTypography.body)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (focusedIdx == installedApps.size) Ink.copy(alpha = 0.12f) else Color.Transparent,
                            androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("Save",
                        color = if (focusedIdx == installedApps.size) TextPrimary else TextSecondary,
                        style = ArflixTypography.body)
                }
            }
        }
    }
}

@Composable
private fun ManageServicesModal(
    railCatalog: com.arflix.tv.data.model.CatalogConfig,
    allCatalogs: List<com.arflix.tv.data.model.CatalogConfig>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val children = remember(railCatalog, allCatalogs) {
        allCatalogs.filter {
            it.kind == com.arflix.tv.data.model.CatalogKind.COLLECTION && it.collectionGroup == railCatalog.collectionGroup
        }.sortedBy { it.title.lowercase() }
    }
    var focusedIdx by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    LaunchedEffect(focusedIdx) {
        if (focusedIdx < children.size) listState.animateScrollToItem(focusedIdx)
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .fillMaxHeight(0.8f)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(glassOr(Color(0xFF1A1A2E)) { sheet })
                .padding(24.dp)
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionUp -> { if (focusedIdx > 0) focusedIdx--; true }
                        Key.DirectionDown -> { if (focusedIdx < children.size) focusedIdx++; true }
                        Key.Enter, Key.DirectionCenter -> {
                            if (focusedIdx < children.size) {
                                onToggle(children[focusedIdx].id)
                            } else {
                                onDismiss()
                            }
                            true
                        }
                        Key.Back -> { onDismiss(); true }
                        else -> false
                    }
                }
        ) {
            Column {
                Text(railCatalog.title, style = ArflixTypography.sectionTitle, color = TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp))
                Text("Enter to show/hide each service",
                    style = ArflixTypography.caption, color = TextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp))
                androidx.compose.foundation.lazy.LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).heightIn(min = 100.dp, max = 600.dp)
                ) {
                    itemsIndexed(children) { idx, svc ->
                        val isVisible = !svc.isHidden
                        val isFocused = idx == focusedIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isFocused) Ink.copy(alpha = 0.12f) else Color.Transparent,
                                    androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                tint = if (isVisible) Color(0xFF7C6AF7) else TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(svc.title,
                                color = if (isVisible) TextPrimary else if (isFocused) TextPrimary else TextSecondary,
                                style = ArflixTypography.body)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (focusedIdx == children.size) Ink.copy(alpha = 0.12f) else Color.Transparent,
                            androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("Done",
                        color = if (focusedIdx == children.size) TextPrimary else TextSecondary,
                        style = ArflixTypography.body)
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MobileCatalogChip(
    icon: ImageVector,
    label: String? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isDestructive) Color(0xFFDC2626).copy(alpha = 0.12f) else Ink.copy(alpha = 0.06f)
    val borderColor = if (isDestructive) Color(0xFFDC2626).copy(alpha = 0.4f) else Ink.copy(alpha = 0.12f)
    val contentColor = when {
        !enabled -> TextSecondary.copy(alpha = 0.3f)
        isDestructive -> Color(0xFFFF6B6B)
        else -> TextSecondary
    }
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(16.dp))
        if (label != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, style = ArflixTypography.caption, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CatalogActionChip(
    icon: ImageVector,
    isFocused: Boolean,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
    label: String? = null,
    onClick: () -> Unit = {}
) {
    // Support both D-pad focus AND touch pressed state
    var isPressed by remember { mutableStateOf(false) }
    val visualActive = isFocused || isPressed
    val bgColor = when {
        !enabled -> shade(0.4f)
        visualActive && isDestructive -> Color(0xFFDC2626)
        visualActive -> Color.White
        else -> Ink.copy(alpha = 0.08f)
    }
    val fgColor = when {
        !enabled -> Ink.copy(alpha = 0.5f)
        visualActive && isDestructive -> Color.White
        visualActive -> Color.Black
        else -> Ink.copy(alpha = 0.7f)
    }
    val shape = RoundedCornerShape(8.dp)
    if (label != null) {
        Row(
            modifier = Modifier
                .height(36.dp)
                .clickable(enabled = enabled, onClick = onClick)
                .background(bgColor, shape)
                .border(
                    width = if (visualActive) 1.5.dp else 1.dp,
                    color = if (visualActive) Ink.copy(alpha = 0.5f) else Ink.copy(alpha = 0.15f),
                    shape = shape
                )
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = label, color = fgColor, style = ArflixTypography.caption)
        }
    } else {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clickable(enabled = enabled, onClick = onClick)
                .background(bgColor, shape)
                .border(
                    width = if (visualActive) 1.5.dp else 1.dp,
                    color = if (visualActive) Ink.copy(alpha = 0.5f) else Ink.copy(alpha = 0.15f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StremioAddonsSettings(
    addons: List<com.arflix.tv.data.model.Addon> = emptyList(),
    focusedIndex: Int = -1,
    focusedActionIndex: Int = 0,
    onToggleAddon: (String) -> Unit = {},
    onDeleteAddon: (String) -> Unit = {},
    onAddCustomAddon: () -> Unit = {},
    webhookEnabled: Boolean = false,
    webhookUrls: List<com.arflix.tv.data.repository.WebhookUrlConfig> = emptyList(),
    webhookIntervalSeconds: Int = 30,
    webhookCompletionPercent: Int = 90,
    onToggleWebhook: () -> Unit = {},
    onWebhookUrlClick: (Int?) -> Unit = {},
    onCycleInterval: () -> Unit = {},
    onCompletionPercentClick: () -> Unit = {},
    neolinkUrl: String = "",
    onNeolinkUrlClick: () -> Unit = {},
    haUrl: String = "",
    onHaUrlClick: () -> Unit = {},
    haToken: String = "",
    onHaTokenClick: () -> Unit = {},
    onOpenSmartHomeClick: () -> Unit = {},
    maUrl: String = "",
    maUsername: String = "",
    maLoggedIn: Boolean = false,
    maLoginBusy: Boolean = false,
    maLoginError: String? = null,
    onMaUrlClick: () -> Unit = {},
    onMaLoginClick: () -> Unit = {},
    onOpenMusicClick: () -> Unit = {},
    groupBlacklistEnabled: Boolean = false,
    blacklistPath: String = "",
    onBlacklistPathClick: () -> Unit = {},
) {
    Column {
        Text(
            text = "STREMIO ADDONS",
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (addons.isEmpty()) {
            Text(
                text = "No addons installed",
                style = ArflixTypography.body,
                color = TextSecondary
            )
        } else {
            addons.forEachIndexed { index, addon ->
                val canDelete = !(addon.id == "opensubtitles" && addon.type == com.arflix.tv.data.model.AddonType.SUBTITLE)
                AddonRow(
                    addon = addon,
                    isFocused = focusedIndex == index,
                    focusedAction = if (focusedIndex == index) focusedActionIndex else -1,
                    canDelete = canDelete,
                    onToggle = { onToggleAddon(addon.id) },
                    onDelete = { onDeleteAddon(addon.id) },
                    modifier = Modifier.settingsFocusSlot(index)
                )
                if (index < addons.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Add custom addon button
        GlassFocusInk(focusedIndex == addons.size) {
            Row(
                modifier = Modifier
                    .settingsFocusSlot(addons.size)
                    .fillMaxWidth()
                    .clickable(onClick = onAddCustomAddon)
                    .settingsCardSurface(focusedIndex == addons.size, Pink)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = Pink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Add Addon",
                    style = ArflixTypography.button,
                    color = Pink
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "INTEGRATION SETTINGS",
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        SettingsRow(
            icon = Icons.Default.Sync,
            title = "Progress Webhook",
            subtitle = "POST playback events to a URL",
            value = if (webhookEnabled) "On" else "Off",
            isFocused = focusedIndex == addons.size + 1,
            onClick = onToggleWebhook,
            modifier = Modifier.settingsFocusSlot(addons.size + 1)
        )

        // Dynamic webhook URL rows
        webhookUrls.forEachIndexed { i, config ->
            Spacer(modifier = Modifier.height(12.dp))
            SettingsRow(
                icon = Icons.Default.Link,
                title = "Webhook URL ${i + 1}",
                subtitle = config.url,
                value = "${config.events.size} events",
                isFocused = focusedIndex == addons.size + 2 + i,
                onClick = { onWebhookUrlClick(i) },
                modifier = Modifier.settingsFocusSlot(addons.size + 2 + i)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Add Webhook URL button
        val addUrlIndex = addons.size + 2 + webhookUrls.size
        GlassFocusInk(focusedIndex == addUrlIndex) {
            Row(
                modifier = Modifier
                    .settingsFocusSlot(addUrlIndex)
                    .fillMaxWidth()
                    .clickable { onWebhookUrlClick(null) }
                    .settingsCardSurface(focusedIndex == addUrlIndex, Pink)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Pink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Add Webhook URL",
                    style = ArflixTypography.button,
                    color = Pink
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.Schedule,
            title = "Webhook Interval",
            subtitle = "How often to fire progress events",
            value = "${webhookIntervalSeconds}s",
            isFocused = focusedIndex == addons.size + 3 + webhookUrls.size,
            onClick = onCycleInterval,
            modifier = Modifier.settingsFocusSlot(addons.size + 3 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.CheckCircle,
            title = "Watched Threshold",
            subtitle = "Mark as watched at this progress %",
            value = "${webhookCompletionPercent}%",
            isFocused = focusedIndex == addons.size + 4 + webhookUrls.size,
            onClick = onCompletionPercentClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 4 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CAMERAS / NVR",
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        SettingsRow(
            icon = Icons.Default.Videocam,
            title = "Neolink NVR URL",
            subtitle = if (neolinkUrl.isNotBlank()) neolinkUrl else "Not configured — Cameras tab hidden",
            value = if (neolinkUrl.isNotBlank()) "Configured" else "—",
            isFocused = focusedIndex == addons.size + 5 + webhookUrls.size,
            onClick = onNeolinkUrlClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 5 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "HOME ASSISTANT",
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        SettingsRow(
            icon = Icons.Default.Home,
            title = "Home Assistant URL",
            subtitle = if (haUrl.isNotBlank()) haUrl else "Not configured — Smart Home hidden",
            value = if (haUrl.isNotBlank()) "Configured" else "—",
            isFocused = focusedIndex == addons.size + 6 + webhookUrls.size,
            onClick = onHaUrlClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 6 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.VpnKey,
            title = "Home Assistant Token",
            subtitle = if (haToken.isNotBlank()) "••••••••" else "Long-lived access token from your HA profile",
            value = if (haToken.isNotBlank()) "Configured" else "—",
            isFocused = focusedIndex == addons.size + 7 + webhookUrls.size,
            onClick = onHaTokenClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 7 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.ChevronRight,
            title = "Open Smart Home Status",
            subtitle = "Preview screen — entry point will move to a quick panel later",
            value = "View",
            isFocused = focusedIndex == addons.size + 8 + webhookUrls.size,
            onClick = onOpenSmartHomeClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 8 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "MUSIC ASSISTANT",
            style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        SettingsRow(
            icon = Icons.Default.Link,
            title = "Music Assistant Server",
            subtitle = maUrl.ifBlank { "Default: ${com.arflix.tv.music.MA_DEFAULT_URL}" },
            value = "Edit",
            isFocused = focusedIndex == addons.size + 9 + webhookUrls.size,
            onClick = onMaUrlClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 9 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.Person,
            title = "Music Assistant Login",
            subtitle = when {
                maLoginBusy -> "Logging in…"
                maLoginError != null -> maLoginError
                maLoggedIn && maUsername.isNotBlank() -> "Logged in as $maUsername"
                maLoggedIn -> "Logged in"
                else -> "Not logged in — your Music Assistant username and password"
            },
            value = if (maLoggedIn) "Change" else "Log in",
            isFocused = focusedIndex == addons.size + 10 + webhookUrls.size,
            onClick = onMaLoginClick,
            modifier = Modifier.settingsFocusSlot(addons.size + 10 + webhookUrls.size)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsRow(
            icon = Icons.Default.ChevronRight,
            title = "Open Music",
            subtitle = if (maLoggedIn) "Now playing, zones, queue and library" else "Log in first",
            value = if (maLoggedIn) "Open" else "",
            isFocused = focusedIndex == addons.size + 11 + webhookUrls.size,
            onClick = { if (maLoggedIn) onOpenMusicClick() },
            modifier = Modifier.settingsFocusSlot(addons.size + 11 + webhookUrls.size)
        )

        if (groupBlacklistEnabled) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "DISPATCHARR",
                style = ArflixTypography.caption.copy(fontSize = 12.sp, letterSpacing = 1.sp),
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            SettingsRow(
                icon = Icons.Default.Block,
                title = "Group Blacklist Path",
                subtitle = if (blacklistPath.isNotBlank()) blacklistPath else "Default: /data/dispatcharr_blacklist.txt",
                value = "Edit",
                isFocused = focusedIndex == addons.size + 12 + webhookUrls.size,
                onClick = onBlacklistPathClick,
                modifier = Modifier.settingsFocusSlot(addons.size + 12 + webhookUrls.size)
            )
        }
    }
}

@Composable
private fun AddonStatusChip(
    text: String,
    background: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = ArflixTypography.caption.copy(fontSize = 11.sp),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun AddonRow(
    addon: com.arflix.tv.data.model.Addon,
    isFocused: Boolean,
    focusedAction: Int = -1,
    canDelete: Boolean = true,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToggleFocused = isFocused && focusedAction == 0
    val isDeleteFocused = canDelete && isFocused && focusedAction == 1
    val isEnabled = addon.isEnabled
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)

    GlassFocusInk(isFocused) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .settingsCardSurface(isFocused, focusRingColor)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Pink.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Widgets,
                        contentDescription = null,
                        tint = Pink,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = addon.name,
                        style = ArflixTypography.cardTitle,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = addon.description,
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AddonStatusChip(
                            text = "Installed",
                            background = Color(0xFF2563EB).copy(alpha = 0.18f),
                            textColor = Color(0xFF93C5FD)
                        )
                        AddonStatusChip(
                            text = if (isEnabled) "Enabled" else "Disabled",
                            background = if (isEnabled) SuccessGreen.copy(alpha = 0.18f) else Ink.copy(alpha = 0.08f),
                            textColor = if (isEnabled) SuccessGreen else TextSecondary
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .border(
                            width = if (isToggleFocused) 2.dp else 0.dp,
                            color = if (isToggleFocused) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(13.dp)
                        )
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(26.dp)
                            .background(
                                color = if (isEnabled) SuccessGreen else Ink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(13.dp)
                            )
                            .padding(3.dp),
                        contentAlignment = if (isEnabled) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    color = Color.White,
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                    }
                }

                if (canDelete) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onDelete() }
                            .background(
                                color = if (isDeleteFocused) Color(0xFFEF4444) else Ink.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = if (isDeleteFocused) 2.dp else 0.dp,
                                color = if (isDeleteFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete addon",
                            tint = if (isDeleteFocused) Color.White else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AccountsSettings(
    isTraktAuthenticated: Boolean,
    traktCode: String?,
    traktUrl: String?,
    isTraktAuthStarting: Boolean,
    isTraktPolling: Boolean,
    isForceCloudSyncing: Boolean,
    isSelfUpdateSupported: Boolean,
    updateStatus: com.arflix.tv.updater.UpdateStatus,
    focusedIndex: Int,
    onConnectTrakt: () -> Unit,
    onCancelTrakt: () -> Unit,
    onDisconnectTrakt: () -> Unit,
    onForceCloudSync: () -> Unit,
    onSwitchProfile: () -> Unit,
    onCheckUpdates: () -> Unit,
    onInstallUpdate: () -> Unit,
    onClearCache: () -> Unit,
    syncServerUrl: String = "",
    onSyncServerUrlClick: () -> Unit = {},
    driveAccountName: String? = null,
    onDriveClick: () -> Unit = {},
    episeerrUrl: String = "",
    onEpiseerrUrlClick: () -> Unit = {},
    tmdbApiKey: String = "",
    onTmdbApiKeyClick: () -> Unit = {},
    traktClientId: String = "",
    onTraktClientIdClick: () -> Unit = {},
    traktClientSecret: String = "",
    onTraktClientSecretClick: () -> Unit = {},
) {
    Column {
        Text(
            text = stringResource(R.string.accounts),
            style = ArflixTypography.sectionTitle,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Trakt removed (Joe, 2026-10-05: "nuke trakt"); see TRAKT_ENABLED.
        SettingsActionRow(
            title = stringResource(R.string.force_cloud_sync),
            description = if (isForceCloudSyncing) {
                "Syncing now"
            } else {
                "Push local state to sync server, then pull latest"
            },
            actionLabel = if (isForceCloudSyncing) "SYNCING" else "SYNC",
            isFocused = focusedIndex == 0,
            onClick = { if (!isForceCloudSyncing) onForceCloudSync() },
            modifier = Modifier.settingsFocusSlot(0)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionRow(
            title = stringResource(R.string.app_update),
            description = when {
                !isSelfUpdateSupported -> "This install is managed by the Play Store"
                updateStatus is com.arflix.tv.updater.UpdateStatus.ReadyToInstall -> "Latest update downloaded and ready to install"
                updateStatus is com.arflix.tv.updater.UpdateStatus.Checking -> "Checking GitHub Releases for a newer APK"
                updateStatus is com.arflix.tv.updater.UpdateStatus.UpdateAvailable -> "Update available: ${updateStatus.update.title.ifBlank { updateStatus.update.tag }}"
                updateStatus is com.arflix.tv.updater.UpdateStatus.Success -> "You already have the latest Xadarr version"
                else -> "Check GitHub Releases for the latest Xadarr APK"
            },
            actionLabel = when {
                !isSelfUpdateSupported -> "PLAY"
                updateStatus is com.arflix.tv.updater.UpdateStatus.ReadyToInstall -> "INSTALL"
                updateStatus is com.arflix.tv.updater.UpdateStatus.Checking -> "CHECKING"
                updateStatus is com.arflix.tv.updater.UpdateStatus.UpdateAvailable -> "UPDATE"
                else -> "CHECK"
            },
            isFocused = focusedIndex == 1,
            onClick = {
                if (updateStatus is com.arflix.tv.updater.UpdateStatus.ReadyToInstall) onInstallUpdate() else onCheckUpdates()
            },
            modifier = Modifier.settingsFocusSlot(1)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.Cloud,
            title = "Sync Server URL",
            subtitle = "Xadarr setup server — enter after installing to sync all settings",
            value = if (syncServerUrl.isBlank()) "Not set" else "Set",
            isFocused = focusedIndex == 2,
            onClick = onSyncServerUrlClick,
            modifier = Modifier.settingsFocusSlot(2)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.CloudSync,
            title = "Google Drive Sync",
            subtitle = "Backup and restore settings across devices using your Google account",
            value = if (driveAccountName != null) driveAccountName else "Not connected",
            isFocused = focusedIndex == 3,
            onClick = onDriveClick,
            modifier = Modifier.settingsFocusSlot(3)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.Cloud,
            title = "Episeerr URL",
            subtitle = "Direct URL to your Episeerr instance for rule management",
            value = if (episeerrUrl.isBlank()) "Not set" else "Set",
            isFocused = focusedIndex == 4,
            onClick = onEpiseerrUrlClick,
            modifier = Modifier.settingsFocusSlot(4)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionRow(
            title = "Clear image cache",
            description = "Wipe cached posters, backdrops and category data so everything reloads fresh",
            actionLabel = "CLEAR",
            isFocused = focusedIndex == 5,
            onClick = onClearCache,
            modifier = Modifier.settingsFocusSlot(5)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SettingsRow(
            icon = Icons.Default.VpnKey,
            title = "TMDB API Key",
            subtitle = "Can also be set via the xadarr-server web UI",
            value = if (tmdbApiKey.isBlank()) "Not set" else "Set",
            isFocused = focusedIndex == 6,
            onClick = onTmdbApiKeyClick,
            modifier = Modifier.settingsFocusSlot(6)
        )


    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AccountActionRow(
    title: String,
    description: String,
    actionLabel: String,
    isEnabled: Boolean,
    isFocused: Boolean
) {
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)
    GlassFocusInk(isFocused) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardSurface(isFocused, focusRingColor)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ArflixTypography.cardTitle,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        if (isEnabled) Pink.copy(alpha = 0.2f) else Ink.copy(alpha = 0.1f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Default.LinkOff else Icons.Default.Link,
                    contentDescription = null,
                    tint = if (isEnabled) Pink else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = actionLabel.uppercase(),
                    style = ArflixTypography.label,
                    color = if (isEnabled) Pink else TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsActionRow(
    title: String,
    description: String,
    actionLabel: String,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)
    GlassFocusInk(isFocused) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .settingsCardSurface(isFocused, focusRingColor)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ArflixTypography.cardTitle,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = ArflixTypography.caption,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        Pink.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Pink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = actionLabel.uppercase(),
                    style = ArflixTypography.label,
                    color = Pink
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AccountRow(
    name: String,
    description: String,
    isConnected: Boolean,
    isWorking: Boolean,
    authCode: String?,
    authUrl: String?,
    isFocused: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    expirationText: String? = null
) {
    val focusRingColor = resolveFocusBorderColor(fallback = Pink)
    GlassFocusInk(isFocused) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clickable(enabled = !isWorking) {
                    if (isConnected) onDisconnect() else onConnect()
                }
                .settingsCardSurface(isFocused, focusRingColor)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = ArflixTypography.cardTitle,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = description,
                        style = ArflixTypography.caption,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            
                if (isConnected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(SuccessGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.connected).uppercase(),
                            style = ArflixTypography.label,
                            color = SuccessGreen
                        )
                    }
                } else if (isWorking) {
                    LoadingIndicator(
                        color = Pink,
                        size = 24.dp,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Pink.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = Pink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.connect).uppercase(),
                            style = ArflixTypography.label,
                            color = Pink
                        )
                    }
                }
            }
        
            // Show expiration date when connected
            if (isConnected && expirationText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = expirationText,
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }

            // Show auth code when polling
            if (!isConnected && isWorking && !authCode.isNullOrBlank() && !authUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Go to: $authUrl",
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.enter_code),
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .background(Pink.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                            .border(1.dp, Pink.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = authCode,
                            style = ArflixTypography.label,
                            color = Pink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.loading_label),
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Data class for input field
 */
data class InputField(
    val label: String,
    val value: String,
    val placeholder: String = "",
    val isSecret: Boolean = false,
    val singleLine: Boolean = true,
    val onValueChange: (String) -> Unit
)

private fun IptvPlaylistEntry.settingsEpgInput(): String {
    return (epgUrls.orEmpty().ifEmpty { listOf(epgUrl) })
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString("\n")
}

private fun splitSettingsEpgInput(raw: String): List<String> {
    return raw
        .split('\n', '\r', ',', ';', '|')
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
}

/**
 * Input modal for text entry (custom addon URL, API keys, etc.)
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun InputModalLegacy(
    title: String,
    fields: List<InputField>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    // Track which element is focused: 0 to fields.size-1 = text fields, fields.size = paste button, fields.size+1 = cancel, fields.size+2 = confirm
    var focusedIndex by remember { mutableIntStateOf(0) } // Start on first text field
    val totalItems = fields.size + 3 // fields + paste + cancel + confirm

    // Create focus requesters for each text field
    val fieldFocusRequesters = remember { fields.map { FocusRequester() } }

    // Clipboard manager for paste functionality
    val clipboardManager = LocalClipboardManager.current

    // Request focus on first field when modal opens
    LaunchedEffect(Unit) {
        if (fieldFocusRequesters.isNotEmpty()) {
            fieldFocusRequesters[0].requestFocus()
        }
    }

    // Request focus when focusedIndex changes to a text field
    LaunchedEffect(focusedIndex) {
        if (focusedIndex < fields.size && focusedIndex >= 0) {
            fieldFocusRequesters[focusedIndex].requestFocus()
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .width(550.dp)
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(32.dp)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (focusedIndex > 0) {
                                        focusedIndex--
                                    }
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (focusedIndex < totalItems - 1) {
                                        focusedIndex++
                                    }
                                    true
                                }
                                Key.DirectionLeft -> {
                                    if (focusedIndex == fields.size + 2) {
                                        focusedIndex = fields.size + 1
                                    }
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (focusedIndex == fields.size + 1) {
                                        focusedIndex = fields.size + 2
                                    }
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    when {
                                        focusedIndex == fields.size -> {
                                            val clipboardText = clipboardManager.getText()?.text
                                            // Paste into URL field (index 1) when available
                                            val targetIndex = if (fields.size > 1) 1 else 0
                                            if (clipboardText != null && fields.size > targetIndex) {
                                                fields[targetIndex].onValueChange(clipboardText)
                                            }
                                            true
                                        }
                                        focusedIndex == fields.size + 1 -> {
                                            onDismiss()
                                            true
                                        }
                                        focusedIndex == fields.size + 2 -> {
                                            onConfirm()
                                            true
                                        }
                                        else -> false
                                    }
                                }
                                else -> false
                            }
                        } else false
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Text(
                text = title,
                style = ArflixTypography.sectionTitle,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Input fields
            fields.forEachIndexed { index, field ->
                val isFocused = focusedIndex == index

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = field.label,
                        style = ArflixTypography.caption,
                        color = if (isFocused) Pink else TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    androidx.compose.material3.TextField(
                        value = field.value,
                        onValueChange = field.onValueChange,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Enter ${field.label.lowercase()}...",
                                color = TextSecondary.copy(alpha = 0.5f)
                            )
                        },
                        textStyle = ArflixTypography.body.copy(color = TextPrimary),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Ink.copy(alpha = 0.1f),
                            unfocusedContainerColor = Ink.copy(alpha = 0.05f),
                            focusedIndicatorColor = Pink,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Pink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(fieldFocusRequesters[index])
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused) resolveFocusBorderColor(fallback = Pink) else Ink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }

                if (index < fields.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Paste button
            val isPasteFocused = focusedIndex == fields.size
            val pasteFocusRingColor = resolveFocusBorderColor(fallback = Pink)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (isPasteFocused) Ink.copy(alpha = 0.15f) else Ink.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = if (isPasteFocused) 2.dp else 0.dp,
                        color = if (isPasteFocused) pasteFocusRingColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentPaste,
                    contentDescription = "Paste",
                    tint = if (isPasteFocused) Pink else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Paste from Clipboard",
                    style = ArflixTypography.button,
                    color = if (isPasteFocused) Pink else TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cancel button
                val isCancelFocused = focusedIndex == fields.size + 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isCancelFocused) Ink.copy(alpha = 0.2f) else Ink.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (isCancelFocused) 2.dp else 0.dp,
                            color = if (isCancelFocused) Pink else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tr("Cancel"),
                        style = ArflixTypography.button,
                        color = if (isCancelFocused) TextPrimary else TextSecondary
                    )
                }

                // Confirm button
                val isConfirmFocused = focusedIndex == fields.size + 2
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isConfirmFocused) SuccessGreen else Pink.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (isConfirmFocused) 2.dp else 0.dp,
                            color = if (isConfirmFocused) SuccessGreen.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tr("Confirm"),
                        style = ArflixTypography.button,
                        color = Color.White
                    )
                }
            }

            // Hint text
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Press Enter to select • Navigate with D-pad",
                style = ArflixTypography.caption,
                color = TextSecondary.copy(alpha = 0.5f)
            )
            }
        }
    }
}

/**
 * TV IME-safe input modal.
 * - D-pad navigation is handled by the dialog container
 * - Keyboard opens only on OK/Click on a field
 * - Back closes the keyboard first (doesn't dismiss), second Back dismisses
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun InputModal(
    title: String,
    supportingText: String? = null,
    fields: List<InputField>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var focusedIndex by remember(title, fields.size) { mutableIntStateOf(0) }
    val totalItems = fields.size + 3 // inputs + paste + cancel + confirm
    val formMaxHeight = when {
        fields.size >= 5 -> 280.dp
        fields.size >= 4 -> 260.dp
        else -> 290.dp
    }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val view = LocalView.current
    val modalFocusRequester = remember { FocusRequester() }
    val formScrollState = rememberScrollState()

    val editTextRefs = remember { MutableList<EditText?>(fields.size) { null } }

    fun anyEditTextFocused(): Boolean = editTextRefs.any { it?.hasFocus() == true }

    fun hideKeyboardAll() {
        val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        editTextRefs.forEach { edit ->
            if (edit != null) {
                imm?.hideSoftInputFromWindow(edit.windowToken, 0)
                edit.clearFocus()
                runCatching { imm?.restartInput(edit) }
            }
        }
        view.requestFocus()
    }

    fun showKeyboardFor(index: Int) {
        val edit = editTextRefs.getOrNull(index) ?: return
        val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        edit.post {
            edit.requestFocus()
            val shown = imm?.showSoftInput(edit, InputMethodManager.SHOW_IMPLICIT) ?: false
            if (!shown) imm?.showSoftInput(edit, InputMethodManager.SHOW_FORCED)
        }
    }

    LaunchedEffect(title, fields.size) {
        // Ensure D-pad events always start from the dialog on all TV devices.
        modalFocusRequester.requestFocus()
    }

    // Auto-scroll the form so the focused field stays in view when D-pad navigates.
    // Each field is ~86dp tall (label 22dp + spacer 6dp + edittext 48dp + spacing 12dp).
    // Scroll proportionally so the active field sits roughly in the middle of the viewport.
    LaunchedEffect(focusedIndex) {
        if (focusedIndex in 0 until fields.size) {
            val approxFieldHeightPx = 260 // rough pixels per field at typical density
            val targetScroll = (focusedIndex * approxFieldHeightPx).coerceAtLeast(0)
            runCatching { formScrollState.animateScrollTo(targetScroll) }
        } else if (focusedIndex >= fields.size) {
            // Focused on paste/cancel/confirm — scroll form to end so it's not blocking
            runCatching { formScrollState.animateScrollTo(formScrollState.maxValue) }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = {
            hideKeyboardAll()
            onDismiss()
        },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(
            onDismiss = {
                hideKeyboardAll()
                onDismiss()
            }
        ) {
            Column(
                modifier = Modifier
                    .then(
                        if (LocalDeviceType.current.isTouchDevice()) Modifier.fillMaxWidth(0.92f).widthIn(max = 600.dp)
                        else Modifier.width(560.dp)
                    )
                    .navigationBarsPadding()
                    .imePadding()
                    .heightIn(max = 560.dp)
                    .background(BackgroundElevated, RoundedCornerShape(14.dp))
                    .border(1.dp, Ink.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(horizontal = if (LocalDeviceType.current.isTouchDevice()) 16.dp else 20.dp, vertical = 18.dp)
                    .focusRequester(modalFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    if (anyEditTextFocused()) {
                                        hideKeyboardAll()
                                    } else {
                                        hideKeyboardAll()
                                        onDismiss()
                                    }
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (focusedIndex > 0) {
                                        if (focusedIndex < fields.size) hideKeyboardAll()
                                        focusedIndex--
                                    }
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (focusedIndex < totalItems - 1) {
                                        if (focusedIndex < fields.size) hideKeyboardAll()
                                        focusedIndex++
                                    }
                                    true
                                }
                                Key.DirectionLeft -> {
                                    if (focusedIndex == fields.size + 2) focusedIndex = fields.size + 1
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (focusedIndex == fields.size + 1) focusedIndex = fields.size + 2
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    when {
                                        focusedIndex in 0 until fields.size -> {
                                            showKeyboardFor(focusedIndex)
                                            true
                                        }
                                        focusedIndex == fields.size -> {
                                            val clipboardText = clipboardManager.getText()?.text
                                            // Paste into the URL/server/host field when present,
                                            // otherwise fall back to the historical second field.
                                            val targetIndex = fields.indexOfFirst { field ->
                                                field.label.contains("url", ignoreCase = true) ||
                                                    field.label.contains("server", ignoreCase = true) ||
                                                    field.label.contains("host", ignoreCase = true)
                                            }.takeIf { it >= 0 } ?: if (fields.size > 1) 1 else 0
                                            val target = fields.getOrNull(targetIndex)
                                            if (clipboardText != null && target != null) {
                                                target.onValueChange(clipboardText)
                                                // Also update the EditText directly to keep in sync
                                                editTextRefs.getOrNull(targetIndex)?.let { edit ->
                                                    edit.setText(clipboardText)
                                                    edit.clearFocus()
                                                }
                                            }
                                            // Ensure Compose focus stays on the modal for D-pad nav
                                            modalFocusRequester.requestFocus()
                                            true
                                        }
                                        focusedIndex == fields.size + 1 -> {
                                            hideKeyboardAll()
                                            onDismiss()
                                            true
                                        }
                                        focusedIndex == fields.size + 2 -> {
                                            hideKeyboardAll()
                                            onConfirm()
                                            true
                                        }
                                        else -> false
                                    }
                                }
                                else -> false
                            }
                        } else false
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Text(
                    text = if (LocalDeviceType.current.isTouchDevice()) {
                        "Tap a field to edit, then tap Confirm"
                    } else {
                        "Use D-pad to move, press OK to edit a field"
                    },
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.75f),
                    modifier = Modifier.padding(top = 2.dp, bottom = if (supportingText == null) 12.dp else 4.dp)
                )
                if (supportingText != null) {
                    Text(
                        text = supportingText,
                        style = ArflixTypography.caption,
                        color = TextSecondary.copy(alpha = 0.68f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = formMaxHeight)
                        .verticalScroll(formScrollState)
                ) {
                    fields.forEachIndexed { index, field ->
                        val isFocused = focusedIndex == index

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(
                                            if (isFocused) Pink.copy(alpha = 0.20f) else Ink.copy(alpha = 0.08f),
                                            RoundedCornerShape(11.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isFocused) Pink else Ink.copy(alpha = 0.12f),
                                            RoundedCornerShape(11.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = ArflixTypography.caption,
                                        color = if (isFocused) Pink else TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = field.label,
                                    style = ArflixTypography.caption,
                                    color = if (isFocused) Pink else TextSecondary
                                )
                            }

                            val regexFieldFocusColor = resolveFocusBorderColor(fallback = Pink)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Ink.copy(alpha = if (isFocused) 0.12f else 0.05f), RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isFocused) 2.dp else 1.dp,
                                        color = if (isFocused) regexFieldFocusColor else Ink.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(2.dp)
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        EditText(ctx).apply {
                                            editTextRefs[index] = this
                                            setText(field.value)
                                            setTextColor(android.graphics.Color.WHITE)
                                            setHintTextColor(android.graphics.Color.GRAY)
                                            hint = field.placeholder.ifBlank { "Enter ${field.label.lowercase()}..." }
                                            textSize = 16f
                                            background = null
                                            setPadding(20, 14, 20, 14)
                                            isSingleLine = field.singleLine
                                            setHorizontallyScrolling(field.singleLine)
                                            minLines = if (field.singleLine) 1 else 3
                                            maxLines = if (field.singleLine) 1 else 5
                                            isFocusable = true
                                            isFocusableInTouchMode = true

                                            val isPasswordField = field.isSecret || field.label.contains("password", ignoreCase = true)
                                            val isLikelyUrlField =
                                                field.label.contains("url", ignoreCase = true) ||
                                                    field.label.contains("m3u", ignoreCase = true) ||
                                                    field.label.contains("epg", ignoreCase = true) ||
                                                    field.label.contains("server", ignoreCase = true)
                                            inputType = if (isPasswordField) {
                                                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                                            } else if (isLikelyUrlField) {
                                                (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI) or
                                                    if (field.singleLine) 0 else InputType.TYPE_TEXT_FLAG_MULTI_LINE
                                            } else {
                                                InputType.TYPE_CLASS_TEXT or
                                                    if (field.singleLine) 0 else InputType.TYPE_TEXT_FLAG_MULTI_LINE
                                            }
                                            if (isPasswordField) {
                                                transformationMethod = PasswordTransformationMethod.getInstance()
                                            }

                                            doAfterTextChanged { editable ->
                                                field.onValueChange(editable?.toString() ?: "")
                                            }

                                            // Sync Compose focusedIndex when this EditText gains native focus
                                            // (prevents Bug 25: clicking one field opens another)
                                            setOnFocusChangeListener { _, hasFocus ->
                                                if (hasFocus && focusedIndex != index) {
                                                    focusedIndex = index
                                                }
                                            }

                                            // Forward D-pad events to Compose navigation instead of letting EditText consume them
                                            setOnKeyListener { v, keyCode, event ->
                                                if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                                                    when (keyCode) {
                                                        android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                            val imm = ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                                            imm?.hideSoftInputFromWindow(windowToken, 0)
                                                            clearFocus()
                                                            focusedIndex = (index + 1).coerceAtMost(totalItems - 1)
                                                            modalFocusRequester.requestFocus()
                                                            true
                                                        }
                                                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                                                            if (index > 0) {
                                                                val imm = ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                                                imm?.hideSoftInputFromWindow(windowToken, 0)
                                                                clearFocus()
                                                                focusedIndex = index - 1
                                                                modalFocusRequester.requestFocus()
                                                            }
                                                            true
                                                        }
                                                        android.view.KeyEvent.KEYCODE_BACK -> {
                                                            val imm = ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                                            imm?.hideSoftInputFromWindow(windowToken, 0)
                                                            clearFocus()
                                                            modalFocusRequester.requestFocus()
                                                            true
                                                        }
                                                        else -> false
                                                    }
                                                } else false
                                            }

                                            setOnEditorActionListener { _, actionId, _ ->
                                                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                                                    val imm = ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                                    imm?.hideSoftInputFromWindow(windowToken, 0)
                                                    clearFocus()
                                                    // Return focus to Compose so D-pad navigation works
                                                    modalFocusRequester.requestFocus()
                                                    true
                                                } else false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    update = { editText ->
                                        val current = editText.text?.toString().orEmpty()
                                        if (current != field.value) {
                                            editText.setText(field.value)
                                            editText.setSelection(field.value.length)
                                        }
                                    }
                                )
                            }

                            if (index < fields.size - 1) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val isPasteFocused = focusedIndex == fields.size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            color = if (isPasteFocused) Color.White else shade(0.82f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isPasteFocused) Color.White else Ink.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            val clipboardText = clipboardManager.getText()?.text
                            // Paste into the URL field (index 1) when available,
                            // otherwise fall back to the first field.
                            val targetIndex = if (fields.size > 1) 1 else 0
                            val target = fields.getOrNull(targetIndex)
                            if (clipboardText != null && target != null) {
                                target.onValueChange(clipboardText)
                                editTextRefs.getOrNull(targetIndex)?.let { edit ->
                                    edit.setText(clipboardText)
                                }
                            }
                        }
                        .padding(vertical = 11.dp, horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = "Paste",
                        tint = if (isPasteFocused) Color.Black else Ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Paste from Clipboard",
                        style = ArflixTypography.button,
                        color = if (isPasteFocused) Color.Black else Ink
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isCancelFocused = focusedIndex == fields.size + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                color = if (isCancelFocused) Color.White else shade(0.82f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCancelFocused) Color.White else Ink.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                hideKeyboardAll()
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("Cancel"),
                            style = ArflixTypography.button,
                            color = if (isCancelFocused) Color.Black else Ink
                        )
                    }

                    val isConfirmFocused = focusedIndex == fields.size + 2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                color = if (isConfirmFocused) Color.White else shade(0.82f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isConfirmFocused) Color.White else Ink.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                hideKeyboardAll()
                                onConfirm()
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("Confirm"),
                            style = ArflixTypography.button,
                            color = if (isConfirmFocused) Color.Black else Ink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (LocalDeviceType.current.isTouchDevice()) "Tap a field to edit, tap Confirm when done" else "OK: edit/select \u2022 Back: close keyboard first",
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.56f)
                    )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SubtitlePickerModal(
    title: String,
    options: List<String>,
    selected: String,
    focusedIndex: Int,
    onFocusChange: (Int) -> Unit,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val safeIndex = focusedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))

    LaunchedEffect(safeIndex) {
        if (options.isNotEmpty()) {
            listState.animateScrollToItem(safeIndex)
        }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .then(
                        if (LocalDeviceType.current.isTouchDevice()) Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp)
                        else Modifier.width(520.dp)
                    )
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(if (LocalDeviceType.current.isTouchDevice()) 20.dp else 28.dp)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (safeIndex > 0) onFocusChange(safeIndex - 1)
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (safeIndex < options.size - 1) onFocusChange(safeIndex + 1)
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    if (options.isNotEmpty()) {
                                        onSelect(options[safeIndex])
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
            ) {
                Text(
                    text = title,
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    state = listState,
                    modifier = Modifier.heightIn(max = 360.dp).xadarrDpadFocusGroup()
                ) {
                    itemsIndexed(options) { index, option ->
                        val isFocused = index == safeIndex
                        val isSelected = option.equals(selected, ignoreCase = true)
                        val optionFocusColor = resolveFocusBorderColor(fallback = Pink)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isFocused) Ink.copy(alpha = 0.12f) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) optionFocusColor else Ink.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelect(option) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                style = ArflixTypography.body,
                                color = if (isFocused) TextPrimary else TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Press Enter to select",
                    style = ArflixTypography.caption,
                    color = TextSecondary.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** All TMDB-supported languages as (code, displayName) pairs. */
@Composable
private fun UiModeWarningDialog(
    nextMode: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var focusedIndex by remember { mutableIntStateOf(0) } // 0 = Confirm, 1 = Cancel
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ModalScrim(onDismiss = onDismiss) {
            Column(
                modifier = Modifier
                    .then(
                        if (LocalDeviceType.current.isTouchDevice()) Modifier.fillMaxWidth(0.92f).widthIn(max = 400.dp)
                        else Modifier.width(400.dp)
                    )
                    .background(BackgroundElevated, RoundedCornerShape(16.dp))
                    .padding(if (LocalDeviceType.current.isTouchDevice()) 20.dp else 28.dp)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Back, Key.Escape -> {
                                    onDismiss()
                                    true
                                }
                                Key.DirectionLeft -> {
                                    if (focusedIndex > 0) focusedIndex--
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (focusedIndex < 1) focusedIndex++
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    if (focusedIndex == 0) onConfirm() else onDismiss()
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
            ) {
                Text(
                    text = "Change UI Mode",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                val modeString = when (nextMode) {
                    "tv" -> "TV"
                    "tablet" -> "Tablet"
                    "phone" -> "Phone"
                    else -> "Auto"
                }

                Text(
                    text = "Are you sure you want to change the UI mode to $modeString?",
                    style = ArflixTypography.body,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val isConfirmFocused = focusedIndex == 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isConfirmFocused) SuccessGreen else SuccessGreen.copy(alpha = 0.6f)
                            )
                            .clickable { onConfirm() }
                            .border(
                                width = if (isConfirmFocused) 2.dp else 0.dp,
                                color = if (isConfirmFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("Confirm"),
                            style = ArflixTypography.button,
                            color = Color.White
                        )
                    }

                    val isCancelFocused = focusedIndex == 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isCancelFocused) Ink.copy(alpha = 0.2f) else Ink.copy(alpha = 0.1f)
                            )
                            .clickable { onDismiss() }
                            .border(
                                width = if (isCancelFocused) 2.dp else 0.dp,
                                color = if (isCancelFocused) Pink else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("Cancel"),
                            style = ArflixTypography.button,
                            color = if (isCancelFocused) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun lanSyncRelativeTime(ts: Long): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 60_000L -> "just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
        else -> "${diff / 86_400_000L}d ago"
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun WatchlistApiPortDialog(
    currentPort: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentPort) { mutableStateOf(currentPort.toString()) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(400.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = "LAN Sync Port", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Port for the LAN sync server (1024–65535).",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter { c -> c.isDigit() }.take(5) },
                    placeholder = { Text("${com.arflix.tv.server.WebAppServer.DEFAULT_PORT}") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Done
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onDone = {
                            val port = value.toIntOrNull()?.coerceIn(1024, 65535)
                                ?: com.arflix.tv.server.WebAppServer.DEFAULT_PORT
                            onSave(port)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TextPrimary,
                        unfocusedBorderColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.TextButton(
                        onClick = {
                            val port = value.toIntOrNull()?.coerceIn(1024, 65535)
                                ?: com.arflix.tv.server.WebAppServer.DEFAULT_PORT
                            onSave(port)
                        }
                    ) {
                        Text("Save", color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun WebhookCompletionPercentDialog(
    currentValue: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue.toString()) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(360.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = "Watched Threshold", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mark item as watched when playback reaches this percentage (50–99%).",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter { c -> c.isDigit() }.take(2) },
                    placeholder = { Text("90") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Done
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onDone = {
                            val pct = value.toIntOrNull()?.coerceIn(50, 99) ?: 90
                            onSave(pct)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.TextButton(
                        onClick = {
                            val pct = value.toIntOrNull()?.coerceIn(50, 99) ?: 90
                            onSave(pct)
                        }
                    ) {
                        Text("Save", color = Pink)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun WebhookUrlDialog(
    currentValue: String,
    currentEvents: Set<String> = com.arflix.tv.data.repository.ALL_WEBHOOK_EVENTS,
    onSave: (String, Set<String>) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    var selectedEvents by remember(currentEvents) { mutableStateOf(currentEvents.toMutableSet() as Set<String>) }
    val inputFocusRequester = remember { FocusRequester() }

    val eventOptions = listOf(
        "start" to "Playback Start",
        "pause" to "Pause",
        "resume" to "Resume",
        "stop" to "Stop",
        "progress" to "Progress",
        "watchlist.add" to "Watchlist Add",
        "watchlist.remove" to "Watchlist Remove",
    )

    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(520.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(
                    text = if (onDelete != null) "Edit Webhook URL" else "Add Webhook URL",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "POST to this URL for each selected event type.",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text("https://your-server/webhook", color = TextSecondary.copy(alpha = 0.4f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Event checkboxes — two columns
                Text(text = "Events", style = ArflixTypography.caption, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val col1 = eventOptions.take(4)
                    val col2 = eventOptions.drop(4)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        col1.forEach { (key, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedEvents = if (key in selectedEvents) selectedEvents - key else selectedEvents + key
                                }.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Checkbox(
                                    checked = key in selectedEvents,
                                    onCheckedChange = { checked ->
                                        selectedEvents = if (checked) selectedEvents + key else selectedEvents - key
                                    },
                                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                                        checkedColor = Pink,
                                        checkmarkColor = androidx.compose.ui.graphics.Color.White,
                                        uncheckedColor = TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = label, style = ArflixTypography.caption, color = TextPrimary)
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        col2.forEach { (key, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedEvents = if (key in selectedEvents) selectedEvents - key else selectedEvents + key
                                }.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.Checkbox(
                                    checked = key in selectedEvents,
                                    onCheckedChange = { checked ->
                                        selectedEvents = if (checked) selectedEvents + key else selectedEvents - key
                                    },
                                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                                        checkedColor = Pink,
                                        checkmarkColor = androidx.compose.ui.graphics.Color.White,
                                        uncheckedColor = TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = label, style = ArflixTypography.caption, color = TextPrimary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val cancelFocus = remember { FocusRequester() }
                    val saveFocus = remember { FocusRequester() }
                    if (onDelete != null) {
                        Surface(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f).pointerInput(Unit) {
                                detectTapGestures(onTap = { onDelete() })
                            },
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFFCC0000).copy(alpha = 0.15f),
                                focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFCC0000).copy(alpha = 0.25f)
                            ),
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                            border = ClickableSurfaceDefaults.border(
                                border = androidx.tv.material3.Border(
                                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFCC0000).copy(alpha = 0.4f))
                                )
                            )
                        ) {
                            Text(
                                text = "Delete",
                                modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = androidx.compose.ui.graphics.Color(0xFFFF4444)
                            )
                        }
                    } else {
                        Surface(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).focusRequester(cancelFocus).pointerInput(Unit) {
                                detectTapGestures(onTap = { onDismiss() })
                            },
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = BackgroundElevated,
                                focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                            ),
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                            border = ClickableSurfaceDefaults.border(
                                border = androidx.tv.material3.Border(
                                    border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                                )
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.cancel),
                                modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        onClick = { onSave(value, selectedEvents) },
                        modifier = Modifier.weight(1f).focusRequester(saveFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onSave(value, selectedEvents) })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Pink.copy(alpha = 0.15f),
                            focusedContainerColor = Pink.copy(alpha = 0.25f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Pink.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Pink
                        )
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(150)
                        inputFocusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

// Mobile-only, so unlike WebhookUrlDialog above this doesn't need the TV D-pad
// Surface/ClickableSurfaceDefaults treatment — a plain Material3 AlertDialog is enough.
@Composable
private fun BookmarkDialog(
    currentName: String,
    currentUrl: String,
    currentIcon: String = "",
    onSave: (String, String, String?) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    var name by remember(currentName) { mutableStateOf(currentName) }
    var url by remember(currentUrl) { mutableStateOf(currentUrl) }
    var icon by remember(currentIcon) { mutableStateOf(currentIcon) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (onDelete != null) "Edit Bookmark" else "Add Bookmark", color = TextPrimary) },
        containerColor = BackgroundElevated,
        text = {
            Column {
                androidx.compose.material3.OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g. Sonarr)", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                        focusedLabelColor = Pink,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = Pink,
                    ),
                )
                androidx.compose.material3.OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL", color = TextSecondary) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                        focusedLabelColor = Pink,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = Pink,
                    ),
                )
                androidx.compose.material3.OutlinedTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Icon URL (optional)", color = TextSecondary) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                        focusedLabelColor = Pink,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = Pink,
                    ),
                )
                if (onDelete != null) {
                    androidx.compose.material3.TextButton(onClick = onDelete, modifier = Modifier.padding(top = 8.dp)) {
                        Text("Delete", color = androidx.compose.ui.graphics.Color(0xFFFF4444))
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    val trimmedUrl = url.trim().let { if (it.isNotBlank() && !it.contains("://")) "http://$it" else it }
                    if (name.isNotBlank() && trimmedUrl.isNotBlank()) onSave(name.trim(), trimmedUrl, icon.trim().ifBlank { null })
                },
            ) { Text("Save", color = Pink) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
    )
}

@Composable
private fun NeolinkUrlDialog(
    currentValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp) else Modifier.width(520.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = "Neolink NVR URL", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Base URL of your Neolink instance. When set, a Cameras tab appears in the nav bar and a Cameras row on the home screen.",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text("http://192.168.1.x:5000", color = TextSecondary.copy(alpha = 0.4f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    if (value.isNotBlank()) {
                        androidx.compose.material3.TextButton(
                            onClick = { onSave("") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Clear", color = TextSecondary) }
                    }
                    androidx.compose.material3.Button(
                        onClick = { onSave(value.trim()) },
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Pink)
                    ) { Text("Save", color = Color.White) }
                }
            }
        }
    }
}

@Composable
private fun SyncServerUrlDialog(
    currentValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(520.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = "Sync Server URL", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Base URL of your Xadarr sync server. Settings, home servers, IPTV, and add-ons will sync from here on first connection.",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text("http://192.168.1.x:7979", color = TextSecondary.copy(alpha = 0.4f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val cancelFocus = remember { FocusRequester() }
                    val saveFocus = remember { FocusRequester() }
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).focusRequester(cancelFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onDismiss() })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = BackgroundElevated,
                            focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { onSave(value) },
                        modifier = Modifier.weight(1f).focusRequester(saveFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onSave(value) })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Pink.copy(alpha = 0.15f),
                            focusedContainerColor = Pink.copy(alpha = 0.25f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Pink.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Pink
                        )
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(150)
                        inputFocusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EpiseerrUrlDialog(
    currentValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(520.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = "Episeerr URL", style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Base URL of your Episeerr instance. Used to open the Episeerr web UI from the rule picker.",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text("http://192.168.1.x:5002", color = TextSecondary.copy(alpha = 0.4f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val cancelFocus = remember { FocusRequester() }
                    val saveFocus = remember { FocusRequester() }
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).focusRequester(cancelFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onDismiss() })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = BackgroundElevated,
                            focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { onSave(value) },
                        modifier = Modifier.weight(1f).focusRequester(saveFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onSave(value) })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Pink.copy(alpha = 0.15f),
                            focusedContainerColor = Pink.copy(alpha = 0.25f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Pink.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Pink
                        )
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(150)
                        inputFocusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiKeyDialog(
    title: String,
    currentValue: String,
    isPassword: Boolean = false,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isMobile = LocalDeviceType.current.isTouchDevice()
    var value by remember(currentValue) { mutableStateOf(currentValue) }
    val inputFocusRequester = remember { FocusRequester() }
    BackHandler { onDismiss() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        inputFocusRequester.requestFocus()
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .then(
                    if (isMobile) Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    else Modifier.width(520.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = title, style = ArflixTypography.sectionTitle, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Can also be set via the xadarr-server web UI",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    singleLine = true,
                    visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Pink,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val cancelFocus = remember { FocusRequester() }
                    val saveFocus = remember { FocusRequester() }
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).focusRequester(cancelFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onDismiss() })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = BackgroundElevated,
                            focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { onSave(value) },
                        modifier = Modifier.weight(1f).focusRequester(saveFocus).pointerInput(Unit) {
                            detectTapGestures(onTap = { onSave(value) })
                        },
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Pink.copy(alpha = 0.15f),
                            focusedContainerColor = Pink.copy(alpha = 0.25f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                        border = ClickableSurfaceDefaults.border(
                            border = androidx.tv.material3.Border(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Pink.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Pink
                        )
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(150)
                        inputFocusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DriveAccountPickerDialog(
    accounts: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        runCatching { firstFocus.requestFocus() }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(420.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundElevated)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(
                    text = "Choose Google Account",
                    style = ArflixTypography.sectionTitle,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Settings will sync to this account's Google Drive",
                    style = ArflixTypography.caption,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                accounts.forEachIndexed { index, account ->
                    val focusRequester = if (index == 0) firstFocus else remember { FocusRequester() }
                    Surface(
                        onClick = { onSelect(account) },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Ink.copy(alpha = 0.05f),
                            focusedContainerColor = Ink.copy(alpha = 0.12f)
                        ),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = account,
                                style = ArflixTypography.cardTitle,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (index < accounts.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = BackgroundElevated,
                        focusedContainerColor = BackgroundElevated.copy(alpha = 0.8f)
                    ),
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                    border = ClickableSurfaceDefaults.border(
                        border = androidx.tv.material3.Border(
                            border = androidx.compose.foundation.BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                        )
                    )
                ) {
                    Text(
                        text = "Cancel",
                        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

val TMDB_LANGUAGES = listOf(
    "en-US" to "English",
    "nl-NL" to "Dutch (Nederlands)",
    "fr-FR" to "French (Francais)",
    "de-DE" to "German (Deutsch)",
    "es-ES" to "Spanish (Espanol)",
    "pt-PT" to "Portuguese (Portugues)",
    "pt-BR" to "Portuguese - Brazil",
    "it-IT" to "Italian (Italiano)",
    "ru-RU" to "Russian",
    "ja-JP" to "Japanese",
    "ko-KR" to "Korean",
    "zh-CN" to "Chinese (Simplified)",
    "zh-TW" to "Chinese (Traditional)",
    "ar-SA" to "Arabic",
    "hi-IN" to "Hindi",
    "tr-TR" to "Turkish (Turkce)",
    "pl-PL" to "Polish (Polski)",
    "sv-SE" to "Swedish (Svenska)",
    "da-DK" to "Danish (Dansk)",
    "no-NO" to "Norwegian (Norsk)",
    "fi-FI" to "Finnish (Suomi)",
    "el-GR" to "Greek",
    "cs-CZ" to "Czech (Cesky)",
    "hu-HU" to "Hungarian (Magyar)",
    "ro-RO" to "Romanian (Romana)",
    "th-TH" to "Thai",
    "vi-VN" to "Vietnamese",
    "id-ID" to "Indonesian",
    "ms-MY" to "Malay",
    "tl-PH" to "Filipino/Tagalog",
    "uk-UA" to "Ukrainian",
    "bg-BG" to "Bulgarian",
    "hr-HR" to "Croatian (Hrvatski)",
    "sr-RS" to "Serbian (Srpski)",
    "sk-SK" to "Slovak (Slovensky)",
    "sl-SI" to "Slovenian (Slovenscina)",
    "he-IL" to "Hebrew",
    "fa-IR" to "Persian (Farsi)",
    "bn-BD" to "Bengali",
    "ta-IN" to "Tamil",
    "te-IN" to "Telugu",
    "ur-PK" to "Urdu",
    "ca-ES" to "Catalan",
    "eu-ES" to "Basque (Euskara)",
    "gl-ES" to "Galician (Galego)",
    "lt-LT" to "Lithuanian",
    "lv-LV" to "Latvian",
    "et-EE" to "Estonian",
    "af-ZA" to "Afrikaans",
    "sw-KE" to "Swahili",
    "sq-AL" to "Albanian (Shqip)"
)
