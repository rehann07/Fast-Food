import android.app.Activity
import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fastfood.auth.LoginViewModel
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    var isEmailLogin by remember { mutableStateOf(true) }
    val auth = FirebaseAuth.getInstance()

    // Email login states
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Phone login states
    var phoneNumber by remember { mutableStateOf("") }
    var phonePassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val db = FirebaseDatabase.getInstance().getReference("Users")  // or Firestore

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Toggle buttons for login method (same as your code)...
        Row {
            Button(
                onClick = {
                    isEmailLogin = true
                    errorMessage = null
                },
                colors = if (isEmailLogin) ButtonDefaults.buttonColors(Color(0xFFF24E1E)) else ButtonDefaults.buttonColors(Color.Gray)
            ) {
                Text("Email Login")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    isEmailLogin = false
                    errorMessage = null
                },
                colors = if (!isEmailLogin) ButtonDefaults.buttonColors(Color(0xFFF24E1E)) else ButtonDefaults.buttonColors(Color.Gray)
            ) {
                Text("Phone Login")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isEmailLogin) {
            // Email login UI (same as before)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    keyboardController?.hide()
                })
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    errorMessage = null
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill both email and password"
                        return@Button
                    }
                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        errorMessage = "Please enter a valid email"
                        return@Button
                    }
                    isLoading = true
                    keyboardController?.hide()

                    viewModel.loginUser(
                        context,
                        email,
                        password,
                        onSuccess = {
                            isLoading = false
                            onLoginSuccess()
                        },
                        onFailure = {
                            isLoading = false
                            errorMessage = it
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RoundedCornerShape(50)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                else Text("Login", color = Color.White)
            }

        } else {
            // Phone login UI (replace OTP with phone + password)
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                placeholder = { Text("+1234567890") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Phone
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phonePassword,
                onValueChange = { phonePassword = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    keyboardController?.hide()
                })
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    errorMessage = null
                    if (phoneNumber.isBlank() || phonePassword.isBlank()) {
                        errorMessage = "Please fill both phone and password"
                        return@Button
                    }
                    isLoading = true
                    keyboardController?.hide()

                    // Query DB to get email by phone
                    db.orderByChild("phone").equalTo(phoneNumber)
                        .get()
                        .addOnSuccessListener { snapshot ->
                            if (snapshot.exists()) {
                                var emailFromPhone: String? = null
                                for (child in snapshot.children) {
                                    emailFromPhone = child.child("email").getValue(String::class.java)
                                    break
                                }

                                if (emailFromPhone != null) {
                                    auth.signInWithEmailAndPassword(emailFromPhone, phonePassword)
                                        .addOnCompleteListener { task ->
                                            isLoading = false
                                            if (task.isSuccessful) {
                                                val user = auth.currentUser
                                                if (user?.isEmailVerified == true) {
                                                    onLoginSuccess()
                                                } else {
                                                    errorMessage = "Please verify your email first."
                                                    auth.signOut()
                                                }
                                            } else {
                                                errorMessage = task.exception?.message ?: "Login failed"
                                            }
                                        }
                                } else {
                                    isLoading = false
                                    errorMessage = "Email not found for this phone."
                                }
                            } else {
                                isLoading = false
                                errorMessage = "Phone number not registered."
                            }
                        }
                        .addOnFailureListener {
                            isLoading = false
                            errorMessage = "Database error: ${it.message}"
                        }

                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RoundedCornerShape(50)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                else Text("Login", color = Color.White)
            }
        }

        // Error message display
        errorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = it, color = Color.Red)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Sign-Up prompt
        Row {
            Text("Don’t have an account? ", color = Color.Gray)
            Text(
                "Sign Up",
                color = Color(0xFFF24E1E),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSignUpClick() }
            )
        }
    }
}
