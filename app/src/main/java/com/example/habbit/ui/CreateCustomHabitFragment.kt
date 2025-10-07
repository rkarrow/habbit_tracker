package com.example.habbit.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.habbit.R
import java.text.SimpleDateFormat
import java.util.*

class CreateCustomHabitFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_create_custom_habit, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val backButton = view.findViewById<TextView>(R.id.backButton)
        val name = view.findViewById<EditText>(R.id.name)
        val save = view.findViewById<TextView>(R.id.save)
        val selectedIconPreview = view.findViewById<ImageView>(R.id.selectedIconPreview)
        val selectedColorPreview = view.findViewById<View>(R.id.selectedColorPreview)
        
        // Back button functionality
        backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        val selectedEmojiPreview = view.findViewById<TextView>(R.id.selectedEmojiPreview)
        val startDateText = view.findViewById<TextView>(R.id.startDateText)

        // Check if we're in edit mode
        val isEditMode = arguments?.getBoolean("isEditMode", false) ?: false
        val habitId = arguments?.getLong("habitId", -1L) ?: -1L
        
        if (isEditMode) {
            // Pre-fill the form with existing habit data
            arguments?.let { args ->
                name.setText(args.getString("habitName", ""))
                save.text = "Update Habit"
            }
        }

        // Initialize with current date or existing start date
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        var selectedStartDate = arguments?.getLong("habitStartDate", calendar.timeInMillis) ?: calendar.timeInMillis
        calendar.timeInMillis = selectedStartDate
        startDateText.text = dateFormat.format(calendar.time)

        // Icon selection
        val iconIds = listOf(R.id.icon_walk, R.id.icon_book, R.id.icon_swim, R.id.icon_chart, R.id.icon_trophy)
        val iconRes = listOf(R.drawable.ic_walk_24, R.drawable.ic_book_24, R.drawable.ic_swim_24, R.drawable.ic_chart_24, R.drawable.ic_trophy_24)
        var selectedIconRes = arguments?.getInt("habitIconRes") ?: iconRes.first()
        
        // Pre-select icon in edit mode
        if (isEditMode) {
            val iconIndex = iconRes.indexOf(selectedIconRes)
            if (iconIndex >= 0) {
                selectedIconPreview.setImageResource(selectedIconRes)
                view.findViewById<ImageView>(iconIds[iconIndex]).scaleX = 1.2f
                view.findViewById<ImageView>(iconIds[iconIndex]).scaleY = 1.2f
            }
        }
        
        iconIds.zip(iconRes).forEach { (viewId, res) ->
            view.findViewById<ImageView>(viewId).setOnClickListener {
                selectedIconRes = res
                selectedIconPreview.setImageResource(res)
                // simple visual feedback: scale selected icon
                iconIds.forEach { id -> view.findViewById<ImageView>(id).scaleX = 1f; view.findViewById<ImageView>(id).scaleY = 1f }
                it.scaleX = 1.2f; it.scaleY = 1.2f
            }
        }

        // Color selection
        val colorViews = listOf(R.id.color1, R.id.color2, R.id.color3, R.id.color4)
        val colors = listOf(
            resources.getColor(R.color.accent_blue, null),
            resources.getColor(R.color.blue_dark, null),
            resources.getColor(R.color.success_green, null),
            resources.getColor(R.color.danger_red, null)
        )
        var selectedColor = arguments?.getInt("habitColor") ?: colors.first()
        
        // Pre-select color in edit mode
        if (isEditMode) {
            selectedColorPreview.backgroundTintList = android.content.res.ColorStateList.valueOf(selectedColor)
        }
        
        colorViews.zip(colors).forEach { (viewId, color) ->
            view.findViewById<View>(viewId).setOnClickListener {
                selectedColor = color
                selectedColorPreview.backgroundTintList = android.content.res.ColorStateList.valueOf(color)
            }
        }

        // Emoji selection
        val emojiIds = listOf(R.id.emoji1, R.id.emoji2, R.id.emoji3, R.id.emoji4, R.id.emoji5, R.id.emoji6)
        val emojis = listOf("😊", "🏃", "📚", "💪", "🎯", "🚭")
        var selectedEmoji = arguments?.getString("habitEmoji") ?: emojis.first()
        
        // Pre-select emoji in edit mode
        if (isEditMode) {
            selectedEmojiPreview.text = selectedEmoji
            val emojiIndex = emojis.indexOf(selectedEmoji)
            if (emojiIndex >= 0) {
                view.findViewById<TextView>(emojiIds[emojiIndex]).scaleX = 1.2f
                view.findViewById<TextView>(emojiIds[emojiIndex]).scaleY = 1.2f
            }
        }
        
        emojiIds.zip(emojis).forEach { (viewId, emoji) ->
            view.findViewById<TextView>(viewId).setOnClickListener {
                selectedEmoji = emoji
                selectedEmojiPreview.text = emoji
                // Visual feedback
                emojiIds.forEach { id -> view.findViewById<TextView>(id).scaleX = 1f; view.findViewById<TextView>(id).scaleY = 1f }
                it.scaleX = 1.2f; it.scaleY = 1.2f
            }
        }

        // Date picker
        startDateText.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedStartDate = calendar.timeInMillis
                    startDateText.text = dateFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        // Goal stepper
        val btnMinus = view.findViewById<ImageView>(R.id.btnGoalMinus)
        val btnPlus = view.findViewById<ImageView>(R.id.btnGoalPlus)
        val txtGoal = view.findViewById<TextView>(R.id.txtGoalValue)
        var goal = arguments?.getInt("habitGoalPerDay") ?: 1
        fun renderGoal() { txtGoal.text = "$goal times" }
        renderGoal()
        btnMinus.setOnClickListener { if (goal > 1) { goal--; renderGoal() } }
        btnPlus.setOnClickListener { goal++; renderGoal() }
        
        save.setOnClickListener {
            val title = name.text?.toString()?.trim().orEmpty()
            if (title.isNotEmpty()) {
                if (isEditMode && habitId != -1L) {
                    // Update existing habit
                    val updatedHabit = com.example.habbit.data.Habit(
                        id = habitId,
                        name = title,
                        description = arguments?.getString("habitDescription") ?: "",
                        goalPerDay = goal,
                        color = selectedColor,
                        iconRes = selectedIconRes,
                        emoji = selectedEmoji,
                        habitType = arguments?.getString("habitType") ?: "good",
                        categoryId = null,
                        startDate = selectedStartDate,
                        isActive = true,
                        currentStreak = arguments?.getInt("habitCurrentStreak") ?: 0,
                        longestStreak = arguments?.getInt("habitLongestStreak") ?: 0,
                        totalCompletions = arguments?.getInt("habitTotalCompletions") ?: 0,
                        createdAt = arguments?.getLong("habitCreatedAt", System.currentTimeMillis()) ?: System.currentTimeMillis()
                    )
                    viewModel.updateHabit(updatedHabit)
                } else {
                    // Create new habit
                    viewModel.addHabit(
                        name = title, 
                        goalPerDay = goal, 
                        color = selectedColor,
                        emoji = selectedEmoji,
                        habitType = "good", // Default to good habit
                        iconRes = selectedIconRes
                    )
                }
                requireActivity().onBackPressedDispatcher.onBackPressed()
            } else {
                name.error = "Name is required"
            }
        }
    }
}



