package com.hussain.circles.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hussain.circles.ui.screen.*
import com.hussain.circles.viewmodel.CircleViewModel
import com.hussain.circles.viewmodel.EventViewModel

sealed class Screen(val route: String) {
    object Circles : Screen("circles")
    object CreateCircle : Screen("circles/create")
    object CircleDetail : Screen("circles/{circleId}") {
        fun createRoute(id: Long) = "circles/$id"
    }
    object Events : Screen("events")
    object CreateEvent : Screen("events/create")
    object EventDetail : Screen("events/{eventId}") {
        fun createRoute(id: Long) = "events/$id"
    }
}

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

val bottomNavItems = listOf(
    BottomNavItem("Circles", Icons.Default.Groups, Screen.Circles.route),
    BottomNavItem("Events", Icons.Default.Event, Screen.Events.route)
)

@Composable
fun NavGraph(
    navController: NavHostController,
    circleViewModel: CircleViewModel,
    eventViewModel: EventViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = Screen.Circles.route, modifier = modifier) {
        composable(Screen.Circles.route) {
            CirclesScreen(
                viewModel = circleViewModel,
                onCreateCircle = { navController.navigate(Screen.CreateCircle.route) },
                onCircleClick = { navController.navigate(Screen.CircleDetail.createRoute(it)) }
            )
        }
        composable(Screen.CreateCircle.route) {
            CreateCircleScreen(
                viewModel = circleViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Screen.CircleDetail.route,
            arguments = listOf(navArgument("circleId") { type = NavType.LongType })
        ) { entry ->
            val circleId = entry.arguments!!.getLong("circleId")
            CircleDetailScreen(
                circleId = circleId,
                viewModel = circleViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Events.route) {
            EventsScreen(
                viewModel = eventViewModel,
                onCreateEvent = { navController.navigate(Screen.CreateEvent.route) },
                onEventClick = { navController.navigate(Screen.EventDetail.createRoute(it)) }
            )
        }
        composable(Screen.CreateEvent.route) {
            CreateEventScreen(
                eventViewModel = eventViewModel,
                circleViewModel = circleViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Screen.EventDetail.route,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { entry ->
            val eventId = entry.arguments!!.getLong("eventId")
            EventDetailScreen(
                eventId = eventId,
                viewModel = eventViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
