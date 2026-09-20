package com.riyaz.rsssmarttime.account

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.riyaz.rsssmarttime.R
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(context: Context) {
    private val appContext = context.applicationContext
    private val auth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(appContext)

    fun currentUser(): AuthUser? = auth.currentUser?.let {
        AuthUser(it.uid, it.email, it.displayName)
    }

    suspend fun createAccount(email: String, password: String): AuthUser {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        return result.user.toAuthUser()
    }

    suspend fun signIn(email: String, password: String): AuthUser {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        return result.user.toAuthUser()
    }

    suspend fun signInWithGoogle(activity: Activity): AuthUser {
        val serverClientId = activity.getString(R.string.google_web_client_id)
        require(serverClientId.isNotBlank()) {
            "Google Sign-In is not configured yet. Add the Firebase web client ID."
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(credential.idToken, null)
        return auth.signInWithCredential(firebaseCredential).await().user.toAuthUser()
    }

    fun signOut() {
        auth.signOut()
    }

    private fun com.google.firebase.auth.FirebaseUser?.toAuthUser(): AuthUser =
        requireNotNull(this) { "Firebase returned no authenticated user." }
            .let { AuthUser(it.uid, it.email, it.displayName) }
}
