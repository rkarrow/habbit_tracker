package com.example.habbit.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.habbit.R
import com.example.habbit.data.SessionManager
import androidx.navigation.fragment.findNavController

class SplashFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_splash, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Handler(Looper.getMainLooper()).postDelayed({
            val session = SessionManager(requireContext())
            if (session.isLoggedIn && session.accountCreated) {
                // User is already logged in, go to home
                findNavController().navigate(R.id.homeFragment)
            } else {
                // User needs to go through onboarding/login
                findNavController().navigate(R.id.action_splash_to_onboarding1)
            }
        }, 1200)
    }
}



