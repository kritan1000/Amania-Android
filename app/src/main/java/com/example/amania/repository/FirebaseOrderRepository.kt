package com.example.amania.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.example.amania.model.Order
import com.example.amania.model.CartItem
import kotlinx.coroutines.tasks.await

class FirebaseOrderRepository {
    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val cartRepository = FirebaseCartRepository()
    
    private fun getOrdersCollection() = database.reference.child("orders")
    
    suspend fun placeOrder(): Order {
        val userId = auth.currentUser?.uid ?: throw Exception("User not authenticated")
        val cartItems = cartRepository.getCartItems()
        val total = cartRepository.getCartTotal()
        
        return try {
            Log.d("FirebaseOrder", "🔄 Placing order for user: $userId")
            val order = Order(id = System.currentTimeMillis().toString(), userId = userId, items = cartItems, total = total)
            getOrdersCollection().child(order.id).setValue(order).await()
            cartRepository.clearCart()
            Log.d("FirebaseOrder", "✅ Order placed successfully: ${order.id}")
            order
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to place order: ${e.message}")
            throw Exception("Failed to place order: ${e.message}")
        }
    }
    
    suspend fun getAllOrders(): List<Order> {
        return try {
            Log.d("FirebaseOrder", "🔄 Fetching all orders")
            val snapshot = getOrdersCollection().get().await()
            val orders = mutableListOf<Order>()
            for (child in snapshot.children) {
                val order = child.getValue(Order::class.java)
                order?.let { orders.add(it) }
            }
            Log.d("FirebaseOrder", "✅ Retrieved ${orders.size} orders")
            orders
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to get orders: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getOrderById(orderId: String): Order? {
        return try {
            Log.d("FirebaseOrder", "🔄 Fetching order with ID: $orderId")
            val snapshot = getOrdersCollection().child(orderId).get().await()
            val order = snapshot.getValue(Order::class.java)
            Log.d("FirebaseOrder", "✅ Retrieved order: ${order?.id}")
            order
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to get order by ID: ${e.message}")
            null
        }
    }
    
    suspend fun getOrdersByDateRange(startDate: Long, endDate: Long): List<Order> {
        return try {
            Log.d("FirebaseOrder", "🔄 Fetching orders between $startDate and $endDate")
            val snapshot = getOrdersCollection().orderByChild("createdAt")
                .startAt(startDate.toDouble()).endAt(endDate.toDouble()).get().await()
            val orders = mutableListOf<Order>()
            for (child in snapshot.children) {
                val order = child.getValue(Order::class.java)
                order?.let { orders.add(it) }
            }
            Log.d("FirebaseOrder", "✅ Retrieved ${orders.size} orders in date range")
            orders
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to get orders by date range: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getTotalOrders(): Int {
        return try {
            Log.d("FirebaseOrder", "🔄 Getting total orders count")
            val allOrders = getAllOrders()
            Log.d("FirebaseOrder", "✅ Total orders: ${allOrders.size}")
            allOrders.size
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to get total orders: ${e.message}")
            0
        }
    }
    
    suspend fun getTotalRevenue(): Double {
        return try {
            Log.d("FirebaseOrder", "🔄 Getting total revenue")
            val allOrders = getAllOrders()
            val totalRevenue = allOrders.sumOf { it.total }
            Log.d("FirebaseOrder", "✅ Total revenue: $totalRevenue")
            totalRevenue
        } catch (e: Exception) {
            Log.e("FirebaseOrder", "❌ Failed to get total revenue: ${e.message}")
            0.0
        }
    }
} 