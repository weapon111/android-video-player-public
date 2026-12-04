package com.example.videoplayer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.videoplayer.player.DecoderType
import com.example.videoplayer.util.PlayerConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** DataStore 实例（单例）。 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "player_settings")

/**
 * 设置持久化仓库：基于 Jetpack DataStore（Preferences）。
 * 暴露 [settings] 流，并提供各设置项的写入方法。
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val DECODER = stringPreferencesKey("decoder_type")
        val SEEK_SECONDS = intPreferencesKey("seek_seconds")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
    }

    /** 当前设置流，每次写入都会触发更新。 */
    val settings: Flow<SettingsState> = context.dataStore.data.map { prefs ->
        val seekSeconds = prefs[Keys.SEEK_SECONDS] ?: PlayerConstants.DEFAULT_SEEK_SECONDS
        SettingsState(
            decoder = DecoderType.fromName(prefs[Keys.DECODER]),
            // 仅保留 5 / 10 两个合法档位
            seekSeconds = if (PlayerConstants.SEEK_SECONDS_OPTIONS.contains(seekSeconds)) {
                seekSeconds
            } else {
                PlayerConstants.DEFAULT_SEEK_SECONDS
            },
            defaultSpeed = prefs[Keys.DEFAULT_SPEED] ?: PlayerConstants.DEFAULT_SPEED
        )
    }

    suspend fun setDecoder(decoder: DecoderType) {
        context.dataStore.edit { it[Keys.DECODER] = decoder.name }
    }

    suspend fun setSeekSeconds(seconds: Int) {
        // 非法值直接忽略，保证设置项只能是 5 或 10
        if (PlayerConstants.SEEK_SECONDS_OPTIONS.contains(seconds)) {
            context.dataStore.edit { it[Keys.SEEK_SECONDS] = seconds }
        }
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_SPEED] = speed }
    }
}
