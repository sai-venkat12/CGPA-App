package com.example.cgpaapp.ui

/**
 * Fragments call this to report calculated semester totals to the host activity.
 * semesterIndex: 0-based semester index
 * weightedSum: sum(gradePoint * credits) for the semester
 * creditsSum: sum(credits) for the semester
 */
interface CgpaHost {
    fun onSemesterCalculated(semesterIndex: Int, weightedSum: Double, creditsSum: Double)
}
