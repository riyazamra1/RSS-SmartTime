package com.riyaz.rsssmarttime.sync

import android.content.Context
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.data.SmartActionStore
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

    suspend fun replaceLocalSmartActionsFromCloud() {
        localActions.save(pullSmartActions())
    }

    suspend fun syncSmartActions() {
        val cloudActions = pullSmartActions()
        val local = localActions.actions.first()
        val byId = (local + cloudActions).associateBy { it.id }
        localActions.save(byId.values.sortedBy { it.triggerAt })
    }
}
