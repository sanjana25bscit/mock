package com.needora.app.data

import android.content.Context

class OnboardingPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(KEY_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_COMPLETED, completed).apply()
    }

    private companion object {
        const val PREFS_NAME = "needora_prefs"
        const val KEY_COMPLETED = "has_completed_onboarding"
    }
}
