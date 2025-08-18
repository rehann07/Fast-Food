package com.example.fastfood.navigation

import HomeViewModel
import LoginScreen
import MainScreen
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fastfood.auth.SignUpScreen
import com.example.fastfood.screens.WelcomeScreen
import com.example.fastfood.components.CartScreen
import com.example.fastfood.splash.SplashScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fastfood.screens.AllCategoriesScreen
import com.example.fastfood.screens.CategoryDetailScreen
import com.example.fastfood.screens.ContactUsScreen
import com.example.fastfood.screens.DeliveryAddressScreen
import com.example.fastfood.screens.HelpScreen
import com.example.fastfood.screens.MyOrdersScreen
import com.example.fastfood.screens.OrderScreen
import com.example.fastfood.screens.PaymentMethodsScreen
import com.example.fastfood.screens.RestaurantDetailScreen
import com.example.fastfood.screens.SearchResultScreen
import com.example.fastfood.screens.SettingsScreen
import com.example.fastfood.viewmodels.CartViewModel


object Routes {
    const val SPLASH = "splash_screen"
    const val WELCOME = "welcome_screen"
    const val LOGIN = "login_screen"
    const val SIGN_UP = "signup_screen"
    const val MAIN = "main_screen"

    const val ORDERS = "orders_screen"
    const val DELIVERY_ADDRESS = "delivery_address_screen"
    const val PAYMENT_METHODS = "payment_methods_screen"
    const val CONTACT_US = "contact_us_screen"
    const val HELP_FAQ = "help_faq_screen"
    const val SETTINGS = "settings_screen"

    private const val SEARCH_RESULT = "searchResult"
    const val ARG_TAG = "tag"
    const val SEARCH_RESULT_ROUTE = "$SEARCH_RESULT/{$ARG_TAG}"

    const val MAIN_WITH_TAB = "main_screen?tab={tab}"
    const val ARG_TAB = "tab"

    const val CART = "cart"
    private const val ORDER_SCREEN = "order_screen"
    const val ARG_FOOD_ID = "foodId"
    const val ORDER_SCREEN_ROUTE = "$ORDER_SCREEN/{$ARG_FOOD_ID}"

    //For categories and restaurants
    const val ALL_CATEGORIES = "all_categories_screen"
    const val ARG_RESTAURANT_ID = "restaurantId"
    const val RESTAURANT_DETAIL = "restaurant_detail_screen/{$ARG_RESTAURANT_ID}"
    fun restaurantDetail(restaurantId: String) = "restaurant_detail_screen/$restaurantId"
    const val ARG_CATEGORY_ID = "categoryId"
    const val CATEGORY_DETAIL = "category_detail_screen/{$ARG_CATEGORY_ID}"
    fun categoryDetail(categoryId: String) = "category_detail_screen/$categoryId"


    fun orderScreenRoute(foodId: String) = "$ORDER_SCREEN/${URLEncoder.encode(foodId, StandardCharsets.UTF_8.toString())}"

    fun searchResultWithTag(tag: String): String =
        "$SEARCH_RESULT/${URLEncoder.encode(tag, StandardCharsets.UTF_8.toString())}"

    fun mainWithTab(tab: String): String = "main_screen?tab=$tab"

}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val cartViewModel: CartViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen(navController = navController)
        }

        // Welcome Screen
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onEmailClick = { navController.navigate(Routes.SIGN_UP) },
                onFacebookClick = { /* TODO: Facebook login */ },
                onGoogleClick = { /* TODO: Google login */ },
                onSignInClick = { navController.navigate(Routes.LOGIN) }
            )
        }

        // Login Screen
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Routes.SIGN_UP)
                }
            )
        }

        // Sign Up Screen
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                },
                onLoginClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        // Main Screen (Bottom navigation)
        composable(
            route = Routes.MAIN_WITH_TAB,
            arguments = listOf(
                navArgument(Routes.ARG_TAB) {
                    defaultValue = "discover"
                }
            )
        ) { backStackEntry ->
            val startTab = backStackEntry.arguments?.getString(Routes.ARG_TAB) ?: "discover"
            MainScreen(
                navController = navController,
                cartViewModel = cartViewModel,
                startTab = startTab
            )
        }

        // Search Result Screen with tag argument
        composable(
            route = Routes.SEARCH_RESULT_ROUTE,
            arguments = listOf(navArgument(Routes.ARG_TAG) {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val tag = backStackEntry.arguments?.getString(Routes.ARG_TAG)
            if (tag == null) {
                Log.e("Navigation", "Missing 'tag' argument in SearchResultScreen")
                // Optionally navigate back or show error UI here
            } else {
                Log.d("Navigation", "Navigated to SearchResultScreen with tag: $tag")
            }

            SearchResultScreen(
                navController = navController,
                tag = tag ?: "",
                cartViewModel = cartViewModel
            )
        }

        composable(Routes.ORDERS) {
            val homeViewModel: HomeViewModel = viewModel()
            val userOrders by homeViewModel.userOrders.collectAsState()

            MyOrdersScreen(
                navController = navController,
                userOrders = userOrders
            )
        }


        composable(Routes.DELIVERY_ADDRESS) { DeliveryAddressScreen(navController) }
        composable(Routes.PAYMENT_METHODS) { PaymentMethodsScreen(navController) }
        composable(Routes.CONTACT_US) { ContactUsScreen(navController) }
        composable(Routes.HELP_FAQ) { HelpScreen(navController) }
        composable(Routes.SETTINGS) { SettingsScreen(navController) }


        composable(Routes.CART) {
            CartScreen(
                navController = navController,
                cartViewModel = cartViewModel
            )
        }

        composable(
            route = Routes.ORDER_SCREEN_ROUTE,
            arguments = listOf(navArgument(Routes.ARG_FOOD_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString(Routes.ARG_FOOD_ID)
            if (foodId != null) {
                OrderScreen(navController, foodId)
            } else {
                // You could navigate back or show error
                // Example:
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }

        composable(Routes.ALL_CATEGORIES) {
            AllCategoriesScreen(navController = navController)
        }

        composable(route = Routes.RESTAURANT_DETAIL) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getString(Routes.ARG_RESTAURANT_ID)
            if (restaurantId != null) {
                RestaurantDetailScreen(
                    navController = navController,
                    cartViewModel = cartViewModel,
                    restaurantId = restaurantId
                )
            }
        }

        composable(route = Routes.CATEGORY_DETAIL) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString(Routes.ARG_CATEGORY_ID)
            if (categoryId != null) {
                CategoryDetailScreen(
                    navController = navController,
                    cartViewModel = cartViewModel,
                    categoryId = categoryId
                )
            }
        }

    }
}
