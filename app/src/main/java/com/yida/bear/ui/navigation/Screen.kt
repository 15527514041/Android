package com.yida.bear.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 路由定义
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    data object Home : Screen("home", "首页", Icons.Filled.Home)
    data object Homework : Screen("homework", "作业", Icons.Filled.MenuBook)
    data object Honor : Screen("honor", "荣誉", Icons.Filled.Star)
    data object Report : Screen("report", "学习报告")
    data object Monitor : Screen("monitor", "学习监测", Icons.Filled.Videocam)
}
