package com.example.videoplayer.player

/**
 * 解码方式枚举：硬解 / 软解。
 * - [HARD]：Media3 ExoPlayer + Android MediaCodec 硬件解码。
 * - [SOFT]：独立软解引擎（libVLC / FFmpeg 软解），通过统一 [PlayerEngine] 接口接入。
 */
enum class DecoderType(val label: String) {
    HARD("硬解（MediaCodec）"),
    SOFT("软解（libVLC / CPU）");

    companion object {
        /** 按持久化字符串解析，未知值回退为硬解。 */
        fun fromName(name: String?): DecoderType =
            entries.firstOrNull { it.name == name } ?: HARD
    }
}
