package com.example.apuFitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.apuFitness.screens.WorkoutHistoryScreen
import com.example.apuFitness.ui.theme.APUFitnessTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.initialize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Firebase.initialize(this)
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            var darkTheme by remember { mutableStateOf(systemInDarkTheme) }

            APUFitnessTheme(darkTheme = darkTheme) {
                var userAuthenticated by remember {
                    mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
                }

                if (userAuthenticated) {
                    val rootNavController = rememberNavController()

                    NavHost(
                        navController = rootNavController,
                        startDestination = ScreenRoutes.MAIN_DASHBOARD
                    ) {
                        composable(ScreenRoutes.MAIN_DASHBOARD) {
                            MainContainerScreen(
                                isDarkTheme = darkTheme,
                                onThemeToggle = { darkTheme = it },
                                onLogout = { userAuthenticated = false },
                                onNavigateToHistory = { rootNavController.navigate(ScreenRoutes.WORKOUT_HISTORY) },
                                onNavigateToWishlist = { rootNavController.navigate(ScreenRoutes.WISHLIST) },
                                onNavigateToAbout = { rootNavController.navigate(ScreenRoutes.ABOUT_US) },
                                onNavigateToFaq = { rootNavController.navigate(ScreenRoutes.FAQ) }
                            )
                        }

                        composable(ScreenRoutes.WORKOUT_HISTORY) {
                            WorkoutHistoryScreen(onBack = { rootNavController.popBackStack() })
                        }
                        composable(ScreenRoutes.WISHLIST) {
                            WishlistScreen(onBack = { rootNavController.popBackStack() })
                        }
                        composable(ScreenRoutes.ABOUT_US) {
                            AboutScreen(onBack = { rootNavController.popBackStack() })
                        }
                        composable(ScreenRoutes.FAQ) {
                            FaqScreen(onBack = { rootNavController.popBackStack() })
                        }
                    }
                } else {
                    AuthScreen(onAuthSuccess = { userAuthenticated = true })
                }
            }
        }
    }
}

object ScreenRoutes {
    const val MAIN_DASHBOARD = "main_dashboard"
    const val WORKOUT_HISTORY = "workout_history"
    const val WISHLIST = "wishlist"
    const val ABOUT_US = "about_us"
    const val FAQ = "faq"
}