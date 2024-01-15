package com.example.amania.view.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amania.model.Product
import com.example.amania.model.ProductCategory
import com.example.amania.viewmodel.ShopViewModel
import com.example.amania.viewmodel.AuthViewModel
import com.example.amania.view.ui.components.ProductImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToProductDetail: (Int) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToProductManagement: () -> Unit,
    onLogout: () -> Unit, // Added logout parameter
    shopViewModel: ShopViewModel,
    authViewModel: AuthViewModel? = null, // Added optional AuthViewModel
    showTopAppBar: Boolean = true // Added parameter to control top app bar visibility
) {
    val products by shopViewModel.products.collectAsState()
    val selectedCategory by shopViewModel.selectedCategory.collectAsState()
    val cartItems by shopViewModel.cartItems.collectAsState()
    val isAdmin = authViewModel?.isAdmin() ?: false
    
    // Filter products based on selected category
    val filteredProducts = remember(products, selectedCategory) {
        if (selectedCategory == null) {
            products
        } else {
            products.filter { it.category == selectedCategory }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize() // This ensures the Column takes full screen height
    ) {
        // Top App Bar (only show if showTopAppBar is true)
        if (showTopAppBar) {
            TopAppBar(
                title = { Text("Amania Clothing Store") },
                actions = {
                    Box {
                        IconButton(onClick = onNavigateToCart) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart"
                            )
                        }
                        if (cartItems.isNotEmpty()) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(cartItems.size.toString())
                            }
                        }
                    }
                    // Only show admin features for admin users
                    if (isAdmin) {
                        IconButton(onClick = onNavigateToProductManagement) {
                            Text("+", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    // Logout button for all users
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
        
        // Category Filter
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CategoryChip(
                    text = "All",
                    isSelected = selectedCategory == null,
                    onClick = { shopViewModel.selectCategory(null) }
                )
            }
            items(ProductCategory.values()) { category ->
                CategoryChip(
                    text = category.name,
                    isSelected = selectedCategory == category,
                    onClick = { shopViewModel.selectCategory(category) }
                )
            }
        }
        
        // Products Grid - Fixed scrolling with proper weight and fillMaxSize
        LazyColumn(
            modifier = Modifier
                .weight(1f) // This makes it take remaining space
                .fillMaxWidth(), // Ensure it takes full width
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Debug item to show product count
            item {
                Text(
                    text = "Showing ${filteredProducts.size} products${if (selectedCategory != null) " in ${selectedCategory.name}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            items(filteredProducts) { product ->
                ProductCard(
                    product = product,
                    onProductClick = { onNavigateToProductDetail(product.id) },
                    onAddToCart = { size ->
                        shopViewModel.addToCart(product, size, 1)
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    onProductClick: () -> Unit,
    onAddToCart: (String) -> Unit
) {
    var selectedSize by remember { mutableStateOf(product.availableSizes.firstOrNull() ?: "") }
    var showSizeDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Product Image
            ProductImage(
                imageUrl = product.imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentDescription = "Product image for ${product.name}"
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "NPR ${String.format("%.0f", product.price)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { showSizeDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Cart")
            }
        }
    }
    
    if (showSizeDialog) {
        AlertDialog(
            onDismissRequest = { showSizeDialog = false },
            title = { Text("Select Size") },
            text = {
                Column {
                    product.availableSizes.forEach { size ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSize = size }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedSize == size,
                                onClick = { selectedSize = size }
                            )
                            Text(size, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (selectedSize.isNotEmpty()) {
                            onAddToCart(selectedSize)
                            showSizeDialog = false
                        }
                    }
                ) {
                    Text("Add to Cart")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSizeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
} 