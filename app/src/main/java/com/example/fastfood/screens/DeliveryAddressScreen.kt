package com.example.fastfood.screens

import DrawerContent
import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.*
import kotlin.coroutines.resume

// Data class for address item
data class AddressItem(val key: String = "", val address: String = "")

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DeliveryAddressScreen(navController: NavController) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val addresses = remember { mutableStateListOf<AddressItem>() }
    var selectedAddressKey by remember { mutableStateOf<String?>(null) }
    var newAddressText by remember { mutableStateOf("Fetching address...") }
    var editingAddress by remember { mutableStateOf<AddressItem?>(null) }
    var editText by remember { mutableStateOf("") }
    var detectLocationTrigger by remember { mutableStateOf(false) }

    val user = FirebaseAuth.getInstance().currentUser
    val database = FirebaseDatabase.getInstance()
    val userRef = user?.uid?.let { database.reference.child("Users").child(it) }
    val userAddressesRef = userRef?.child("addresses")

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Utilities...
    fun isLocationEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    suspend fun getCurrentLocation(context: Context): Location? {
        return suspendCancellableCoroutine { cont ->
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 0L).setMaxUpdates(1).build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    cont.resume(result.lastLocation)
                    fusedLocationClient.removeLocationUpdates(this)
                }
            }
            try {
                fusedLocationClient.requestLocationUpdates(request, callback, null)
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { fusedLocationClient.removeLocationUpdates(callback) }
            } catch (e: SecurityException) {
                e.printStackTrace()
                cont.resume(null)
            }
        }
    }

    suspend fun fetchLocationAndSetAddress(onAddressFetched: (String) -> Unit) {
        if (!locationPermissionState.status.isGranted) {
            onAddressFetched("Location permission not granted.")
            return
        }
        if (!isLocationEnabled(context)) {
            onAddressFetched("Please enable location services.")
            return
        }
        try {
            val location = getCurrentLocation(context)
            if (location != null) {
                val geocoder = Geocoder(context, Locale.getDefault())
                val address = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    ?.firstOrNull()?.getAddressLine(0) ?: "Unable to detect address."
                onAddressFetched(address)
            } else {
                onAddressFetched("Location not available.")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onAddressFetched("Error getting address.")
        }
    }

    LaunchedEffect(user) {
        userAddressesRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                addresses.clear()
                snapshot.children.forEach { child ->
                    child.getValue(String::class.java)?.let {
                        addresses.add(AddressItem(key = child.key ?: "", address = it))
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // Get selected address key
        userRef?.child("selectedAddress")?.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                selectedAddressKey = snapshot.getValue(String::class.java)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    LaunchedEffect(detectLocationTrigger) {
        if (detectLocationTrigger) {
            if (!locationPermissionState.status.isGranted) locationPermissionState.launchPermissionRequest()
            else fetchLocationAndSetAddress { newAddressText = it }
            detectLocationTrigger = false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { DrawerContent(navController) }
    ) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = { Text("Delivery Addresses") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()) {

                OutlinedTextField(
                    value = newAddressText,
                    onValueChange = { newAddressText = it },
                    label = { Text("Add New Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { detectLocationTrigger = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0069C0))
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Detect", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Detect My Location", color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val addressToSave = newAddressText.trim()
                        if (addressToSave.isNotEmpty()) {
                            val key = userAddressesRef?.push()?.key
                            key?.let {
                                userAddressesRef.child(it).setValue(addressToSave)
                            }
                            newAddressText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00))
                ) {
                    Text("Save Address", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                addresses.forEach { item ->
                    val isSelected = item.key == selectedAddressKey
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFFFD180) else Color(0xFFFFE8D6)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.address, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                Text("Deliver between 9AM - 9PM", fontSize = 12.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = {
                                    editingAddress = item
                                    editText = item.address
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                                IconButton(onClick = {
                                    userAddressesRef?.child(item.key)?.removeValue()
                                    if (selectedAddressKey == item.key) {
                                        userRef?.child("selectedAddress")?.removeValue()
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                                TextButton(
                                    onClick = {
                                        userRef?.child("selectedAddress")?.setValue(item.key)
                                        selectedAddressKey = item.key
                                    }
                                ) {
                                    Text(
                                        if (isSelected) "Selected" else "Select",
                                        color = if (isSelected) Color.DarkGray else Color(0xFF0069C0)
                                    )
                                }
                            }
                        }
                    }
                }

                editingAddress?.let {
                    AlertDialog(
                        onDismissRequest = { editingAddress = null },
                        title = { Text("Edit Address") },
                        text = {
                            OutlinedTextField(
                                value = editText,
                                onValueChange = { editText = it },
                                label = { Text("Address") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val updatedAddress = editText.trim()
                                if (updatedAddress.isNotEmpty()) {
                                    userAddressesRef?.child(it.key)?.setValue(updatedAddress)
                                    editingAddress = null
                                }
                            }) {
                                Text("Save")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { editingAddress = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}
