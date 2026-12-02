package com.group1.classcue.data

import android.content.Context

/** Case 11 "The Class Alarm": how loud a reminder is allowed to be. */
enum class ClassMode { SOUND, VIBRATE, SILENT }

data class ReminderSettings(
    val enabled: Boolean = true,
    val defaultMinutes: Int = 10,
    val classMode: ClassMode = ClassMode.VIBRATE,   // quiet by default
)

/**
 * Small app settings saved with SharedPreferences (a simple key-value file).
 * The class list itself is in the Room database.
 */
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("classcue_settings", Context.MODE_PRIVATE)

    fun load() = ReminderSettings(
        enabled = prefs.getBoolean(KEY_ENABLED, true),
        defaultMinutes = prefs.getInt(KEY_DEFAULT_MINUTES, 10),
        classMode = ClassMode.entries.getOrElse(prefs.getInt(KEY_MODE, ClassMode.VIBRATE.ordinal)) {
            ClassMode.VIBRATE
        },
    )

    fun save(settings: ReminderSettings) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putInt(KEY_DEFAULT_MINUTES, settings.defaultMinutes)
            .putInt(KEY_MODE, settings.classMode.ordinal)
            .apply()
    }

    /** True after the user finished Welcome + Allow reminders once. */
    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    /** True after the "Keep reminders on time" step was shown once (also for apps installed before it existed). */
    var backgroundStepShown: Boolean
        get() = prefs.getBoolean(KEY_BG_STEP, false)
        set(value) = prefs.edit().putBoolean(KEY_BG_STEP, value).apply()

    /** Request codes of the alarms we scheduled, so we can cancel them later. */
    var scheduledAlarmCodes: Set<Int>
        get() = prefs.getStringSet(KEY_ALARMS, emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
        set(value) = prefs.edit().putStringSet(KEY_ALARMS, value.map { it.toString() }.toSet()).apply()

    /**
     * Reminders already shown today, as "2026-12-02|123" (date|alarm code).
     * Used so a late reminder is not sent twice for the same class meeting.
     */
    fun wasShownToday(code: Int): Boolean =
        "${java.time.LocalDate.now()}|$code" in (prefs.getStringSet(KEY_SHOWN, emptySet()) ?: emptySet())

    fun markShownToday(code: Int) {
        val today = java.time.LocalDate.now().toString()
        val kept = (prefs.getStringSet(KEY_SHOWN, emptySet()) ?: emptySet())
            .filter { it.startsWith("$today|") } // forget older days
            .toMutableSet()
        kept += "$today|$code"
        prefs.edit().putStringSet(KEY_SHOWN, kept).apply()
    }

    private companion object {
        const val KEY_SHOWN = "shown_today"
        const val KEY_BG_STEP = "background_step_shown"
        const val KEY_ENABLED = "reminders_enabled"
        const val KEY_DEFAULT_MINUTES = "default_minutes"
        const val KEY_MODE = "class_mode"
        const val KEY_ONBOARDED = "onboarding_done"
        const val KEY_ALARMS = "scheduled_alarms"
    }
}
