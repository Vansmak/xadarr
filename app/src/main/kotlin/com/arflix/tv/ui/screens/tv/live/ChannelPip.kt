package com.arflix.tv.ui.screens.tv.live

import android.view.SurfaceView
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import com.arflix.tv.network.OkHttpProvider

/**
 * Keep an eye on the channel you left (Joe, 2026-12-18: "why not just a small overlay like PiP
 * when a channel is marked ... I see with my own eyes"). Replaces logo detection as the default;
 * CommercialSwapPrompt / Episeerr breakwatch stay in the code, switched off.
 *
 * Fullscreen: hold Right = previous channel + PiP of the one you left. Tap Right stays the plain
 * previous channel (Joe: "act just like it would have"); landing on the PiP's channel closes it.
 * Back closes it. Recents grid: hold a tile = tune there + PiP of the one you left.
 * The PiP holds a fixed channel, so surfing Up/Down doesn't change it; tuning that channel by hand
 * closes it. Muted; its own player, so it costs one provider connection while it's up.
 */
@Stable
class ChannelPipState {
    var channelId by mutableStateOf<String?>(null)
    /** Voice "it's a commercial": the channel to put in the PiP as soon as anything else is tuned. */
    var armedId by mutableStateOf<String?>(null)
}

/** Hold Right in fullscreen: [tunePrevious] flips to the previous channel; [playing] is the one left. */
fun pipLeaving(pip: ChannelPipState, playing: String?, tunePrevious: () -> Unit) {
    if (playing == null || isLibraryChannelId(playing)) return tunePrevious()
    tunePrevious()
    pip.channelId = playing
}

@OptIn(UnstableApi::class)
@Composable
fun ChannelPip(pip: ChannelPipState, channel: EnrichedChannel?, playingChannelId: String?, visible: Boolean) {
    val id = pip.channelId
    // TV asleep / app in the background: close it, so it never holds a connection unseen.
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_STOP) pip.channelId = null
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    // Tuned it by hand (guide, number, grid): no point showing it twice.
    LaunchedEffect(id, playingChannelId) { if (id != null && id == playingChannelId) pip.channelId = null }
    // Voice "it's a commercial": surf any way you like; the first other channel brings the PiP up.
    LaunchedEffect(pip.armedId, playingChannelId) {
        val armed = pip.armedId ?: return@LaunchedEffect
        if (playingChannelId != null && playingChannelId != armed) { pip.channelId = armed; pip.armedId = null }
    }
    if (id == null || channel == null || channel.id != id) return
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(context).setDataSourceFactory(
                    OkHttpDataSource.Factory(OkHttpProvider.client).setUserAgent("Xadarr/1.2.0 (Android TV)")
                )
            )
            .setRenderersFactory(DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setLoadControl(DefaultLoadControl.Builder().setBufferDurationsMs(3_000, 10_000, 750, 1_500).build())
            .build().apply {
                volume = 0f
                // Not just muted: Dolby (AC-3) passes straight through to the soundbar, where volume
                // 0 does nothing and it kept the soundbar on the PiP's sound (Joe, TBS, 2026-12-18).
                trackSelectionParameters = trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true).build()
                playWhenReady = true
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }
    LaunchedEffect(channel.id) {
        player.stop()
        player.clearMediaItems()
        player.setMediaItem(
            MediaItem.Builder().setUri(channel.source.streamUrl)
                .setLiveConfiguration(MediaItem.LiveConfiguration.Builder().setTargetOffsetMs(4_000).build())
                .build()
        )
        player.prepare()
    }
    if (!visible) return   // guide open: keep the stream going, just don't draw it
    Box(Modifier.fillMaxSize().zIndex(290f).padding(top = 28.dp, end = 28.dp), contentAlignment = Alignment.TopEnd) {
        Box(
            Modifier.width(200.dp).aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .border(2.dp, LiveColors.Accent, RoundedCornerShape(10.dp))
                .background(Color.Black),
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        setKeepContentOnPlayerReset(true)
                        // Two SurfaceViews: without this the PiP can land behind the fullscreen video.
                        (videoSurfaceView as? SurfaceView)?.setZOrderMediaOverlay(true)
                        this.player = player
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            Text(
                channel.name,
                style = LiveType.CellTitle.copy(color = Color.White, fontSize = 13.sp),
                modifier = Modifier.align(Alignment.BottomStart)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(topEnd = 8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}
