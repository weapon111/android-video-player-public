package com.example.videoplayer.player

import android.content.Context

/** 播放器引擎工厂：按设置中的解码方式创建对应引擎。 */
object PlayerEngineFactory {

    fun create(context: Context, decoder: DecoderType): PlayerEngine =
        when (decoder) {
            DecoderType.HARD -> Media3ExoEngine(context)
            DecoderType.SOFT -> SoftDecoderEngine(context)
        }
}
