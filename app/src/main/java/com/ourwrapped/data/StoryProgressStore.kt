package com.ourwrapped.data

import android.content.Context
import androidx.core.content.edit

/**
 * Recuerda si la historia ya se completó al menos una vez.
 * SharedPreferences = pequeño almacén clave/valor incluido en Android
 * (ideal para uno o dos datos; para más usaríamos otra solución).
 */
class StoryProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences("story_progress", Context.MODE_PRIVATE)

    val isCompleted: Boolean
        get() = prefs.getBoolean(KEY_COMPLETED, false)

    fun markCompleted() {
        prefs.edit { putBoolean(KEY_COMPLETED, true) }
    }

    private companion object {
        const val KEY_COMPLETED = "completed"
    }
}
