package com.example.fastfood.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fastfood.data.CartItem

@Composable
fun InteractiveMiniCart(
    lastItem: CartItem?, // Now takes the whole CartItem object
    totalPrice: Double,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (CartItem) -> Unit,
    onNavigateToCart: () -> Unit
) {
    // The bar is only visible if there is an item to interact with
    AnimatedVisibility(
        visible = lastItem != null,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        // Use a non-null assertion because AnimatedVisibility ensures lastItem is not null here
        lastItem!!

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Side: Item Name and Quantity Controls
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    // The function call is renamed to be unique
                    MiniCartQuantityControl(
                        quantity = lastItem.quantity,
                        onIncrease = { onIncrease(lastItem) },
                        onDecrease = { onDecrease(lastItem) }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    // Item Name
                    Column {
                        Text(
                            text = lastItem.foodItem.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis // This ensures long text truncates gracefully
                        )
                        Text(
                            text = "Added to cart",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right Side: View Cart Button with Price
                Button(
                    onClick = onNavigateToCart,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimary,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "View Cart | ₹${"%.2f".format(totalPrice)}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// The function definition is renamed to be unique
@Composable
private fun MiniCartQuantityControl(quantity: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f))

    ) {
        // The call to the helper is also renamed
        MiniCartIconButton(icon = Icons.Default.Remove, onClick = onDecrease)
        Text(
            text = "$quantity",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        MiniCartIconButton(icon = Icons.Default.Add, onClick = onIncrease)
    }
}

// This helper function is also renamed to avoid any potential conflict
@Composable
private fun MiniCartIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = Color.White
        )
    }
}
