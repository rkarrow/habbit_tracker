package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.Habit
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HabitDetailsFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    private var currentHabit: Habit? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_habit_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val habitId = arguments?.getLong("habitId") ?: return
        
        // Get habit from ViewModel
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            currentHabit = habits.find { it.id == habitId }
            currentHabit?.let { habit ->
                setupHabitDetails(habit)
            }
        }
        
        setupButtons()
    }
    
    private fun setupHabitDetails(habit: Habit) {
        view?.findViewById<TextView>(R.id.habitTitle)?.text = habit.name
        view?.findViewById<TextView>(R.id.habitDescription)?.text = habit.description.ifEmpty { "No description" }
        view?.findViewById<TextView>(R.id.habitEmoji)?.text = habit.emoji
        view?.findViewById<TextView>(R.id.currentStreak)?.text = habit.currentStreak.toString()
        view?.findViewById<TextView>(R.id.longestStreak)?.text = habit.longestStreak.toString()
        view?.findViewById<TextView>(R.id.totalCompletions)?.text = habit.totalCompletions.toString()
        
        // Set icon and color
        if (habit.iconRes != 0) {
            view?.findViewById<ImageView>(R.id.habitIcon)?.setImageResource(habit.iconRes)
            view?.findViewById<ImageView>(R.id.habitIcon)?.setColorFilter(habit.color)
        }
        view?.findViewById<View>(R.id.colorIndicator)?.setBackgroundColor(habit.color)
        
        // Calculate completion rate
        val daysSinceStart = ((System.currentTimeMillis() - habit.startDate) / (24 * 60 * 60 * 1000)).toInt() + 1
        val completionRate = if (daysSinceStart > 0) {
            ((habit.totalCompletions.toFloat() / daysSinceStart) * 100).toInt()
        } else 0
        view?.findViewById<TextView>(R.id.completionRate)?.text = "$completionRate%"
        
        // Setup recent activity
        setupRecentActivity(habit.id)
        
        // Check if habit is completed today
        checkTodayCompletion(habit.id)
    }
    
    private fun setupRecentActivity(habitId: Long) {
        val recyclerView = view?.findViewById<RecyclerView>(R.id.recentActivityRecycler)
        recyclerView?.layoutManager = LinearLayoutManager(requireContext())
        
        viewModel.getCompletionsForHabit(habitId).observe(viewLifecycleOwner) { completions ->
            val recentCompletions = completions.take(10) // Show last 10 completions
            recyclerView?.adapter = HabitCompletionAdapter(recentCompletions)
        }
    }
    
    private fun checkTodayCompletion(habitId: Long) {
        lifecycleScope.launch {
            val isCompleted = viewModel.isHabitCompleted(habitId, System.currentTimeMillis())
            val completeBtn = view?.findViewById<Button>(R.id.completeTodayBtn)
            completeBtn?.text = if (isCompleted) "Completed Today ✓" else "Complete Today"
            completeBtn?.isEnabled = !isCompleted
        }
    }
    
    private fun setupButtons() {
        view?.findViewById<Button>(R.id.completeTodayBtn)?.setOnClickListener {
            currentHabit?.let { habit ->
                lifecycleScope.launch {
                    val isCompleted = viewModel.isHabitCompleted(habit.id, System.currentTimeMillis())
                    if (isCompleted) {
                        viewModel.uncompleteHabit(habit.id, System.currentTimeMillis())
                    } else {
                        viewModel.completeHabit(habit.id)
                    }
                    checkTodayCompletion(habit.id)
                }
            }
        }
        
        view?.findViewById<Button>(R.id.setReminderBtn)?.setOnClickListener {
            currentHabit?.let { habit ->
                val bundle = Bundle().apply {
                    putLong("habitId", habit.id)
                }
                findNavController().navigate(R.id.habitReminderFragment, bundle)
            }
        }
        
        view?.findViewById<Button>(R.id.calendarViewBtn)?.setOnClickListener {
            currentHabit?.let { habit ->
                val bundle = Bundle().apply {
                    putLong("habitId", habit.id)
                }
                findNavController().navigate(R.id.calendarViewFragment, bundle)
            }
        }
    }
}

class HabitCompletionAdapter(private val completions: List<com.example.habbit.data.HabitCompletion>) : 
    RecyclerView.Adapter<HabitCompletionAdapter.VH>() {
    
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateText: TextView = itemView.findViewById(R.id.completionDate)
        val moodText: TextView = itemView.findViewById(R.id.completionMood)
        val notesText: TextView = itemView.findViewById(R.id.completionNotes)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit_completion, parent, false)
        return VH(view)
    }
    
    override fun onBindViewHolder(holder: VH, position: Int) {
        val completion = completions[position]
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        
        holder.dateText.text = dateFormat.format(Date(completion.completionDate))
        holder.moodText.text = completion.mood.ifEmpty { "😊" }
        holder.notesText.text = completion.notes.ifEmpty { "No notes" }
    }
    
    override fun getItemCount() = completions.size
}

