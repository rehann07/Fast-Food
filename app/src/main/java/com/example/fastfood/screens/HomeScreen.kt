package com.example.fastfood.screens

import HomeViewModel
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavController
import com.example.fastfood.R
import com.example.fastfood.components.AddToCartBottomSheet
import com.example.fastfood.components.BannerView
import com.example.fastfood.components.FoodListRow
import com.example.fastfood.components.PopularFoodRow
import com.example.fastfood.data.FoodItem
import com.example.fastfood.data.foodItems
import com.example.fastfood.viewmodels.CartViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


@Composable
fun HomeScreen(
    mainNavController: NavController,
    bottomNavController: NavController,
    cartViewModel: CartViewModel,
    homeViewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val address by homeViewModel.selectedAddress.collectAsState()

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
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                val (list1, topline, topBar, banner, bottomline, list2) = createRefs()

                // Modern top bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .constrainAs(topBar) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                ) {
                    // Pass the dynamic address here and a click handler to open address selection screen
                    HomeTopBar(
                        cartViewModel = cartViewModel,
                        onCartClick = {
                            mainNavController.navigate("cart") // Navigate using the main controller
                        }
                    )
                }

                // Banner
                BannerView(
                    modifier = Modifier
                        .fillMaxWidth()

                        .constrainAs(banner) {
                            top.linkTo(topBar.bottom, margin = 16.dp)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                )

                // "Fastest delivery" heading
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                        .constrainAs(topline) {
                            top.linkTo(banner.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                ) {
                    Row(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = "Fastest delivery 🔥",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.see_all),
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // Food list
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .constrainAs(list1) {
                            top.linkTo(topline.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                ) {
                    // Let's create some sample data using our new model
                    FoodListRow(
                        items = foodItems,
                        onFoodItemClick = { foodItem ->
                            // Instead of adding to cart, we now set the selected item
                            selectedFoodItem = foodItem
                        }
                    )
                }

                // Popular items header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                        .constrainAs(bottomline) {
                            top.linkTo(list1.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                ) {
                    Row(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = "Popular items 👏",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.see_all),
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .constrainAs(list2) {
                            top.linkTo(bottomline.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                ) {
                    PopularFoodRow(
                        items = foodItems,
                        onFoodItemClick = { foodItem ->
                            // Same logic: set the selected item to show the sheet
                            selectedFoodItem = foodItem
                        }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(cartViewModel: CartViewModel, onCartClick: () -> Unit) {
    val cartItems by cartViewModel.cartItems.collectAsState()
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
            painter = painterResource(R.drawable.ic_home),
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

        BadgedBox(
            badge = {
                if (cartItems.isNotEmpty()) {
                    Badge { Text(text = cartItems.size.toString()) }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Cart",
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onCartClick() }
            )
        }
    }
}

