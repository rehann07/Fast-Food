package com.example.fastfood.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.example.fastfood.data.FoodItem
import com.example.fastfood.R
import androidx.compose.foundation.clickable

@Composable
fun PopularFoodRow(
    items: List<FoodItem>,
    onFoodItemClick: (FoodItem) -> Unit  // Callback for clicks
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { food ->
            Card(
                modifier = Modifier
                    .width(230.dp)
                    .height(280.dp)
                    .clickable { onFoodItemClick(food) },  // <-- Click listener here
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Image(
                        painter = painterResource(food.imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = food.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = food.description,
                                fontSize = 12.sp,
                                color = Color.DarkGray,
                                maxLines = 2,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.ic_deliver),
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = food.delivery, fontSize = 12.sp, color = Color.DarkGray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.ic_time),
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = food.time, fontSize = 12.sp, color = Color.DarkGray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.ic_star),
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = food.rating, fontSize = 12.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

//@Preview
//@Composable
//fun PrevPopularFoodList(){
//    PopularFoodRow(popularItems) {
//        // Handle click, e.g. log or navigate
//        println("Clicked on popular item: ${it.name}")
//    }
//}

//Different
//@Composable
//fun PopularFoodRow(items: List<FoodItem>, onAddToCartClick: (FoodItem) -> Unit) {
//    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
//        items.forEach { foodItem ->
//            // Design for popular items might be a full-width row
//            // For now, we reuse the same card for simplicity
//            FoodItemCard(foodItem = foodItem, onAddToCartClick = onAddToCartClick)
//            Spacer(modifier = Modifier.height(8.dp))
//        }
//    }
//}