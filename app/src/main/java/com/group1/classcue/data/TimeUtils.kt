package com.group1.classcue.data

import java.time.LocalDateTime

/** Days are numbered 1 = Monday ... 7 = Sunday (same as java.time.DayOfWeek.value). */
object Days {
    val SHORT = listOf("M", "T", "W", "Th", "F", "S", "Sn")
    val FULL = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val ABBR = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun has(mask: Int, day: Int) = mask and (1 shl (day - 1)) != 0
    fun toggle(mask: Int, day: Int) = mask xor (1 shl (day - 1))
    fun list(mask: Int) = (1..7).filter { has(mask, it) }
}

/** 480 -> "8:00 AM" */
fun formatTime(minute: Int): String {
    val h = minute / 60
    val m = minute % 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    val ampm = if (h < 12) "AM" else "PM"
    return "%d:%02d %s".format(h12, m, ampm)
}

/** 480, 540 -> "8:00 - 9:00 AM";  660, 780 -> "11:00 AM - 1:00 PM" */
fun formatRange(start: Int, end: Int): String {
    val sameHalf = (start < 720) == (end < 720)
    return if (sameHalf) formatTime(start).substringBeforeLast(" ") + " - " + formatTime(end)
    else formatTime(start) + " - " + formatTime(end)
}

/** 240 -> "4 HOUR", 30 -> "30 MINUTE", 90 -> "1 HR 30 MIN" */
fun formatBreak(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "$m MINUTE"
        m == 0 -> "$h HOUR"
        else -> "$h HR $m MIN"
    }
}

/** 10 -> "10 minutes", 60 -> "1 hour", 1 -> "1 minute" */
fun formatMinutes(minutes: Int): String = when {
    minutes == 60 -> "1 hour"
    minutes == 1 -> "1 minute"
    else -> "$minutes minutes"
}

/** One meeting of a class on a specific day, e.g. IT102 on Friday 7:00-10:00. */
data class Occurrence(
    val subject: SubjectEntity,
    val schedule: ScheduleEntity,
    val day: Int,
) {
    val start get() = schedule.startMinute
    val end get() = schedule.endMinute
}

/** All class meetings on [day], sorted by start time. */
fun occurrencesOn(classes: List<SubjectWithSchedules>, day: Int): List<Occurrence> =
    classes.flatMap { c ->
        c.schedules.filter { Days.has(it.days, day) }.map { Occurrence(c.subject, it, day) }
    }.sortedBy { it.start }

fun minuteOfDay(t: LocalDateTime) = t.hour * 60 + t.minute

/**
 * When should the next reminder ring for a class on [day] at [startMinute]?
 * Looks up to two weeks ahead and returns the first reminder time that is still in the future.
 *
 * Late reminder: if the reminder time has already passed but the class has NOT started yet
 * (e.g. it's 8:55, class at 9:00, remind 10 min before), and [allowLate] is true,
 * the reminder is sent right away instead of skipping to next week.
 */
fun nextReminderTime(
    now: LocalDateTime, day: Int, startMinute: Int, remindMinutes: Int, allowLate: Boolean = false,
): LocalDateTime {
    for (offset in 0..14L) {
        val date = now.toLocalDate().plusDays(offset)
        if (date.dayOfWeek.value != day) continue
        val classStart = date.atStartOfDay().plusMinutes(startMinute.toLong())
        val remindAt = classStart.minusMinutes(remindMinutes.toLong())
        if (remindAt.isAfter(now)) return remindAt
        if (allowLate && classStart.isAfter(now)) return now.plusSeconds(3)
    }
    return now.plusWeeks(1) // not reached
}
