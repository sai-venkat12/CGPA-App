package com.example.cgpaapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import com.example.cgpaapp.R
import com.example.cgpaapp.model.Course

class CourseAdapter(
    private val items: MutableList<Course>,
    private val onRemove: (pos: Int) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val etName: EditText = view.findViewById(R.id.etCourseName)
        val etCredits: EditText = view.findViewById(R.id.etCredits)
        val etGradePoint: EditText = view.findViewById(R.id.etGradePoint)
        val btnRemove: Button = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.etName.setText(item.name)
        holder.etCredits.setText(if (item.credits == 0) "" else item.credits.toString())
        holder.etGradePoint.setText(
            if (item.gradePoint == 0.0) "" else item.gradePoint.toString()
        )

        // update model when editing (simple)
        holder.etName.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) item.name = holder.etName.text.toString()
        }
        holder.etCredits.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val v = holder.etCredits.text.toString()
                item.credits = v.toIntOrNull() ?: 0
            }
        }
        holder.etGradePoint.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val v = holder.etGradePoint.text.toString()
                item.gradePoint = v.toDoubleOrNull() ?: 0.0
            }
        }

        holder.btnRemove.setOnClickListener {
            onRemove(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
