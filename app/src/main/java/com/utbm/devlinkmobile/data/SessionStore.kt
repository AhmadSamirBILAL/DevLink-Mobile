package com.utbm.devlinkmobile.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("devlink_session", Context.MODE_PRIVATE)
    private val _currentUserId = MutableStateFlow(readUserId())

    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    fun setCurrentUserId(value: Long?) {
        if (value == null) {
            preferences.edit().remove(KEY_USER_ID).apply()
        } else {
            preferences.edit().putLong(KEY_USER_ID, value).apply()
        }
        _currentUserId.value = value
    }

    private fun readUserId(): Long? {
        if (!preferences.contains(KEY_USER_ID)) return null

        return preferences.getLong(KEY_USER_ID, -1L).takeIf { it > 0L }
    }

    private companion object {
        private const val KEY_USER_ID = "current_user_id"
    }
}
