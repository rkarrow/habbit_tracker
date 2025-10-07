package com.example.habbit.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.google.android.material.tabs.TabLayout
import com.example.habbit.data.SessionManager
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var avatarUri: Uri? = null

    private val pickPhoto = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val dataUri = result.data?.data
            if (dataUri != null && view != null) {
                avatarUri = dataUri
                view?.findViewById<ImageView>(R.id.profileAvatar)?.setImageURI(dataUri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val avatar = view.findViewById<ImageView>(R.id.profileAvatar)
        val addPhoto = view.findViewById<ImageButton>(R.id.addPhotoButton)
        val name = view.findViewById<TextView>(R.id.profileName)
        val points = view.findViewById<TextView>(R.id.profilePoints)
        val tabs = view.findViewById<TabLayout>(R.id.profileTabs)
        val activityList = view.findViewById<RecyclerView>(R.id.activityList)
        val friendsList = view.findViewById<RecyclerView>(R.id.friendsList)
        val achievementsList = view.findViewById<RecyclerView>(R.id.achievementsList)
        val settings = view.findViewById<ImageButton>(R.id.settingsButton)
        val logoutButton = view.findViewById<ImageButton>(R.id.logoutButton)

        val fullName = SessionManager(requireContext()).fullName ?: ""
        name.text = if (fullName.isNotBlank()) fullName else "Your Name"
        points.text = "14,532 Points"

        addPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            pickPhoto.launch(Intent.createChooser(intent, "Select Photo"))
        }

        settings.setOnClickListener {
            val navController = findNavController()
            navController.navigate(R.id.action_profile_to_settings)
        }

        logoutButton.setOnClickListener {
            showLogoutDialog()
        }

        // Setup lists
        activityList.layoutManager = LinearLayoutManager(requireContext())
        friendsList.layoutManager = LinearLayoutManager(requireContext())
        achievementsList.layoutManager = LinearLayoutManager(requireContext())

        activityList.adapter = ActivityEventAdapter(
            listOf(
                ActivityEvent("112 points earned!", "Today, 12:14 AM"),
                ActivityEvent("62 points earned!", "Today, 09:42 AM"),
                ActivityEvent("Challenge completed!", "Yesterday, 18:24 PM"),
                ActivityEvent("Weekly streak is broken!", "2 days ago"),
                ActivityEvent("96 points earned!", "10 Jun, 19:24 PM"),
                ActivityEvent("10 points earned!", "10 Jun, 08:12 AM")
            )
        )

        friendsList.adapter = FriendAdapter(
            listOf(
                Friend("Sharie Bento", 92),
                Friend("Micah Dantoni", 72),
                Friend("Oral Padlo", 66),
                Friend("Regina Stire", 54),
                Friend("Marressa Mcdiarmid", 41),
                Friend("Jennings Stohler", 39)
            )
        )

        achievementsList.adapter = ProfileAchievementAdapter(
            listOf(
                com.example.habbit.data.Achievement(
                    title = "Best Runner!",
                    description = "Completed running habit for 30 days",
                    type = "streak",
                    targetValue = 30,
                    emoji = "🏃",
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis() - (30 * 24 * 60 * 60 * 1000L)
                ),
                com.example.habbit.data.Achievement(
                    title = "Best of the month!",
                    description = "Completed all habits this month",
                    type = "completion",
                    targetValue = 1,
                    emoji = "🏆",
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis() - (2 * 24 * 60 * 60 * 1000L)
                )
            )
        )

        // Tabs behavior
        tabs.addTab(tabs.newTab().setText("Activity"))
        tabs.addTab(tabs.newTab().setText("Friends"))
        tabs.addTab(tabs.newTab().setText("Achievements"))

        fun showList(index: Int) {
            activityList.isVisible = index == 0
            friendsList.isVisible = index == 1
            achievementsList.isVisible = index == 2
        }

        showList(0)
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                showList(tab.position)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout? You will need to sign in again to access your habits.")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        val sessionManager = SessionManager(requireContext())
        
        // Clear all session data
        sessionManager.clearSession()
        
        // Show logout confirmation
        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
        
        // Navigate to login screen
        val navController = findNavController()
        navController.navigate(R.id.loginEmailFragment)
    }
}

data class ActivityEvent(val title: String, val time: String)

class ActivityEventAdapter(private val items: List<ActivityEvent>) : RecyclerView.Adapter<ActivityEventAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_activity_event, parent, false)
        return VH(v)
    }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.eventTitle)
        private val time: TextView = itemView.findViewById(R.id.eventTime)
        fun bind(item: ActivityEvent) {
            title.text = item.title
            time.text = item.time
        }
    }
}

data class Friend(val name: String, val points: Int)

class FriendAdapter(private val items: List<Friend>) : RecyclerView.Adapter<FriendAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_friend, parent, false)
        return VH(v)
    }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val initials: TextView = itemView.findViewById(R.id.friendInitials)
        private val name: TextView = itemView.findViewById(R.id.friendName)
        private val score: TextView = itemView.findViewById(R.id.friendScore)
        fun bind(item: Friend) {
            name.text = item.name
            score.text = "${item.points} Points"
            initials.text = item.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
        }
    }
}

class ProfileAchievementAdapter(private val items: List<com.example.habbit.data.Achievement>) : RecyclerView.Adapter<ProfileAchievementAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_achievement, parent, false)
        return VH(v)
    }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val emoji: TextView = itemView.findViewById(R.id.achievementEmoji)
        private val title: TextView = itemView.findViewById(R.id.achievementTitle)
        private val description: TextView = itemView.findViewById(R.id.achievementDescription)
        fun bind(item: com.example.habbit.data.Achievement) {
            emoji.text = item.emoji
            title.text = item.title
            description.text = item.description
        }
    }
}


