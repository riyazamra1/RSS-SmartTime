package com.riyaz.rsssmarttime.sync

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val deviceId: String
) {
    private fun userRoot() = db.collection("users").document(
        requireNotNull(auth.currentUser?.uid) { "Sign in before syncing." }
    )

    suspend fun upsert(document: CloudSyncDocument) {
        val data = hashMapOf<String, Any?>(
            "collection" to document.collection,
            "payload" to document.payload,
            "updatedAtMillis" to document.updatedAtMillis,
            "deviceId" to deviceId,
            "deleted" to document.deleted,
            "serverUpdatedAt" to FieldValue.serverTimestamp()
        )
        userRoot().collection(document.collection).document(document.id).set(data).await()
    }

    suspend fun delete(collection: String, id: String) {
        userRoot().collection(collection).document(id).set(
            mapOf(
                "collection" to collection,
                "deleted" to true,
                "updatedAtMillis" to System.currentTimeMillis(),
                "deviceId" to deviceId,
                "serverUpdatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun readCollection(collection: String): List<CloudSyncDocument> {
        return userRoot().collection(collection).get().await().documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            CloudSyncDocument(
                id = doc.id,
                collection = collection,
                payload = (data["payload"] as? Map<*, *>)?.entries
                    ?.associate { (key, value) -> key.toString() to value } ?: emptyMap(),
                updatedAtMillis = (data["updatedAtMillis"] as? Number)?.toLong() ?: 0L,
                deviceId = data["deviceId"] as? String ?: "",
                deleted = data["deleted"] as? Boolean ?: false
            )
        }
    }
}
