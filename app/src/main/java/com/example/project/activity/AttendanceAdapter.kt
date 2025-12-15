package com.example.project.activity
import android.content.Context
import android.view.*
import android.widget.*
import com.example.project.R
import com.example.project.data.Student
class AttendanceAdapter(
    private val context: Context,
    private val students: List<Student>,
    private val presentMap: MutableMap<Int, Boolean>
) : ArrayAdapter<Student>(context, 0, students) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val v = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_attendance, parent, false)

        val tvName = v.findViewById<TextView>(R.id.tvName)
        val cb = v.findViewById<CheckBox>(R.id.cbPresent)
        val student = students[position]
        tvName.text = student.name
        cb.setOnCheckedChangeListener(null)
        cb.isChecked = presentMap[student.id] ?: false

        cb.setOnCheckedChangeListener { _, value ->
            presentMap[student.id] = value
        }
        return v
    }
}
