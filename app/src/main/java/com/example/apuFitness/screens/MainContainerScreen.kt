package com.example.apuFitness

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToFaq: () -> Unit
) {
    var currentSelection by remember { mutableIntStateOf(0) }
    val repository = remember { FitnessRepository() }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("APUFitness") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("Home", "Profile").forEachIndexed { index, screenName ->
                    NavigationBarItem(
                        selected = currentSelection == index,
                        label = { Text(screenName) },
                        icon = {
                            Icon(
                                imageVector = if (screenName == "Home") Icons.Default.Home else Icons.Default.Person,
                                contentDescription = screenName
                            )
                        },
                        onClick = { currentSelection = index }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentSelection) {
                0 -> HomeScreen(
                    isUserLoggedIn = true,
                    repository = repository,
                    onLogFinished = { message ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    onTriggerSync = { steps, calories, onSyncFinished ->
                        onSyncFinished()
                    }
                )
                1 -> ProfileScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    onSignOutRequested = {
                        FirebaseAuth.getInstance().signOut()
                        onLogout()
                    },
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToWishlist = onNavigateToWishlist,
                    onNavigateToAbout = onNavigateToAbout,
                    onNavigateToFaq = onNavigateToFaq
                )
            }
        }
    }
}