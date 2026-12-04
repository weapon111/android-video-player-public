package com.example.videoplayer.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videoplayer.player.DecoderType
import com.example.videoplayer.util.PlayerConstants
import com.example.videoplayer.viewmodel.SettingsViewModel
import java.util.Locale

/** 设置页：解码器、双击跳转秒数、默认倍速，全部经 DataStore 持久化。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 默认解码器
            SectionTitle("默认解码器")
            RadioOption(
                label = DecoderType.HARD.label,
                selected = settings.decoder == DecoderType.HARD
            ) { settingsViewModel.setDecoder(DecoderType.HARD) }
            RadioOption(
                label = DecoderType.SOFT.label,
                selected = settings.decoder == DecoderType.SOFT
            ) { settingsViewModel.setDecoder(DecoderType.SOFT) }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            // 双击快退 / 快进秒数（5 / 10）
            SectionTitle("双击快退 / 快进秒数")
            PlayerConstants.SEEK_SECONDS_OPTIONS.forEach { seconds ->
                RadioOption(
                    label = "${seconds} 秒",
                    selected = settings.seekSeconds == seconds
                ) { settingsViewModel.setSeekSeconds(seconds) }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            // 默认播放倍速
            SectionTitle("默认播放倍速")
            PlayerConstants.SPEEDS.forEach { speed ->
                RadioOption(
                    label = "${formatSpeed(speed)}x",
                    selected = settings.defaultSpeed == speed
                ) { settingsViewModel.setDefaultSpeed(speed) }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun RadioOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.padding(horizontal = 8.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

/** 倍速文本格式化：1.0 → 1，其余保留两位小数。 */
private fun formatSpeed(speed: Float): String =
    if (speed == 1f) "1.0" else String.format(Locale.US, "%.2f", speed).trimEnd('0').trimEnd('.')
