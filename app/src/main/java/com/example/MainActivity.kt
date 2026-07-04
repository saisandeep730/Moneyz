package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.FinanceRepository
import com.example.ui.auth.*
import com.example.ui.finance.FinanceViewModel
import com.example.ui.finance.MainFinanceContainer
import com.example.ui.finance.OnboardingScreen
import com.example.ui.theme.MoneyzTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    private lateinit var repository: FinanceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = FinanceRepository(applicationContext)

        setContent {
            MoneyzTheme {
                val navController = rememberNavController()

                // Viewmodels instantiation with manual factory or direct passing
                // Since we use direct constructor injection, we can instantiate easily:
                val authViewModel = viewModel { AuthViewModel(repository) }
                val financeViewModel = viewModel { FinanceViewModel(repository) }

                val userProfile by financeViewModel.userProfile.collectAsState()
                val isConnected by financeViewModel.isFirebaseConnected.collectAsState()

                // Track initial route
                var startRoute by remember { mutableStateOf("loading") }

                LaunchedEffect(isConnected) {
                    val firebaseUser = if (isConnected) FirebaseAuth.getInstance().currentUser else null
                    if (firebaseUser != null) {
                        // User is authenticated in Firebase
                        financeViewModel.loadData()
                        // Wait a short moment to read Firestore budget
                        kotlinx.coroutines.delay(800)
                        val budget = financeViewModel.userProfile.value?.monthlyBudget ?: 0.0
                        if (budget <= 0.0) {
                            startRoute = "onboarding"
                        } else {
                            startRoute = "main"
                        }
                    } else if (!isConnected) {
                        // In offline demo preview, start straight in main tab container
                        startRoute = "main"
                    } else {
                        // Firebase initialized but no current active session
                        startRoute = "login"
                    }
                }

                if (startRoute != "loading") {
                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = {
                                    financeViewModel.loadData()
                                    val budget = financeViewModel.userProfile.value?.monthlyBudget ?: 0.0
                                    if (budget <= 0.0) {
                                        navController.navigate("onboarding") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("main") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateToSignup = { navController.navigate("signup") },
                                onNavigateToForgot = { navController.navigate("forgot_password") }
                            )
                        }

                        composable("signup") {
                            SignUpScreen(
                                viewModel = authViewModel,
                                onSignupSuccess = {
                                    financeViewModel.loadData()
                                    navController.navigate("onboarding") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = { navController.navigate("login") }
                            )
                        }

                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                viewModel = authViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("onboarding") {
                            OnboardingScreen(
                                viewModel = financeViewModel,
                                onSetupComplete = {
                                    navController.navigate("main") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("main") {
                            MainFinanceContainer(
                                viewModel = financeViewModel,
                                onLogout = {
                                    financeViewModel.logout()
                                    navController.navigate("login") {
                                        popUpTo("main") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
