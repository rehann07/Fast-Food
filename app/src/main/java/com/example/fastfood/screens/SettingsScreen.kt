package com.example.fastfood.screens

import DrawerContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { DrawerContent(navController) }
    ) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = { Text("Settings") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                ExpandableSettingsItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    content = {
                        Text("Manage your notification preferences:\n\n• Enable/disable app notifications\n• Customize sound and vibration\n• Set do-not-disturb hours")
                    }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                ExpandableSettingsItem(
                    icon = Icons.Default.Language,
                    title = "Language",
                    content = {
                        Text("Select your preferred language for the app interface.\n\n• English\n• Hindi\n• Marathi\n• More coming soon...")
                    }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                ExpandableSettingsItem(
                    icon = Icons.Default.PrivacyTip,
                    title = "Privacy Policy",
                    content = {
                        Text("Your data is important to us.\n\n• We do not share personal information.\n• All transactions are secured.\n• You can delete your data anytime.")
                    }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                ExpandableSettingsItem(
                    icon = Icons.Default.Info,
                    title = "About App",
                    content = {
                        Text("FastFood Delivery App\n\nVersion: 1.0.0\n\nThis app lets users order food from local restaurants and have it delivered quickly.")
                    }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                ExpandableSettingsItem(
                    icon = Icons.Default.Logout,
                    title = "Logout",
                    content = {
                        Text("Clicking logout will sign you out of your account.\n\nMake sure to save any ongoing orders.")
                    }
                )
            }
        }
    }
}

@Composable
fun ExpandableSettingsItem(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(12.dp)
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = Color(0xFFFF6B00),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }

        if (expanded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 12.dp)
            ) {
                content()
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun SettingsPreview() {
    SettingsScreen(navController = rememberNavController())
}
