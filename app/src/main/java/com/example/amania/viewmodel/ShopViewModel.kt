package com.example.amania.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.amania.repository.Repository
import com.example.amania.model.Product
import com.example.amania.model.ProductCategory
import com.example.amania.model.CartItem
import com.example.amania.model.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShopViewModel : ViewModel() {
    private val repository = Repository()
    
    // Product state
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()
    
    // Cart state
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    private val _cartTotal = MutableStateFlow(0.0)
    val cartTotal: StateFlow<Double> = _cartTotal.asStateFlow()
    
    // Order state
    private val _orderState = MutableStateFlow<OrderState>(OrderState.Idle)
    val orderState: StateFlow<OrderState> = _orderState.asStateFlow()
    
    // Product management state
    private val _productManagementState = MutableStateFlow<ProductManagementState>(ProductManagementState.Idle)
    val productManagementState: StateFlow<ProductManagementState> = _productManagementState.asStateFlow()
    
    init {
        loadProducts()
        loadCartItems()
    }
    
    fun loadProducts() {
        viewModelScope.launch {
            try {
                val products = repository.getAllProducts()
                _products.value = products
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun initializeSampleProducts() {
        viewModelScope.launch {
            try {
                val success = repository.initializeSampleProducts()
                if (success) {
                    loadProducts() // Reload products after initialization
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun selectCategory(category: ProductCategory?) {
        _selectedCategory.value = category
    }
    
    fun loadCartItems() {
        viewModelScope.launch {
            try {
                val cartItems = repository.getCartItems()
                _cartItems.value = cartItems
                updateCartTotal()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    private fun updateCartTotal() {
        viewModelScope.launch {
            try {
                val total = repository.getCartTotal()
                _cartTotal.value = total
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun addToCart(product: Product, size: String, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                val cartItem = CartItem(
                    productId = product.id,
                    productName = product.name,
                    price = product.price,
                    quantity = quantity,
                    size = size,
                    imageUrl = product.imageUrl
                )
                val success = repository.addToCart(cartItem)
                if (success) {
                    loadCartItems()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun removeFromCart(productId: Int, size: String) {
        viewModelScope.launch {
            try {
                val success = repository.removeFromCart(productId, size)
                if (success) {
                    loadCartItems()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun updateCartItemQuantity(productId: Int, size: String, quantity: Int) {
        viewModelScope.launch {
            try {
                val success = repository.updateCartItemQuantity(productId, size, quantity)
                if (success) {
                    loadCartItems()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun placeOrder() {
        viewModelScope.launch {
            try {
                _orderState.value = OrderState.Loading
                val order = repository.placeOrder()
                _orderState.value = OrderState.Success(order)
                loadCartItems() // Refresh cart after order
            } catch (e: Exception) {
                _orderState.value = OrderState.Error(e.message ?: "Failed to place order")
            }
        }
    }
    
    fun clearOrderState() {
        _orderState.value = OrderState.Idle
    }
    
    // Product Management Functions
    fun addProduct(name: String, description: String, price: Double, category: ProductCategory, sizes: List<String>, imageUrl: String = "") {
        viewModelScope.launch {
            try {
                _productManagementState.value = ProductManagementState.Loading
                val nextId = repository.getNextProductId()
                val product = Product(
                    id = nextId,
                    name = name,
                    description = description,
                    price = price,
                    category = category,
                    availableSizes = sizes,
                    imageUrl = imageUrl
                )
                val success = repository.addProduct(product)
                if (success) {
                    _productManagementState.value = ProductManagementState.Success("Product added successfully")
                    loadProducts() // Refresh products list
                } else {
                    _productManagementState.value = ProductManagementState.Error("Failed to add product")
                }
            } catch (e: Exception) {
                _productManagementState.value = ProductManagementState.Error(e.message ?: "Failed to add product")
            }
        }
    }
    
    fun updateProduct(product: Product) {
        viewModelScope.launch {
            try {
                _productManagementState.value = ProductManagementState.Loading
                val success = repository.updateProduct(product)
                if (success) {
                    _productManagementState.value = ProductManagementState.Success("Product updated successfully")
                    loadProducts() // Refresh products list
                } else {
                    _productManagementState.value = ProductManagementState.Error("Failed to update product")
                }
            } catch (e: Exception) {
                _productManagementState.value = ProductManagementState.Error(e.message ?: "Failed to update product")
            }
        }
    }
    
    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            try {
                _productManagementState.value = ProductManagementState.Loading
                val success = repository.deleteProduct(productId)
                if (success) {
                    _productManagementState.value = ProductManagementState.Success("Product deleted successfully")
                    loadProducts() // Refresh products list
                } else {
                    _productManagementState.value = ProductManagementState.Error("Failed to delete product")
                }
            } catch (e: Exception) {
                _productManagementState.value = ProductManagementState.Error(e.message ?: "Failed to delete product")
            }
        }
    }
    
    fun clearProductManagementState() {
        _productManagementState.value = ProductManagementState.Idle
    }
}

sealed class OrderState {
    object Idle : OrderState()
    object Loading : OrderState()
    data class Success(val order: Order) : OrderState()
    data class Error(val message: String) : OrderState()
}

sealed class ProductManagementState {
    object Idle : ProductManagementState()
    object Loading : ProductManagementState()
    data class Success(val message: String) : ProductManagementState()
    data class Error(val message: String) : ProductManagementState()
} 