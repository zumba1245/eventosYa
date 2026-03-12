package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

sealed class AppScreen(val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String) {
    object Events : AppScreen("events", Icons.Default.DateRange, "Eventos")
    object Tickets : AppScreen("tickets", Icons.Default.ShoppingCart, "Tickets")
    object Profile : AppScreen("profile", Icons.Default.Person, "Perfil")
    object Scanner : AppScreen("scanner", Icons.Default.QrCodeScanner, "Escanear")
}

@Composable
fun AdminNavigation(
    onLogout: () -> Unit = {},
    dynamicColorEnabled: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    highContrastEnabled: Boolean,
    onHighContrastChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    var userRole by remember { mutableStateOf("user") }
    
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        userRole = snapshot.getString("role") ?: "user"
                    }
                }
        }
    }

    val isAdmin = userRole == "admin"
    val isStaff = userRole == "staff"

    val screens = remember(userRole) {
        when (userRole) {
            "admin" -> listOf(AppScreen.Events, AppScreen.Tickets, AppScreen.Profile)
            "staff" -> listOf(AppScreen.Scanner, AppScreen.Profile)
            else -> listOf(AppScreen.Events, AppScreen.Tickets, AppScreen.Profile)
        }
    }

    BoxWithConstraints {
        val useRail = maxWidth >= 600.dp
        
        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    screens.forEach { screen ->
                        NavigationRailItem(
                            icon = { Icon(screen.icon, null) },
                            label = { Text(screen.label) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }

            Scaffold(
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            screens.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(screen.icon, null) },
                                    label = { Text(screen.label) },
                                    selected = currentRoute?.startsWith(screen.route) == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (isAdmin && currentRoute == "events") {
                        ExtendedFloatingActionButton(
                            onClick = { navController.navigate("create_event") },
                            icon = { Icon(Icons.Default.Add, null) },
                            text = { Text("Crear Evento") }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = if (isStaff) "scanner" else "events",
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable("events") { 
                        AdminHomeScreen(
                            viewModel = viewModel(),
                            onNavigateToEdit = { eventId ->
                                navController.navigate("edit_event/$eventId")
                            }
                        ) 
                    }
                    composable(
                        route = "edit_event/{eventId}",
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                        EditEventScreen(
                            eventId = eventId,
                            viewModel = viewModel(),
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("tickets") { 
                        AdminTicketsScreen(viewModel = viewModel()) 
                    }
                    composable("scanner") {
                        StaffScannerScreen(viewModel = viewModel())
                    }
                    composable("profile") {
                        AdminProfileScreen(
                            onLogout = onLogout,
                            dynamicColorEnabled = dynamicColorEnabled,
                            highContrastEnabled = highContrastEnabled,
                            onDynamicColorChange = onDynamicColorChange,
                            onHighContrastChange = onHighContrastChange
                        )
                    }
                    composable("create_event") {
                        CreateEventScreen(
                            viewModel = viewModel(),
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
