package com.mobile.kaelo.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mobile.kaelo.ui.screens.achievements.AchievementsScreen
import com.mobile.kaelo.ui.screens.add_edit.AddEditHabitScreen
import com.mobile.kaelo.ui.screens.home.HomeScreen
import com.mobile.kaelo.ui.screens.habits.HabitsScreen
import com.mobile.kaelo.ui.screens.habits.HabitDetailsScreen
import com.mobile.kaelo.ui.screens.progress.ProgressScreen
import com.mobile.kaelo.ui.screens.retomada.RetomadaScreen
import com.mobile.kaelo.ui.screens.settings.ProfileScreen
import com.mobile.kaelo.ui.screens.streak.StreakScreen
import com.mobile.kaelo.ui.screens.settings.SettingsScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home,
        modifier = modifier
    ) {
        composable<Screen.Home> {
            HomeScreen(
                onAddHabit = { navController.navigate(Screen.AddEditHabit()) },
                onOpenHabit = { habitId -> navController.navigate(Screen.HabitDetails(habitId)) },
                onOpenStreak = { navController.navigate(Screen.Streak) }
            )
        }

        composable<Screen.Streak> {
            StreakScreen(
                onClose = { navController.popBackStack() },
                onStartReturn = { habitId -> navController.navigate(Screen.Retomada(habitId)) }
            )
        }

        composable<Screen.Retomada> { entry ->
            val route = entry.toRoute<Screen.Retomada>()
            RetomadaScreen(habitId = route.habitId, onNavigateBack = { navController.popBackStack() })
        }

        composable<Screen.Habits> {
            HabitsScreen(
                onOpenHabit = { habitId -> navController.navigate(Screen.HabitDetails(habitId)) },
                onCreateHabit = { navController.navigate(Screen.AddEditHabit()) },
                onEditHabit = { habitId -> navController.navigate(Screen.AddEditHabit(habitId)) }
            )
        }

        composable<Screen.HabitDetails> { entry ->
            val route = entry.toRoute<Screen.HabitDetails>()
            HabitDetailsScreen(
                habitId = route.habitId,
                onNavigateBack = { navController.popBackStack() },
                onEditHabit = { habitId -> navController.navigate(Screen.AddEditHabit(habitId)) }
            )
        }

        composable<Screen.AddEditHabit> { entry ->
            val route = entry.toRoute<Screen.AddEditHabit>()
            AddEditHabitScreen(
                habitId = route.habitId,
                onNavigateBack = { navController.popBackStack() },
                onArchived = {
                    // Sai do formulário e também dos detalhes do hábito que acabou de ser arquivado
                    navController.popBackStack()
                    val detailsRoute = Screen.HabitDetails::class.qualifiedName.orEmpty()
                    if (navController.currentBackStackEntry?.destination?.route?.startsWith(detailsRoute) == true) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable<Screen.Progress> {
            ProgressScreen(onOpenAchievements = { navController.navigate(Screen.Achievements) })
        }

        composable<Screen.Profile> {
            ProfileScreen(onOpenSettings = { navController.navigate(Screen.Settings) })
        }

        composable<Screen.Settings> {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable<Screen.Achievements> {
            AchievementsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
