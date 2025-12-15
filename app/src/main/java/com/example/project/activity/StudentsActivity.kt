package com.example.project.activity

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.project.R
import com.example.project.data.AppDatabase
import com.example.project.data.Student
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudentsActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var btnAdd: Button
    private lateinit var lv: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val names = mutableListOf<String>()
    private val students = mutableListOf<Student>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_students)

        etName = findViewById(R.id.etStudentName)
        btnAdd = findViewById(R.id.btnAddStudent)
        lv = findViewById(R.id.lvStudents)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        lv.adapter = adapter

        val dao = AppDatabase.getInstance(this).studentDao()

        // load students
        lifecycleScope.launch {
            dao.getAll().collectLatest { list ->
                students.clear()
                students.addAll(list)
                names.clear()
                names.addAll(list.map { it.name })
                adapter.notifyDataSetChanged()
            }
        }

        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    dao.insert(Student(name = name))
                }
                etName.text.clear()
            } else {
                Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
