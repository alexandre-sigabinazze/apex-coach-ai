package com.apexcoach.ai.ui.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsVolleyball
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apexcoach.ai.ui.screens.CoachDashboardScreen
import com.apexcoach.ai.ui.screens.DietScreen
import com.apexcoach.ai.ui.screens.GameJourneyScreen
import com.apexcoach.ai.ui.screens.GymsScreen
import com.apexcoach.ai.ui.screens.HypertrophyScreen
import com.apexcoach.ai.ui.screens.MovementAnalysisScreen
import com.apexcoach.ai.ui.screens.OnboardingScreen
import com.apexcoach.ai.ui.screens.SpecificTrainingScreen
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftPurple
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
            onComplete = { name, birthDate, gender, heightCm, weightKg, gymTime, volleyTime ->
                viewModel.completeOnboarding(name, birthDate, gender, heightCm, weightKg, gymTime, volleyTime)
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

    val navItems = listOf(
        BottomNavItem("coach", "Coach IA", Icons.Default.AutoAwesome),
        BottomNavItem("diet", "Dieta", Icons.Default.Restaurant),
        BottomNavItem("hypertrophy", "Treino", Icons.Default.FitnessCenter),
        BottomNavItem("specific", "Vôlei/Abs", Icons.Default.SportsVolleyball),
        BottomNavItem("gyms", "Academias", Icons.Default.LocationCity)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = navItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = PureWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { quickMealCameraLauncher.launch(null) },
                    containerColor = EnergeticOrange,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Foto rápida da refeição")
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = PureWhite) {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalPurple,
                                selectedTextColor = RoyalPurple,
                                indicatorColor = SoftPurple,
                                unselectedIconColor = MediumGray,
                                unselectedTextColor = MediumGray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "coach",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("coach") {
                CoachDashboardScreen(
                    viewModel = viewModel,
                    onOpenJourney = { navController.navigate("journey") }
                )
            }
            composable("journey") {
                GameJourneyScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("diet") {
                DietScreen(viewModel = viewModel)
            }
            composable("hypertrophy") {
                HypertrophyScreen(
                    viewModel = viewModel,
                    onOpenMovementAnalysis = { exerciseName ->
                        navController.navigate("movement/${Uri.encode(exerciseName)}")
                    }
                )
            }
            composable("specific") {
                SpecificTrainingScreen(
                    viewModel = viewModel,
                    onOpenMovementAnalysis = { exerciseName ->
                        navController.navigate("movement/${Uri.encode(exerciseName)}")
                    }
                )
            }
            composable("gyms") {
                GymsScreen(viewModel = viewModel)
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
