package com.example.amania

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.amania.view.navigation.NavigationDestinations
import com.example.amania.view.navigation.Screen
import com.example.amania.view.ui.screens.*
import com.example.amania.view.ui.theme.AmaniaTheme
import com.example.amania.viewmodel.AuthViewModel
import com.example.amania.viewmodel.ShopViewModel
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Test Firebase connection
        testFirebaseConnection()
        
        setContent {
            AmaniaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AmaniaApp()
                }
            }
        }
    }
    
    private fun testFirebaseConnection() {
        FirebaseDatabase.getInstance().reference.child("test").child("connection")
            .setValue(mapOf("timestamp" to System.currentTimeMillis()))
            .addOnSuccessListener {
                Log.d("Firebase", "✅ Firebase Realtime Database connection successful!")
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "❌ Firebase Realtime Database connection failed: ${e.message}")
            }
    }
}

@Composable
fun AmaniaApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val shopViewModel: ShopViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = NavigationDestinations.LOGIN
    ) {
        composable(NavigationDestinations.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(NavigationDestinations.REGISTER) },
                onNavigateToForgotPassword = { navController.navigate(NavigationDestinations.FORGOT_PASSWORD) },
                onLoginSuccess = { navController.navigate(NavigationDestinations.MAIN_USER) }, // Changed to MAIN_USER
                onAdminLoginSuccess = { navController.navigate(NavigationDestinations.ADMIN_HOME) },
                authViewModel = authViewModel
            )
        }
        
        composable(NavigationDestinations.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = { 
                    authViewModel.clearRegistrationSuccess()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(NavigationDestinations.REGISTER) { inclusive = true }
                    }
                },
                onRegisterSuccess = { 
                    // This won't be called anymore since we handle success in RegisterScreen
                },
                authViewModel = authViewModel
            )
        }
        
        composable(NavigationDestinations.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateToLogin = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }
        
        // Main User Screen with Bottom Navigation
        composable(NavigationDestinations.MAIN_USER) {
            MainUserScreen(
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToCart = { navController.navigate(NavigationDestinations.CART) },
                onNavigateToProductManagement = { navController.navigate(NavigationDestinations.PRODUCT_MANAGEMENT) },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel,
                authViewModel = authViewModel
            )
        }
        
        // Keep the old HOME route for backward compatibility (admin still uses it)
        composable(NavigationDestinations.HOME) {
            HomeScreen(
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToCart = { navController.navigate(NavigationDestinations.CART) },
                onNavigateToProductManagement = { navController.navigate(NavigationDestinations.PRODUCT_MANAGEMENT) },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel,
                authViewModel = authViewModel
            )
        }
        
        composable(NavigationDestinations.ADMIN_HOME) {
            AdminHomeScreen(
                onNavigateToProductManagement = { navController.navigate(NavigationDestinations.PRODUCT_MANAGEMENT) },
                onNavigateToUserManagement = { navController.navigate(NavigationDestinations.USER_MANAGEMENT) },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel
            )
        }
        
        composable(
            route = "${NavigationDestinations.PRODUCT_DETAIL}/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            ProductDetailScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel
            )
        }
        
        composable(NavigationDestinations.CART) {
            CartScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCheckout = { navController.navigate(NavigationDestinations.CHECKOUT) },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel
            )
        }
        
        composable(NavigationDestinations.CHECKOUT) {
            CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
                onOrderSuccess = { navController.navigate(NavigationDestinations.ORDER_SUCCESS) },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel
            )
        }
        
        composable(NavigationDestinations.ORDER_SUCCESS) {
            OrderSuccessScreen(
                onNavigateToHome = {
                    navController.navigate(NavigationDestinations.HOME) {
                        popUpTo(NavigationDestinations.HOME) { inclusive = true }
                    }
                }
            )
        }
        
        composable(NavigationDestinations.PRODUCT_MANAGEMENT) {
            ProductManagementScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = { 
                    authViewModel.logout()
                    navController.navigate(NavigationDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                shopViewModel = shopViewModel
            )
        }
    }
}


