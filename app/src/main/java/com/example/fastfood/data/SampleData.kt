package com.example.fastfood.data

import com.example.fastfood.R


// --- SAMPLE DATA ---

val foodItems = listOf(
    // Let's assign some items to Domino's (res1)
    FoodItem("3", "Cheesy Pizza", "Cheesy layered pizza delight", R.drawable.img_cheesypizza, 10.0, "10$", "20-30min", "9.6", restaurantId = "res1"),
    FoodItem("7", "Mushroom Pasta", "Pasta in creamy mushroom sauce", R.drawable.img_mashroompasta, 7.0, "7$", "25-35min", "9.1", restaurantId = "res1"),

    // Let's assign some items to Burger King (res2)
    FoodItem("2", "Spicy Burger", "Juicy burger with spicy sauce", R.drawable.img_spicyburger, 6.0, "6$", "35-40min", "9.2", restaurantId = "res2"),
    FoodItem("5", "Crispy Chicken", "Fried chicken with crispy skin and tender meat", R.drawable.img_crispychicken, 8.0, "8$", "30-40min", "9.3", restaurantId = "res2"),
    FoodItem("8", "BBQ Wings", "Spicy BBQ chicken wings with dip", R.drawable.img_bbqwings, 5.0, "5$", "15-20min", "9.0", restaurantId = "res2"),

    // Let's assign some items to Sweet Treats (res4) and the "dessert" category
    FoodItem("11", "Fruit Bowl", "Fresh mixed fruit served chilled", R.drawable.img_fruitbowl, 4.0, "4$", "10-15min", "9.8", restaurantId = "res4", categoryId = "dessert"),
    FoodItem("4", "Sweet Noodles", "Noodles with a sweet & spicy kick", R.drawable.img_sweetnoodles, 2.0, "2$", "60-90min", "9.7", restaurantId = "res4", categoryId = "dessert"),


    // Items assigned to the "brunch" category but no specific restaurant
    FoodItem("1", "Crazy Taco", "Tacos with extra crunch and flavor", R.drawable.img_crazytacos, 3.0, "3$", "40-50min", "9.5", categoryId = "brunch"),
    FoodItem("6", "Veg Supreme Roll", "Roll stuffed with veggies and tangy sauce", R.drawable.img_vegroll, 4.0, "4$", "20-25min", "8.9", categoryId = "brunch"),
    FoodItem("9", "Hakka Noodles", "Chinese-style stir-fried noodles", R.drawable.img_hakkanoodles, 3.0, "3$", "20-30min", "9.4", categoryId = "brunch"),
    FoodItem("10", "Paneer Tikka", "Grilled paneer with Indian spices", R.drawable.img_paneertikka, 6.0, "6$", "25-30min", "9.2", categoryId = "brunch")
)


val popularItems = listOf(
    PopularItem("1", "Berry Smoothie", "Fresh berries blended with yogurt", R.drawable.img_berrysmoothie, 4.0, "4$", "5-10min", "9.6"),
    PopularItem("2", "Pasta Alfredo", "Creamy white sauce pasta with herbs", R.drawable.img_pasta, 6.0, "6$", "30-40min", "9.3"),
    PopularItem("3", "Veggie Wrap", "Healthy wrap packed with fresh veggies", R.drawable.img_veggiewrap, 5.0, "5$", "25-30min", "9.0"),
    PopularItem("4", "Sweet Noodles", "Noodles with a sweet & spicy kick", R.drawable.img_sweetnoodles, 2.0, "2$", "60-90min", "9.7"),
    PopularItem("5", "Grilled Sandwich", "Crispy grilled sandwich with cheese", R.drawable.img_grilledsandwitch, 4.0, "4$", "15-20min", "8.8"),
    PopularItem("6", "Spicy Burger", "Juicy burger with spicy sauce", R.drawable.img_spicyburger, 6.0, "6$", "35-40min", "9.2"),
    PopularItem("7", "Chicken Biryani", "Aromatic basmati rice with spiced chicken", R.drawable.img_chickenbriyani, 7.0, "7$", "45-55min", "9.4"),
    PopularItem("8", "Cheesy Pizza", "Cheesy layered pizza delight", R.drawable.img_cheesypizza, 10.0, "10$", "20-30min", "9.6"),
    PopularItem("9", "Sushi Platter", "Assorted sushi with soy and wasabi", R.drawable.img_sushiplatter, 12.0, "12$", "20-25min", "9.1"),
    PopularItem("10", "Loaded Fries", "Crispy fries topped with cheese & bacon", R.drawable.img_loadedfries, 3.0, "3$", "10-15min", "8.9"),
    PopularItem("11", "Crazy Taco", "Tacos with extra crunch and flavor", R.drawable.img_crazytacos, 3.0, "3$", "40-50min", "9.5"),
    PopularItem("12", "Falafel Bowl", "Middle Eastern chickpea delight", R.drawable.img_fafelbowl, 6.0, "6$", "35-45min", "9.0"),
)

val sampleCategories = listOf(
    CategoryItem(id = "brunch", name = "Brunch", imageRes = R.drawable.img_brunch, description = "94 Pieces"),
    CategoryItem(id = "seafood", name = "Sea food", imageRes = R.drawable.img_seafood, description = "43 Pieces"),
    CategoryItem(id = "dessert", name = "Dessert", imageRes = R.drawable.img_desserts, description = "38 Pieces")
)

val sampleRestaurants = listOf(
    RestaurantItem("res1", "Burger Palace", "Best grilled burgers in town", R.drawable.img_spicyburger, "Free", "30-40 min", "9.1"),
    RestaurantItem("res2", "Taco Fiesta", "Authentic Mexican tacos", R.drawable.img_crazytacos, "$2", "25-35 min", "9.3"),
    RestaurantItem("res3", "Pizza Central", "Wood-fired pizza with cheese burst", R.drawable.img_cheesypizza, "$3", "40-50 min", "9.4"),
    RestaurantItem("res4", "Noodle Express", "Quick Asian-style noodles", R.drawable.img_sweetnoodles, "$1.5", "20-30 min", "9.0"),
    RestaurantItem("res5", "Sweet Tooth", "Desserts and ice creams", R.drawable.img_desserts, "Free", "15-20 min", "9.6")
)

// This list now uses your FoodItem data structure and is linked to the restaurants/categories above
val allFoodItems = listOf(
    FoodItem("1", "Crazy Taco", "Tacos with extra crunch and flavor", R.drawable.img_crazytacos, 3.0, "3$", "40-50min", "9.5", categoryId = "brunch"),
    FoodItem("2", "Spicy Burger", "Juicy burger with spicy sauce", R.drawable.img_spicyburger, 6.0, "6$", "35-40min", "9.2", restaurantId = "res2"),
    FoodItem("3", "Cheesy Pizza", "Cheesy layered pizza delight", R.drawable.img_cheesypizza, 10.0, "10$", "20-30min", "9.6", restaurantId = "res1"),
    FoodItem("4", "Sweet Noodles", "Noodles with a sweet & spicy kick", R.drawable.img_sweetnoodles, 2.0, "2$", "60-90min", "9.7", restaurantId = "res4", categoryId = "dessert"),
    FoodItem("5", "Crispy Chicken", "Fried chicken with crispy skin and tender meat", R.drawable.img_crispychicken, 8.0, "8$", "30-40min", "9.3", restaurantId = "res2"),
    FoodItem("6", "Veg Supreme Roll", "Roll stuffed with veggies and tangy sauce", R.drawable.img_vegroll, 4.0, "4$", "20-25min", "8.9", categoryId = "brunch"),
    FoodItem("7", "Mushroom Pasta", "Pasta in creamy mushroom sauce", R.drawable.img_mashroompasta, 7.0, "7$", "25-35min", "9.1", restaurantId = "res1"),
    FoodItem("8", "BBQ Wings", "Spicy BBQ chicken wings with dip", R.drawable.img_bbqwings, 5.0, "5$", "15-20min", "9.0", restaurantId = "res2"),
    FoodItem("9", "Hakka Noodles", "Chinese-style stir-fried noodles", R.drawable.img_hakkanoodles, 3.0, "3$", "20-30min", "9.4", categoryId = "brunch"),
    FoodItem("10", "Paneer Tikka", "Grilled paneer with Indian spices", R.drawable.img_paneertikka, 6.0, "6$", "25-30min", "9.2"), // No specific restaurant/category
    FoodItem("11", "Fruit Bowl", "Fresh mixed fruit served chilled", R.drawable.img_fruitbowl, 4.0, "4$", "10-15min", "9.8", restaurantId = "res4", categoryId = "dessert")
)
