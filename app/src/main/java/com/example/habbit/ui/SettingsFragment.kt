package com.example.habbit.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.habbit.R
import android.widget.TextView
import android.widget.Switch
import android.widget.Toast
import com.example.habbit.ui.HydrationReminderWorker
import com.example.habbit.data.SessionManager
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Set titles on included rows (first section)
        val groups = mutableListOf<ViewGroup>()
        // Manually address positions since includes don't get IDs; traverse children
        val root = view as ViewGroup
        fun findAllIncludes(vg: ViewGroup, acc: MutableList<ViewGroup>) {
            for (i in 0 until vg.childCount) {
                val child = vg.getChildAt(i)
                if (child is ViewGroup && child.id == View.NO_ID && child.javaClass.name.contains("LinearLayout")) {
                    // possible include root
                    if (child.findViewById<TextView>(R.id.rowTitle) != null) acc.add(child)
                }
                if (child is ViewGroup) findAllIncludes(child, acc)
            }
        }
        findAllIncludes(root, groups)
        val titles = listOf("Account", "Notifications", "Privacy", "Language", "Dark Mode")
        groups.filter { it.findViewById<TextView>(R.id.rowTitle) != null }
            .take(titles.size)
            .forEachIndexed { index, group ->
                group.findViewById<TextView>(R.id.rowTitle).text = titles[index]
                val sw = group.findViewById<Switch>(R.id.rowSwitch)
                if (sw != null && titles[index] == "Notifications") {
                    sw.setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) HydrationReminderWorker.schedule(requireContext(), 2)
                        else HydrationReminderWorker.cancel(requireContext())
                    }
                }
            }

        // Setup logout functionality
        val logoutRow = view.findViewById<View>(R.id.logoutRow)
        logoutRow?.setOnClickListener {
            showLogoutDialog()
        }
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



