package com.example.amania.view.navigation

object NavigationDestinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val ADMIN_HOME = "admin_home" // Added admin home
    const val MAIN_USER = "main_user" // Added main user screen with bottom navigation
    const val SEARCH = "search" // Added search screen
    const val PROFILE = "profile" // Added profile screen
    const val PRODUCT_DETAIL = "product_detail"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "order_success"
    const val PRODUCT_MANAGEMENT = "product_management"
    const val USER_MANAGEMENT = "user_management" // Added user management
    const val ANALYTICS = "analytics" // Added analytics
}

sealed class Screen(val route: String) {
    object Login : Screen(NavigationDestinations.LOGIN)
    object Register : Screen(NavigationDestinations.REGISTER)
    object ForgotPassword : Screen(NavigationDestinations.FORGOT_PASSWORD)
    object Home : Screen(NavigationDestinations.HOME)
    object AdminHome : Screen(NavigationDestinations.ADMIN_HOME) // Added admin home
    object MainUser : Screen(NavigationDestinations.MAIN_USER) // Added main user screen
    object Search : Screen(NavigationDestinations.SEARCH) // Added search screen
    object Profile : Screen(NavigationDestinations.PROFILE) // Added profile screen
    object ProductDetail : Screen("${NavigationDestinations.PRODUCT_DETAIL}/{productId}") {
        fun createRoute(productId: Int) = "${NavigationDestinations.PRODUCT_DETAIL}/$productId"
    }
    object Cart : Screen(NavigationDestinations.CART)
    object Checkout : Screen(NavigationDestinations.CHECKOUT)
    object OrderSuccess : Screen(NavigationDestinations.ORDER_SUCCESS)
    object ProductManagement : Screen(NavigationDestinations.PRODUCT_MANAGEMENT)
    object UserManagement : Screen(NavigationDestinations.USER_MANAGEMENT) // Added user management
    object Analytics : Screen(NavigationDestinations.ANALYTICS) // Added analytics
} 