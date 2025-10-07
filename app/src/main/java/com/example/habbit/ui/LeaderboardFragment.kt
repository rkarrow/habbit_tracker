package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R

class LeaderboardFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_leaderboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val list = view.findViewById<RecyclerView>(R.id.leaderList)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = LeaderboardAdapter(
            listOf(
                LBItem(1, "Mert Kahveci", 1452),
                LBItem(2, "MirayK", 1223),
                LBItem(3, "Onur O.", 968),
                LBItem(4, "Jennings Stohler", 912),
                LBItem(5, "Scotty Tovias", 846),
                LBItem(6, "Amelina Aguila", 771),
                LBItem(7, "Kally Cirrincione", 693),
                LBItem(8, "Layla Schupbach", 555)
            )
        )
    }
}

data class LBItem(val rank: Int, val name: String, val points: Int)

class LeaderboardAdapter(private val items: List<LBItem>) : RecyclerView.Adapter<LBVH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LBVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_leaderboard, parent, false)
        return LBVH(v)
    }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: LBVH, position: Int) = holder.bind(items[position])
}

class LBVH(view: View) : RecyclerView.ViewHolder(view) {
    fun bind(item: LBItem) {
        itemView.findViewById<android.widget.TextView>(R.id.rank).text = item.rank.toString()
        itemView.findViewById<android.widget.TextView>(R.id.name).text = item.name
        itemView.findViewById<android.widget.TextView>(R.id.points).text = "${item.points} Points"
    }
}




