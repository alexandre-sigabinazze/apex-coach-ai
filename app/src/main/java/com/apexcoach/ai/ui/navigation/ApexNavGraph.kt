package com.apexcoach.ai.ui.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apexcoach.ai.ui.screens.DietScreen
import com.apexcoach.ai.ui.screens.EvolutionScreen
import com.apexcoach.ai.ui.screens.GymsScreen
import com.apexcoach.ai.ui.screens.HomeHubScreen
import com.apexcoach.ai.ui.screens.MovementAnalysisScreen
import com.apexcoach.ai.ui.screens.OnboardingScreen
import com.apexcoach.ai.ui.screens.TrainingHubScreen
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemSurface
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun ApexNavGraph(viewModel: ApexCoachViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val statusMessage by viewModel.statusMessage.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val isProfileLoaded by viewModel.isProfileLoaded.collectAsState()

    if (isProfileLoaded && !profile.isOnboarded) {
        OnboardingScreen(
            onComplete = { name, birthDate, gender, heightCm, weightKg, avatarId ->
                viewModel.completeOnboarding(name, birthDate, gender, heightCm, weightKg, avatarId)
            }
        )
        return
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    // Botão rápido flutuante (Laranja) para fotografar refeição de qualquer aba
    val quickMealCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.analyzeAndLogMealPhoto(bitmap, "Refeição Rápida")
        }
    }

    // 4 abas limpas, intuitivas e focadas na jornada do atleta
    val navItems = listOf(
        BottomNavItem("home", "Início", Icons.Default.Home),
        BottomNavItem("nutrition", "Nutrição", Icons.Default.Restaurant),
        BottomNavItem("training", "Treinos", Icons.Default.FitnessCenter),
        BottomNavItem("evolution", "Evolução", Icons.Default.TrendingUp)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = navItems.any { it.route == currentRoute }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = SystemObsidian,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { quickMealCameraLauncher.launch(null) },
                    shape = CircleShape,
                    containerColor = EnergeticOrange,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Foto rápida da refeição")
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RoyalPurple.copy(alpha = 0.7f), EnergeticOrange.copy(alpha = 0.6f), RoyalPurple.copy(alpha = 0.7f))
                                )
                            )
                    )
                    NavigationBar(containerColor = SystemSurface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ManaPurpleGlow,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = SoftPurple,
                                    unselectedIconColor = MutedTextGray,
                                    unselectedTextColor = MutedTextGray
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeHubScreen(
                    viewModel = viewModel,
                    onNavigateTab = { navigateToTab(it) }
                )
            }
            composable("nutrition") {
                DietScreen(viewModel = viewModel)
            }
            composable("training") {
                TrainingHubScreen(
                    viewModel = viewModel,
                    onOpenGyms = { navController.navigate("gyms") },
                    onOpenMovementAnalysis = { exerciseName ->
                        navController.navigate("movement/${Uri.encode(exerciseName)}")
                    }
                )
            }
            composable("evolution") {
                EvolutionScreen(viewModel = viewModel)
            }
            composable("gyms") {
                GymsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "movement/{exerciseName}",
                arguments = listOf(navArgument("exerciseName") { type = NavType.StringType })
            ) { entry ->
                val exName = entry.arguments?.getString("exerciseName").orEmpty()
                MovementAnalysisScreen(
                    initialExerciseName = exName,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
