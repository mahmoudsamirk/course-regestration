package com.example.project.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(att: Attendance)

    @Query("""SELECT * FROM attendance WHERE courseId = :courseId AND date = :date""")
    fun getAttendanceForCourseAndDate(
        courseId: Int,
        date: Long
    ): Flow<List<Attendance>>
}
