package com.example.videoplayer.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.videoplayer.data.VideoItem
import com.example.videoplayer.ui.theme.GrayText
import com.example.videoplayer.ui.theme.WhiteText
import com.example.videoplayer.util.FormatUtils
import com.example.videoplayer.util.PlayerConstants
import com.example.videoplayer.viewmodel.ListViewModel
import com.example.videoplayer.viewmodel.PlayerViewModel
import com.example.videoplayer.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay
import java.util.Locale

/** 双击跳转浮层方向。 */
private sealed class SeekOverlay(val seconds: Int) {
    class Rewind(seconds: Int) : SeekOverlay(seconds)
    class FastForward(seconds: Int) : SeekOverlay(seconds)
}

/** 播放页：视频画面 + 自定义控制层 + 双击左右分区手势 + 倍速菜单 + 全屏。 */
@Composable
fun PlayerScreen(
    listViewModel: ListViewModel,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val playerViewModel: PlayerViewModel = viewModel()

    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val state by playerViewModel.state.collectAsStateWithLifecycle()
    val speed by playerViewModel.speed.collectAsStateWithLifecycle()
    val player by playerViewModel.playerFlow.collectAsStateWithLifecycle()
    val available by playerViewModel.available.collectAsStateWithLifecycle()
    val renderView by playerViewModel.renderView.collectAsStateWithLifecycle()
    val video: VideoItem? = listViewModel.selectedVideo

    var isFullscreen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var speedMenuExpanded by remember { mutableStateOf(false) }
    var seekOverlay by remember { mutableStateOf<SeekOverlay?>(null) }

    // 绑定视频与设置，创建对应解码引擎
    LaunchedEffect(video, settings) {
        if (video != null) playerViewModel.bind(video, settings)
    }

    // 定时刷新播放进度
    LaunchedEffect(Unit) {
        while (true) {
            playerViewModel.refresh()
            delay(500)
        }
    }

    // 双击浮层短暂展示后自动消失
    LaunchedEffect(seekOverlay) {
        if (seekOverlay != null) {
            delay(600)
            seekOverlay = null
        }
    }

    if (video == null) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("未选择视频", color = WhiteText)
        }
        return
    }

    val activity = context as? Activity

    // 全屏切换：横竖屏 + 系统栏隐藏 / 恢复
    fun toggleFullscreen() {
        isFullscreen = !isFullscreen
        activity?.requestedOrientation = if (isFullscreen) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        val window = activity?.window ?: return
        val controller = WindowInsetsControllerCompat(window, view)
        if (isFullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 视频渲染画面：硬解走 PlayerView；软解走引擎提供的 VLCVideoLayout
        val softVideoView = renderView
        if (softVideoView != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { softVideoView },
                update = { }
            )
        } else {
            val playerView = remember {
                PlayerView(context).apply {
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    // 关闭 Media3 自带控制条，使用下方自定义控制层
                    useController = false
                    // 开启 Media3 针对 Compose 层级 SurfaceView 的黑屏同步 workaround
                    setEnableComposeSurfaceSyncWorkaround(true)
                    keepScreenOn = true
                }
            }
            LaunchedEffect(player) {
                playerView.player = player
            }
            DisposableEffect(Unit) {
                onDispose { playerView.player = null }
            }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { playerView },
                update = { }
            )
        }

        // 解码 / 播放错误提示层（硬解失败、编码不支持等情况不再静默黑屏）
        if (state.error != null && available) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    state.error ?: "播放出错",
                    color = WhiteText,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                Text("可返回列表重试，或在设置中切换解码方式", color = GrayText)
            }
        }

        // 软解引擎不可用时的提示层
        if (!available) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    state.error ?: "当前引擎不可用",
                    color = WhiteText,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                Text("可返回设置切换为硬解播放", color = GrayText)
            }
        }

        // 手势层：单击切换控制条；双击左半区后退、右半区前进
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(playerViewModel.seekSeconds) {
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = { offset ->
                            val half = size.width / 2
                            val stepMs = playerViewModel.seekSeconds * 1000L
                            if (offset.x < half) {
                                playerViewModel.seekBy(-stepMs)
                                seekOverlay = SeekOverlay.Rewind(playerViewModel.seekSeconds)
                            } else {
                                playerViewModel.seekBy(stepMs)
                                seekOverlay = SeekOverlay.FastForward(playerViewModel.seekSeconds)
                            }
                        }
                    )
                }
        )

        // 顶部栏
        if (controlsVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = WhiteText)
                }
                Text(
                    text = video.title,
                    color = WhiteText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                // 当前解码方式标识
                Text(
                    text = playerViewModel.decoderType.label,
                    color = GrayText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // 中央播放 / 暂停按钮
        if (controlsVisible && available) {
            IconButton(
                onClick = { playerViewModel.togglePlay() },
                modifier = Modifier.align(Alignment.Center).size(64.dp)
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (state.isPlaying) "暂停" else "播放",
                    tint = WhiteText,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        // 双击跳转浮层提示
        seekOverlay?.let { overlay ->
            val icon = if (overlay is SeekOverlay.Rewind) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.FastForward
            val sign = if (overlay is SeekOverlay.Rewind) "-" else "+"
            Column(
                modifier = Modifier.align(
                    if (overlay is SeekOverlay.Rewind) Alignment.CenterStart else Alignment.CenterEnd
                ).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = WhiteText, modifier = Modifier.size(36.dp))
                Text("$sign${overlay.seconds}s", color = WhiteText)
            }
        }

        // 底部控制条
        if (controlsVisible && available) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                val duration = state.durationMs.coerceAtLeast(0L)
                Slider(
                    value = state.positionMs.coerceIn(0L, duration).toFloat(),
                    valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                    onValueChange = { playerViewModel.seekTo(it.toLong()) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${FormatUtils.formatDuration(state.positionMs)} / ${FormatUtils.formatDuration(duration)}",
                        color = WhiteText,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // 倍速菜单
                        Box {
                            TextButton(onClick = { speedMenuExpanded = true }) {
                                Text("${formatSpeed(speed)}x", color = WhiteText)
                            }
                            DropdownMenu(
                                expanded = speedMenuExpanded,
                                onDismissRequest = { speedMenuExpanded = false }
                            ) {
                                PlayerConstants.SPEEDS.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text("${formatSpeed(item)}x") },
                                        onClick = {
                                            playerViewModel.setSpeed(item)
                                            speedMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { toggleFullscreen() }) {
                            Icon(
                                if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = "全屏",
                                tint = WhiteText
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 倍速文本格式化。 */
private fun formatSpeed(speed: Float): String =
    if (speed == 1f) "1.0" else String.format(Locale.US, "%.2f", speed).trimEnd('0').trimEnd('.')
