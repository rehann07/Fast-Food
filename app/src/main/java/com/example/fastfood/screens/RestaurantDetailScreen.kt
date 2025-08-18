package com.example.fastfood.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fastfood.components.AddToCartBottomSheet
import com.example.fastfood.components.FoodItemRow // We'll create this
import com.example.fastfood.data.FoodItem
import com.example.fastfood.data.allFoodItems
import com.example.fastfood.data.sampleRestaurants
import com.example.fastfood.viewmodels.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    restaurantId: String
) {
    val context = LocalContext.current
    val restaurant = sampleRestaurants.find { it.id == restaurantId }
    val foodItems = allFoodItems.filter { it.restaurantId == restaurantId }

    // --- NEW: State to manage which food item is selected for the dialog ---
    var selectedFoodItem by remember { mutableStateOf<FoodItem?>(null) }

    // --- Show the bottom sheet when an item is selected ---
    if (selectedFoodItem != null) {
        AddToCartBottomSheet(
            foodItem = selectedFoodItem!!,
            onConfirm = { quantity ->
                cartViewModel.addItemsToCart(selectedFoodItem!!, quantity)
                Toast.makeText(context, "${selectedFoodItem!!.name} added to cart", Toast.LENGTH_SHORT).show()
                selectedFoodItem = null // Close the sheet
            },
            onDismiss = {
                selectedFoodItem = null // Close the sheet
            }
        )
    }

    if (restaurant == null) {
        // Handle case where restaurant is not found
        Text("Restaurant not found!")
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(restaurant.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Header with restaurant image and info
                Image(
                    painter = painterResource(id = restaurant.imageRes),
                    contentDescription = restaurant.name,
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(restaurant.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                // Add more restaurant details here if you want
                Spacer(modifier = Modifier.height(16.dp))
                Text("Menu", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            items(foodItems) { food ->
                FoodItemRow(
                    foodItem = food,
                    onAddToCartClick = {
                            foodItem ->
                        // Same logic: set the selected item to show the sheet
                        selectedFoodItem = foodItem
                    }
                )
            }
        }
    }
}
