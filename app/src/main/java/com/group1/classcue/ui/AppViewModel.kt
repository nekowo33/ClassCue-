package com.group1.classcue.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group1.classcue.data.AppDatabase
import com.group1.classcue.data.Days
import com.group1.classcue.data.ReminderSettings
import com.group1.classcue.data.ScheduleEntity
import com.group1.classcue.data.SettingsStore
import com.group1.classcue.data.SubjectEntity
import com.group1.classcue.data.SubjectWithSchedules
import com.group1.classcue.data.formatRange
import com.group1.classcue.data.nextReminderTime
import com.group1.classcue.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * The ViewModel sits between the screens and the data.
 * Screens read state from here and call functions here; they never touch the database directly.
 * It also survives screen rotation, so nothing is lost.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).classDao()
    private val settingsStore = SettingsStore(app)

    /** All saved classes. Updates automatically when the database changes. */
    val classes: StateFlow<List<SubjectWithSchedules>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _settings = MutableStateFlow(settingsStore.load())
    val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    val onboardingDone get() = settingsStore.onboardingDone
    fun finishOnboarding() { settingsStore.onboardingDone = true }

    /** "Keep reminders on time" step: shown once, including for people who installed an older version. */
    val backgroundStepShown get() = settingsStore.backgroundStepShown
    fun markBackgroundStepShown() { settingsStore.backgroundStepShown = true }

    init {
        // Make sure all reminders are scheduled whenever the app opens.
        viewModelScope.launch { ReminderScheduler.rescheduleAll(getApplication()) }
    }

    suspend fun load(id: Long): SubjectWithSchedules? = dao.get(id)

    /**
     * Saves a class (new if subject.id == 0) and re-schedules reminders.
     * Returns a message for the user, e.g. "Saved! Next reminder: Mon 7:50 AM".
     */
    suspend fun save(subject: SubjectEntity, schedules: List<ScheduleEntity>): String {
        val toSave = if (subject.id == 0L) subject.copy(colorIndex = dao.count()) else subject
        dao.save(toSave, schedules)
        ReminderScheduler.rescheduleAll(getApplication())
        return if (settings.value.enabled) {
            "Saved! Next reminder: " + nextReminderLabel(toSave.remindMinutes, schedules)
        } else {
            "Saved! (Reminders are off in Settings)"
        }
    }

    fun delete(subjectId: Long) = viewModelScope.launch {
        dao.delete(subjectId)
        ReminderScheduler.rescheduleAll(getApplication())
    }

    fun saveSettings(new: ReminderSettings) = viewModelScope.launch {
        settingsStore.save(new)
        _settings.value = new
        ReminderScheduler.rescheduleAll(getApplication())
    }

    /**
     * Input checking: does any block overlap another class (or another block of the same
     * class) on the same day? Returns a readable message, or null if there is no overlap.
     */
    fun findOverlap(subjectId: Long, blocks: List<ScheduleEntity>): String? {
        val others = classes.value.filter { it.subject.id != subjectId }
        for ((i, b) in blocks.withIndex()) {
            for (day in Days.list(b.days)) {
                for (c in others) for (o in c.schedules) {
                    if (Days.has(o.days, day) && overlaps(b, o)) {
                        return "${c.subject.code} (${Days.ABBR[day - 1]} ${formatRange(o.startMinute, o.endMinute)})"
                    }
                }
                for (j in blocks.indices) if (j > i) {
                    val o = blocks[j]
                    if (Days.has(o.days, day) && overlaps(b, o)) {
                        return "Schedule ${j + 1} of this class (${Days.ABBR[day - 1]} ${formatRange(o.startMinute, o.endMinute)})"
                    }
                }
            }
        }
        return null
    }

    private fun overlaps(a: ScheduleEntity, b: ScheduleEntity) =
        a.startMinute < b.endMinute && b.startMinute < a.endMinute

    private fun nextReminderLabel(remindMinutes: Int, schedules: List<ScheduleEntity>): String {
        val now = LocalDateTime.now()
        val next = schedules.flatMap { s ->
            Days.list(s.days).map { d -> nextReminderTime(now, d, s.startMinute, remindMinutes, allowLate = true) }
        }.minOrNull() ?: return "-"
        if (java.time.Duration.between(now, next).seconds < 60) return "right now (class starts soon)"
        val fmt = when (next.toLocalDate()) {
            now.toLocalDate() -> "'today' h:mm a"
            now.toLocalDate().plusDays(1) -> "'tomorrow' h:mm a"
            else -> "EEE, MMM d h:mm a"
        }
        return next.format(DateTimeFormatter.ofPattern(fmt))
    }
}
