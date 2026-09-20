package com.riyaz.rsssmarttime.account

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.riyaz.rsssmarttime.sync.SmartTimeCloudSync
import com.riyaz.rsssmarttime.sync.SyncState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class AccountSyncCoordinator(context: Context) {
    private val appContext = context.applicationContext
    private val auth = FirebaseAuth.getInstance()
    private val sync = SmartTimeCloudSync(appContext)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val _state = MutableStateFlow(
        if (auth.currentUser == null) SyncState.SIGNED_OUT else SyncState.IDLE
    )
    val state: StateFlow<SyncState> = _state.asStateFlow()

    fun syncNow() {
        if (auth.currentUser == null) {
            _state.value = SyncState.SIGNED_OUT
            return
        }
        scope.launch {
            _state.value = SyncState.SYNCING
            runCatching { sync.syncSmartActions() }
                .onSuccess { _state.value = SyncState.SYNCED }
                .onFailure { _state.value = SyncState.ERROR }
        }
    }

    fun close() {
        scope.coroutineContext.cancel()
    }
}
