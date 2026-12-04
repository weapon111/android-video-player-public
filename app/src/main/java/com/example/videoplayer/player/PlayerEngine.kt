package com.example.videoplayer.player

import android.net.Uri
import android.view.View
import androidx.media3.common.Player
import kotlinx.coroutines.flow.StateFlow

/**
 * 播放器引擎统一接口。
 *
 * 两条解码路径都实现该接口：
 * - 硬解：[Media3ExoEngine]，底层为 ExoPlayer + MediaCodec 硬件解码；
 * - 软解：[SoftDecoderEngine]，预留独立软解引擎（libVLC / FFmpeg）接入位。
 *
 * UI 层只依赖本接口，不直接感知底层播放器类型。
 */
interface PlayerEngine {

    /** 当前引擎对应的解码方式。 */
    val decoderType: DecoderType

    /** 引擎是否可实际播放。 */
    val available: Boolean

    /** 播放状态流。 */
    val state: StateFlow<PlaybackState>

    /**
     * 底层 Media3 Player 实例。硬解引擎返回 ExoPlayer，可绑定到 PlayerView；
     * 软解引擎返回 null，使用 [renderView] 承载 VLC 视频画面。
     */
    val player: Player?

    /**
     * 非 Media3 的渲染视图。硬解引擎返回 null（画面由 PlayerView 承载）；
     * 软解引擎返回内部创建的 VLCVideoLayout。
     */
    val renderView: View?
        get() = null

    /** 打开指定视频并准备播放。 */
    fun open(uri: Uri, startPositionMs: Long = 0L)

    /** 开始 / 继续播放。 */
    fun play()

    /** 暂停。 */
    fun pause()

    /** 跳转到指定位置（毫秒）。 */
    fun seekTo(positionMs: Long)

    /** 相对跳转：正数前进，负数后退（毫秒）。 */
    fun seekBy(offsetMs: Long)

    /** 设置播放倍速。 */
    fun setSpeed(speed: Float)

    /** 释放引擎持有的播放器与资源。 */
    fun release()

    /** 由 UI 定时调用，刷新进度到状态流。 */
    fun refreshPosition()
}
