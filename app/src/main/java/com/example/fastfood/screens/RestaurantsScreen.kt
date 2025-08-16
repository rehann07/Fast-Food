package com.example.fastfood.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fastfood.R
import com.example.fastfood.components.CategoryListRow
import com.example.fastfood.components.RestaurantCard
import com.example.fastfood.data.RestaurantItem
import com.example.fastfood.data.sampleCategories
import com.example.fastfood.data.sampleRestaurants
import com.example.fastfood.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun RestaurantsScreen(navController: NavController) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            RestaurantTopBar() // Using a more specific name for the TopBar
            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Restaurants",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // This now correctly calls the updated SectionHeader
            SectionHeader(
                title = "Categories",
                onSeeAllClick = {
                    navController.navigate(Routes.ALL_CATEGORIES)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            // This now correctly calls the updated CategoryListRow
            CategoryListRow(
                items = sampleCategories,
                onCategoryClick = { category ->
                    navController.navigate(Routes.categoryDetail(category.id))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(title = "All restaurants", showSeeAll = false)
            Spacer(modifier = Modifier.height(8.dp))
            // This now correctly calls the updated AllRestaurantsColumn
            AllRestaurantsColumn(
                items = sampleRestaurants,
                onRestaurantClick = { restaurant ->
                    navController.navigate(Routes.restaurantDetail(restaurant.id))
                }
            )
        }
    }
}


@Composable
fun RestaurantTopBar() {
    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    val database = FirebaseDatabase.getInstance()
    val userAddressesRef = user?.uid?.let {
        database.reference.child("Users").child(it).child("addresses")
    }

    val addresses = remember { mutableStateListOf<AddressItem>() }
    var selectedAddress by remember { mutableStateOf("Select Address") }
    var expanded by remember { mutableStateOf(false) }

    // Load addresses from Firebase
    LaunchedEffect(user) {
        userAddressesRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                addresses.clear()
                snapshot.children.forEach { child ->
                    child.getValue(String::class.java)?.let {
                        addresses.add(AddressItem(key = child.key ?: "", address = it))
                    }
                }
                if (selectedAddress == "Select Address" && addresses.isNotEmpty()) {
                    selectedAddress = addresses.first().address
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_home),
            contentDescription = "App Icon",
            modifier = Modifier.size(30.dp)
        )

        // Address with Dropdown
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Delivery To",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .wrapContentWidth()
                    .clickable { expanded = true }
            ) {
                Text(
                    text = selectedAddress,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown"
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    addresses.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.address, maxLines = 1) },
                            onClick = {
                                selectedAddress = item.address
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        Image(
            painter = painterResource(id = R.drawable.ic_profile), // Example: using a profile icon
            contentDescription = "Profile",
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    showSeeAll: Boolean = true,
    onSeeAllClick: () -> Unit = {} // Added click handler with a default empty action
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp) // Apply padding here for consistency
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        if (showSeeAll) {
            Spacer(modifier = Modifier.weight(1f))
            Image(
                painter = painterResource(id = R.drawable.see_all),
                contentDescription = "See all",
                modifier = Modifier.clickable { onSeeAllClick() } // Make the image clickable
            )
        }
    }
}

@Composable
fun AllRestaurantsColumn(
    items: List<RestaurantItem>,
    onRestaurantClick: (RestaurantItem) -> Unit // Added click handler
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items.forEach { restaurant ->
            // This assumes you have the RestaurantCard component from the previous steps
            RestaurantCard(
                restaurant = restaurant,
                onRestaurantClick = onRestaurantClick
            )
        }
    }
}

