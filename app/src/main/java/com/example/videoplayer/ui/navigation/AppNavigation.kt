package com.example.videoplayer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.videoplayer.ui.list.ListScreen
import com.example.videoplayer.ui.player.PlayerScreen
import com.example.videoplayer.ui.settings.SettingsScreen
import com.example.videoplayer.viewmodel.ListViewModel
import com.example.videoplayer.viewmodel.SettingsViewModel

/** 页面路由常量。 */
object Routes {
    const val LIST = "list"
    const val PLAYER = "player"
    const val SETTINGS = "settings"
}

/** 应用导航宿主。 */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController: NavHostController = rememberNavController()
    val listViewModel: ListViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
        modifier = modifier
    ) {
        composable(Routes.LIST) {
            ListScreen(
                listViewModel = listViewModel,
                onOpenPlayer = { navController.navigate(Routes.PLAYER) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.PLAYER) {
            PlayerScreen(
                listViewModel = listViewModel,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
