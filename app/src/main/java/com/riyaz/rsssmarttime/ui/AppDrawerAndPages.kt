package com.riyaz.rsssmarttime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

sealed class ScreenRoute(val route: String, val title: String, val icon: ImageVector) {
    object Home : ScreenRoute("home", "AI Clock & Dashboard", Icons.Default.Home)
    object Alarms : ScreenRoute("alarms", "Alarms", Icons.Default.Star)
    object Actions : ScreenRoute("actions", "Smart Actions", Icons.Default.List)
    object Timers : ScreenRoute("timers", "Timers", Icons.Default.Refresh)
    object Stopwatch : ScreenRoute("stopwatch", "Stopwatch", Icons.Default.Check)
    object WorldClock : ScreenRoute("world_clock", "World Clock", Icons.Default.Home)
    object Widgets : ScreenRoute("widgets", "Clock Studio & Widgets", Icons.Default.Star)
    object Sleep : ScreenRoute("sleep", "Sleep & Audio Studio", Icons.Default.Favorite)
    object Settings : ScreenRoute("settings", "Settings", Icons.Default.Settings)
    object About : ScreenRoute("about", "About SmartTime", Icons.Default.Info)
    object Contact : ScreenRoute("contact", "Contact & Support", Icons.Default.Phone)
    object Privacy : ScreenRoute("privacy", "Privacy Policy", Icons.Default.Lock)
    object Terms : ScreenRoute("terms", "Terms of Service", Icons.Default.List)
}

@Composable
fun DrawerContent(
    currentRoute: String,
    userEmail: String,
    onNavigate: (ScreenRoute) -> Unit,
    onSignOut: () -> Unit
) {
    val routes = listOf(
        ScreenRoute.Home,
        ScreenRoute.Alarms,
        ScreenRoute.Actions,
        ScreenRoute.Timers,
        ScreenRoute.Stopwatch,
        ScreenRoute.WorldClock,
        ScreenRoute.Widgets,
        ScreenRoute.Sleep,
        ScreenRoute.Settings,
        ScreenRoute.About,
        ScreenRoute.Contact,
        ScreenRoute.Privacy,
        ScreenRoute.Terms
    )

    Surface(modifier = Modifier.fillMaxHeight().width(300.dp), color = Color(0xFF111111)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Drawer Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFD8B15A),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = Color.Black)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("RSS SmartTime", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(userEmail.ifBlank { "Signed in user" }, color = Color(0xFF8F8F8F), style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider(color = Color(0xFF222222), modifier = Modifier.padding(vertical = 8.dp))

                // Navigation Items
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(routes.size) { index ->
                        val item = routes[index]
                        val selected = currentRoute == item.route
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null, tint = if (selected) Color(0xFFD8B15A) else Color(0xFF9E9E9E)) },
                            label = { Text(item.title, color = if (selected) Color(0xFFD8B15A) else Color.White) },
                            selected = selected,
                            onClick = { onNavigate(item) },
                            colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Color(0xFF252014))
                        )
                    }
                }
            }

            // Footer Sign Out
            Column {
                HorizontalDivider(color = Color(0xFF222222), modifier = Modifier.padding(vertical = 8.dp))
                TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFD8B15A))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = Color(0xFFD8B15A))
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(userEmail: String, onBack: () -> Unit, onReplayTour: () -> Unit) {
    var darkMode by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var cloudSync by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Settings", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Configure app appearance, account, and sync.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Account", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Signed in as: $userEmail", color = Color.White)
                        Text("Status: Verified Account", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Preferences", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Dark Theme (Graphite & Gold)", color = Color.White)
                            Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Notifications Enabled", color = Color.White)
                            Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Encrypted Cloud Sync", color = Color.White)
                            Switch(checked = cloudSync, onCheckedChange = { cloudSync = it })
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Feature Onboarding", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Replay the full-screen animated feature tour.", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onReplayTour) { Text("Replay Feature Tour") }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("About RSS SmartTime", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Time. Triggers. Intelligence.", color = Color(0xFFD8B15A))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Application Details", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Product: RSS SmartTime", color = Color.White)
                        Text("Version: 0.1.0 (Build 1)", color = Color(0xFF9E9E9E))
                        Text("Developer: Razeen Secure Solution", color = Color(0xFF9E9E9E))
                        Text("Package: com.riyaz.rsssmarttime", color = Color(0xFF9E9E9E))
                    }
                }
            }
        }
    }
}

@Composable
fun ContactScreen(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Contact & Support", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Reach out to Razeen Secure Solution support.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Official Support", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Email: support@rsssmarttime.app", color = Color.White)
                        Text("Response time: Within 24 hours", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Privacy Policy", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Your data protection and privacy standards.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Data Collection & Security", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("RSS SmartTime encrypts sensitive local data using Android Keystore and protects user records. Public source code is maintained securely without embedded secrets.", color = Color(0xFFB8B8B8))
                    }
                }
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Terms of Service", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Applicable terms for RSS SmartTime.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Usage Terms", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("By using RSS SmartTime, you agree to the Razeen Secure Solution software license terms, automated execution rules, and mandatory authentication standards.", color = Color(0xFFB8B8B8))
                    }
                }
            }
        }
    }
}
