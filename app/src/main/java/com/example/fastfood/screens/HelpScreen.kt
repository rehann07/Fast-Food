package com.example.fastfood.screens

import DrawerContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(navController: NavController) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { DrawerContent(navController) }
    ) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = { Text("Help & FAQ") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Help, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top
            ) {
                Text("Frequently Asked Questions", fontSize = 20.sp, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))

                FaqItem(
                    question = "How do I place an order?",
                    answer = "Browse the menu, add items to your cart, and proceed to checkout to place an order."
                )

                FaqItem(
                    question = "What payment methods are accepted?",
                    answer = "We accept credit/debit cards, UPI, and wallet payments."
                )

                FaqItem(
                    question = "How can I track my order?",
                    answer = "Go to 'My Orders' section to view live tracking details of your current order."
                )

                FaqItem(
                    question = "How do I cancel or modify my order?",
                    answer = "Orders can be modified or cancelled within 2 minutes of placement from 'My Orders' screen."
                )

                FaqItem(
                    question = "I have an issue. How do I contact support?",
                    answer = "You can use the 'Contact Us' screen or write to support@fastfood.com."
                )
            }
        }
    }
}

@Composable
fun FaqItem(question: String, answer: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = question, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = answer, fontSize = 14.sp)
    }
}

@Preview(showSystemUi = true)
@Composable
fun HelpFaqPreview() {
    HelpScreen(navController = rememberNavController())
}
