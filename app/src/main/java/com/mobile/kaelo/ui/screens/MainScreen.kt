package com.mobile.kaelo.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mobile.kaelo.ui.navigation.AppNavigation
import com.mobile.kaelo.ui.navigation.Screen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomNavigation = destination?.route?.startsWith(Screen.AddEditHabit::class.qualifiedName.orEmpty()) != true
    val items = listOf(
        Triple(Screen.Home, "Hoje", Icons.Default.Home),
        Triple(Screen.Habits, "Hábitos", Icons.Default.CheckCircle),
        Triple(Screen.Progress, "Progresso", Icons.Default.Star),
        Triple(Screen.Profile, "Perfil", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            if (showBottomNavigation) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                    items.forEach { (screen, label, icon) ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { entry ->
                                entry.route == screen::class.qualifiedName ||
                                    (screen == Screen.Habits && entry.route?.startsWith(Screen.HabitDetails::class.qualifiedName.orEmpty()) == true) ||
                                    (screen == Screen.Progress && entry.route == Screen.Achievements::class.qualifiedName) ||
                                    (screen == Screen.Profile && entry.route == Screen.Settings::class.qualifiedName) ||
                                    (screen == Screen.Home && entry.route == Screen.Streak::class.qualifiedName) ||
                                    (screen == Screen.Home && entry.route?.startsWith(Screen.Retomada::class.qualifiedName.orEmpty()) == true)
                            } == true,
                            onClick = {
                                navController.navigate(screen) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(navController = navController, modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()))
    }
}
