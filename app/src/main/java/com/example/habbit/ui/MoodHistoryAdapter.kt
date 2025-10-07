package com.example.habbit.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.data.MoodLog
import java.text.SimpleDateFormat
import java.util.*

class MoodHistoryAdapter(
    private var moods: List<MoodLog>,
    private val onEditMood: (MoodLog) -> Unit,
    private val onDeleteMood: (MoodLog) -> Unit
) : RecyclerView.Adapter<MoodHistoryAdapter.MoodHistoryViewHolder>() {

    class MoodHistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val moodEmoji: TextView = view.findViewById(R.id.moodEmoji)
        val moodTime: TextView = view.findViewById(R.id.moodTime)
        val moodDate: TextView = view.findViewById(R.id.moodDate)
        val editMoodBtn: TextView = view.findViewById(R.id.editMoodBtn)
        val deleteMoodBtn: TextView = view.findViewById(R.id.deleteMoodBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodHistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood_history, parent, false)
        return MoodHistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodHistoryViewHolder, position: Int) {
        val mood = moods[position]
        holder.moodEmoji.text = mood.emoji
        holder.moodTime.text = formatTimeAgo(mood.createdAt)
        holder.moodDate.text = formatFullDate(mood.createdAt)
        
        holder.editMoodBtn.setOnClickListener {
            onEditMood(mood)
        }
        
        holder.deleteMoodBtn.setOnClickListener {
            onDeleteMood(mood)
        }
    }

    override fun getItemCount(): Int = moods.size

    fun updateMoods(newMoods: List<MoodLog>) {
        moods = newMoods
        notifyDataSetChanged()
    }

    private fun formatTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < 60 * 1000 -> "Just now"
            diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m ago"
            diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h ago"
            else -> {
                val date = Date(timestamp)
                val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
                formatter.format(date)
            }
        }
    }

    private fun formatFullDate(timestamp: Long): String {
        val date = Date(timestamp)
        val formatter = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
        return formatter.format(date)
    }
}


