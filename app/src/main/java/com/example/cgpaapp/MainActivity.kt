package com.example.cgpaapp

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.cgpaapp.databinding.ActivityMainBinding
import com.example.cgpaapp.model.SemesterTotals
import com.example.cgpaapp.ui.CgpaHost
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity(), CgpaHost {

    private lateinit var binding: ActivityMainBinding

    // change if you want a different number of semesters
    private val semesterCount = 8

    // shared prefs / gson
    private lateinit var prefs: SharedPreferences
    private val PREFS_NAME = "cgpa_prefs"
    private val KEY_SEM_TOT = "cgpa_semesters"
    private val gson = Gson()

    // in-memory list of semester totals (weightedSum, creditsSum)
    private val semesterTotals = MutableList(semesterCount) { SemesterTotals() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadSemestersFromPrefs()

        // set up pager adapter (assumes you have SemesterPagerAdapter)
        val adapter = SemesterPagerAdapter(this, semesterCount)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = "Sem ${position + 1}"
        }.attach()

        // show CGPA on launch
        updateCgpaDisplay()
    }

    /**
     * Called by fragments when they compute a semester's totals.
     * Fragment should call host.onSemesterCalculated(index, weightedSum, creditsSum)
     */
    override fun onSemesterCalculated(semesterIndex: Int, weightedSum: Double, creditsSum: Double) {
        if (semesterIndex in 0 until semesterCount) {
            semesterTotals[semesterIndex].weightedSum = weightedSum
            semesterTotals[semesterIndex].creditsSum = creditsSum
            saveSemestersToPrefs()
            updateCgpaDisplay()
        }
    }

    // compute CGPA across all semesters (ignore semesters with zero credits)
    private fun computeCgpa(): Double {
        var totalWeighted = 0.0
        var totalCredits = 0.0
        for (s in semesterTotals) {
            totalWeighted += s.weightedSum
            totalCredits += s.creditsSum
        }
        return if (totalCredits > 0.0) totalWeighted / totalCredits else 0.0
    }

    // update bottom UI: show overall CGPA (formatted to 2 decimals)
    private fun updateCgpaDisplay() {
        val cgpa = computeCgpa()
        val cgpaText = String.format("CGPA: %.2f", cgpa)
        // tvCgpa must exist in activity_main.xml -> bind -> ActivityMainBinding.tvCgpa
        binding.tvCgpa.text = cgpaText
    }

    private fun saveSemestersToPrefs() {
        val json = gson.toJson(semesterTotals)
        prefs.edit().putString(KEY_SEM_TOT, json).apply()
    }

    private fun loadSemestersFromPrefs() {
        val json = prefs.getString(KEY_SEM_TOT, null)
        if (!json.isNullOrBlank()) {
            try {
                val type = object : TypeToken<List<SemesterTotals>>() {}.type
                val list: List<SemesterTotals> = gson.fromJson(json, type)
                for (i in 0 until minOf(list.size, semesterTotals.size)) {
                    semesterTotals[i] = list[i]
                }
            } catch (e: Exception) {
                // corrupted prefs — ignore
            }
        }
    }
}
