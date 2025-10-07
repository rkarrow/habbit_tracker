package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.habbit.R

abstract class BaseOnboardingFragment(private val layoutRes: Int) : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(layoutRes, container, false)
    }
}

class Onboarding1Fragment : BaseOnboardingFragment(R.layout.fragment_onboarding_1) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.continueEmail)?.setOnClickListener {
            findNavController().navigate(R.id.action_onb1_to_onb2)
        }
    }
}

class Onboarding2Fragment : BaseOnboardingFragment(R.layout.fragment_onboarding_2) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.continueEmail)?.setOnClickListener {
            findNavController().navigate(R.id.action_onb2_to_onb3)
        }
    }
}

class Onboarding3Fragment : BaseOnboardingFragment(R.layout.fragment_onboarding_3) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.continueEmail)?.setOnClickListener {
            findNavController().navigate(R.id.action_onb_to_email)
        }
    }
}



