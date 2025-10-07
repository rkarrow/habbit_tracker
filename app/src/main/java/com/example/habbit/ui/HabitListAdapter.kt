package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import android.widget.CheckBox
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.Habit
import android.app.AlertDialog
import android.widget.EditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HabitListAdapter : ListAdapter<Habit, HabitListAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.habitTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.habitSubtitle)
        private val emoji: TextView = itemView.findViewById(R.id.habitEmoji)
        private val icon: ImageView = itemView.findViewById(R.id.habitIcon)
        private val streakText: TextView = itemView.findViewById(R.id.streakText)
        private val completionCheckbox: CheckBox = itemView.findViewById(R.id.completionCheckbox)
        
        fun bind(item: Habit) {
            title.text = item.name
            subtitle.text = "Goal: ${item.goalPerDay}/day"
            itemView.findViewById<View>(R.id.colorDot).setBackgroundColor(item.color)
            
            // Display streak
            streakText.text = "🔥 ${item.currentStreak}"
            
            // Display emoji if available
            if (item.emoji.isNotEmpty()) {
                emoji.text = item.emoji
                emoji.visibility = View.VISIBLE
            } else {
                emoji.visibility = View.GONE
            }
            
            // Display icon if available
            if (item.iconRes != 0) {
                icon.setImageResource(item.iconRes)
                icon.setColorFilter(item.color)
                icon.visibility = View.VISIBLE
            } else {
                icon.visibility = View.GONE
            }
            
            // Check completion status for today
            CoroutineScope(Dispatchers.Main).launch {
                val isCompleted = checkCompletionStatus(item.id)
                completionCheckbox.isChecked = isCompleted
            }
            
            // Handle completion checkbox
            completionCheckbox.setOnCheckedChangeListener { _, isChecked ->
                CoroutineScope(Dispatchers.Main).launch {
                    val viewModel = getViewModel()
                    if (isChecked) {
                        viewModel.completeHabit(item.id)
                    } else {
                        viewModel.uncompleteHabit(item.id, System.currentTimeMillis())
                    }
                }
            }
            
            // Handle item click to navigate to details
            itemView.setOnClickListener {
                val context = itemView.context
                if (context is androidx.fragment.app.FragmentActivity) {
                    val navController = androidx.navigation.Navigation.findNavController(itemView)
                    val bundle = Bundle().apply {
                        putLong("habitId", item.id)
                    }
                    navController.navigate(R.id.habitDetailsFragment, bundle)
                }
            }
            // Edit - navigate to custom habit creation page with pre-filled data
            itemView.findViewById<View>(R.id.btnEdit)?.setOnClickListener {
                val context = itemView.context
                if (context is androidx.fragment.app.FragmentActivity) {
                    val navController = androidx.navigation.Navigation.findNavController(itemView)
                    val bundle = Bundle().apply {
                        putLong("habitId", item.id)
                        putString("habitName", item.name)
                        putInt("habitGoalPerDay", item.goalPerDay)
                        putInt("habitColor", item.color)
                        putString("habitEmoji", item.emoji)
                        putString("habitType", item.habitType)
                        putInt("habitIconRes", item.iconRes)
                        putString("habitDescription", item.description)
                        putLong("habitStartDate", item.startDate)
                        putInt("habitCurrentStreak", item.currentStreak)
                        putInt("habitLongestStreak", item.longestStreak)
                        putInt("habitTotalCompletions", item.totalCompletions)
                        putLong("habitCreatedAt", item.createdAt)
                        putBoolean("isEditMode", true)
                    }
                    navController.navigate(R.id.createCustomHabitFragment, bundle)
                }
            }
            // Delete
            itemView.findViewById<View>(R.id.btnDelete)?.setOnClickListener {
                val context = itemView.context
                AlertDialog.Builder(context)
                    .setTitle("Delete habit?")
                    .setMessage("This cannot be undone.")
                    .setPositiveButton("Delete") { _, _ ->
                        if (context is androidx.fragment.app.FragmentActivity) {
                            val vm = androidx.lifecycle.ViewModelProvider(context)[HabitViewModel::class.java]
                            vm.deleteHabit(item)
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
        
        private suspend fun checkCompletionStatus(habitId: Long): Boolean {
            return withContext(Dispatchers.IO) {
                val viewModel = getViewModel()
                viewModel.isHabitCompleted(habitId, System.currentTimeMillis())
            }
        }
        
        private fun getViewModel(): HabitViewModel {
            val context = itemView.context
            return if (context is androidx.fragment.app.FragmentActivity) {
                androidx.lifecycle.ViewModelProvider(context)[HabitViewModel::class.java]
            } else {
                throw IllegalStateException("Context is not a FragmentActivity")
            }
        }
    }

    private class Diff : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean = oldItem == newItem
    }
}






