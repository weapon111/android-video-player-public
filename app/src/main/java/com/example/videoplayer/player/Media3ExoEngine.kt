package com.example.videoplayer.player

import android.content.Context
import android.net.Uri
import android.view.View
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 硬解引擎：基于 Media3 ExoPlayer，默认使用 Android MediaCodec 硬件解码。
 * 开启解码器回退：个别格式硬解不可用时可回退到平台软解渲染器。
 */
class Media3ExoEngine(context: Context) : PlayerEngine {

    override val decoderType: DecoderType = DecoderType.HARD
    override val available: Boolean = true

    private var _player: ExoPlayer? = null
    override val player: Player? get() = _player
    override val renderView: View? = null

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    init {
        val renderersFactory = DefaultRenderersFactory(context)
            // 允许在硬解解码器不可用时回退，避免播放失败
            .setEnableDecoderFallback(true)

        _player = ExoPlayer.Builder(context)
            .setRenderersFactory(renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context))
            .build()
            .also { exoPlayer ->
                exoPlayer.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) = refreshPosition()
                    override fun onIsPlayingChanged(isPlaying: Boolean) = refreshPosition()
                    override fun onPlayerError(error: PlaybackException) {
                        val p = _player
                        _state.value = PlaybackState(
                            isPlaying = false,
                            positionMs = p?.currentPosition ?: 0L,
                            durationMs = p?.duration?.coerceAtLeast(0L) ?: 0L,
                            bufferedPositionMs = p?.bufferedPosition ?: 0L,
                            state = EngineState.ERROR,
                            error = error.message ?: "播放失败（${error.errorCodeName}）"
                        )
                    }
                })
            }
    }

    override fun open(uri: Uri, startPositionMs: Long) {
        _player?.apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            if (startPositionMs > 0) seekTo(startPositionMs)
            playWhenReady = true
        }
    }

    override fun play() {
        _player?.play()
    }

    override fun pause() {
        _player?.pause()
    }

    override fun seekTo(positionMs: Long) {
        _player?.seekTo(positionMs.coerceAtLeast(0L))
    }

    override fun seekBy(offsetMs: Long) {
        val current = _player?.currentPosition ?: return
        _player?.seekTo((current + offsetMs).coerceAtLeast(0L))
    }

    override fun setSpeed(speed: Float) {
        _player?.playbackParameters = PlaybackParameters(speed)
    }

    override fun release() {
        _player?.release()
        _player = null
    }

    override fun refreshPosition() {
        val p = _player ?: return
        _state.value = PlaybackState(
            isPlaying = p.isPlaying,
            positionMs = p.currentPosition,
            durationMs = p.duration.coerceAtLeast(0L),
            bufferedPositionMs = p.bufferedPosition,
            state = when (p.playbackState) {
                Player.STATE_IDLE -> EngineState.IDLE
                Player.STATE_BUFFERING -> EngineState.BUFFERING
                Player.STATE_READY -> EngineState.READY
                Player.STATE_ENDED -> EngineState.ENDED
                else -> EngineState.IDLE
            },
            error = _state.value.error
        )
    }
}
