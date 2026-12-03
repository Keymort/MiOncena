package com.example.mioncena.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mioncena.ui.formations.FormationEditScreen
import com.example.mioncena.ui.formations.FormationsScreen
import com.example.mioncena.ui.matches.MatchEditScreen
import com.example.mioncena.ui.matches.MatchesScreen
import com.example.mioncena.ui.players.PlayerEditScreen
import com.example.mioncena.ui.players.PlayersScreen
import com.example.mioncena.ui.theme.CespedOscuro
import com.example.mioncena.ui.theme.Dorado

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    PLANTILLA("players", "Plantilla", Icons.Filled.Groups),
    FORMACIONES("formations", "Formaciones", Icons.Filled.SportsSoccer),
    PARTIDOS("matches", "Partidos", Icons.Filled.EmojiEvents)
}

@Composable
fun MiOncenaNavHost(navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = Tab.entries.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CespedOscuro) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CespedOscuro,
                                selectedTextColor = Dorado,
                                indicatorColor = Dorado,
                                unselectedIconColor = Color.White.copy(alpha = 0.75f),
                                unselectedTextColor = Color.White.copy(alpha = 0.75f)
                            )
                        )
                    }
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = navController,
            startDestination = Tab.PLANTILLA.route,
            modifier = Modifier.padding(inner)
        ) {
            composable(Tab.PLANTILLA.route) {
                PlayersScreen(
                    onAdd = { navController.navigate("player/-1") },
                    onOpen = { id -> navController.navigate("player/$id") }
                )
            }
            composable(
                "player/{playerId}",
                arguments = listOf(navArgument("playerId") { type = NavType.LongType })
            ) {
                PlayerEditScreen(onBack = { navController.popBackStack() })
            }

            composable(Tab.FORMACIONES.route) {
                FormationsScreen(
                    onAdd = { navController.navigate("formation/-1") },
                    onOpen = { id -> navController.navigate("formation/$id") }
                )
            }
            composable(
                "formation/{formationId}",
                arguments = listOf(navArgument("formationId") { type = NavType.LongType })
            ) {
                FormationEditScreen(onBack = { navController.popBackStack() })
            }

            composable(Tab.PARTIDOS.route) {
                MatchesScreen(
                    onAdd = { navController.navigate("match/-1") },
                    onOpen = { id -> navController.navigate("match/$id") }
                )
            }
            composable(
                "match/{matchId}",
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) {
                MatchEditScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
