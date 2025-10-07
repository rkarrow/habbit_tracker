package com.example.habbit.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarAdapter(private val onSelect: (Date) -> Unit = {}) : RecyclerView.Adapter<CalendarAdapter.VH>() {
    private val days: List<Date> = generateTwoWeeks()
    private var selectedPosition: Int = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = days.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(days[position], position == selectedPosition)
        holder.itemView.setOnClickListener {
            val previous = selectedPosition
            selectedPosition = position
            if (previous != -1) notifyItemChanged(previous)
            notifyItemChanged(position)
            onSelect(days[position])
        }
    }

    class VH(item: View) : RecyclerView.ViewHolder(item) {
        private val dayText: TextView = item.findViewById(R.id.dayText)
        private val statusIndicator: View = item.findViewById(R.id.statusIndicator)
        fun bind(date: Date, selected: Boolean) {
            val dayFormat = SimpleDateFormat("d", Locale.getDefault())
            dayText.text = dayFormat.format(date)
            dayText.isSelected = selected
        }
    }

    companion object {
        private fun generateTwoWeeks(): List<Date> {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_MONTH, -3)
            return (0 until 14).map {
                val d = cal.time
                cal.add(Calendar.DAY_OF_MONTH, 1)
                d
            }
        }
    }
}





