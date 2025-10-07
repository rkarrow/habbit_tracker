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

class MoodAdapter(
    private var moods: List<MoodLog>,
    private val onEditMood: (MoodLog) -> Unit = {},
    private val onDeleteMood: (MoodLog) -> Unit = {}
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val moodEmoji: TextView = view.findViewById(R.id.moodEmoji)
        val moodTime: TextView = view.findViewById(R.id.moodTime)
        val editMoodBtn: TextView = view.findViewById(R.id.editMoodBtn)
        val deleteMoodBtn: TextView = view.findViewById(R.id.deleteMoodBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.moodEmoji.text = mood.emoji
        holder.moodTime.text = formatTimeAgo(mood.createdAt)
        
        holder.editMoodBtn.setOnClickListener {
            onEditMood(mood)
        }
        
        holder.deleteMoodBtn.setOnClickListener {
            onDeleteMood(mood)
        }
    }

    override fun getItemCount(): Int = moods.size

    fun updateMoods(newMoods: List<MoodLog>) {
        android.util.Log.d("MoodAdapter", "updateMoods called with ${newMoods.size} moods")
        newMoods.forEach { mood ->
            android.util.Log.d("MoodAdapter", "Mood: ${mood.emoji} at ${mood.createdAt}")
        }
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
}
