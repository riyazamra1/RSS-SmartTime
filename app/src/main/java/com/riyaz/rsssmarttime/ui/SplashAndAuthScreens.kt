package com.riyaz.rsssmarttime.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1800)
        onFinished()
    }
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1F190D), Color(0xFF080808)))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFD8B15A),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Home, contentDescription = "Logo", tint = Color.Black, modifier = Modifier.size(44.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("RSS SmartTime", color = Color(0xFFD8B15A), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Time. Triggers. Intelligence.", color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("Razeen Secure Solution", color = Color(0xFF707070), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthenticated: (String) -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var isOtpRequired by remember { mutableStateOf(false) }
    var isForgotPassword by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var termsAccepted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
                modifier = Modifier.fillMaxWidth().wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when {
                            isForgotPassword -> "Reset Password"
                            isOtpRequired -> "Email Verification (OTP)"
                            isRegister -> "Create Account"
                            else -> "Welcome to SmartTime"
                        },
                        color = Color(0xFFD8B15A),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when {
                            isForgotPassword -> "Enter your email to receive a secure recovery code."
                            isOtpRequired -> "Enter the 6-digit verification code sent to $email."
                            isRegister -> "Register an account with RSS SmartTime."
                            else -> "Sign in to access your AI clock and synced automations."
                        },
                        color = Color(0xFF9E9E9E),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))

                    if (isForgotPassword) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    errorMessage = "Please enter a valid email."
                                } else {
                                    successMessage = "Password reset instructions sent to $email."
                                    isForgotPassword = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Send Recovery Link") }
                        TextButton(onClick = { isForgotPassword = false; errorMessage = null }) {
                            Text("Back to Sign In", color = Color(0xFFD8B15A))
                        }
                    } else if (isOtpRequired) {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { if (it.length <= 6) otpCode = it },
                            label = { Text("6-Digit OTP Code") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            singleLine = true
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (otpCode.length == 6) {
                                    onAuthenticated(email.ifBlank { "user@rsssmarttime.app" })
                                } else {
                                    errorMessage = "Please enter a valid 6-digit OTP code."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Verify & Continue") }
                        TextButton(onClick = {
                            successMessage = "A new 6-digit OTP code has been sent."
                        }) {
                            Text("Resend OTP Code", color = Color(0xFFD8B15A))
                        }
                    } else {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )

                        if (isRegister) {
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = termsAccepted,
                                    onCheckedChange = { termsAccepted = it }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "I accept the Terms of Service and Privacy Policy.",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (email.isBlank() || password.isBlank()) {
                                    errorMessage = "Please fill in all required fields."
                                } else if (isRegister && !termsAccepted) {
                                    errorMessage = "You must accept the Terms and Privacy Policy to register."
                                } else {
                                    isOtpRequired = true
                                    errorMessage = null
                                    successMessage = "Verification code sent to $email."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isRegister) "Register Account" else "Sign In")
                        }

                        if (!isRegister) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { isForgotPassword = true; errorMessage = null }) {
                                    Text("Forgot Password?", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = { isRegister = true; errorMessage = null }) {
                                    Text("Create Account", color = Color(0xFFD8B15A), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        } else {
                            TextButton(onClick = { isRegister = false; errorMessage = null }) {
                                Text("Already have an account? Sign In", color = Color(0xFFD8B15A), style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                onAuthenticated("google_user@rsssmarttime.app")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFD8B15A))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign in with Google", color = Color.White)
                        }
                    }

                    errorMessage?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    successMessage?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = Color(0xFFD8B15A), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
