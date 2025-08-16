import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fastfood.components.InteractiveMiniCart
import com.example.fastfood.navigation.BottomNavigationBar
import com.example.fastfood.navigation.FavoriteScreen
import com.example.fastfood.screens.RestaurantsScreen
import com.example.fastfood.screens.SearchScreen
import com.example.fastfood.navigation.Routes // Assuming you have this
import com.example.fastfood.screens.HomeScreen
import com.example.fastfood.viewmodels.CartViewModel

@Composable
fun MainScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    startTab: String = "discover"
) {
    val bottomNavController = rememberNavController()

    // --- STATE FOR CONTROLLING THE MINI CART ---
    // 1. Get state from the CartViewModel
    val cartItems by cartViewModel.cartItems.collectAsState()
    val lastInteractedItem by cartViewModel.lastInteractedItem.collectAsState()
    val totalPrice by cartViewModel.totalPrice.collectAsState()

    // 2. Get the current destination from the bottom NavController
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 3. Determine if the MiniCartBar should be shown
    // It should only be visible on the "discover" screen AND if the cart is not empty.
    val showMiniCart = currentRoute == "discover" && cartItems.isNotEmpty()


    // Your LaunchedEffect is fine as it is
    androidx.compose.runtime.LaunchedEffect(startTab) {
        bottomNavController.navigate(startTab) {
            popUpTo(bottomNavController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        // The bottomBar is now a Column that holds both components
        bottomBar = {
            Column {
            // --- USE THE NEW INTERACTIVE MINI CART ---
            if (showMiniCart) {
                InteractiveMiniCart(
                    lastItem = lastInteractedItem,
                    totalPrice = totalPrice,
                    onIncrease = { cartViewModel.increaseQuantity(it) },
                    onDecrease = { cartViewModel.decreaseQuantity(it) },
                    onNavigateToCart = { navController.navigate(Routes.CART) }
                )
            }
            BottomNavigationBar(navController = bottomNavController)
        }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "discover",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("discover") {
                HomeScreen(
                    mainNavController = navController,
                    bottomNavController = bottomNavController,
                    cartViewModel = cartViewModel
                )
            }
            composable("restaurants") { RestaurantsScreen(navController) }
            composable("search") { SearchScreen(navController) }
            composable("favorite") { FavoriteScreen() }
            composable("profile") { ProfileScreen(navController) }
        }
    }
}
