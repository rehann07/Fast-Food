package com.example.fastfood.data

// This combines your AllRestaurantsItem structure with the necessary 'id'
data class RestaurantItem(
    val id: String, // The 'id' is essential for navigation
    val name: String,
    val description: String,
    val imageRes: Int,
    val delivery: String,
    val time: String,
    val rating: String
)

