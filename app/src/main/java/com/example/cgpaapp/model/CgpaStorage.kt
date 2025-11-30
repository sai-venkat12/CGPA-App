package com.example.cgpaapp.model

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CgpaStorage(private val prefs: SharedPreferences) {
    private val gson = Gson()
    private val KEY = "cgpa_semester_totals"

    private fun getMap(): MutableMap<Int, SemesterTotals> {
        val json = prefs.getString(KEY, null) ?: return mutableMapOf()
        val type = object : TypeToken<MutableMap<Int, SemesterTotals>>() {}.type
        return gson.fromJson(json, type) ?: mutableMapOf()
    }

    private fun saveMap(map: Map<Int, SemesterTotals>) {
        prefs.edit().putString(KEY, gson.toJson(map)).apply()
    }

    fun saveSemesterTotals(totals: SemesterTotals) {
        val m = getMap()
        m[totals.semesterIndex] = totals
        saveMap(m)
    }

    fun getAllTotals(): Map<Int, SemesterTotals> = getMap()

    fun clearAll() {
        prefs.edit().remove(KEY).apply()
    }
}
