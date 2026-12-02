package com.lifequest.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.presentation.achievements.AchievementsScreen
import com.lifequest.app.presentation.auth.AuthScreen
import com.lifequest.app.presentation.calendar.CalendarScreen
import com.lifequest.app.presentation.habits.HabitsScreen
import com.lifequest.app.presentation.hero.HeroScreen
import com.lifequest.app.presentation.rewards.RewardsScreen
import com.lifequest.app.presentation.settings.SettingsScreen
import com.lifequest.app.presentation.skills.SkillsScreen
import com.lifequest.app.presentation.statistics.StatisticsScreen
import com.lifequest.app.presentation.tasks.TasksScreen

sealed class Screen(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Hero : Screen("hero", "Hero", Icons.Rounded.Home)
    data object Tasks : Screen("tasks", "Tasks", Icons.Rounded.CheckCircle)
    data object Skills : Screen("skills", "Skills", Icons.Rounded.AutoAwesome)
    data object Calendar : Screen("calendar", "Calendar", Icons.Rounded.CalendarMonth)
    data object Statistics : Screen("statistics", "Stats", Icons.Rounded.BarChart)

    data object Habits : Screen("habits", "Habits")
    data object Rewards : Screen("rewards", "Rewards")
    data object Achievements : Screen("achievements", "Achievements")
    data object Settings : Screen("settings", "Settings")
    data object Auth : Screen("auth", "Google Cloud Sync")
}

private val bottomDestinations = listOf(
    Screen.Hero,
    Screen.Tasks,
    Screen.Skills,
    Screen.Calendar,
    Screen.Statistics
)

@Composable
fun LifeQuestNavHost(
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    var openTaskCreator by remember { mutableStateOf(false) }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                val navShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                Box(
                    modifier = Modifier
                        .clip(navShape)
                        .background(LifeQuestColors.BgElevated)
                        .border(1.dp, LifeQuestColors.CardBorder, navShape)
                ) {
                    NavigationBar(
                        containerColor = LifeQuestColors.BgElevated,
                        contentColor = LifeQuestColors.TextPrimary
                    ) {
                        bottomDestinations.forEach { screen ->
                            val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(screen.route) },
                                icon = {
                                    screen.icon?.let { Icon(it, contentDescription = screen.label) }
                                },
                                label = { Text(screen.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LifeQuestColors.BlueLight,
                                    selectedTextColor = LifeQuestColors.BlueLight,
                                    indicatorColor = LifeQuestColors.BlueSurface,
                                    unselectedIconColor = LifeQuestColors.TextSecondary,
                                    unselectedTextColor = LifeQuestColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Hero.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Hero.route) {
                HeroScreen(
                    onCreateTaskClick = {
                        openTaskCreator = true
                        navigateTopLevel(Screen.Tasks.route)
                    },
                    onNavigateToTasks = { navigateTopLevel(Screen.Tasks.route) },
                    onNavigateToSkills = { navigateTopLevel(Screen.Skills.route) },
                    onNavigateToHabits = { navController.navigate(Screen.Habits.route) },
                    onNavigateToRewards = { navController.navigate(Screen.Rewards.route) },
                    onNavigateToAchievements = { navController.navigate(Screen.Achievements.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToAuth = { navController.navigate(Screen.Auth.route) }
                )
            }
            composable(Screen.Tasks.route) {
                TasksScreen(
                    openCreatorOnLaunch = openTaskCreator,
                    onCreatorConsumed = { openTaskCreator = false }
                )
            }
            composable(Screen.Skills.route) {
                SkillsScreen()
            }
            composable(Screen.Calendar.route) {
                CalendarScreen()
            }
            composable(Screen.Statistics.route) {
                StatisticsScreen()
            }
            composable(Screen.Habits.route) {
                HabitsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Rewards.route) {
                RewardsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Achievements.route) {
                AchievementsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Auth.route) {
                AuthScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
