package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.habbit.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddActionSheet(
    private val onNewGoodHabit: () -> Unit, 
    private val onQuitBadHabit: () -> Unit,
    private val onAddGoal: () -> Unit,
    private val onEmoji: (String) -> Unit
) : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.sheet_add_actions, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.cardNewGoodHabit).setOnClickListener { onNewGoodHabit(); dismiss() }
        view.findViewById<View>(R.id.cardQuitBadHabit).setOnClickListener { onQuitBadHabit(); dismiss() }
        view.findViewById<View>(R.id.cardAddGoal).setOnClickListener { onAddGoal(); dismiss() }
        val emojis = listOf("\uD83D\ude20","\uD83D\ude10","\uD83D\ude42","\uD83D\ude0A","\uD83D\ude0D")
        val ids = listOf(R.id.emoji1, R.id.emoji2, R.id.emoji3, R.id.emoji4, R.id.emoji5)
        ids.zip(emojis).forEach { (id, e) ->
            view.findViewById<TextView>(id).apply {
                text = e
                setOnClickListener { onEmoji(e); dismiss() }
            }
        }
    }
}




