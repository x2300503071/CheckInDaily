package com.xiaokesong.checkindaily.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xiaokesong.checkindaily.R
import com.xiaokesong.checkindaily.ui.calendar.CalendarScreen
import com.xiaokesong.checkindaily.ui.habit.HabitDetailScreen
import com.xiaokesong.checkindaily.ui.habit.HabitEditScreen
import com.xiaokesong.checkindaily.ui.home.HomeScreen
import com.xiaokesong.checkindaily.ui.stats.StatsScreen

/**
 * <summary>
 * 底部 Tab 定义。
 * </summary>
 */
private data class TabItem(
    val route: String, // 路由
    val labelRes: Int, // 文案
    val icon: ImageVector, // 未选中图标
    val selectedIcon: ImageVector, // 选中图标
)

/**
 * <summary>
 * 应用主导航：三 Tab + 编辑/详情页。
 * </summary>
 */
@Composable
fun CheckInNav() {
    val navController = rememberNavController() // 导航控制器
    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination // 当前目的地
    val tabs = listOf(
        TabItem(Routes.HOME, R.string.tab_today, Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
        TabItem(Routes.CALENDAR, R.string.tab_calendar, Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
        TabItem(Routes.STATS, R.string.tab_stats, Icons.Outlined.Insights, Icons.Filled.Insights),
    )
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!showBottomBar) return@Scaffold
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                contentDescription = stringResource(tab.labelRes),
                            )
                        },
                        label = { Text(stringResource(tab.labelRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
    ) { inner ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(inner),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onAddHabit = { navController.navigate(Routes.habitEdit()) },
                    onEditHabit = { id -> navController.navigate(Routes.habitEdit(id)) },
                    onOpenDetail = { id -> navController.navigate(Routes.habitDetail(id)) },
                )
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(
                    onOpenDetail = { id -> navController.navigate(Routes.habitDetail(id)) },
                )
            }
            composable(Routes.STATS) {
                StatsScreen(
                    onOpenDetail = { id -> navController.navigate(Routes.habitDetail(id)) },
                )
            }
            composable(
                route = Routes.HABIT_EDIT,
                arguments = listOf(
                    navArgument("habitId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("habitId") ?: -1L
                HabitEditScreen(habitId = id, onFinished = { navController.popBackStack() })
            }
            composable(
                route = Routes.HABIT_DETAIL,
                arguments = listOf(navArgument("habitId") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("habitId") ?: return@composable
                HabitDetailScreen(
                    habitId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { editId -> navController.navigate(Routes.habitEdit(editId)) },
                )
            }
        }
    }
}
