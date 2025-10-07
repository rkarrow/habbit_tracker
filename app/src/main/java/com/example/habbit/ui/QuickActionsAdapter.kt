package com.example.habbit.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R

class QuickActionsAdapter(private val onAction: (String) -> Unit) : RecyclerView.Adapter<QuickActionsAdapter.VH>() {
    private val actions = listOf("💧 Water", "🚶 Walk", "🧘 Meditate", "📚 Read")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_quick_action, parent, false)
        return VH(v, onAction)
    }

    override fun getItemCount(): Int = actions.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(actions[position])
    }

    class VH(item: View, private val onAction: (String) -> Unit) : RecyclerView.ViewHolder(item) {
        private val text: TextView = item.findViewById(R.id.actionText)
        fun bind(label: String) {
            text.text = label
            itemView.setOnClickListener { onAction(label) }
        }
    }
}





