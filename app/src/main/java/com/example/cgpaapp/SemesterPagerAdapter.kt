package com.example.cgpaapp

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class SemesterPagerAdapter(activity: FragmentActivity, private val semesters: Int) :
    FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = semesters
    override fun createFragment(position: Int): Fragment = SemesterFragment.newInstance(position)
}
