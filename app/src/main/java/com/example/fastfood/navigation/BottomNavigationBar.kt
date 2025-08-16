package com.example.fastfood.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fastfood.R

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Discover", R.drawable.ic_discover, "discover"),
        BottomNavItem("Restaurants", R.drawable.ic_resto, "restaurants"),
        BottomNavItem("Search",R.drawable.ic_search, "search"),
        BottomNavItem("Favourite", R.drawable.ic_fav, "favorite"),
        BottomNavItem("Profile", R.drawable.ic_profile, "profile")
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    currentRoute?.let {
                        if (it != item.route) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                },
                icon = { Icon(painter = painterResource(id = item.icon), contentDescription = item.title) },
                label = {
                    Text(
                        text = item.title,
                        fontSize = 9.sp, // Reduce font size
                        maxLines = 1      // Prevent wrapping
                    )
                }

            )
        }
    }
}



@Composable
fun FavoriteScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Favorite Screen")
    }
}

@Preview
@Composable
fun Prev1() {
    val fakeNavController = rememberNavController()  // Create a mock navigation controller
    BottomNavigationBar(navController = fakeNavController)
}
