package com.example.fastfood.data

data class CategoryItem(
    val id: String,
    val name: String,
    val imageRes: Int,
    val description: String // <-- Make sure this property exists
)
