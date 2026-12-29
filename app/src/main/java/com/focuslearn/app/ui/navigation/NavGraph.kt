package com.focuslearn.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.ui.affairs.AffairsScreen
import com.focuslearn.app.ui.dashboard.DashboardScreen
import com.focuslearn.app.ui.focus.FocusScreen
import com.focuslearn.app.ui.vocab.VocabQuizScreen
import com.focuslearn.app.ui.vocab.VocabScreen

sealed class Route(val route: String, val label: String, val icon: ImageVector) {
    data object Dashboard : Route("dashboard", "Home", Icons.Default.Home)
    data object Focus : Route("focus", "Focus", Icons.Default.DoNotDisturbOn)
    data object Vocab : Route("vocab", "Vocab", Icons.Default.MenuBook)
    data object Affairs : Route("affairs", "Affairs", Icons.Default.Newspaper)
    data object VocabQuiz : Route("vocab_quiz", "Quiz", Icons.Default.MenuBook)

    companion object {
        val bottomItems = listOf(Dashboard, Focus, Vocab, Affairs)
    }
}

@Composable
fun FocusLearnNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Route.bottomItems.map { it.route }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Route.bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Dashboard.route) {
                DashboardScreen(
                    container = container,
                    onNavigateFocus = { navigateTab(Route.Focus.route) },
                    onNavigateVocab = { navigateTab(Route.Vocab.route) },
                    onNavigateAffairs = { navigateTab(Route.Affairs.route) },
                    onNavigateQuiz = { navController.navigate(Route.VocabQuiz.route) }
                )
            }
            composable(Route.Focus.route) {
                FocusScreen(container = container)
            }
            composable(Route.Vocab.route) {
                VocabScreen(
                    container = container,
                    onOpenQuiz = { navController.navigate(Route.VocabQuiz.route) }
                )
            }
            composable(Route.Affairs.route) {
                AffairsScreen(container = container)
            }
            composable(Route.VocabQuiz.route) {
                VocabQuizScreen(
                    container = container,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
