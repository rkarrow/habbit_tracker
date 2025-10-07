package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.Habit
import com.example.habbit.data.HabitCompletion
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CalendarViewFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    private var currentHabit: Habit? = null
    private var currentCalendar = Calendar.getInstance()
    private var habitCompletions = listOf<HabitCompletion>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_calendar_view, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val habitId = arguments?.getLong("habitId") ?: return
        
        // Get habit from ViewModel
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            currentHabit = habits.find { it.id == habitId }
            currentHabit?.let { habit ->
                setupCalendar(habit)
            }
        }
        
        setupNavigation()
    }
    
    private fun setupCalendar(habit: Habit) {
        val monthYearText = view?.findViewById<TextView>(R.id.monthYearText)
        val calendarGrid = view?.findViewById<RecyclerView>(R.id.calendarGrid)
        
        updateMonthYearText()
        
        // Setup calendar grid
        calendarGrid?.layoutManager = GridLayoutManager(requireContext(), 7)
        
        // Get completions for the habit
        viewModel.getCompletionsForHabit(habit.id).observe(viewLifecycleOwner) { completions ->
            habitCompletions = completions
            updateCalendarGrid()
        }
    }
    
    private fun setupNavigation() {
        val prevMonthBtn = view?.findViewById<ImageView>(R.id.prevMonthBtn)
        val nextMonthBtn = view?.findViewById<ImageView>(R.id.nextMonthBtn)
        
        prevMonthBtn?.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateMonthYearText()
            updateCalendarGrid()
        }
        
        nextMonthBtn?.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateMonthYearText()
            updateCalendarGrid()
        }
    }
    
    private fun updateMonthYearText() {
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        view?.findViewById<TextView>(R.id.monthYearText)?.text = monthYearFormat.format(currentCalendar.time)
    }
    
    private fun updateCalendarGrid() {
        val calendarGrid = view?.findViewById<RecyclerView>(R.id.calendarGrid)
        val calendarDays = generateCalendarDays()
        calendarGrid?.adapter = CalendarDayAdapter(calendarDays, habitCompletions)
    }
    
    private fun generateCalendarDays(): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        
        // Get first day of month and number of days
        val firstDayOfMonth = currentCalendar.clone() as Calendar
        firstDayOfMonth.set(Calendar.DAY_OF_MONTH, 1)
        
        val lastDayOfMonth = currentCalendar.clone() as Calendar
        lastDayOfMonth.set(Calendar.DAY_OF_MONTH, lastDayOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH))
        
        // Add empty cells for days before the first day of the month
        val firstDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK)
        for (i in 1 until firstDayOfWeek) {
            days.add(CalendarDay.Empty)
        }
        
        // Add days of the month
        for (day in 1..lastDayOfMonth.get(Calendar.DAY_OF_MONTH)) {
            val dayCalendar = currentCalendar.clone() as Calendar
            dayCalendar.set(Calendar.DAY_OF_MONTH, day)
            days.add(CalendarDay.Day(day, dayCalendar.timeInMillis))
        }
        
        return days
    }
}

sealed class CalendarDay {
    object Empty : CalendarDay()
    data class Day(val dayNumber: Int, val timestamp: Long) : CalendarDay()
}

class CalendarDayAdapter(
    private val days: List<CalendarDay>,
    private val completions: List<HabitCompletion>
) : RecyclerView.Adapter<CalendarDayAdapter.VH>() {
    
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dayText: TextView = itemView.findViewById(R.id.dayText)
        val statusIndicator: View = itemView.findViewById(R.id.statusIndicator)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return VH(view)
    }
    
    override fun onBindViewHolder(holder: VH, position: Int) {
        val day = days[position]
        
        when (day) {
            is CalendarDay.Empty -> {
                holder.dayText.text = ""
                holder.statusIndicator.visibility = View.GONE
            }
            is CalendarDay.Day -> {
                holder.dayText.text = day.dayNumber.toString()
                
                // Check if this day has a completion
                val isCompleted = completions.any { completion ->
                    val completionDate = Calendar.getInstance().apply {
                        timeInMillis = completion.completionDate
                    }
                    val dayDate = Calendar.getInstance().apply {
                        timeInMillis = day.timestamp
                    }
                    completionDate.get(Calendar.YEAR) == dayDate.get(Calendar.YEAR) &&
                    completionDate.get(Calendar.MONTH) == dayDate.get(Calendar.MONTH) &&
                    completionDate.get(Calendar.DAY_OF_MONTH) == dayDate.get(Calendar.DAY_OF_MONTH)
                }
                
                holder.statusIndicator.visibility = View.VISIBLE
                holder.statusIndicator.setBackgroundColor(
                    if (isCompleted) {
                        holder.itemView.context.getColor(R.color.success_green)
                    } else {
                        holder.itemView.context.getColor(R.color.gray_300)
                    }
                )
            }
        }
    }
    
    override fun getItemCount() = days.size
}
