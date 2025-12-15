package com.example.project.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import androidx.lifecycle.lifecycleScope
import com.example.project.R
import com.example.project.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class AttendanceActivity : AppCompatActivity() {

    private lateinit var lvCourses: ListView
    private lateinit var lvStudents: ListView
    private lateinit var btnSave: Button

    private lateinit var courseDao: CourseDao
    private lateinit var studentDao: StudentDao
    private lateinit var attendanceDao: AttendanceDao

    private var courses: List<Course> = listOf()
    private var students: List<Student> = listOf()

    private val presentMap = mutableMapOf<Int, Boolean>()
    private var selectedCourseId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

        lvCourses = findViewById(R.id.lvCourses)
        lvStudents = findViewById(R.id.lvStudents)
        btnSave = findViewById(R.id.btnSave)

        val db = AppDatabase.getInstance(this)
        courseDao = db.courseDao()
        studentDao = db.studentDao()
        attendanceDao = db.attendanceDao()

        loadCourses()
        btnSave.setOnClickListener { saveAttendance() }
    }

    private fun loadCourses() {
        lifecycleScope.launch {
            courseDao.getAll().collectLatest { list ->
                courses = list
                lvCourses.adapter = ArrayAdapter(
                    this@AttendanceActivity,
                    android.R.layout.simple_list_item_1,
                    list.map { it.name }
                )
            }
        }

        lvCourses.setOnItemClickListener { _, _, pos, _ ->
            selectedCourseId = courses[pos].id
            presentMap.clear()
            loadStudents()
        }

    }

    private fun loadStudents() {
        lifecycleScope.launch {
            studentDao.getAll().collectLatest { list ->
                students = list
                lvStudents.adapter = AttendanceAdapter(
                    this@AttendanceActivity,
                    students,
                    presentMap
                )
            }
        }
    }

    private fun saveAttendance() {
        if (selectedCourseId == -1) {
            Toast.makeText(this, "Select a course first", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val today = resetDay()
            students.forEach { s ->
                attendanceDao.insert(
                    Attendance(
                        studentId = s.id,
                        courseId = selectedCourseId,
                        date = today,
                        present = presentMap[s.id] ?: false
                    )
                )
            }
        }

        Toast.makeText(this, "Attendance Saved", Toast.LENGTH_SHORT).show()
    }

    private fun resetDay(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
}
