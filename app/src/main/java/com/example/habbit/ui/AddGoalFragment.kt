package com.example.habbit.ui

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

class AddGoalFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_add_goal, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val backButton = view.findViewById<TextView>(R.id.backButton)
        val titleInput = view.findViewById<EditText>(R.id.goalTitle)
        val descriptionInput = view.findViewById<EditText>(R.id.goalDescription)
        val unitInput = view.findViewById<EditText>(R.id.goalUnit)
        val saveButton = view.findViewById<TextView>(R.id.saveGoal)
        
        // Back button functionality
        backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        
        // Check if we're in edit mode
        val isEditMode = arguments?.getBoolean("isEditMode", false) ?: false
        val goalId = arguments?.getLong("goalId", -1L) ?: -1L
        
        if (isEditMode) {
            // Pre-fill the form with existing goal data
            arguments?.let { args ->
                titleInput.setText(args.getString("goalTitle", ""))
                descriptionInput.setText(args.getString("goalDescription", ""))
                unitInput.setText(args.getString("goalUnit", ""))
                saveButton.text = "Update Goal"
            }
        }
        
        // Target stepper
        val btnMinus = view.findViewById<ImageView>(R.id.btnTargetMinus)
        val btnPlus = view.findViewById<ImageView>(R.id.btnTargetPlus)
        val txtTarget = view.findViewById<TextView>(R.id.txtTargetValue)
        var targetValue = arguments?.getInt("goalTargetValue", 10) ?: 10
        fun renderTarget() { txtTarget.text = targetValue.toString() }
        renderTarget()
        btnMinus.setOnClickListener { if (targetValue > 1) { targetValue--; renderTarget() } }
        btnPlus.setOnClickListener { targetValue++; renderTarget() }
        
        // Emoji selection
        val emojiIds = listOf(R.id.goalEmoji1, R.id.goalEmoji2, R.id.goalEmoji3, R.id.goalEmoji4, R.id.goalEmoji5, R.id.goalEmoji6)
        val emojis = listOf("🎯", "📚", "💪", "🏆", "⭐", "🚀")
        var selectedEmoji = arguments?.getString("goalEmoji") ?: emojis.first()
        
        // Pre-select emoji in edit mode
        if (isEditMode) {
            val emojiIndex = emojis.indexOf(selectedEmoji)
            if (emojiIndex >= 0) {
                view.findViewById<TextView>(emojiIds[emojiIndex]).scaleX = 1.2f
                view.findViewById<TextView>(emojiIds[emojiIndex]).scaleY = 1.2f
            }
        }
        
        emojiIds.zip(emojis).forEach { (viewId, emoji) ->
            view.findViewById<TextView>(viewId).setOnClickListener {
                selectedEmoji = emoji
                // Visual feedback
                emojiIds.forEach { id -> view.findViewById<TextView>(id).scaleX = 1f; view.findViewById<TextView>(id).scaleY = 1f }
                it.scaleX = 1.2f; it.scaleY = 1.2f
            }
        }
        
        // Color selection
        val colorViews = listOf(R.id.goalColor1, R.id.goalColor2, R.id.goalColor3, R.id.goalColor4)
        val colors = listOf(
            resources.getColor(R.color.accent_blue, null),
            resources.getColor(R.color.blue_dark, null),
            resources.getColor(R.color.success_green, null),
            resources.getColor(R.color.danger_red, null)
        )
        var selectedColor = arguments?.getInt("goalColor") ?: colors.first()
        
        // Pre-select color in edit mode
        if (isEditMode) {
            val colorIndex = colors.indexOf(selectedColor)
            if (colorIndex >= 0) {
                // Visual indication of selected color
                view.findViewById<View>(colorViews[colorIndex]).scaleX = 1.1f
                view.findViewById<View>(colorViews[colorIndex]).scaleY = 1.1f
            }
        }
        
        colorViews.zip(colors).forEach { (viewId, color) ->
            view.findViewById<View>(viewId).setOnClickListener {
                selectedColor = color
                // Visual feedback
                colorViews.forEach { id -> view.findViewById<View>(id).scaleX = 1f; view.findViewById<View>(id).scaleY = 1f }
                it.scaleX = 1.1f; it.scaleY = 1.1f
            }
        }
        
        saveButton.setOnClickListener {
            val title = titleInput.text?.toString()?.trim().orEmpty()
            val description = descriptionInput.text?.toString()?.trim().orEmpty()
            val unit = unitInput.text?.toString()?.trim().orEmpty()
            
            if (title.isNotEmpty()) {
                if (isEditMode && goalId != -1L) {
                    // Update existing goal
                    val updatedGoal = com.example.habbit.data.Goal(
                        id = goalId,
                        title = title,
                        description = description,
                        targetValue = targetValue,
                        currentValue = arguments?.getInt("goalCurrentValue", 0) ?: 0,
                        unit = unit.ifEmpty { "times" },
                        targetDate = arguments?.getLong("goalTargetDate", 0L) ?: 0L,
                        color = selectedColor,
                        emoji = selectedEmoji,
                        createdAt = arguments?.getLong("goalCreatedAt", System.currentTimeMillis()) ?: System.currentTimeMillis()
                    )
                    viewModel.updateGoal(updatedGoal)
                } else {
                    // Create new goal
                    viewModel.addGoal(
                        title = title,
                        description = description,
                        targetValue = targetValue,
                        unit = unit.ifEmpty { "times" },
                        color = selectedColor,
                        emoji = selectedEmoji
                    )
                }
                requireActivity().onBackPressedDispatcher.onBackPressed()
            } else {
                titleInput.error = "Title is required"
            }
        }
    }
}


