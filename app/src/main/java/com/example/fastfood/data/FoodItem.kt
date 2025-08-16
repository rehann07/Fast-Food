package com.example.fastfood.data

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val imageRes: Int,
    val price: Double,
    val delivery: String,
    val time: String,
    val rating: String,
    // These IDs link the food to a restaurant and category.
    // They are nullable in case some items don't have a category/restaurant.
    val restaurantId: String? = null,
    val categoryId: String? = null
)
