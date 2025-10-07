package com.example.habbit.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.habbit.R
import com.example.habbit.data.Habit
import java.text.SimpleDateFormat
import java.util.*

class HabitReminderFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    private var currentHabit: Habit? = null
    private var selectedHour = 9
    private var selectedMinute = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_habit_reminder, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val habitId = arguments?.getLong("habitId") ?: return
        
        // Get habit from ViewModel
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            currentHabit = habits.find { it.id == habitId }
            currentHabit?.let { habit ->
                setupHabitInfo(habit)
            }
        }
        
        setupTimePicker()
        setupSaveButton()
    }
    
    private fun setupHabitInfo(habit: Habit) {
        view?.findViewById<TextView>(R.id.habitName)?.text = habit.name
        view?.findViewById<TextView>(R.id.habitEmoji)?.text = habit.emoji
        
        if (habit.iconRes != 0) {
            view?.findViewById<ImageView>(R.id.habitIcon)?.setImageResource(habit.iconRes)
            view?.findViewById<ImageView>(R.id.habitIcon)?.setColorFilter(habit.color)
        }
    }
    
    private fun setupTimePicker() {
        val timeText = view?.findViewById<TextView>(R.id.timeText)
        val selectTimeBtn = view?.findViewById<TextView>(R.id.selectTimeBtn)
        
        updateTimeText()
        
        selectTimeBtn?.setOnClickListener {
            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    selectedHour = hour
                    selectedMinute = minute
                    updateTimeText()
                },
                selectedHour,
                selectedMinute,
                false
            )
            timePickerDialog.show()
        }
    }
    
    private fun updateTimeText() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
        calendar.set(Calendar.MINUTE, selectedMinute)
        
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        view?.findViewById<TextView>(R.id.timeText)?.text = timeFormat.format(calendar.time)
    }
    
    private fun setupSaveButton() {
        view?.findViewById<Button>(R.id.saveReminderBtn)?.setOnClickListener {
            currentHabit?.let { habit ->
                val message = view?.findViewById<EditText>(R.id.messageInput)?.text.toString()
                val repeatDays = getSelectedDays()
                
                viewModel.addReminder(
                    habitId = habit.id,
                    hour = selectedHour,
                    minute = selectedMinute,
                    message = message,
                    repeatDays = repeatDays
                )
                
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }
    
    private fun getSelectedDays(): String {
        val days = mutableListOf<String>()
        
        if (view?.findViewById<CheckBox>(R.id.mondayCheck)?.isChecked == true) days.add("1")
        if (view?.findViewById<CheckBox>(R.id.tuesdayCheck)?.isChecked == true) days.add("2")
        if (view?.findViewById<CheckBox>(R.id.wednesdayCheck)?.isChecked == true) days.add("3")
        if (view?.findViewById<CheckBox>(R.id.thursdayCheck)?.isChecked == true) days.add("4")
        if (view?.findViewById<CheckBox>(R.id.fridayCheck)?.isChecked == true) days.add("5")
        if (view?.findViewById<CheckBox>(R.id.saturdayCheck)?.isChecked == true) days.add("6")
        if (view?.findViewById<CheckBox>(R.id.sundayCheck)?.isChecked == true) days.add("7")
        
        return if (days.isEmpty()) "1,2,3,4,5,6,7" else days.joinToString(",")
    }
}
