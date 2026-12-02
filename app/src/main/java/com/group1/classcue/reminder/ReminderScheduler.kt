package com.group1.classcue.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.group1.classcue.data.AppDatabase
import com.group1.classcue.data.Days
import com.group1.classcue.data.SettingsStore
import com.group1.classcue.data.nextReminderTime
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Schedules reminders with Android's AlarmManager.
 *
 * Simple rule: every time something changes (class saved, deleted, settings changed,
 * phone restarted, or a reminder just rang) we cancel all our alarms and schedule
 * the next reminder for every class meeting again. Each meeting has one alarm, and
 * after it rings it is re-scheduled for the following week.
 */
object ReminderScheduler {

    const val ACTION_REMIND = "com.group1.classcue.REMIND"
    const val ACTION_SNOOZED_REMIND = "com.group1.classcue.REMIND_SNOOZED"
    const val ACTION_SNOOZE = "com.group1.classcue.SNOOZE"
    const val EXTRA_SUBJECT_ID = "subjectId"
    const val EXTRA_SCHEDULE_ID = "scheduleId"
    const val EXTRA_DAY = "day"
    const val SNOOZE_MINUTES = 5

    /** A unique number for each (schedule block, day) pair. */
    fun requestCode(scheduleId: Long, day: Int) = (scheduleId * 8 + day).toInt()

    suspend fun rescheduleAll(context: Context) {
        val store = SettingsStore(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java)

        // 1. Cancel everything we scheduled before.
        for (code in store.scheduledAlarmCodes) {
            alarmManager.cancel(reminderIntent(context, ACTION_REMIND, code, 0, 0, 0))
        }

        // 2. Schedule the next reminder for every class meeting.
        val codes = mutableSetOf<Int>()
        val settings = store.load()
        if (settings.enabled) {
            val now = LocalDateTime.now()
            for (c in AppDatabase.get(context).classDao().getAll()) {
                for (s in c.schedules) {
                    for (day in Days.list(s.days)) {
                        val code = requestCode(s.id, day)
                        // Late reminder allowed only if this meeting's reminder wasn't shown yet today.
                        val time = nextReminderTime(
                            now, day, s.startMinute, c.subject.remindMinutes,
                            allowLate = !store.wasShownToday(code),
                        )
                        setAlarm(context, time, reminderIntent(context, ACTION_REMIND, code, c.subject.id, s.id, day))
                        codes += code
                    }
                }
            }
        }
        store.scheduledAlarmCodes = codes
    }

    /** Snooze: show the same reminder again in 5 minutes. */
    fun snooze(context: Context, subjectId: Long, scheduleId: Long, day: Int) {
        val time = LocalDateTime.now().plusMinutes(SNOOZE_MINUTES.toLong())
        val code = requestCode(scheduleId, day)
        setAlarm(context, time, reminderIntent(context, ACTION_SNOOZED_REMIND, code, subjectId, scheduleId, day))
    }

    private fun setAlarm(context: Context, time: LocalDateTime, pending: PendingIntent) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val millis = time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            // Rings at the exact minute, even if the phone is idle.
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
        } else {
            // Fallback if exact alarms are not allowed: may be a few minutes late.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
        }
    }

    private fun reminderIntent(
        context: Context, action: String, code: Int, subjectId: Long, scheduleId: Long, day: Int,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(action)
            .putExtra(EXTRA_SUBJECT_ID, subjectId)
            .putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            .putExtra(EXTRA_DAY, day)
        return PendingIntent.getBroadcast(
            context, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
