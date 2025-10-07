package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.habbit.R

class ExploreFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_explore, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Suggested quick adds
        view.findViewById<View>(R.id.suggWalk)?.setOnClickListener { viewModel.addHabit("Walk", 1, resources.getColor(R.color.accent_blue, null)) }
        view.findViewById<View>(R.id.suggSwim)?.setOnClickListener { viewModel.addHabit("Swim", 1, resources.getColor(R.color.accent_blue, null)) }
        view.findViewById<View>(R.id.suggRead)?.setOnClickListener { viewModel.addHabit("Read", 1, resources.getColor(R.color.accent_blue, null)) }

        // Clubs: navigate to challenge or show toast; for now, navigate to Challenge
        view.findViewById<View>(R.id.clubCats)?.setOnClickListener { navigateToChallenge() }
        view.findViewById<View>(R.id.clubCity)?.setOnClickListener { navigateToChallenge() }
        view.findViewById<View>(R.id.clubRunners)?.setOnClickListener { navigateToChallenge() }
    }

    private fun navigateToChallenge() {
        (activity as? com.example.habbit.MainActivity)?.let { act ->
            val navHost = act.supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val navController = (navHost as androidx.navigation.fragment.NavHostFragment).navController
            navController.navigate(R.id.challengeDetailFragment)
        }
    }
}




