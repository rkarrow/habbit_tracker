package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.habbit.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class NewBadHabitSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.sheet_new_bad_habit, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.createCustom)?.setOnClickListener {
            dismiss()
            (activity as? com.example.habbit.MainActivity)?.let { act ->
                val navHost = act.supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                val navController = (navHost as androidx.navigation.fragment.NavHostFragment).navController
                navController.navigate(R.id.createCustomHabitFragment)
            }
        }
        
        // Handle popular bad habits
        view.findViewById<View>(R.id.cardSmoking)?.setOnClickListener {
            addPopularBadHabit("Quit Smoking", "🚭", R.drawable.ic_clock_24, android.graphics.Color.parseColor("#FF6B6B"))
            dismiss()
        }
        
        view.findViewById<View>(R.id.cardJunkFood)?.setOnClickListener {
            addPopularBadHabit("Stop Junk Food", "🍔", R.drawable.ic_clock_24, android.graphics.Color.parseColor("#FF6B6B"))
            dismiss()
        }
        
        view.findViewById<View>(R.id.cardSocialMedia)?.setOnClickListener {
            addPopularBadHabit("Reduce Social Media", "📱", R.drawable.ic_clock_24, android.graphics.Color.parseColor("#FF6B6B"))
            dismiss()
        }
    }
    
    private fun addPopularBadHabit(name: String, emoji: String, iconRes: Int, color: Int) {
        (activity as? com.example.habbit.MainActivity)?.let { act ->
            val navHost = act.supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val navController = (navHost as androidx.navigation.fragment.NavHostFragment).navController
            val currentFragment = navController.currentDestination?.id
            
            // Add habit using ViewModel
            if (currentFragment == R.id.homeFragment) {
                val homeFragment = act.supportFragmentManager.fragments.find { it is HomeFragment } as? HomeFragment
                homeFragment?.let { fragment ->
                    val viewModel = androidx.lifecycle.ViewModelProvider(act)[HabitViewModel::class.java]
                    viewModel.addHabit(name, 1, color, emoji, "bad", iconRes)
                }
            }
        }
    }
}
