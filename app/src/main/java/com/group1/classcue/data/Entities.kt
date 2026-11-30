package com.group1.classcue.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * One subject, e.g. "IT102 - Mobile App Development".
 * A subject can meet several times a week, so its meeting times live in [ScheduleEntity].
 */
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,              // course code, e.g. "IT102" (required)
    val name: String,              // subject name, e.g. "Mobile App Development" (required)
    val notes: String = "",        // optional notes
    val remindMinutes: Int = 10,   // remind this many minutes before class starts
    val colorIndex: Int = 0,       // which card color this subject uses
)

/**
 * One "Schedule" block from the Add Class form: which days, what time, where, and with whom.
 * [days] is a bit mask: Monday = bit 0 ... Sunday = bit 6 (see DayUtils).
 */
@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("subjectId")],
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long = 0,
    val days: Int,                 // bit mask of days
    val startMinute: Int,          // minutes after midnight, e.g. 8:00 AM = 480
    val endMinute: Int,
    val room: String = "",         // optional (rooms are not fixed in our university)
    val professor: String = "",    // optional
    val isLab: Boolean = false,    // Lecture or Laboratory
)

/** A subject together with all of its schedule blocks (Room builds this with a JOIN). */
data class SubjectWithSchedules(
    @Embedded val subject: SubjectEntity,
    @Relation(parentColumn = "id", entityColumn = "subjectId")
    val schedules: List<ScheduleEntity>,
)
