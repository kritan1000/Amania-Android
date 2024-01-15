package com.example.amania.repository

import com.example.amania.model.User
import com.example.amania.model.Product
import com.example.amania.model.ProductCategory
import com.example.amania.model.CartItem
import com.example.amania.model.Order

class Repository {
    private val authRepository = FirebaseAuthRepository()
    private val productRepository = FirebaseProductRepository()
    private val cartRepository = FirebaseCartRepository()
    private val orderRepository = FirebaseOrderRepository()
    
    // Auth operations
    suspend fun registerUser(email: String, password: String, name: String): Result<Boolean> {
        return authRepository.registerUser(email, password, name)
    }
    
    suspend fun loginUser(email: String, password: String): Result<User?> {
        return authRepository.loginUser(email, password)
    }
    
    suspend fun resetPassword(email: String): Result<Boolean> {
        return authRepository.resetPassword(email)
    }
    
    fun getCurrentUser(): User? {
        return authRepository.getCurrentUser()
    }
    
    fun logout() {
        authRepository.logout()
    }
    
    suspend fun updateUserProfile(name: String): Result<User?> {
        return authRepository.updateUserProfile(name)
    }
    
    // Product operations
    suspend fun getAllProducts(): List<Product> {
        return productRepository.getAllProducts()
    }
    
    suspend fun getProductsByCategory(category: ProductCategory): List<Product> {
        return productRepository.getProductsByCategory(category)
    }
    
    suspend fun getProductById(id: Int): Product? {
        return productRepository.getProductById(id)
    }
    
    suspend fun addProduct(product: Product): Boolean {
        return productRepository.addProduct(product)
    }
    
    suspend fun updateProduct(product: Product): Boolean {
        return productRepository.updateProduct(product)
    }
    
    suspend fun deleteProduct(productId: Int): Boolean {
        return productRepository.deleteProduct(productId)
    }
    
    suspend fun getNextProductId(): Int {
        return productRepository.getNextProductId()
    }
    
    suspend fun initializeSampleProducts(): Boolean {
        return productRepository.initializeSampleProducts()
    }
    
    // Cart operations
    suspend fun getCartItems(): List<CartItem> {
        return cartRepository.getCartItems()
    }
    
    suspend fun addToCart(cartItem: CartItem): Boolean {
        return cartRepository.addToCart(cartItem)
    }
    
    suspend fun removeFromCart(productId: Int, size: String): Boolean {
        return cartRepository.removeFromCart(productId, size)
    }
    
    suspend fun updateCartItemQuantity(productId: Int, size: String, quantity: Int): Boolean {
        return cartRepository.updateCartItemQuantity(productId, size, quantity)
    }
    
    suspend fun getCartTotal(): Double {
        return cartRepository.getCartTotal()
    }
    
    suspend fun clearCart(): Boolean {
        return cartRepository.clearCart()
    }
    
    // Order operations
    suspend fun placeOrder(): Order {
        return orderRepository.placeOrder()
    }
    
    suspend fun getAllOrders(): List<Order> {
        return orderRepository.getAllOrders()
    }
    
    suspend fun getOrderById(orderId: String): Order? {
        return orderRepository.getOrderById(orderId)
    }
    
    suspend fun getOrdersByDateRange(startDate: Long, endDate: Long): List<Order> {
        return orderRepository.getOrdersByDateRange(startDate, endDate)
    }
    
    suspend fun getTotalOrders(): Int {
        return orderRepository.getTotalOrders()
    }
    
    suspend fun getTotalRevenue(): Double {
        return orderRepository.getTotalRevenue()
    }
} 