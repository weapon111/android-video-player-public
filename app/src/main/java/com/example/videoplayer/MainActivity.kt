package com.example.videoplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import com.example.videoplayer.ui.navigation.AppNavigation
import com.example.videoplayer.ui.theme.VideoPlayerTheme

/** 应用唯一 Activity，承载 Compose 导航宿主。 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 开启边缘到边缘布局，把状态栏区域交给 Compose 内边距处理，避免顶部控件被遮挡
        enableEdgeToEdge()
        setContent {
            VideoPlayerTheme {
                AppNavigation()
            }
        }
    }
}
