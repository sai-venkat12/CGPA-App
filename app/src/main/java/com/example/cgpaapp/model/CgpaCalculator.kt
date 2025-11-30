package com.example.cgpaapp.model

object CgpaCalculator {
    // returns Pair(CGPA, totalCredits). CGPA=0.0 if no credits found.
    fun computeCgpa(totals: Collection<SemesterTotals>): Pair<Double, Double> {
        var weighted = 0.0
        var credits = 0.0
        for (s in totals) {
            weighted += s.weightedSum
            credits += s.creditsSum
        }
        val cgpa = if (credits > 0.0) weighted / credits else 0.0
        return Pair(cgpa, credits)
    }
}
