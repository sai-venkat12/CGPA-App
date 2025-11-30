package com.example.cgpaapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cgpaapp.databinding.FragmentSemesterBinding

class SemesterFragment : Fragment() {

    private var semesterIndex: Int = 0
    private lateinit var binding: FragmentSemesterBinding
    private lateinit var adapter: CourseAdapter

    companion object {
        fun newInstance(index: Int): SemesterFragment {
            val fragment = SemesterFragment()
            val args = Bundle()
            args.putInt("semester_index", index)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        semesterIndex = arguments?.getInt("semester_index") ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentSemesterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CourseAdapter(mutableListOf())
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.btnAddCourse.setOnClickListener {
            adapter.addCourse(Course("", 0, 0.0))
        }

        binding.btnCalculate.setOnClickListener {
            val gpa = adapter.calculateGPA()
            binding.tvSemesterGpa.text = "Semester GPA: %.2f".format(gpa)
        }
    }
}
