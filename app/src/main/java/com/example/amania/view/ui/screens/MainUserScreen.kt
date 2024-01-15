package com.example.amania.view.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.amania.viewmodel.AuthViewModel
import com.example.amania.viewmodel.ShopViewModel

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Search : BottomNavItem("search", "Search", Icons.Default.Search)
    object Profile : BottomNavItem("profile", "Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainUserScreen(
    onNavigateToProductDetail: (Int) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToProductManagement: () -> Unit,
    onLogout: () -> Unit,
    shopViewModel: ShopViewModel,
    authViewModel: AuthViewModel
) {
    val cartItems by shopViewModel.cartItems.collectAsState()
    var selectedTab by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Home) }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(BottomNavItem.Home, BottomNavItem.Search, BottomNavItem.Profile).forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = selectedTab == item,
                        onClick = { selectedTab = item }
                    )
                }
            }
        },
        floatingActionButton = {
            // Cart FAB
            FloatingActionButton(
                onClick = onNavigateToCart,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart"
                    )
                    if (cartItems.isNotEmpty()) {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Text(cartItems.size.toString())
                        }
                    }
                }
            }
        }
            ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                BottomNavItem.Home -> {
                    HomeScreen(
                        onNavigateToProductDetail = onNavigateToProductDetail,
                        onNavigateToCart = onNavigateToCart,
                        onNavigateToProductManagement = onNavigateToProductManagement,
                        onLogout = onLogout,
                        shopViewModel = shopViewModel,
                        authViewModel = authViewModel,
                        showTopAppBar = false // Hide top app bar since we have bottom navigation
                    )
                }
                BottomNavItem.Search -> {
                    SearchScreen(
                        onNavigateBack = { selectedTab = BottomNavItem.Home },
                        onNavigateToProductDetail = onNavigateToProductDetail,
                        onLogout = onLogout,
                        shopViewModel = shopViewModel
                    )
                }
                BottomNavItem.Profile -> {
                    UserProfileScreen(
                        onNavigateBack = { selectedTab = BottomNavItem.Home },
                        onLogout = onLogout,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
} 