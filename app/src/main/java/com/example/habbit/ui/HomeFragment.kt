package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.habbit.data.SessionManager

class HomeFragment : Fragment() {
    private val viewModel: HabitViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.habitsRecycler)
        val goalsRecycler = view.findViewById<RecyclerView>(R.id.goalsRecycler)
        val calendar = view.findViewById<RecyclerView>(R.id.calendarRecycler)
        val quick = view.findViewById<RecyclerView>(R.id.quickActionsRecycler)
        val recentMoodsRecycler = view.findViewById<RecyclerView>(R.id.recentMoodsRecycler)
        val chipClubs = view.findViewById<TextView>(R.id.chipClubs)
        val fab = view.findViewById<FloatingActionButton>(R.id.addHabitFab)
        val iconCalendar = view.findViewById<View>(R.id.iconCalendar)
        val iconBell = view.findViewById<View>(R.id.iconBell)
        val createCustomHabitBtn = view.findViewById<TextView>(R.id.createCustomHabitBtn)
        val addGoalBtn = view.findViewById<TextView>(R.id.addGoalBtn)
        val moodEmoji1 = view.findViewById<TextView>(R.id.moodEmoji1)
        val moodEmoji2 = view.findViewById<TextView>(R.id.moodEmoji2)
        val moodEmoji3 = view.findViewById<TextView>(R.id.moodEmoji3)
        val moodEmoji4 = view.findViewById<TextView>(R.id.moodEmoji4)
        val viewAllMoodsBtn = view.findViewById<TextView>(R.id.viewAllMoodsBtn)
        val viewMoodAnalyticsBtn = view.findViewById<TextView>(R.id.viewMoodAnalyticsBtn)
        
        // Debug: Check if mood emoji views are found
        android.util.Log.d("HomeFragment", "moodEmoji1 found: ${moodEmoji1 != null}")
        android.util.Log.d("HomeFragment", "moodEmoji2 found: ${moodEmoji2 != null}")
        android.util.Log.d("HomeFragment", "moodEmoji3 found: ${moodEmoji3 != null}")
        android.util.Log.d("HomeFragment", "moodEmoji4 found: ${moodEmoji4 != null}")
        android.util.Log.d("HomeFragment", "viewAllMoodsBtn found: ${viewAllMoodsBtn != null}")
        val adapter = HabitListAdapter()
        var goalsAdapter = GoalAdapter(emptyList())
        val moodAdapter = MoodAdapter(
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
        
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        
        goalsRecycler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        goalsRecycler.adapter = goalsAdapter

        recentMoodsRecycler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recentMoodsRecycler.adapter = moodAdapter

        calendar.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        calendar.adapter = CalendarAdapter { selectedDate ->
            // could forward to viewmodel if needed; for now, no-op except visual select
        }

        quick.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        quick.adapter = QuickActionsAdapter { label ->
            val emoji = label.substringBefore(" ")
            val name = label.substringAfter(" ")
            val color = when (name) {
                "Water" -> android.graphics.Color.parseColor("#4C6FFF")
                "Walk" -> android.graphics.Color.parseColor("#4C6FFF")
                "Meditate" -> android.graphics.Color.parseColor("#4C6FFF")
                "Read" -> android.graphics.Color.parseColor("#4C6FFF")
                else -> android.graphics.Color.parseColor("#4C6FFF")
            }
            val iconRes = when (name) {
                "Water" -> R.drawable.ic_clock_24
                "Walk" -> R.drawable.ic_walk_24
                "Meditate" -> R.drawable.ic_swim_24
                "Read" -> R.drawable.ic_book_24
                else -> R.drawable.ic_clock_24
            }
            viewModel.addHabit(name, 1, color, emoji, "good", iconRes)
        }

        chipClubs.setOnClickListener {
            findNavController().navigate(R.id.exploreFragment)
        }

        iconCalendar.setOnClickListener {
            // Scroll calendar to today (position 3 from generator) as a simple action
            calendar.scrollToPosition(3)
        }
        iconBell.setOnClickListener { findNavController().navigate(R.id.notificationsFragment) }

        // Greeting with saved name
        view.findViewById<TextView>(R.id.greeting)?.let { greetingView ->
            val name = SessionManager(requireContext()).firstName ?: ""
            if (name.isNotBlank()) {
                greetingView.text = "Hi, $name 👋"
            }
        }

        viewModel.habits.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }
        
        viewModel.goals.observe(viewLifecycleOwner) { goals ->
            goalsAdapter = GoalAdapter(goals)
            goalsRecycler.adapter = goalsAdapter
        }

        viewModel.recentMoods.observe(viewLifecycleOwner) { moods ->
            android.util.Log.d("HomeFragment", "Recent moods updated: ${moods.size} moods")
            moods.forEach { mood ->
                android.util.Log.d("HomeFragment", "Mood: ${mood.emoji} at ${mood.createdAt}")
            }
            moodAdapter.updateMoods(moods)
        }

        fab.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add)
        }

        createCustomHabitBtn.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_create_custom_habit)
        }

        addGoalBtn.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add_goal)
        }

        // Mood emoji click listeners with more diverse options
        moodEmoji1?.setOnClickListener {
            android.util.Log.d("HomeFragment", "Mood emoji 1 clicked: 😊")
            viewModel.addMood("😊")
            updateMoodEmojiSelection(moodEmoji1, listOf(moodEmoji1, moodEmoji2, moodEmoji3, moodEmoji4))
        }

        moodEmoji2?.setOnClickListener {
            android.util.Log.d("HomeFragment", "Mood emoji 2 clicked: 🤩")
            viewModel.addMood("🤩")
            updateMoodEmojiSelection(moodEmoji2, listOf(moodEmoji1, moodEmoji2, moodEmoji3, moodEmoji4))
        }

        moodEmoji3?.setOnClickListener {
            android.util.Log.d("HomeFragment", "Mood emoji 3 clicked: 😌")
            viewModel.addMood("😌")
            updateMoodEmojiSelection(moodEmoji3, listOf(moodEmoji1, moodEmoji2, moodEmoji3, moodEmoji4))
        }

        moodEmoji4?.setOnClickListener {
            android.util.Log.d("HomeFragment", "Mood emoji 4 clicked: 💪")
            viewModel.addMood("💪")
            updateMoodEmojiSelection(moodEmoji4, listOf(moodEmoji1, moodEmoji2, moodEmoji3, moodEmoji4))
        }

        viewAllMoodsBtn?.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_emoji_tracking)
        }

        viewMoodAnalyticsBtn?.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_mood_analytics)
        }

        // Make FAB draggable
        fab.setOnTouchListener(object : View.OnTouchListener {
            var dX = 0f
            var dY = 0f
            override fun onTouch(v: View, event: android.view.MotionEvent): Boolean {
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        dX = v.x - event.rawX
                        dY = v.y - event.rawY
                        return true
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val parent = v.parent as View
                        var newX = event.rawX + dX
                        var newY = event.rawY + dY
                        // clamp within parent bounds
                        newX = newX.coerceIn(0f, parent.width - v.width.toFloat())
                        newY = newY.coerceIn(0f, parent.height - v.height.toFloat())
                        v.x = newX
                        v.y = newY
                        return true
                    }
                }
                return false
            }
        })

        // Listen for mood emoji from AddActionSheet via SavedStateHandle
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<String>("add_mood")?.observe(viewLifecycleOwner) { emoji ->
            if (!emoji.isNullOrEmpty()) {
                viewModel.addMood(emoji)
            }
        }
    }

    private fun updateMoodEmojiSelection(selectedEmoji: TextView, allEmojis: List<TextView>) {
        // Reset all emojis to unselected state
        allEmojis.forEach { emoji ->
            emoji.background = androidx.core.content.ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_unselected)
            emoji.scaleX = 1f
            emoji.scaleY = 1f
        }
        
        // Set selected emoji to selected state
        selectedEmoji.background = androidx.core.content.ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_selected)
        selectedEmoji.scaleX = 1.1f
        selectedEmoji.scaleY = 1.1f
        
        // Reset after a short delay for visual feedback
        view?.postDelayed({
            selectedEmoji.scaleX = 1f
            selectedEmoji.scaleY = 1f
        }, 200)
    }
}



