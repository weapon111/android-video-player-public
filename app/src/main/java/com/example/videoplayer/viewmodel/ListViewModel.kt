package com.example.videoplayer.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.VideoItem
import com.example.videoplayer.data.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 视频列表页 ViewModel：扫描本地视频、管理选中条目与缩略图加载。 */
class ListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VideoRepository(application)

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** 当前点击选中的视频，供播放页读取。 */
    var selectedVideo: VideoItem? = null
        private set

    /** 重新扫描本地视频。 */
    fun loadVideos() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            runCatching { repository.loadVideos() }
                .onSuccess { _videos.value = it }
                .onFailure { _error.value = it.message ?: "视频加载失败" }
            _loading.value = false
        }
    }

    fun select(video: VideoItem) {
        selectedVideo = video
    }

    /** 加载缩略图（供列表项协程调用）。 */
    suspend fun loadThumbnail(uri: android.net.Uri, width: Int, height: Int): Bitmap? =
        repository.loadThumbnail(uri, width, height)
}
