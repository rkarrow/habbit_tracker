package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.ImageView
import android.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.Goal

class GoalAdapter(private val goals: List<Goal>) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {

    class GoalViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emoji: TextView = view.findViewById(R.id.goalEmoji)
        val title: TextView = view.findViewById(R.id.goalTitle)
        val progress: TextView = view.findViewById(R.id.goalProgress)
        val progressBar: ProgressBar = view.findViewById(R.id.goalProgressBar)
        val colorIndicator: View = view.findViewById(R.id.goalColorIndicator)
        val editButton: ImageView = view.findViewById(R.id.btnEditGoal)
        val deleteButton: ImageView = view.findViewById(R.id.btnDeleteGoal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        
        holder.emoji.text = goal.emoji
        holder.title.text = goal.title
        
        val progressPercentage = if (goal.targetValue > 0) {
            (goal.currentValue.toFloat() / goal.targetValue.toFloat() * 100).toInt()
        } else 0
        
        holder.progress.text = "${goal.currentValue} / ${goal.targetValue} ${goal.unit}"
        holder.progressBar.progress = progressPercentage
        holder.colorIndicator.setBackgroundColor(goal.color)

        // Edit button click listener - navigate to goal creation page with pre-filled data
        holder.editButton.setOnClickListener {
            val context = holder.itemView.context
            if (context is androidx.fragment.app.FragmentActivity) {
                val navController = androidx.navigation.Navigation.findNavController(holder.itemView)
                val bundle = Bundle().apply {
                    putLong("goalId", goal.id)
                    putString("goalTitle", goal.title)
                    putString("goalDescription", goal.description)
                    putInt("goalTargetValue", goal.targetValue)
                    putInt("goalCurrentValue", goal.currentValue)
                    putString("goalUnit", goal.unit)
                    putInt("goalColor", goal.color)
                    putString("goalEmoji", goal.emoji)
                    putLong("goalTargetDate", goal.targetDate)
                    putLong("goalCreatedAt", goal.createdAt)
                    putBoolean("isEditMode", true)
                }
                navController.navigate(R.id.addGoalFragment, bundle)
            }
        }

        // Delete button click listener
        holder.deleteButton.setOnClickListener {
            val context = holder.itemView.context
            AlertDialog.Builder(context)
                .setTitle("Delete Goal?")
                .setMessage("Are you sure you want to delete '${goal.title}'? This cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    if (context is androidx.fragment.app.FragmentActivity) {
                        val vm = androidx.lifecycle.ViewModelProvider(context)[HabitViewModel::class.java]
                        vm.deleteGoal(goal)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun getItemCount() = goals.size
}

