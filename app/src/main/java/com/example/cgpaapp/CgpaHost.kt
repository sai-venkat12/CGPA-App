package com.example.cgpaapp

/**
 * Interface that semester fragments use to notify the host (MainActivity) that
 * semester totals have been (re)calculated.
 *
 * semesterIndex - 0-based index of semester (0..semesterCount-1)
 * totalGradePoints - sum of (credit * gradePoint) for the semester
 * totalCredits - sum of credits for the semester
 */
interface CgpaHost {
    fun onSemesterCalculated(semesterIndex: Int, totalGradePoints: Float, totalCredits: Float)
}
