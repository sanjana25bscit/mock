package com.needora.app.data

import android.content.Context
import com.needora.app.model.AppNotification
import com.needora.app.model.NotificationType
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.model.StatusUpdateEvent
import com.needora.app.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

data class LocalDataSnapshot(
    val profile: UserProfile?,
    val requests: List<ReliefRequest>?,
    val notifications: List<AppNotification>?
)

/**
 * Persistent local storage for user profile data, relief requests (with status history),
 * and in-app notifications. Works alongside [ChecklistPreferences] and
 * [LearningProgressPreferences] so user data, requests, activities, and results
 * survive app restarts completely offline.
 */
class LocalDataStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LocalDataSnapshot {
        return LocalDataSnapshot(
            profile = loadProfile(),
            requests = loadRequests(),
            notifications = loadNotifications()
        )
    }

    fun saveProfile(profile: UserProfile) {
        val obj = JSONObject().apply {
            put("name", profile.name)
            put("email", profile.email)
            put("phone", profile.phone)
            put("primaryAddress", profile.primaryAddress)
            put("bloodGroup", profile.bloodGroup)
            put("emergencyContactName", profile.emergencyContactName)
            put("emergencyContactPhone", profile.emergencyContactPhone)
            put("memberSince", profile.memberSince)
        }
        prefs.edit().putString(KEY_USER_PROFILE, obj.toString()).apply()
    }

    fun saveRequests(requests: List<ReliefRequest>) {
        val array = JSONArray()
        requests.forEach { req ->
            val historyArray = JSONArray()
            req.statusHistory.forEach { event ->
                historyArray.put(
                    JSONObject().apply {
                        put("status", event.status.name)
                        put("note", event.note)
                        put("timestamp", event.timestamp)
                    }
                )
            }
            array.put(
                JSONObject().apply {
                    put("id", req.id)
                    put("category", req.category.name)
                    put("title", req.title)
                    put("location", req.location)
                    put("notes", req.notes)
                    put("submittedAgo", req.submittedAgo)
                    put("peopleCount", req.peopleCount)
                    put("status", req.status.name)
                    put("requesterName", req.requesterName)
                    put("contactPhone", req.contactPhone)
                    put("urgency", req.urgency.name)
                    put("importance", req.importance.name)
                    put("lastUpdatedLabel", req.lastUpdatedLabel)
                    put("statusHistory", historyArray)
                }
            )
        }
        prefs.edit().putString(KEY_RELIEF_REQUESTS, array.toString()).apply()
    }

    fun saveNotifications(notifications: List<AppNotification>) {
        val array = JSONArray()
        notifications.take(MAX_NOTIFICATIONS).forEach { n ->
            array.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("type", n.type.name)
                    put("title", n.title)
                    put("message", n.message)
                    put("timeLabel", n.timeLabel)
                    put("isRead", n.isRead)
                    if (n.targetKey != null) {
                        put("targetKey", n.targetKey)
                    }
                }
            )
        }
        prefs.edit().putString(KEY_NOTIFICATIONS, array.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_USER_PROFILE, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            UserProfile(
                name = obj.getString("name"),
                email = obj.getString("email"),
                phone = obj.getString("phone"),
                primaryAddress = obj.getString("primaryAddress"),
                bloodGroup = obj.optString("bloodGroup", "O+"),
                emergencyContactName = obj.optString("emergencyContactName", "Emergency Contact"),
                emergencyContactPhone = obj.optString("emergencyContactPhone", ""),
                memberSince = obj.optString("memberSince", "Member since 2026")
            )
        }.getOrNull()
    }

    private fun loadRequests(): List<ReliefRequest>? {
        if (!prefs.contains(KEY_RELIEF_REQUESTS)) return null
        val raw = prefs.getString(KEY_RELIEF_REQUESTS, null) ?: return null
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val category = ReliefCategory.entries.firstOrNull {
                        it.name == obj.optString("category")
                    } ?: ReliefCategory.FOOD_WATER
                    val status = RequestStatus.entries.firstOrNull {
                        it.name == obj.optString("status")
                    } ?: RequestStatus.ACTIVE
                    val urgency = RequestUrgency.entries.firstOrNull {
                        it.name == obj.optString("urgency")
                    } ?: RequestUrgency.MEDIUM
                    val importance = RequestImportance.entries.firstOrNull {
                        it.name == obj.optString("importance")
                    } ?: RequestImportance.IMPORTANT

                    val historyArray = obj.optJSONArray("statusHistory")
                    val history = if (historyArray != null) {
                        buildList {
                            for (j in 0 until historyArray.length()) {
                                val evObj = historyArray.getJSONObject(j)
                                val evStatus = RequestStatus.entries.firstOrNull {
                                    it.name == evObj.optString("status")
                                } ?: status
                                add(
                                    StatusUpdateEvent(
                                        status = evStatus,
                                        note = evObj.optString("note", "Status updated"),
                                        timestamp = evObj.optString("timestamp", "Saved")
                                    )
                                )
                            }
                        }
                    } else {
                        listOf(StatusUpdateEvent(status, "Request logged on Needora", obj.optString("submittedAgo", "Saved")))
                    }

                    add(
                        ReliefRequest(
                            id = obj.getString("id"),
                            category = category,
                            title = obj.getString("title"),
                            location = obj.getString("location"),
                            notes = obj.optString("notes", ""),
                            submittedAgo = obj.optString("submittedAgo", "Saved"),
                            peopleCount = obj.optInt("peopleCount", 1).coerceAtLeast(1),
                            status = status,
                            requesterName = obj.optString("requesterName", "Needora Member"),
                            contactPhone = obj.optString("contactPhone", ""),
                            urgency = urgency,
                            importance = importance,
                            lastUpdatedLabel = obj.optString("lastUpdatedLabel", "Saved"),
                            statusHistory = history
                        )
                    )
                }
            }
        }.getOrNull()
    }

    private fun loadNotifications(): List<AppNotification>? {
        if (!prefs.contains(KEY_NOTIFICATIONS)) return null
        val raw = prefs.getString(KEY_NOTIFICATIONS, null) ?: return null
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = NotificationType.entries.firstOrNull {
                        it.name == obj.optString("type")
                    } ?: NotificationType.REMINDER
                    val target = if (obj.has("targetKey") && !obj.isNull("targetKey")) {
                        obj.optString("targetKey")
                    } else {
                        null
                    }
                    add(
                        AppNotification(
                            id = obj.getString("id"),
                            type = type,
                            title = obj.getString("title"),
                            message = obj.optString("message", ""),
                            timeLabel = obj.optString("timeLabel", "Saved"),
                            isRead = obj.optBoolean("isRead", false),
                            targetKey = target
                        )
                    )
                }
            }
        }.getOrNull()
    }

    private companion object {
        const val PREFS_NAME = "needora_local_data_prefs"
        const val KEY_USER_PROFILE = "user_profile_json"
        const val KEY_RELIEF_REQUESTS = "relief_requests_json"
        const val KEY_NOTIFICATIONS = "notifications_json"
        const val MAX_NOTIFICATIONS = 50
    }
}
