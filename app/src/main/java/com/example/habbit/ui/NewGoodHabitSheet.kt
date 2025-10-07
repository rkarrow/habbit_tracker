package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.habbit.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class NewGoodHabitSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.sheet_new_good_habit, container, false)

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
        
        // Handle popular habits
        view.findViewById<View>(R.id.cardWalk)?.setOnClickListener {
            addPopularHabit("Walk", "🚶", R.drawable.ic_walk_24, android.graphics.Color.parseColor("#4C6FFF"))
            dismiss()
        }
        
        view.findViewById<View>(R.id.cardSwim)?.setOnClickListener {
            addPopularHabit("Swim", "🏊", R.drawable.ic_swim_24, android.graphics.Color.parseColor("#4C6FFF"))
            dismiss()
        }
        
        view.findViewById<View>(R.id.cardRead)?.setOnClickListener {
            addPopularHabit("Read", "📚", R.drawable.ic_book_24, android.graphics.Color.parseColor("#4C6FFF"))
            dismiss()
        }
    }
    
    private fun addPopularHabit(name: String, emoji: String, iconRes: Int, color: Int) {
        (activity as? com.example.habbit.MainActivity)?.let { act ->
            val navHost = act.supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val navController = (navHost as androidx.navigation.fragment.NavHostFragment).navController
            val currentFragment = navController.currentDestination?.id
            
            // Add habit using ViewModel
            if (currentFragment == R.id.homeFragment) {
                val homeFragment = act.supportFragmentManager.fragments.find { it is HomeFragment } as? HomeFragment
                homeFragment?.let { fragment ->
                    val viewModel = androidx.lifecycle.ViewModelProvider(act)[HabitViewModel::class.java]
                    viewModel.addHabit(name, 1, color, emoji, "good", iconRes)
                }
            }
        }
    }
}


