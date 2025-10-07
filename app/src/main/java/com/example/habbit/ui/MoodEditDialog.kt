package com.example.habbit.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.habbit.R
import com.example.habbit.data.MoodLog
import com.example.habbit.data.MoodTypes
import com.example.habbit.data.MoodCategory

class MoodEditDialog(
    private val mood: MoodLog,
    private val onMoodUpdated: (String) -> Unit
) : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val emojiGrid = view.findViewById<GridLayout>(R.id.emojiGrid)
        val currentMoodText = view.findViewById<TextView>(R.id.currentMoodText)
        
        currentMoodText.text = "Current mood: ${mood.emoji}"
        
        // Create categorized mood selection
        val categories = listOf(
            MoodCategory.HAPPY to "Happy",
            MoodCategory.EXCITED to "Excited",
            MoodCategory.CALM to "Calm", 
            MoodCategory.ENERGETIC to "Energetic",
            MoodCategory.LOVED to "Loved",
            MoodCategory.CONFIDENT to "Confident",
            MoodCategory.GRATEFUL to "Grateful",
            MoodCategory.PEACEFUL to "Peaceful",
            MoodCategory.MOTIVATED to "Motivated",
            MoodCategory.SAD to "Sad",
            MoodCategory.TIRED to "Tired",
            MoodCategory.ANXIOUS to "Anxious"
        )
        
        categories.forEach { (category, categoryName) ->
            // Add category header
            val categoryHeader = LayoutInflater.from(requireContext()).inflate(R.layout.item_mood_category_header, emojiGrid, false)
            val headerText = categoryHeader.findViewById<TextView>(R.id.categoryHeaderText)
            headerText.text = categoryName
            headerText.textSize = 14f
            emojiGrid.addView(categoryHeader)
            
            // Add moods for this category (limit to 6 per category for dialog)
            val categoryMoods = MoodTypes.getMoodsByCategory(category).take(6)
            categoryMoods.forEach { moodType ->
                val emojiView = LayoutInflater.from(requireContext()).inflate(R.layout.item_emoji_option, emojiGrid, false)
                val emojiText = emojiView.findViewById<TextView>(R.id.emojiText)
                
                emojiText.text = moodType.emoji
                
                emojiView.setOnClickListener {
                    onMoodUpdated(moodType.emoji)
                    dismiss()
                }
                
                emojiGrid.addView(emojiView)
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return dialog
    }
}
