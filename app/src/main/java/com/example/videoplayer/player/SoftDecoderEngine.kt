package com.example.videoplayer.player

import android.content.Context
import android.net.Uri
import android.view.View
import androidx.media3.common.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

/**
 * 软解引擎：基于 libVLC，由 CPU 完成解码；视频画面输出到内部创建的 [VLCVideoLayout]。
 *
 * 与硬解 ExoPlayer 不同，VLC 播放器不能直接绑定 Media3 的 PlayerView，
 * 因此通过 [renderView] 把自己的视频布局交给播放页展示。
 */
class SoftDecoderEngine(context: Context) : PlayerEngine {

    override val decoderType: DecoderType = DecoderType.SOFT
    override val available: Boolean = true
    override val player: Player? = null

    private val appContext = context.applicationContext
    private var libVLC: LibVLC? = null
    private var mediaPlayer: MediaPlayer? = null
    private var media: Media? = null
    private var videoLayout: VLCVideoLayout? = null

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    init {
        val instance = LibVLC(appContext, ArrayList<String>())
        libVLC = instance

        val player = MediaPlayer(instance)
        mediaPlayer = player

        val layout = VLCVideoLayout(appContext)
        videoLayout = layout
        player.attachViews(layout, null, false, false)

        player.setEventListener(object : MediaPlayer.EventListener {
            override fun onEvent(event: MediaPlayer.Event) {
                when (event.type) {
                    MediaPlayer.Event.EncounteredError -> {
                        _state.value = _state.value.copy(
                            state = EngineState.ERROR,
                            error = "软解播放出错，请返回列表重试"
                        )
                    }
                    else -> refreshPosition()
                }
            }
        })
    }

    override val renderView: View? get() = videoLayout

    override fun open(uri: Uri, startPositionMs: Long) {
        media?.release()
        val vlc = libVLC ?: return
        val mediaItem = Media(vlc, uri)
        media = mediaItem
        mediaPlayer?.setMedia(mediaItem)
        mediaPlayer?.play()
        if (startPositionMs > 0) {
            mediaPlayer?.time = startPositionMs
        }
    }

    override fun play() {
        mediaPlayer?.play()
    }

    override fun pause() {
        mediaPlayer?.pause()
    }

    override fun seekTo(positionMs: Long) {
        mediaPlayer?.time = positionMs.coerceAtLeast(0L)
    }

    override fun seekBy(offsetMs: Long) {
        val current = mediaPlayer?.time ?: return
        mediaPlayer?.time = (current + offsetMs).coerceAtLeast(0L)
    }

    override fun setSpeed(speed: Float) {
        mediaPlayer?.rate = speed
    }

    override fun release() {
        mediaPlayer?.stop()
        mediaPlayer?.detachViews()
        media?.release()
        mediaPlayer?.release()
        libVLC?.release()
        mediaPlayer = null
        libVLC = null
        videoLayout = null
        media = null
    }

    override fun refreshPosition() {
        val player = mediaPlayer ?: return
        _state.value = PlaybackState(
            isPlaying = player.isPlaying,
            positionMs = player.time,
            durationMs = player.length.coerceAtLeast(0L),
            bufferedPositionMs = player.time,
            state = when (player.playerState) {
                Media.State.Playing, Media.State.Paused -> EngineState.READY
                Media.State.Opening -> EngineState.BUFFERING
                Media.State.Ended -> EngineState.ENDED
                Media.State.Error -> EngineState.ERROR
                else -> EngineState.IDLE
            },
            error = _state.value.error
        )
    }
}
