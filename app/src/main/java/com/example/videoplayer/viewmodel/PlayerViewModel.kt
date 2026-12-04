package com.example.videoplayer.viewmodel

import android.app.Application
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.SettingsState
import com.example.videoplayer.data.VideoItem
import androidx.media3.common.Player
import com.example.videoplayer.player.DecoderType
import com.example.videoplayer.player.PlayerEngine
import com.example.videoplayer.player.PlayerEngineFactory
import com.example.videoplayer.player.PlaybackState
import com.example.videoplayer.util.PlayerConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 播放页 ViewModel：持有播放器引擎，转发播放 / 暂停 / 跳转 / 倍速控制，
 * 并把引擎状态暴露给 Compose UI。引擎在 [onCleared] 时释放。
 */
class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private var engine: PlayerEngine? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _speed = MutableStateFlow(PlayerConstants.DEFAULT_SPEED)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    /** 双击跳转秒数（来自设置）。 */
    var seekSeconds: Int = PlayerConstants.DEFAULT_SEEK_SECONDS
        private set

    /** 当前选用的解码方式。 */
    var decoderType: DecoderType = DecoderType.HARD
        private set

    /** 底层 Player 实例流：引擎创建 / 释放时通知 UI 重新绑定 PlayerView。 */
    private val _player = MutableStateFlow<Player?>(null)
    val playerFlow: StateFlow<Player?> = _player.asStateFlow()

    /** 当前引擎是否可实际播放。 */
    private val _available = MutableStateFlow(true)
    val available: StateFlow<Boolean> = _available.asStateFlow()

    /** 软解引擎提供的视频布局；硬解引擎为 null（画面由 PlayerView 承载）。 */
    private val _renderView = MutableStateFlow<View?>(null)
    val renderView: StateFlow<View?> = _renderView.asStateFlow()

    /** 绑定视频与设置，创建对应解码引擎。 */
    fun bind(video: VideoItem, settings: SettingsState) {
        release()
        seekSeconds = settings.seekSeconds
        decoderType = settings.decoder

        val created = PlayerEngineFactory.create(getApplication(), settings.decoder)
        engine = created
        _available.value = created.available
        _player.value = created.player
        _renderView.value = created.renderView

        _speed.value = settings.defaultSpeed
        created.setSpeed(settings.defaultSpeed)

        viewModelScope.launch {
            created.state.collect { _state.value = it }
        }
        created.open(video.uri)
    }

    fun togglePlay() {
        val e = engine ?: return
        if (e.state.value.isPlaying) e.pause() else e.play()
    }

    fun seekBy(offsetMs: Long) {
        engine?.seekBy(offsetMs)
    }

    fun seekTo(positionMs: Long) {
        engine?.seekTo(positionMs)
    }

    fun setSpeed(speed: Float) {
        _speed.value = speed
        engine?.setSpeed(speed)
    }

    /** 底层 Media3 Player；软解引擎返回 null，画面使用 [renderView]。 */
    val exoPlayer: Player? get() = _player.value

    fun refresh() {
        engine?.refreshPosition()
    }

    fun release() {
        engine?.release()
        engine = null
        _player.value = null
        _renderView.value = null
    }

    override fun onCleared() {
        release()
    }
}
