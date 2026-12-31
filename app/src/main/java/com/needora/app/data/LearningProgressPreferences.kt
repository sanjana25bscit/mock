package com.needora.app.data

import android.content.Context
import com.needora.app.model.DrillAttemptResult
import com.needora.app.model.QuizAttemptResult
import com.needora.app.model.UserActivityLog
import org.json.JSONArray
import org.json.JSONObject

data class SavedProgressSnapshot(
    val quizResults: Map<String, QuizAttemptResult>,
    val drillResults: Map<String, DrillAttemptResult>,
    val completedActivityIds: Set<String>,
    val readGuideIds: Set<String>,
    val reviewedCategoryIds: Set<String>,
    val savedShelterIds: Set<String>,
    val userActivityLogs: List<UserActivityLog>,
    val isDarkTheme: Boolean
)

class LearningProgressPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(defaultSavedShelterIds: Set<String>): SavedProgressSnapshot {
        val quizResults = loadQuizResults()
        val drillResults = loadDrillResults()
        val completedActivityIds = prefs.getStringSet(KEY_COMPLETED_ACTIVITIES, emptySet())
            ?.toSet().orEmpty()
        val readGuideIds = prefs.getStringSet(KEY_READ_GUIDES, emptySet())
            ?.toSet().orEmpty()
        val reviewedCategoryIds = prefs.getStringSet(KEY_REVIEWED_CATEGORIES, emptySet())
            ?.toSet().orEmpty()
        val savedShelterIds = if (prefs.contains(KEY_SAVED_SHELTERS)) {
            prefs.getStringSet(KEY_SAVED_SHELTERS, emptySet())?.toSet().orEmpty()
        } else {
            defaultSavedShelterIds
        }
        val activityLogs = loadActivityLogs()
        val isDarkTheme = prefs.getBoolean(KEY_DARK_THEME, false)

        return SavedProgressSnapshot(
            quizResults = quizResults,
            drillResults = drillResults,
            completedActivityIds = completedActivityIds,
            readGuideIds = readGuideIds,
            reviewedCategoryIds = reviewedCategoryIds,
            savedShelterIds = savedShelterIds,
            userActivityLogs = activityLogs,
            isDarkTheme = isDarkTheme
        )
    }

    fun save(snapshot: SavedProgressSnapshot) {
        prefs.edit()
            .putString(KEY_QUIZ_RESULTS, encodeQuizResults(snapshot.quizResults))
            .putString(KEY_DRILL_RESULTS, encodeDrillResults(snapshot.drillResults))
            .putStringSet(KEY_COMPLETED_ACTIVITIES, snapshot.completedActivityIds)
            .putStringSet(KEY_READ_GUIDES, snapshot.readGuideIds)
            .putStringSet(KEY_REVIEWED_CATEGORIES, snapshot.reviewedCategoryIds)
            .putStringSet(KEY_SAVED_SHELTERS, snapshot.savedShelterIds)
            .putString(KEY_ACTIVITY_LOGS, encodeActivityLogs(snapshot.userActivityLogs))
            .putBoolean(KEY_DARK_THEME, snapshot.isDarkTheme)
            .apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun encodeQuizResults(results: Map<String, QuizAttemptResult>): String {
        val array = JSONArray()
        results.values.forEach { r ->
            val answersObj = JSONObject()
            r.selectedAnswers.forEach { (qId, optionIdx) ->
                answersObj.put(qId, optionIdx)
            }
            array.put(
                JSONObject().apply {
                    put("quizId", r.quizId)
                    put("correctCount", r.correctCount)
                    put("totalCount", r.totalCount)
                    put("attemptCount", r.attemptCount)
                    put("selectedAnswers", answersObj)
                }
            )
        }
        return array.toString()
    }

    private fun loadQuizResults(): Map<String, QuizAttemptResult> {
        val raw = prefs.getString(KEY_QUIZ_RESULTS, null) ?: return emptyMap()
        return runCatching {
            val array = JSONArray(raw)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val quizId = obj.getString("quizId")
                    val answersObj = obj.optJSONObject("selectedAnswers")
                    val answers = buildMap {
                        if (answersObj != null) {
                            val keys = answersObj.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                put(k, answersObj.getInt(k))
                            }
                        }
                    }
                    put(
                        quizId,
                        QuizAttemptResult(
                            quizId = quizId,
                            correctCount = obj.getInt("correctCount"),
                            totalCount = obj.getInt("totalCount"),
                            selectedAnswers = answers,
                            attemptCount = obj.optInt("attemptCount", 1)
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeDrillResults(results: Map<String, DrillAttemptResult>): String {
        val array = JSONArray()
        results.values.forEach { r ->
            array.put(
                JSONObject().apply {
                    put("activityId", r.activityId)
                    put("selectedIndex", r.selectedIndex)
                    put("isCorrect", r.isCorrect)
                    put("attempts", r.attempts)
                    put("pointsEarned", r.pointsEarned)
                }
            )
        }
        return array.toString()
    }

    private fun loadDrillResults(): Map<String, DrillAttemptResult> {
        val raw = prefs.getString(KEY_DRILL_RESULTS, null) ?: return emptyMap()
        return runCatching {
            val array = JSONArray(raw)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val activityId = obj.getString("activityId")
                    put(
                        activityId,
                        DrillAttemptResult(
                            activityId = activityId,
                            selectedIndex = obj.getInt("selectedIndex"),
                            isCorrect = obj.getBoolean("isCorrect"),
                            attempts = obj.optInt("attempts", 1),
                            pointsEarned = obj.optInt("pointsEarned", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeActivityLogs(logs: List<UserActivityLog>): String {
        val array = JSONArray()
        logs.take(MAX_LOGS).forEach { log ->
            array.put(
                JSONObject().apply {
                    put("id", log.id)
                    put("type", log.type)
                    put("title", log.title)
                    put("subtitle", log.subtitle)
                    put("badge", log.badge)
                    put("timestamp", log.timestamp)
                }
            )
        }
        return array.toString()
    }

    private fun loadActivityLogs(): List<UserActivityLog> {
        val raw = prefs.getString(KEY_ACTIVITY_LOGS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        UserActivityLog(
                            id = obj.getString("id"),
                            type = obj.optString("type", "ACTIVITY"),
                            title = obj.getString("title"),
                            subtitle = obj.optString("subtitle", ""),
                            badge = obj.optString("badge", "Saved"),
                            timestamp = obj.optString("timestamp", "Saved locally")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val PREFS_NAME = "needora_progress_prefs"
        const val KEY_QUIZ_RESULTS = "quiz_results"
        const val KEY_DRILL_RESULTS = "drill_results"
        const val KEY_COMPLETED_ACTIVITIES = "completed_activities"
        const val KEY_READ_GUIDES = "read_guides"
        const val KEY_REVIEWED_CATEGORIES = "reviewed_categories"
        const val KEY_SAVED_SHELTERS = "saved_shelters"
        const val KEY_ACTIVITY_LOGS = "user_activity_logs"
        const val KEY_DARK_THEME = "dark_theme_enabled"
        const val MAX_LOGS = 40
    }
}
