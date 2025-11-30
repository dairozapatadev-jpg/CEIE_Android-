package com.example.deportes.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.deportes.ui.viewmodel.AuthViewModel

// Importaciones de las pantallas (Asegúrate que estas rutas sean correctas)
import com.example.deportes.ui.screens.SplashScreen
import com.example.deportes.ui.screens.RegisterScreen // <--- NECESITAS ESTA
import com.example.deportes.ui.screens.LoginScreen    // <--- NECESITAS ESTA
import com.example.deportes.ui.screens.SportsScreen   // <--- NECESITAS ESTA
import com.example.deportes.ui.screens.AdminScreen
import com.example.deportes.ui.screens.PremiumScreen

//-----------------------------------------------------
// RUTAS DE LA APP
//-----------------------------------------------------
sealed class Screen(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector?
) {
    object Splash : Screen("splash", "Splash", null)
    object Register : Screen("register", "Registro", null)
    object Login : Screen("login", "Login", null)
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Admin : Screen("admin", "Administrador", Icons.Default.AdminPanelSettings)
    object Premium : Screen("premium", "Premium", Icons.Default.Star)
}

//-----------------------------------------------------
// NAVEGACIÓN PRINCIPAL
//-----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationGraph(authViewModel: AuthViewModel) {

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val uiState by authViewModel.uiState.collectAsState()

    // --- Mostrar Splash ---
    if (uiState.showSplash) {
        SplashScreen(
            onNavigateNext = {
                authViewModel.hideSplash()
                if (uiState.isLoggedIn) {
                    if (uiState.isAdmin) {
                        navController.navigate(Screen.Admin.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                } else {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
        )
        return
    }

    // Mostrar menú hamburguesa en pantallas permitidas
    val showDrawer = currentRoute in listOf(
        Screen.Home.route,
        Screen.Admin.route,
        Screen.Premium.route
    )

    if (showDrawer) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DrawerContent(
                    currentRoute = currentRoute,
                    isAdmin = uiState.isAdmin,
                    userName = uiState.userName,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Register.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                        scope.launch { drawerState.close() }
                    }
                )
            }
        ) {
            NavHostContent(navController, drawerState, uiState, authViewModel, scope)
        }
    } else {
        NavHostContent(navController, drawerState, uiState, authViewModel, scope)
    }
}

//-----------------------------------------------------
// CONTENIDO DEL NAVHOST
//-----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavHostContent(
    navController: NavHostController,
    drawerState: DrawerState,
    uiState: com.example.deportes.ui.viewmodel.AuthUiState,
    authViewModel: AuthViewModel,
    scope: CoroutineScope
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Register.route,
        modifier = Modifier
    ) {

        // --- REGISTER ---
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegister = { name ->
                    authViewModel.registerUser(name)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        // --- LOGIN ---
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    authViewModel.loginAsAdmin()
                    navController.navigate(Screen.Admin.route) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.popBackStack()
                },
                onLoginFailed = {}
            )
        }

        // --- HOME ---
        composable(Screen.Home.route) {
            SportsScreen(
                onMenuClick = {
                    scope.launch { drawerState.open() }
                }
            )
        }

        // --- ADMIN ---
        composable(Screen.Admin.route) {
            AdminScreen(
                registeredUsers = uiState.registeredUsers,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Register.route) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            )
        }

        // --- PREMIUM ---
        composable(Screen.Premium.route) {
            PremiumScreen(
                isPremium = uiState.isPremium,
                onUpgrade = {
                    authViewModel.upgradeToPremium()
                }
            )
        }
    }
}

//-----------------------------------------------------
// DRAWER - MENÚ LATERAL
//-----------------------------------------------------
@Composable
fun DrawerContent(
    currentRoute: String?,
    isAdmin: Boolean,
    userName: String?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Text("🏃", style = MaterialTheme.typography.displayMedium)
            Text(
                "Deportes",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            if (userName != null) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Opción: Inicio
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Inicio") },
            selected = currentRoute == Screen.Home.route,
            onClick = { onNavigate(Screen.Home.route) }
        )

        // Opción: Administrador (Solo si es Admin)
        if (isAdmin) {
            NavigationDrawerItem(
                icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                label = { Text("Administrador") },
                selected = currentRoute == Screen.Admin.route,
                onClick = { onNavigate(Screen.Admin.route) }
            )
        }

        // Opción: Premium
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Star, contentDescription = null) },
            label = { Text("Premium") },
            selected = currentRoute == Screen.Premium.route,
            onClick = { onNavigate(Screen.Premium.route) }
        )

        Spacer(Modifier.weight(1f))

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Opción: Cerrar Sesión
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
            label = { Text("Cerrar Sesión") },
            selected = false,
            onClick = onLogout
        )
    }
}