package com.example.videoplayer.data

import com.example.videoplayer.player.DecoderType

/**
 * 播放器设置状态。
 * @param decoder 默认解码方式（硬解 / 软解）
 * @param seekSeconds 双击手势快退 / 快进秒数，仅允许 5 或 10
 * @param defaultSpeed 默认播放倍速
 */
data class SettingsState(
    val decoder: DecoderType = DecoderType.HARD,
    val seekSeconds: Int = 5,
    val defaultSpeed: Float = 1f
)
