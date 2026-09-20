package com.riyaz.rsssmarttime.account

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)

sealed interface AuthState {
    data object SignedOut : AuthState
    data class SignedIn(val user: AuthUser) : AuthState
    data class Error(val message: String) : AuthState
}
