import androidx.lifecycle.ViewModel
import com.example.fastfood.screens.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel : ViewModel() {

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _selectedAddress = MutableStateFlow("Loading address...")
    val selectedAddress: StateFlow<String> = _selectedAddress

    private val _userOrders = MutableStateFlow<List<Order>>(emptyList())
    val userOrders: StateFlow<List<Order>> = _userOrders

    private val addressRef = FirebaseDatabase.getInstance()
        .getReference("users")
        .child(userId)
        .child("deliveryAddresses")

    private val ordersRef = FirebaseDatabase.getInstance()
        .getReference("Orders")
        .child(userId)

    // Store the listeners
    private val addressListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            var selected: String? = null
            for (addressSnapshot in snapshot.children) {
                val isSelected = addressSnapshot.child("isSelected").getValue(Boolean::class.java) ?: false
                if (isSelected) {
                    selected = addressSnapshot.child("address").getValue(String::class.java)
                    break
                }
            }
            _selectedAddress.value = selected ?: "No address selected"
        }

        override fun onCancelled(error: DatabaseError) {
            _selectedAddress.value = "Failed to load address"
        }
    }

    private val ordersListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val orders = mutableListOf<Order>()
            for (orderSnap in snapshot.children) {
                val order = orderSnap.getValue(Order::class.java)
                order?.let {
                    orders.add(it.copy(id = orderSnap.key ?: ""))
                }
            }
            _userOrders.value = orders
        }

        override fun onCancelled(error: DatabaseError) {
            // Handle error if needed
        }
    }

    init {
        addressRef.addValueEventListener(addressListener)
        ordersRef.addValueEventListener(ordersListener)
    }

    override fun onCleared() {
        super.onCleared()
        addressRef.removeEventListener(addressListener)
        ordersRef.removeEventListener(ordersListener)
    }
}
