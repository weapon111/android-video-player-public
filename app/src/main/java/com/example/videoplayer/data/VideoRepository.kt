package com.example.videoplayer.data

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 本地视频仓库：通过 MediaStore.Video 扫描手机内视频文件，并提供缩略图加载。
 * 适配分区存储：仅通过 ContentResolver 查询，不直接访问文件路径。
 */
class VideoRepository(private val context: Context) {

    /** 扫描全部本地视频，按添加时间倒序。 */
    suspend fun loadVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATE_ADDED
        )

        context.contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            buildList {
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri: Uri = ContentUris.withAppendedId(collection, id)
                    add(
                        VideoItem(
                            id = id,
                            title = cursor.getString(titleCol) ?: "未知视频",
                            uri = uri,
                            durationMs = cursor.getLong(durationCol),
                            width = cursor.getInt(widthCol),
                            height = cursor.getInt(heightCol),
                            sizeBytes = cursor.getLong(sizeCol),
                            mimeType = cursor.getString(mimeCol),
                            dateAdded = cursor.getLong(dateCol)
                        )
                    )
                }
            }
        } ?: emptyList()
    }

    /**
     * 加载视频缩略图。Android Q（API 29）起使用 [ContentResolver.loadThumbnail]；
     * 更低版本返回 null，UI 展示占位图。
     */
    suspend fun loadThumbnail(uri: Uri, width: Int, height: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    context.contentResolver.loadThumbnail(uri, Size(width, height), null)
                }.getOrNull()
            } else {
                null
            }
        }
}
