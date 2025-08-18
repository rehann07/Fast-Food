package com.example.fastfood.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.fastfood.R
import com.example.fastfood.components.AddToCartBottomSheet
import com.example.fastfood.data.FoodItem
import com.example.fastfood.data.foodItems
import com.example.fastfood.navigation.Routes
import com.example.fastfood.viewmodels.CartViewModel

@Composable
fun SearchScreen(navController: NavController) {
    val tags = listOf(
        "Burger", "Vegetarian", "Healthy", "Wrap", "Fast Food", "Salad", "Snack",
        "Sandwich", "Sushi", "Desserts", "Thai", "Lunch", "Pizza", "Kebab",
        "Breakfast", "Wings"
    )

    var searchText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val filteredTags = tags.filter {
        searchText.isBlank() || it.contains(searchText, ignoreCase = true)
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text("Search") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF2F2F2),
                unfocusedContainerColor = Color(0xFFF2F2F2),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchText.isNotBlank()) {
                    focusManager.clearFocus()
                    navController.navigate(Routes.searchResultWithTag(searchText.trim()))
                }
            }),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Popular Categories",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 100.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredTags.isEmpty()) {
                item {
                    Text("No matching tags found.", color = Color.Gray)
                }
            } else {
                items(filteredTags) { tag ->
                    CategoryChip(text = tag) {
                        focusManager.clearFocus()
                        searchText = tag
                        navController.navigate(Routes.searchResultWithTag(tag))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(text: String, onClick: () -> Unit) {
    Surface(
        color = Color(0xFFF2F2F2), // Use a light gray color for the background
        shape = RoundedCornerShape(50),
        shadowElevation = 4.dp,
        modifier = Modifier
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 36.dp) // Ensures a minimum height
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                color = Color(0xFFF24E1E), // Use the primary orange for the text
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

        }
    }
}
@Composable
fun SearchResultScreen(navController: NavController, tag: String, cartViewModel: CartViewModel) {
    val results = foodItems.filter {
        it.name.contains(tag, ignoreCase = true) || it.description.contains(tag, ignoreCase = true)
    }

    val context = LocalContext.current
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                start = 16.dp,
                end = 16.dp
            )
    ) {
        // 🔙 Custom Back Button + Title Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Results for \"$tag\"",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No matching food found.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results) { item ->
                    FoodCard(
                        foodItem = item,
                        onItemClick = {
                                foodItem ->
                            // Same logic: set the selected item to show the sheet
                            selectedFoodItem = foodItem
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FoodCard(foodItem: FoodItem,onItemClick: (FoodItem) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable { onItemClick(foodItem) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = foodItem.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = foodItem.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = foodItem.description,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        maxLines = 2
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    InfoRow(R.drawable.ic_deliver, foodItem.delivery)
                    InfoRow(R.drawable.ic_time, foodItem.time)
                    InfoRow(R.drawable.ic_star, foodItem.rating)
                }
            }
        }
    }
}

@Composable
fun InfoRow(iconRes: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(id = iconRes), contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 12.sp, color = Color.DarkGray)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SearchScreenPreview() {
    MaterialTheme {
        SearchScreen(navController = rememberNavController())
    }
}
