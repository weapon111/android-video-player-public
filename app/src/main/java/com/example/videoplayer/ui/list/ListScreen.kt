package com.example.videoplayer.ui.list

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videoplayer.data.VideoItem
import com.example.videoplayer.ui.theme.GrayText
import com.example.videoplayer.util.FormatUtils
import com.example.videoplayer.util.PermissionUtils
import com.example.videoplayer.viewmodel.ListViewModel

/** 本地视频列表页。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    listViewModel: ListViewModel,
    onOpenPlayer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val videos by listViewModel.videos.collectAsStateWithLifecycle()
    val loading by listViewModel.loading.collectAsStateWithLifecycle()
    val error by listViewModel.error.collectAsStateWithLifecycle()

    var granted by remember { mutableStateOf(PermissionUtils.hasVideoPermission(context)) }

    // 权限请求回调：授予后触发扫描
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result ->
        granted = result
        if (result) listViewModel.loadVideos()
    }

    LaunchedEffect(granted) {
        if (granted) listViewModel.loadVideos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("本地视频播放器") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                !granted -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("需要视频读取权限以扫描本地视频")
                    Spacer(Modifier.height(12.dp))
                    androidx.compose.material3.Button(
                        onClick = { launcher.launch(PermissionUtils.requiredPermission()) }
                    ) {
                        Text("授予权限")
                    }
                }

                loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                error != null -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(error ?: "加载失败")
                    Spacer(Modifier.height(12.dp))
                    androidx.compose.material3.Button(onClick = { listViewModel.loadVideos() }) {
                        Text("重试")
                    }
                }

                videos.isEmpty() -> Text(
                    "暂无本地视频",
                    modifier = Modifier.align(Alignment.Center),
                    color = GrayText
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(videos, key = { it.id }) { video ->
                        VideoRow(
                            video = video,
                            listViewModel = listViewModel,
                            onClick = {
                                listViewModel.select(video)
                                onOpenPlayer()
                            }
                        )
                    }
                }
            }
        }
    }
}

/** 单个视频列表条目：缩略图、标题、时长、分辨率、大小。 */
@Composable
private fun VideoRow(
    video: VideoItem,
    listViewModel: ListViewModel,
    onClick: () -> Unit
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(video.id) {
        bitmap = listViewModel.loadThumbnail(video.uri, 240, 135)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .height(84.dp)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(width = 120.dp, height = 68.dp),
                contentAlignment = Alignment.Center
            ) {
                val image = bitmap
                if (image != null) {
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = video.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.VideoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = GrayText
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                val subtitle = listOf(
                    FormatUtils.formatDuration(video.durationMs),
                    FormatUtils.formatResolution(video.width, video.height),
                    FormatUtils.formatSize(video.sizeBytes)
                ).joinToString(" · ")
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayText
                )
            }
        }
    }
}
