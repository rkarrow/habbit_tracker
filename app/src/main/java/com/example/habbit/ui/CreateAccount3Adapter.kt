package com.example.habbit.ui

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.habbit.R

data class HabitChoice(val title: String, val iconRes: Int)

class HabitChoiceAdapter(private val context: Context, private val items: List<HabitChoice>) : BaseAdapter() {
    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: View.inflate(context, R.layout.item_habit_choice, null)
        val item = items[position]
        view.findViewById<ImageView>(R.id.choiceIcon).setImageResource(item.iconRes)
        view.findViewById<TextView>(R.id.choiceTitle).text = item.title
        return view
    }
}







