package com.example.cgpaapp

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cgpaapp.databinding.ItemCourseBinding

data class Course(var name: String, var credits: Int, var gradePoint: Double)

class CourseAdapter(private val courses: MutableList<Course>) :
    RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    inner class CourseViewHolder(val binding: ItemCourseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courses[position]
        holder.binding.etCourseName.setText(course.name)
        holder.binding.etCredits.setText(course.credits.toString())
        holder.binding.etGradePoint.setText(course.gradePoint.toString())

        holder.binding.btnRemove.setOnClickListener {
            courses.removeAt(position)
            notifyItemRemoved(position)
        }

        holder.binding.etCourseName.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { course.name = s.toString() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        holder.binding.etCredits.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                course.credits = s.toString().toIntOrNull() ?: 0
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        holder.binding.etGradePoint.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                course.gradePoint = s.toString().toDoubleOrNull() ?: 0.0
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun getItemCount(): Int = courses.size

    fun addCourse(course: Course) {
        courses.add(course)
        notifyItemInserted(courses.size - 1)
    }

    fun calculateGPA(): Double {
        var totalCredits = 0
        var totalPoints = 0.0
        for (c in courses) {
            totalCredits += c.credits
            totalPoints += c.credits * c.gradePoint
        }
        return if (totalCredits > 0) totalPoints / totalCredits else 0.0
    }
}
