package com.example.videoplayer.player

/** 引擎内部播放状态枚举（与具体播放器实现解耦）。 */
enum class EngineState { IDLE, BUFFERING, READY, ENDED, ERROR }

/**
 * 统一播放状态快照，供 UI 层观察。
 * @param isPlaying 是否正在播放
 * @param positionMs 当前位置（毫秒）
 * @param durationMs 总时长（毫秒）
 * @param bufferedPositionMs 已缓冲位置（毫秒）
 * @param state 播放状态
 * @param error 错误信息（无错误为 null）
 */
data class PlaybackState(
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val state: EngineState = EngineState.IDLE,
    val error: String? = null
)
