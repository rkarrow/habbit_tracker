package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.habbit.R
import com.example.habbit.data.SessionManager

class CreateAccount1Fragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_create_account_1, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val first = view.findViewById<android.widget.EditText>(R.id.firstName)
        val last = view.findViewById<android.widget.EditText>(R.id.lastName)
        view.findViewById<View>(R.id.next1)?.setOnClickListener {
            val session = com.example.habbit.data.SessionManager(requireContext())
            session.firstName = first.text?.toString()?.trim()
            session.lastName = last.text?.toString()?.trim()
            findNavController().navigate(R.id.action_ca1_to_ca2)
        }
    }
}

class CreateAccount2Fragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_create_account_2, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager(requireContext())
        val male = view.findViewById<View>(R.id.genderMale)
        val female = view.findViewById<View>(R.id.genderFemale)
        val next = view.findViewById<View>(R.id.next2)

        fun select(g: String) {
            session.selectedGender = g
            next.isEnabled = true
        }
        male.setOnClickListener { select("male") }
        female.setOnClickListener { select("female") }

        next.setOnClickListener {
            findNavController().navigate(R.id.action_ca2_to_ca3)
        }
    }
}

class CreateAccount3Fragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_create_account_3, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val grid = view.findViewById<android.widget.GridView>(R.id.habitGrid)
        val items = listOf(
            HabitChoice("Drink water", R.drawable.ic_clock_24),
            HabitChoice("Run", R.drawable.ic_walk_24),
            HabitChoice("Read books", R.drawable.ic_book_24),
            HabitChoice("Meditate", R.drawable.ic_swim_24),
            HabitChoice("Study", R.drawable.ic_chart_24),
            HabitChoice("Journal", R.drawable.ic_trophy_24),
            HabitChoice("Plant care", R.drawable.ic_compass_24),
            HabitChoice("Sleep", R.drawable.ic_bell_24)
        )
        grid.adapter = HabitChoiceAdapter(requireContext(), items)
        val session = SessionManager(requireContext())
        grid.setOnItemClickListener { _, _, position, _ ->
            session.selectedFirstHabit = items[position].title
            view.findViewById<View>(R.id.finishBtn).isEnabled = true
        }
        val finish = view.findViewById<View>(R.id.finishBtn)
        finish.isEnabled = false
        finish.setOnClickListener {
            session.accountCreated = true
            findNavController().navigate(R.id.homeFragment)
        }
    }
}


