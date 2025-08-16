package com.example.fastfood.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.fastfood.splash.UserPreferences
import com.google.firebase.auth.*
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

open class LoginViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val realtimeDb = FirebaseDatabase.getInstance().reference

    // Check if user is logged in and email is verified — useful for persistence login check
    fun isUserLoggedInAndVerified(): Boolean {
        val user = auth.currentUser
        return user != null && user.isEmailVerified
    }

    // Email/password login with persistence
    open fun loginUser(
        context: Context,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        if (user.isEmailVerified) {
                            // Save login state in DataStore
                            CoroutineScope(Dispatchers.IO).launch {
                                UserPreferences.setUserLoggedIn(context, true)
                            }
                            onSuccess()
                        } else {
                            onFailure("Please verify your email before logging in.")
                        }
                    } else {
                        onFailure("Failed to get current user after login.")
                    }
                } else {
                    onFailure(task.exception?.message ?: "Unknown error occurred.")
                }
            }
    }

    // Phone login
    fun verifyPhoneCredential(
        context: Context,
        verificationId: String,
        code: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                CoroutineScope(Dispatchers.IO).launch {
                    UserPreferences.setUserLoggedIn(context, true)
                }
                onSuccess()
            } else {
                onFailure(task.exception?.message ?: "OTP Verification failed")
            }
        }
    }

    // Sign-up
    open fun signUpUser(
        name: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        val userData = mapOf(
                            "name" to name,
                            "email" to email,
                            "phone" to phone
                        )
                        realtimeDb.child("Users")
                            .child(user.uid)
                            .setValue(userData)
                            .addOnSuccessListener {
                                sendVerificationEmail(onSuccess, onFailure)
                            }
                            .addOnFailureListener { e ->
                                onFailure("Failed to save user data: ${e.message}")
                            }
                    } else {
                        onFailure("User creation succeeded but user is null.")
                    }
                } else {
                    onFailure(task.exception?.message ?: "Unknown error occurred.")
                }
            }
    }

    // Send verification email
    private fun sendVerificationEmail(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = auth.currentUser
        if (user == null) {
            onFailure("Failed to send verification email: user is null.")
            return
        }
        user.sendEmailVerification().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                onFailure(task.exception?.message ?: "Failed to send verification email.")
            }
        }
    }

    // Optional: Logout and clear login state
    fun logout(context: Context) {
        auth.signOut()
        CoroutineScope(Dispatchers.IO).launch {
            UserPreferences.setUserLoggedIn(context, false)
        }
    }
}
