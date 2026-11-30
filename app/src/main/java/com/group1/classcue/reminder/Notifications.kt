package com.group1.classcue.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.group1.classcue.MainActivity
import com.group1.classcue.R
import com.group1.classcue.data.ClassMode
import com.group1.classcue.data.ScheduleEntity
import com.group1.classcue.data.SubjectEntity
import com.group1.classcue.data.formatRange
import com.group1.classcue.data.minuteOfDay
import java.time.LocalDateTime

/**
 * Builds the reminder notification.
 *
 * Case 11 "The Class Alarm": reminders are normal notifications, NOT alarm sounds,
 * so they follow the phone's silent / vibrate / Do Not Disturb setting.
 * On top of that, Class Mode picks one of three channels: Sound, Vibrate only, or Silent.
 */
object Notifications {

    private const val CH_SOUND = "reminders_sound"
    private const val CH_VIBRATE = "reminders_vibrate"
    private const val CH_SILENT = "reminders_silent"
    private val VIBRATION = longArrayOf(0, 300, 200, 300)

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val sound = NotificationChannel(CH_SOUND, "Reminders - Sound", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Class reminders with sound and vibration"
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build(),
            )
            enableVibration(true)
            vibrationPattern = VIBRATION
        }
        val vibrate = NotificationChannel(CH_VIBRATE, "Reminders - Vibrate only", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Class reminders that only vibrate"
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = VIBRATION
        }
        val silent = NotificationChannel(CH_SILENT, "Reminders - Silent", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Class reminders with no sound and no vibration"
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannels(listOf(sound, vibrate, silent))
    }

    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun notificationId(scheduleId: Long, day: Int) = ReminderScheduler.requestCode(scheduleId, day)

    fun show(context: Context, subject: SubjectEntity, schedule: ScheduleEntity, day: Int, mode: ClassMode) {
        if (!canNotify(context)) return

        val minutesLeft = schedule.startMinute - minuteOfDay(LocalDateTime.now())
        val title = when {
            minutesLeft > 1 -> "${subject.code} starts in $minutesLeft minutes"
            minutesLeft == 1 -> "${subject.code} starts in 1 minute"
            else -> "${subject.code} is starting now"
        }
        val where = schedule.room.ifBlank { "Room not set" }
        val details = "${formatRange(schedule.startMinute, schedule.endMinute)} · $where"
        val id = notificationId(schedule.id, day)

        // Tap the notification -> open this class's Class Details screen.
        val openIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.EXTRA_OPEN_SUBJECT, subject.id)
        val openPending = PendingIntent.getActivity(
            context, id, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        // "Snooze 5 min" button.
        val snoozeIntent = Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderScheduler.ACTION_SNOOZE)
            .putExtra(ReminderScheduler.EXTRA_SUBJECT_ID, subject.id)
            .putExtra(ReminderScheduler.EXTRA_SCHEDULE_ID, schedule.id)
            .putExtra(ReminderScheduler.EXTRA_DAY, day)
        val snoozePending = PendingIntent.getBroadcast(
            context, id, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channel = when (mode) {
            ClassMode.SOUND -> CH_SOUND
            ClassMode.VIBRATE -> CH_VIBRATE
            ClassMode.SILENT -> CH_SILENT
        }

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF8A9A6B.toInt())
            .setContentTitle(title)
            .setContentText(subject.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${subject.name}\n$details"))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .addAction(0, "Snooze ${ReminderScheduler.SNOOZE_MINUTES} min", snoozePending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission was removed while the app was running; nothing to show.
        }
    }

    fun cancel(context: Context, id: Int) = NotificationManagerCompat.from(context).cancel(id)
}
