package com.group1.classcue.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** DAO = Data Access Object: all the database reads and writes for classes. */
@Dao
interface ClassDao {

    /** Live list of all classes. The UI updates by itself whenever the data changes. */
    @Transaction
    @Query("SELECT * FROM subjects ORDER BY code")
    fun observeAll(): Flow<List<SubjectWithSchedules>>

    @Transaction
    @Query("SELECT * FROM subjects ORDER BY code")
    suspend fun getAll(): List<SubjectWithSchedules>

    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun get(id: Long): SubjectWithSchedules?

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun count(): Int

    @Insert
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Insert
    suspend fun insertSchedules(schedules: List<ScheduleEntity>)

    @Query("DELETE FROM schedules WHERE subjectId = :subjectId")
    suspend fun deleteSchedulesOf(subjectId: Long)

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubjectRow(subjectId: Long)

    /** Add (id = 0) or update a class and replace its schedule blocks, all-or-nothing. */
    @Transaction
    suspend fun save(subject: SubjectEntity, schedules: List<ScheduleEntity>): Long {
        val id = if (subject.id == 0L) {
            insertSubject(subject)
        } else {
            updateSubject(subject)
            deleteSchedulesOf(subject.id)
            subject.id
        }
        insertSchedules(schedules.map { it.copy(id = 0, subjectId = id) })
        return id
    }

    /** Delete a class and all of its schedule blocks. */
    @Transaction
    suspend fun delete(subjectId: Long) {
        deleteSchedulesOf(subjectId)
        deleteSubjectRow(subjectId)
    }
}
