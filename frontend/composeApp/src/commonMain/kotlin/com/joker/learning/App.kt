package com.joker.learning

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.joker.learning.ui.*

// ============================================================
// App 入口：导航 + Material3 主题
// ============================================================

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "首页")
    data object Notes : Screen("notes", "笔记")
    data object Learn : Screen("learn", "学习")
    data object Playground : Screen("playground", "练习场")
}

val bottomNavItems = listOf(Screen.Home, Screen.Notes, Screen.Learn, Screen.Playground)

@Composable
fun App() {
    MaterialTheme(
        colorScheme = darkColorScheme()
    ) {
        val navController = rememberNavController()
        Scaffold(
            bottomBar = { BottomNavBar(navController) }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) { HomeScreen() }
                composable(Screen.Notes.route) { NoteListScreen() }
                composable(Screen.Learn.route) { LearnScreen() }
                composable(Screen.Playground.route) { PlaygroundScreen() }
            }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = when (screen) {
                            Screen.Home -> Icons.Default.Home
                            Screen.Notes -> Icons.Default.Book
                            Screen.Learn -> Icons.Default.School
                            Screen.Playground -> Icons.Default.Code
                        },
                        contentDescription = screen.title
                    )
                },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
