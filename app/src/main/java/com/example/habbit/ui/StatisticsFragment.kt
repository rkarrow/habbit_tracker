package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.Habit
import com.example.habbit.data.Achievement
import kotlinx.coroutines.launch

class StatisticsFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_statistics, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupStatistics()
        setupTopHabits()
        setupAchievements()
    }
    
    private fun setupStatistics() {
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            val totalHabits = habits.size
            val totalCompletions = habits.sumOf { it.totalCompletions }
            val avgStreak = if (habits.isNotEmpty()) {
                habits.map { it.currentStreak }.average()
            } else 0.0
            
            // Calculate success rate
            val totalDays = habits.sumOf { habit ->
                ((System.currentTimeMillis() - habit.startDate) / (24 * 60 * 60 * 1000)).toInt() + 1
            }
            val successRate = if (totalDays > 0) {
                ((totalCompletions.toFloat() / totalDays) * 100).toInt()
            } else 0
            
            view?.findViewById<TextView>(R.id.totalHabits)?.text = totalHabits.toString()
            view?.findViewById<TextView>(R.id.totalCompletions)?.text = totalCompletions.toString()
            view?.findViewById<TextView>(R.id.avgStreak)?.text = String.format("%.1f", avgStreak)
            view?.findViewById<TextView>(R.id.successRate)?.text = "$successRate%"
        }
    }
    
    private fun setupTopHabits() {
        val recyclerView = view?.findViewById<RecyclerView>(R.id.topHabitsRecycler)
        recyclerView?.layoutManager = LinearLayoutManager(requireContext())
        
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            val topHabits = habits.sortedByDescending { it.currentStreak }.take(5)
            recyclerView?.adapter = TopHabitsAdapter(topHabits)
        }
    }
    
    private fun setupAchievements() {
        val recyclerView = view?.findViewById<RecyclerView>(R.id.achievementsRecycler)
        recyclerView?.layoutManager = LinearLayoutManager(requireContext())
        
        viewModel.achievements.observe(viewLifecycleOwner) { achievements ->
            val unlockedAchievements = achievements.filter { it.isUnlocked }
                .sortedByDescending { it.unlockedAt }
                .take(5)
            recyclerView?.adapter = AchievementsAdapter(unlockedAchievements)
        }
    }
}

class TopHabitsAdapter(private val habits: List<Habit>) : RecyclerView.Adapter<TopHabitsAdapter.VH>() {
    
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emoji: TextView = itemView.findViewById(R.id.habitEmoji)
        val name: TextView = itemView.findViewById(R.id.habitName)
        val streak: TextView = itemView.findViewById(R.id.habitStreak)
        val colorDot: View = itemView.findViewById(R.id.colorDot)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_habit, parent, false)
        return VH(view)
    }
    
    override fun onBindViewHolder(holder: VH, position: Int) {
        val habit = habits[position]
        holder.emoji.text = habit.emoji
        holder.name.text = habit.name
        holder.streak.text = "🔥 ${habit.currentStreak}"
        holder.colorDot.setBackgroundColor(habit.color)
    }
    
    override fun getItemCount() = habits.size
}

class AchievementsAdapter(private val achievements: List<Achievement>) : RecyclerView.Adapter<AchievementsAdapter.VH>() {
    
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emoji: TextView = itemView.findViewById(R.id.achievementEmoji)
        val title: TextView = itemView.findViewById(R.id.achievementTitle)
        val description: TextView = itemView.findViewById(R.id.achievementDescription)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return VH(view)
    }
    
    override fun onBindViewHolder(holder: VH, position: Int) {
        val achievement = achievements[position]
        holder.emoji.text = achievement.emoji
        holder.title.text = achievement.title
        holder.description.text = achievement.description
    }
    
    override fun getItemCount() = achievements.size
}

