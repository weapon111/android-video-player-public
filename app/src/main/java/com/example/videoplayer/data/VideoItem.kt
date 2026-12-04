package com.example.videoplayer.data

import android.net.Uri

/**
 * 本地视频条目数据模型。
 * @param id MediaStore 中的视频 ID
 * @param title 视频标题（文件名）
 * @param uri 可播放的 Content Uri
 * @param durationMs 时长（毫秒）
 * @param width 分辨率宽（像素）
 * @param height 分辨率高（像素）
 * @param sizeBytes 文件大小（字节）
 * @param mimeType MIME 类型
 * @param dateAdded 添加时间（毫秒）
 */
data class VideoItem(
    val id: Long,
    val title: String,
    val uri: Uri,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val mimeType: String?,
    val dateAdded: Long
)
