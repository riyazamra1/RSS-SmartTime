package com.riyaz.rsssmarttime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartTimeApp(this) }
    }
}

@Composable
private fun SmartTimeApp(activity: MainActivity) {
    var showAccount by remember { mutableStateOf(false) }
    if (showAccount) {
        AccountScreen(activity = activity, onBack = { showAccount = false })
    } else {
        SmartTimeHome(onAccount = { showAccount = true })
    }
}

@Composable
private fun SmartTimeHome(onAccount: () -> Unit = {}) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }

    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now))
    val date = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date(now))

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "RSS SmartTime",
                        color = Color(0xFFD8B15A),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Time. Triggers. Intelligence.", color = Color(0xFFB8B8B8))
                }
                TextButton(onClick = onAccount) { Text("Account", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold) }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF211C12), Color(0xFF111111))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("AI CLOCK", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            time,
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Light
                        )
                        Text(date, color = Color(0xFFBDBDBD))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Ready to understand your next time-based request.",
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "What should happen next?",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Create a Smart Action with a time, trigger and action sequence.",
                        color = Color(0xFF9E9E9E)
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { }) {
                        Text("+ Create Smart Action", color = Color(0xFFD8B15A))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroCard("Smart Actions", "Schedule • Trigger • Execute", Modifier.weight(1f))
                HeroCard("Widgets", "Animated • Battery-aware", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AccountScreen(activity: MainActivity, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Sign in to sync SmartTime across your devices.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
            Text("RSS SmartTime Account", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text("Login / Create Account", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                singleLine = true
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        runCatching {
                            com.riyaz.rsssmarttime.account.FirebaseAuthRepository(activity)
                                .signIn(email, password)
                        }.onSuccess {
                            message = "Signed in. Cloud sync can now use this account."
                        }.onFailure {
                            message = it.message ?: "Sign-in failed."
                        }
                        busy = false
                    }
                }) { Text("Sign In") }

                Button(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        runCatching {
                            com.riyaz.rsssmarttime.account.FirebaseAuthRepository(activity)
                                .createAccount(email, password)
                        }.onSuccess {
                            message = "Account created. Cloud sync is ready."
                        }.onFailure {
                            message = it.message ?: "Account creation failed."
                        }
                        busy = false
                    }
                }) { Text("Create") }
            }

            Button(enabled = !busy, onClick = {
                busy = true
                scope.launch {
                    runCatching {
                        com.riyaz.rsssmarttime.account.FirebaseAuthRepository(activity)
                            .signInWithGoogle(activity)
                    }.onSuccess {
                        message = "Google account signed in. Cloud sync is ready."
                    }.onFailure {
                        message = it.message ?: "Google sign-in failed."
                    }
                    busy = false
                }
            }) { Text("Continue with Google") }

            Text(message, color = Color(0xFF9E9E9E))
            Text(
                "Same account on another phone → download/sync the same alarms, Smart Actions and future SmartTime data.",
                color = Color(0xFFBDBDBD)
            )
        }
    }
}

@Composable
private fun HeroCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Color(0xFF8F8F8F), style = MaterialTheme.typography.bodySmall)
        }
    }
}
