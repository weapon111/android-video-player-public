package com.example.videoplayer.util

/** 播放器全局常量。 */
object PlayerConstants {

    /** 可选播放倍速档位。 */
    val SPEEDS: List<Float> = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)

    /** 双击手势快退 / 快进可选秒数（仅 5 或 10）。 */
    val SEEK_SECONDS_OPTIONS: List<Int> = listOf(5, 10)

    /** 默认倍速。 */
    const val DEFAULT_SPEED: Float = 1f

    /** 默认双击跳转秒数。 */
    const val DEFAULT_SEEK_SECONDS: Int = 5
}
