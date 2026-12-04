package com.example.videoplayer.util

import java.util.Locale
import java.util.concurrent.TimeUnit

/** 时长 / 文件大小格式化工具。 */
object FormatUtils {

    /** 毫秒 → mm:ss 或 hh:mm:ss。 */
    fun formatDuration(ms: Long): String {
        if (ms <= 0) return "00:00"
        val hours = TimeUnit.MILLISECONDS.toHours(ms)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    /** 字节 → 可读大小（KB / MB / GB）。 */
    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        var size = bytes.toDouble()
        var index = 0
        while (size >= 1024 && index < units.lastIndex) {
            size /= 1024.0
            index++
        }
        return String.format(Locale.US, "%.1f %s", size, units[index])
    }

    /** 分辨率文本，如 1920×1080；宽高未知时返回空。 */
    fun formatResolution(width: Int, height: Int): String =
        if (width > 0 && height > 0) "${width}×$height" else "未知分辨率"
}
