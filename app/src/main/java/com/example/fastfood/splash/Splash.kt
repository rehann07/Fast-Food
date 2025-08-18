package com.example.fastfood.splash

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.fastfood.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val scale = remember { Animatable(0.5f) }
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    // Collect login state from DataStore (null initially while loading)
    val isLoggedIn by UserPreferences
        .isUserLoggedIn(context)
        .collectAsState(initial = null)

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn != null) {
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(
                    durationMillis = 800,
                    easing = { OvershootInterpolator(2f).getInterpolation(it) }
                )
            )
            delay(2000L)

            val currentUser = auth.currentUser
            val isUserVerified = currentUser?.isEmailVerified == true

            if (isLoggedIn == true && currentUser != null && isUserVerified) {
                navController.navigate("main_screen") {
                    popUpTo("splash_screen") { inclusive = true }
                }
            } else {
                navController.navigate("welcome_screen") {
                    popUpTo("splash_screen") { inclusive = true }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE22323)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_logo),
            contentDescription = "Splash Logo",
            modifier = Modifier
                .scale(scale.value)
                .fillMaxWidth(0.5f)
        )
    }
}
