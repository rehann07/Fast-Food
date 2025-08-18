package com.example.fastfood.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fastfood.components.AddToCartBottomSheet
import com.example.fastfood.components.FoodItemRow
import com.example.fastfood.data.FoodItem
import com.example.fastfood.data.allFoodItems
import com.example.fastfood.data.sampleCategories
import com.example.fastfood.viewmodels.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    categoryId: String
) {
    val context = LocalContext.current
    val category = sampleCategories.find { it.id == categoryId }
    val foodItems = allFoodItems.filter { it.categoryId == categoryId }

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

    if (category == null) {
        Text("Category not found!")
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category.name) },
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
