package com.example.cgpaapp.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cgpaapp.R
import com.example.cgpaapp.databinding.FragmentSemesterBinding
import com.example.cgpaapp.model.Course

private const val PREFS = "cgpa_prefs"

class SemesterFragment : Fragment() {

    private var _binding: FragmentSemesterBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CourseAdapter
    private val courses = mutableListOf<Course>()
    private var semesterIndex = 0
    private lateinit var prefs: SharedPreferences

    companion object {
        private const val ARG_INDEX = "arg_index"
        fun newInstance(index: Int): SemesterFragment {
            val f = SemesterFragment()
            val b = Bundle()
            b.putInt(ARG_INDEX, index)
            f.arguments = b
            return f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        semesterIndex = arguments?.getInt(ARG_INDEX) ?: 0
        prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSemesterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CourseAdapter(courses) { pos ->
            courses.removeAt(pos)
            adapter.notifyItemRemoved(pos)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.btnAddCourse.setOnClickListener {
            courses.add(Course())
            adapter.notifyItemInserted(courses.size - 1)
            binding.recyclerView.scrollToPosition(courses.size - 1)
        }

        binding.btnCalculate.setOnClickListener {
            // first ensure data from edittext is updated (remove focus)
            view.clearFocus()
            calculateAndSave()
        }

        // load pre-saved semester GPA string if exists
        val savedGpa = prefs.getFloat("sem_gpa_${semesterIndex}", -1f)
        if (savedGpa >= 0f) {
            binding.tvSemesterGpa.text = "Semester GPA: %.2f".format(savedGpa)
        }
    }

    private fun calculateAndSave() {
        var totalCredits = 0
        var weightedSum = 0.0

        for (c in courses) {
            val cr = c.credits
            val gp = c.gradePoint
            if (cr <= 0) continue
            totalCredits += cr
            weightedSum += gp * cr
        }

        if (totalCredits == 0) {
            Toast.makeText(requireContext(), "Add at least one course with credits", Toast.LENGTH_SHORT).show()
            return
        }

        val semGpa = weightedSum / totalCredits
        // Save three values
        prefs.edit()
            .putFloat("sem_gpa_${semesterIndex}", semGpa.toFloat())
            .putInt("sem_credits_${semesterIndex}", totalCredits)
            .putFloat("sem_weighted_${semesterIndex}", weightedSum.toFloat())
            .apply()

        binding.tvSemesterGpa.text = "Semester GPA: %.2f".format(semGpa)

        // notify MainActivity to refresh CGPA display (MainActivity will read prefs)
        (activity as? CgpaHost)?.onSemesterCalculated()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
