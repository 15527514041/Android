package com.yida.bear.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yida.bear.ui.screen.home.HomeScreen
import com.yida.bear.ui.screen.homework.HomeworkScreen
import com.yida.bear.ui.screen.honor.HonorScreen
import com.yida.bear.monitor.screen.MonitorScreen
import com.yida.bear.ui.theme.*

/**
 * 应用导航骨架
 */
@Composable
fun YidaNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 底部导航栏配置
    val bottomNavItems = listOf(Screen.Home, Screen.Monitor, Screen.Homework, Screen.Honor)

    Scaffold(
        bottomBar = {
            // 仅在主页面上显示底部导航
            if (currentRoute in bottomNavItems.map { it.route }) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let {
                                    Icon(
                                        imageVector = it,
                                        contentDescription = screen.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    style = YidaTypography.labelMedium
                                )
                            },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(300, easing = EaseInOutCubic)) +
                        slideInHorizontally { it / 4 }
            },
            exitTransition = {
                fadeOut(tween(200))
            },
            popEnterTransition = {
                fadeIn(tween(200))
            },
            popExitTransition = {
                fadeOut(tween(300, easing = EaseInOutCubic)) +
                        slideOutHorizontally { it / 4 }
            }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToHomework = {
                        navController.navigate(Screen.Homework.route)
                    },
                    onNavigateToHonor = {
                        navController.navigate(Screen.Honor.route)
                    }
                )
            }
            composable(Screen.Homework.route) {
                HomeworkScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Monitor.route) {
                MonitorScreen()
            }
            composable(Screen.Honor.route) {
                HonorScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
