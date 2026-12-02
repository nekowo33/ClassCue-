package com.group1.classcue.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.group1.classcue.data.AppDatabase
import com.group1.classcue.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Runs when a reminder alarm rings, or when the user taps "Snooze" on a notification. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val subjectId = intent.getLongExtra(ReminderScheduler.EXTRA_SUBJECT_ID, -1)
        val scheduleId = intent.getLongExtra(ReminderScheduler.EXTRA_SCHEDULE_ID, -1)
        val day = intent.getIntExtra(ReminderScheduler.EXTRA_DAY, 0)

        if (intent.action == ReminderScheduler.ACTION_SNOOZE) {
            Notifications.cancel(context, Notifications.notificationId(scheduleId, day))
            ReminderScheduler.snooze(context, subjectId, scheduleId, day)
            return
        }

        // Reading the database takes a moment, so finish the work in the background.
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = SettingsStore(context)
                val settings = store.load()
                val subject = AppDatabase.get(context).classDao().get(subjectId)
                val schedule = subject?.schedules?.firstOrNull { it.id == scheduleId }
                if (settings.enabled && subject != null && schedule != null) {
                    Notifications.show(context, subject.subject, schedule, day, settings.classMode)
                    store.markShownToday(ReminderScheduler.requestCode(scheduleId, day))
                }
                // A normal reminder just rang: schedule next week's one.
                if (intent.action == ReminderScheduler.ACTION_REMIND) {
                    ReminderScheduler.rescheduleAll(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
