package com.riyaz.rsssmarttime.sync

import android.content.Context
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.data.SmartActionStore
import com.riyaz.rsssmarttime.sleep.SleepMeditationSession
import kotlinx.coroutines.flow.first

class SmartTimeCloudSync(context: Context) {
    private val appContext = context.applicationContext
    private val deviceId = DeviceIdentity(appContext).id
    private val cloud = FirestoreSyncRepository(deviceId = deviceId)
    private val localActions = SmartActionStore(appContext)

    suspend fun pushSmartAction(action: SmartAction) {
        cloud.upsert(SmartActionCloudMapper.toDocument(action, deviceId))
    }

    suspend fun pullSmartActions(): List<SmartAction> {
        return cloud.readCollection(SyncCollections.SMART_ACTIONS)
            .filterNot { it.deleted }
            .mapNotNull(SmartActionCloudMapper::fromDocument)
    }

    suspend fun pushSleepMeditationSession(session: SleepMeditationSession) {
        cloud.upsert(SleepMeditationCloudMapper.toDocument(session, deviceId))
    }

    suspend fun pullSleepMeditationSessions(): List<SleepMeditationSession> =
        cloud.readCollection(SyncCollections.SLEEP_MEDITATION_SESSIONS)
            .filterNot { it.deleted }
            .mapNotNull(SleepMeditationCloudMapper::fromDocument)

    suspend fun replaceLocalSmartActionsFromCloud() {
        localActions.save(pullSmartActions())
    }

    /** Two-way last-write-wins merge using SmartAction.updatedAtMillis. */
    suspend fun syncSmartActions() {
        val local = localActions.actions.first()
        val cloudDocuments = cloud.readCollection(SyncCollections.SMART_ACTIONS)
        val cloudActions = cloudDocuments
            .filterNot { it.deleted }
            .mapNotNull(SmartActionCloudMapper::fromDocument)
        val cloudById = cloudActions.associateBy { it.id }
        val merged = (local + cloudActions)
            .groupBy { it.id }
            .mapNotNull { (_, records) -> records.maxByOrNull { it.updatedAtMillis } }
            .sortedBy { it.triggerAt }

        localActions.save(merged)

        local.forEach { localAction ->
            val cloudAction = cloudById[localAction.id]
            if (cloudAction == null || localAction.updatedAtMillis > cloudAction.updatedAtMillis) {
                cloud.upsert(SmartActionCloudMapper.toDocument(localAction, deviceId))
            }
        }
    }
}
