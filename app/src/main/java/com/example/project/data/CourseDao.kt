package com.example.project.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Insert
    suspend fun insert(course: Course)

    @Query("SELECT * FROM courses")
    fun getAll(): Flow<List<Course>>
}
