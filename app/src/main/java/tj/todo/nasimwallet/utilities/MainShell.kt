// MainShell.kt
package tj.todo.nasimwallet.utilities

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import tj.todo.nasimwallet.navigation.AppNavHost
import tj.todo.nasimwallet.navigation.Screen

// Цвета для бара
private val AppPrimary = Color(0xFF1A87DD)
private val AppMuted = Color(0xFF64748B)

@Composable
fun MainShell() {
    val nav = rememberNavController()

    // Показываем нижний бар только на верхних вкладках
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = when (currentRoute) {
        Screen.HomeScreen.route,
        Screen.PaymentsScreen.route,
        Screen.HistoryScreen.route -> true
        else -> false
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (showBottomBar) {
                BottomBar(nav = nav)
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = nav,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun BottomBar(nav: NavHostController) {
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    NavigationBar(
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(8.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        fun go(route: String) {
            nav.navigate(route) {
                popUpTo(nav.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val items = listOf(
            Triple(Screen.HomeScreen.route, Icons.Default.Person, "Home"),
            Triple(Screen.PaymentsScreen.route, Icons.Default.ArrowUpward, "Payments"),
            Triple(Screen.HistoryScreen.route, Icons.Default.AccessTime, "History"),
            Triple(Screen.SettingsScreen.route, Icons.Default.Settings, "Settings")
        )

        items.forEach { (route, icon, label) ->
            val selected = current == route

            NavigationBarItem(
                selected = selected,
                onClick = { go(route) },
                icon = {
                    // Анимация увеличения иконки для выбранной вкладки
                    val scale = animateFloatAsState(if (selected) 1.3f else 1f)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
                            .background(
                                color = if (selected) AppPrimary.copy(alpha = 0.2f) else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = if (selected) AppPrimary else AppMuted)
                    }
                },
                label = {
                    Text(
                        label,
                        fontSize = 12.sp,
                        color = if (selected) AppPrimary else AppMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent // используем свой фон для пузырька
                )
            )
        }
    }
}
