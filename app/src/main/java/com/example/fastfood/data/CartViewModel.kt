package com.example.fastfood.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fastfood.data.CartItem
import com.example.fastfood.data.FoodItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CartViewModel : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    private val _lastInteractedItem = MutableStateFlow<CartItem?>(null)
    val lastInteractedItem = _lastInteractedItem.asStateFlow()

    // --- Price Calculations ---
    val subtotalPrice = cartItems.map { list ->
        list.sumOf { it.foodItem.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee = 50.0 // You can make this dynamic later

    val totalPrice = subtotalPrice.map { subtotal ->
        if (subtotal > 0) subtotal + deliveryFee else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)


    // --- NEW FUNCTION ---
    // Adds a specific quantity of an item to the cart.
    fun addItemsToCart(foodItem: FoodItem, quantity: Int) {
        _cartItems.update { currentCart ->
            val cart = currentCart.toMutableList()
            val existingItem = cart.find { it.foodItem.id == foodItem.id }

            val updatedItem = if (existingItem != null) {
                val index = cart.indexOf(existingItem)
                // Add the new quantity to the existing quantity
                existingItem.copy(quantity = existingItem.quantity + quantity).also { cart[index] = it }
            } else {
                // Add as a new item with the specified quantity
                CartItem(foodItem = foodItem, quantity = quantity).also { cart.add(it) }
            }
            // Set this as the last item the user interacted with for the mini-cart
            _lastInteractedItem.value = updatedItem
            cart
        }
    }

    // --- Functions to Modify Cart ---
    fun addToCart(foodItem: FoodItem) {
        _cartItems.update { currentCart ->
            val cart = currentCart.toMutableList()
            val existingItem = cart.find { it.foodItem.id == foodItem.id }

            val updatedItem = if (existingItem != null) {
                val index = cart.indexOf(existingItem)
                existingItem.copy(quantity = existingItem.quantity + 1).also { cart[index] = it }
            } else {
                CartItem(foodItem = foodItem, quantity = 1).also { cart.add(it) }
            }
            _lastInteractedItem.value = updatedItem
            cart
        }
    }

    fun increaseQuantity(item: CartItem) {
        updateItemQuantity(item, item.quantity + 1)
    }

    fun decreaseQuantity(item: CartItem) {
        updateItemQuantity(item, item.quantity - 1)
    }

    fun removeItem(item: CartItem) {
        _cartItems.update { currentCart ->
            currentCart.toMutableList().also {
                it.remove(item)
                // If this was the last item shown in the mini cart, clear it
                if (_lastInteractedItem.value?.foodItem?.id == item.foodItem.id) {
                    _lastInteractedItem.value = null
                }
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _lastInteractedItem.value = null
    }

    // Private helper to reduce code duplication
    private fun updateItemQuantity(item: CartItem, newQuantity: Int) {
        _cartItems.update { currentCart ->
            val cart = currentCart.toMutableList()
            val index = cart.indexOfFirst { it.foodItem.id == item.foodItem.id }
            if (index != -1) {
                if (newQuantity > 0) {
                    val updatedItem = item.copy(quantity = newQuantity)
                    cart[index] = updatedItem
                    _lastInteractedItem.value = updatedItem
                } else {
                    // If quantity is 0 or less, remove the item
                    cart.removeAt(index)
                    if (_lastInteractedItem.value?.foodItem?.id == item.foodItem.id) {
                        _lastInteractedItem.value = null
                    }
                }
            }
            cart
        }
    }
}