package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.GridLayout
import com.example.habbit.R
import com.example.habbit.data.MoodLog
import com.example.habbit.data.MoodTypes
import com.example.habbit.data.MoodCategory
import java.text.SimpleDateFormat
import java.util.*

class EmojiTrackingFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_emoji_tracking, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val backButton = view.findViewById<TextView>(R.id.backButton)
        val titleText = view.findViewById<TextView>(R.id.titleText)
        val quickEmojiContainer = view.findViewById<GridLayout>(R.id.quickEmojiContainer)
        val moodHistoryRecycler = view.findViewById<RecyclerView>(R.id.moodHistoryRecycler)
        
        titleText.text = "Mood Tracking"
        
        // Back button
        backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        
        // Create categorized mood sections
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
            val categoryHeader = LayoutInflater.from(requireContext()).inflate(R.layout.item_mood_category_header, quickEmojiContainer, false)
            val headerText = categoryHeader.findViewById<TextView>(R.id.categoryHeaderText)
            headerText.text = categoryName
            quickEmojiContainer.addView(categoryHeader)
            
            // Add moods for this category
            val categoryMoods = MoodTypes.getMoodsByCategory(category).take(8) // Limit to 8 per category
            categoryMoods.forEach { moodType ->
                val emojiView = LayoutInflater.from(requireContext()).inflate(R.layout.item_quick_emoji, quickEmojiContainer, false)
                val emojiText = emojiView.findViewById<TextView>(R.id.emojiText)
                val emojiLabel = emojiView.findViewById<TextView>(R.id.emojiLabel)
                
                emojiText.text = moodType.emoji
                emojiLabel.text = moodType.name
                
                emojiView.setOnClickListener {
                    viewModel.addMood(moodType.emoji)
                    // Visual feedback
                    emojiView.alpha = 0.7f
                    emojiView.postDelayed({ emojiView.alpha = 1.0f }, 200)
                }
                
                quickEmojiContainer.addView(emojiView)
            }
        }
        
        // Setup mood history recycler
        moodHistoryRecycler.layoutManager = LinearLayoutManager(requireContext())
        val moodHistoryAdapter = MoodHistoryAdapter(
            moods = emptyList(),
            onEditMood = { mood ->
                val dialog = MoodEditDialog(mood) { newEmoji ->
                    viewModel.updateMood(mood.id, newEmoji)
                }
                dialog.show(parentFragmentManager, "edit_mood")
            },
            onDeleteMood = { mood ->
                viewModel.deleteMood(mood.id)
            }
        )
        moodHistoryRecycler.adapter = moodHistoryAdapter
        
        // Observe mood data
        viewModel.allMoods.observe(viewLifecycleOwner) { moods ->
            moodHistoryAdapter.updateMoods(moods)
        }
    }
}
