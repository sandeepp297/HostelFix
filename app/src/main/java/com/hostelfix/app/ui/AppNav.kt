package com.hostelfix.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hostelfix.app.data.UserProfile

private data class Tab(val route: String, val label: String, val icon: ImageVector)

// Entry point of the whole UI. MainActivity only calls this.
@Composable
fun HostelFixApp(vm: AppViewModel = viewModel()) {
    HostelFixTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val u = vm.user
            when {
                vm.checking -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                u == null -> LoginScreen(vm)
                else -> MainShell(vm, u)
            }
        }
    }
}

@Composable
private fun MainShell(vm: AppViewModel, user: UserProfile) {
    val ctx = LocalContext.current
    val nav = rememberNavController()
    val tabs = if (user.role == "student") listOf(
        Tab("home", "Home", Icons.Default.Home),
        Tab("complaints", "Complaints", Icons.Default.Description),
        Tab("notices", "Notices", Icons.Default.Campaign),
        Tab("profile", "Profile", Icons.Default.Person)
    ) else listOf(
        Tab("dashboard", "Dashboard", Icons.Default.Dashboard),
        Tab("complaints", "Complaints", Icons.Default.Description),
        Tab("notices", "Notices", Icons.Default.Campaign),
        Tab("profile", "Profile", Icons.Default.Person)
    )
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = tabs.any { it.route == route }

    val goTab: (String) -> Unit = { r ->
        nav.navigate(r) {
            popUpTo(tabs.first().route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Ask for the notification permission (Android 13 and newer).
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    // Show an Android alert for every NEW notification that arrives while the app is running.
    val startedAt = remember { System.currentTimeMillis() - 60_000 }
    val shown = remember { mutableSetOf<String>() }
    LaunchedEffect(vm.notifications) {
        vm.notifications.filter { !it.read && it.createdAt > startedAt }.forEach { n ->
            if (shown.add(n.id)) NotificationHelper.show(ctx, n.id.hashCode(), n.title, n.body)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) NavigationBar(containerColor = Color.White) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = route == t.route,
                        onClick = { goTab(t.route) },
                        icon = { Icon(t.icon, null) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Indigo, selectedTextColor = Indigo, indicatorColor = Color(0xFFE0DCF7)
                        )
                    )
                }
            }
        }
    ) { pad ->
        NavHost(
            nav, startDestination = tabs.first().route,
            modifier = Modifier.padding(pad).then(if (showBar) Modifier else Modifier.navigationBarsPadding())
        ) {
            composable("home") {
                HomeScreen(
                    vm,
                    onNew = { nav.navigate("new") },
                    onOpen = { nav.navigate("detail/$it") },
                    onRoom = { nav.navigate("room") },
                    onComplaints = { goTab("complaints") },
                    onNotices = { goTab("notices") },
                    onBell = { nav.navigate("notifications") }
                )
            }
            composable("dashboard") {
                DashboardScreen(vm, onOpen = { nav.navigate("detail/$it") }, onViewAll = { goTab("complaints") })
            }
            composable("complaints") { ComplaintsScreen(vm) { nav.navigate("detail/$it") } }
            composable("notices") { NoticesScreen(vm) }
            composable("profile") { ProfileScreen(vm, onPanel = { nav.navigate("panel") }) }
            composable("new") { NewComplaintScreen(vm) { nav.popBackStack() } }
            composable("room") { MyRoomScreen(vm) { nav.popBackStack() } }
            composable("notifications") {
                NotificationsScreen(vm, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("detail/$it") })
            }
            composable("panel") {
                AdminPanelScreen(
                    vm, onBack = { nav.popBackStack() },
                    onComplaints = { goTab("complaints") }, onNotices = { goTab("notices") },
                    onReports = { nav.navigate("reports") }
                )
            }
            composable("reports") { ReportsScreen(vm) { nav.popBackStack() } }
            composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                DetailScreen(vm, it.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
            }
        }
    }
}
