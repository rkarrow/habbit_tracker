package com.example.habbit.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.habbit.R

class AddHabitFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_add_habit, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val backButton = view.findViewById<TextView>(R.id.backButton)
        val nameField: EditText = view.findViewById(R.id.inputName)
        val goalField: EditText = view.findViewById(R.id.inputGoal)
        val addButton: Button = view.findViewById(R.id.addButton)
        
        // Back button functionality
        backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        var name = ""
        var goal = 1
        nameField.doAfterTextChanged { name = it?.toString().orEmpty() }
        goalField.doAfterTextChanged { text ->
            goal = text?.toString()?.toIntOrNull() ?: 1
        }

        addButton.setOnClickListener {
            if (name.isNotBlank()) {
                viewModel.addHabit(name, goal, Color.parseColor("#FF9800"))
                requireActivity().onBackPressedDispatcher.onBackPressed()
            } else {
                nameField.error = getString(R.string.error_name_required)
            }
        }
    }
}






