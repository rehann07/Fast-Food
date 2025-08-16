import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.fastfood.CloudinaryConstants
import com.example.fastfood.R
import com.example.fastfood.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.google.firebase.database.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val context = LocalContext.current

    var name by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf("Loading...") }
    var photoUrl by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                uploadToCloudinary(
                    imageUri = it,
                    context = context,
                    onSuccess = { url ->
                        photoUrl = url
                        updatePhotoUrlInRealtimeDB(user?.uid, url, context)
                    },
                    onError = { err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() }
                )
            }
        }
    )

    // Fetch user data from Realtime DB
    LaunchedEffect(user) {
        user?.uid?.let { uid ->
            val dbRef = FirebaseDatabase.getInstance().getReference("Users").child(uid)
            dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    name = snapshot.child("name").getValue(String::class.java) ?: "User Name"
                    email = snapshot.child("email").getValue(String::class.java) ?: "Email"
                    photoUrl = snapshot.child("photoUrl").getValue(String::class.java) ?: ""
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(context, "Error loading data", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { DrawerContent(navController) }
    ) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = { Text("Profile") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    AsyncImage(
                    model = photoUrl.takeIf { it.isNotEmpty() }
                        ?: selectedImageUri
                        ?: R.drawable.ic_profile,
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .clickable { launcher.launch("image/*") },
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(email, fontSize = 14.sp, color = Color.Gray)
                }
            }
        }
    }
}

fun uploadToCloudinary(
    imageUri: Uri,
    context: android.content.Context,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val contentResolver = context.contentResolver
    val inputStream = contentResolver.openInputStream(imageUri)
    val imageBytes = inputStream?.readBytes()

    if (imageBytes == null) {
        onError("Could not read image")
        return
    }

    val requestBody = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("file", "profile.jpg", RequestBody.create("image/*".toMediaTypeOrNull(), imageBytes))
        .addFormDataPart("upload_preset", CloudinaryConstants.UPLOAD_PRESET)
        .build()

    val request = Request.Builder()
        .url("https://api.cloudinary.com/v1_1/${CloudinaryConstants.CLOUD_NAME}/image/upload")
        .post(requestBody)
        .build()

    OkHttpClient().newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            onError("Upload failed: ${e.message}")
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                if (!response.isSuccessful) {
                    onError("Upload failed with code: ${response.code}")
                    return
                }

                val responseString = response.body?.string()
                if (responseString != null) {
                    try {
                        val json = JSONObject(responseString)
                        val url = json.getString("secure_url")
                        onSuccess(url)
                    } catch (e: Exception) {
                        onError("Failed to parse response: ${e.message}")
                    }
                } else {
                    onError("Empty response from Cloudinary")
                }
            }
        }
    })
}

// Save Cloudinary image URL to Realtime DB
fun updatePhotoUrlInRealtimeDB(userId: String?, photoUrl: String, context: android.content.Context) {
    if (userId == null) return

    val userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId)
    userRef.child("photoUrl").setValue(photoUrl)
        .addOnSuccessListener {
            Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Failed to save photo URL", Toast.LENGTH_SHORT).show()
        }
}
@Composable
fun DrawerContent(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(260.dp)
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DrawerItem(R.drawable.ic_profile, "My Profile", navController, Routes.mainWithTab("profile"))
            DrawerItem(R.drawable.ic_orders, "My Orders", navController, "orders_screen")
            DrawerItem(R.drawable.ic_location, "Delivery Address", navController, "delivery_address_screen")
            DrawerItem(R.drawable.ic_payment, "Payments Methods", navController, "payment_methods_screen")
            DrawerItem(R.drawable.ic_email, "Contact Us", navController, "contact_us_screen")
            DrawerItem(R.drawable.ic_settings, "Settings", navController, "settings_screen")
            DrawerItem(R.drawable.ic_faq, "Help & FAQ", navController, "help_faq_screen")
        }

        Column {
            Divider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
            Button(
                onClick = { logOut(navController) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logout),
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log out", color = Color.White)
            }
        }
    }
}

// Drawer Item
@Composable
fun DrawerItem(iconRes: Int, title: String, navController: NavController, route: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            .padding(vertical = 8.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, fontSize = 16.sp)
    }
}



// Log Out Function
fun logOut(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    auth.signOut()  // Firebase logout

    // Navigate to Login screen after logout
    navController.navigate("login_screen") {
        popUpTo("profile_screen") { inclusive = true }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewProfileWithSidebar() {
    ProfileScreen(navController = rememberNavController())
}
