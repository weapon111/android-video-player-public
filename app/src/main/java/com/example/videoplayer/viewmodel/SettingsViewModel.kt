package com.example.videoplayer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.SettingsRepository
import com.example.videoplayer.data.SettingsState
import com.example.videoplayer.player.DecoderType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 设置页 ViewModel：读取与写入持久化设置。 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)

    val settings: StateFlow<SettingsState> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsState()
    )

    fun setDecoder(decoder: DecoderType) = viewModelScope.launch {
        repository.setDecoder(decoder)
    }

    fun setSeekSeconds(seconds: Int) = viewModelScope.launch {
        repository.setSeekSeconds(seconds)
    }

    fun setDefaultSpeed(speed: Float) = viewModelScope.launch {
        repository.setDefaultSpeed(speed)
    }
}
