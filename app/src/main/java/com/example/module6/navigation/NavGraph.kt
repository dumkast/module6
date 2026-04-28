package com.example.module6.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.module6.presentation.ui.screen.LoginScreen
import com.example.module6.presentation.ui.screen.NobelDetailScreen
import com.example.module6.presentation.ui.screen.NobelListScreen
import com.example.module6.presentation.viewmodel.AuthViewModel
import com.example.module6.presentation.viewmodel.NobelUiState
import com.example.module6.presentation.viewmodel.NobelViewModel

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val nobelViewModel: NobelViewModel = viewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val nobelUiState by nobelViewModel.uiState.collectAsState()

    val startDestination = if (isLoggedIn) "nobel_list" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("nobel_list") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("nobel_list") {
            NobelListScreen(
                viewModel = nobelViewModel,
                onPrizeClick = { prize ->
                    navController.navigate("nobel_detail/${prize.awardYear}_${prize.category}")
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("nobel_detail/{prizeKey}") { backStackEntry ->
            val prizeKey = backStackEntry.arguments?.getString("prizeKey") ?: ""
            val prize = when (nobelUiState) {
                is NobelUiState.Success -> (nobelUiState as NobelUiState.Success).prizes.find {
                    "${it.awardYear}_${it.category}" == prizeKey
                }
                else -> null
            }
            NobelDetailScreen(
                prize = prize,
                viewModel = nobelViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}