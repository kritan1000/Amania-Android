package com.example.amania.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.example.amania.model.CartItem
import kotlinx.coroutines.tasks.await

class FirebaseCartRepository {
    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private fun getCartCollection() = database.reference.child("carts")
    
    suspend fun getCartItems(): List<CartItem> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        return try {
            Log.d("FirebaseCart", "🔄 Fetching cart items for user: $userId")
            val snapshot = getCartCollection().child(userId).child("items").get().await()
            val cartItems = mutableListOf<CartItem>()
            for (child in snapshot.children) {
                val cartItem = child.getValue(CartItem::class.java)
                cartItem?.let { cartItems.add(it) }
            }
            Log.d("FirebaseCart", "✅ Retrieved ${cartItems.size} cart items")
            cartItems
        } catch (e: Exception) {
            Log.e("FirebaseCart", "❌ Failed to get cart items: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun addToCart(cartItem: CartItem): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return try {
            Log.d("FirebaseCart", "🔄 Adding item to cart: ${cartItem.productName}")
            getCartCollection().child(userId).child("items").child(cartItem.productId.toString()).setValue(cartItem).await()
            Log.d("FirebaseCart", "✅ Item added to cart successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseCart", "❌ Failed to add item to cart: ${e.message}")
            false
        }
    }
    
    suspend fun removeFromCart(productId: Int, size: String): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return try {
            Log.d("FirebaseCart", "🔄 Removing item from cart: $productId")
            getCartCollection().child(userId).child("items").child(productId.toString()).removeValue().await()
            Log.d("FirebaseCart", "✅ Item removed from cart successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseCart", "❌ Failed to remove item from cart: ${e.message}")
            false
        }
    }
    
    suspend fun updateCartItemQuantity(productId: Int, size: String, quantity: Int): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return try {
            Log.d("FirebaseCart", "🔄 Updating cart item quantity: $productId")
            val cartItems = getCartItems()
            val item = cartItems.find { it.productId == productId && it.size == size }
            item?.let {
                val updatedItem = it.copy(quantity = quantity)
                getCartCollection().child(userId).child("items").child(productId.toString()).setValue(updatedItem).await()
                Log.d("FirebaseCart", "✅ Cart item quantity updated successfully")
            }
            true
        } catch (e: Exception) {
            Log.e("FirebaseCart", "❌ Failed to update cart item quantity: ${e.message}")
            false
        }
    }
    
    suspend fun getCartTotal(): Double {
        val cartItems = getCartItems()
        return cartItems.sumOf { it.price * it.quantity }
    }
    
    suspend fun clearCart(): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return try {
            Log.d("FirebaseCart", "🔄 Clearing cart for user: $userId")
            getCartCollection().child(userId).removeValue().await()
            Log.d("FirebaseCart", "✅ Cart cleared successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseCart", "❌ Failed to clear cart: ${e.message}")
            false
        }
    }
} 