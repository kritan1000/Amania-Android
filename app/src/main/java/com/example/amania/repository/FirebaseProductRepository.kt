package com.example.amania.repository

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import com.example.amania.model.Product
import com.example.amania.model.ProductCategory
import kotlinx.coroutines.tasks.await

class FirebaseProductRepository {
    private val database = FirebaseDatabase.getInstance()
    private val productsRef = database.reference.child("products")
    
    suspend fun getAllProducts(): List<Product> {
        return try {
            Log.d("FirebaseProduct", "🔄 Fetching all products")
            val snapshot = productsRef.get().await()
            val products = mutableListOf<Product>()
            for (child in snapshot.children) {
                val product = child.getValue(Product::class.java)
                product?.let { products.add(it) }
            }
            Log.d("FirebaseProduct", "✅ Retrieved ${products.size} products")
            products
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to get products: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getProductsByCategory(category: ProductCategory): List<Product> {
        return try {
            Log.d("FirebaseProduct", "🔄 Fetching products for category: ${category.name}")
            val allProducts = getAllProducts()
            val filteredProducts = allProducts.filter { it.category == category }
            Log.d("FirebaseProduct", "✅ Retrieved ${filteredProducts.size} products for ${category.name}")
            filteredProducts
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to get products by category: ${e.message}")
            emptyList()
        }
    }
    
    suspend fun getProductById(id: Int): Product? {
        return try {
            Log.d("FirebaseProduct", "🔄 Fetching product with ID: $id")
            val allProducts = getAllProducts()
            val product = allProducts.find { it.id == id }
            Log.d("FirebaseProduct", "✅ Retrieved product: ${product?.name}")
            product
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to get product by ID: ${e.message}")
            null
        }
    }
    
    suspend fun addProduct(product: Product): Boolean {
        return try {
            Log.d("FirebaseProduct", "🔄 Adding product: ${product.name}")
            productsRef.child(product.id.toString()).setValue(product).await()
            Log.d("FirebaseProduct", "✅ Product added successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to add product: ${e.message}")
            false
        }
    }
    
    suspend fun updateProduct(product: Product): Boolean {
        return try {
            Log.d("FirebaseProduct", "🔄 Updating product: ${product.name}")
            productsRef.child(product.id.toString()).setValue(product).await()
            Log.d("FirebaseProduct", "✅ Product updated successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to update product: ${e.message}")
            false
        }
    }
    
    suspend fun deleteProduct(productId: Int): Boolean {
        return try {
            Log.d("FirebaseProduct", "🔄 Deleting product with ID: $productId")
            productsRef.child(productId.toString()).removeValue().await()
            Log.d("FirebaseProduct", "✅ Product deleted successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to delete product: ${e.message}")
            false
        }
    }
    
    suspend fun getNextProductId(): Int {
        return try {
            Log.d("FirebaseProduct", "🔄 Getting next product ID")
            val allProducts = getAllProducts()
            val nextId = if (allProducts.isEmpty()) 1 else allProducts.maxOf { it.id } + 1
            Log.d("FirebaseProduct", "✅ Next product ID: $nextId")
            nextId
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to get next product ID: ${e.message}")
            1
        }
    }
    
    // Method to initialize sample products for testing
    suspend fun initializeSampleProducts(): Boolean {
        return try {
            Log.d("FirebaseProduct", "🔄 Initializing sample products")
            
            val sampleProducts = listOf(
                Product(
                    id = 1,
                    name = "Classic White T-Shirt",
                    description = "Comfortable cotton t-shirt perfect for everyday wear",
                    price = 1500.0,
                    category = ProductCategory.TSHIRTS,
                    availableSizes = listOf("S", "M", "L", "XL"),
                    imageUrl = "https://picsum.photos/300/400?random=1"
                ),
                Product(
                    id = 2,
                    name = "Blue Denim Jeans",
                    description = "Stylish blue denim jeans with perfect fit",
                    price = 2500.0,
                    category = ProductCategory.PANTS,
                    availableSizes = listOf("30", "32", "34", "36"),
                    imageUrl = "https://picsum.photos/300/400?random=2"
                ),
                Product(
                    id = 3,
                    name = "Black Leather Jacket",
                    description = "Premium leather jacket for a stylish look",
                    price = 5000.0,
                    category = ProductCategory.JACKET,
                    availableSizes = listOf("S", "M", "L", "XL"),
                    imageUrl = "https://picsum.photos/300/400?random=3"
                ),
                Product(
                    id = 4,
                    name = "Formal White Shirt",
                    description = "Elegant formal shirt for professional occasions",
                    price = 2000.0,
                    category = ProductCategory.SHIRT,
                    availableSizes = listOf("S", "M", "L", "XL"),
                    imageUrl = "https://picsum.photos/300/400?random=4"
                ),
                Product(
                    id = 5,
                    name = "Striped Polo T-Shirt",
                    description = "Casual striped polo t-shirt for casual outings",
                    price = 1800.0,
                    category = ProductCategory.TSHIRTS,
                    availableSizes = listOf("S", "M", "L"),
                    imageUrl = "https://picsum.photos/300/400?random=5"
                ),
                Product(
                    id = 6,
                    name = "Khaki Chino Pants",
                    description = "Comfortable khaki chino pants for casual wear",
                    price = 2200.0,
                    category = ProductCategory.PANTS,
                    availableSizes = listOf("30", "32", "34"),
                    imageUrl = "https://picsum.photos/300/400?random=6"
                )
            )
            
            for (product in sampleProducts) {
                productsRef.child(product.id.toString()).setValue(product).await()
            }
            
            Log.d("FirebaseProduct", "✅ Sample products initialized successfully")
            true
        } catch (e: Exception) {
            Log.e("FirebaseProduct", "❌ Failed to initialize sample products: ${e.message}")
            false
        }
    }
} 