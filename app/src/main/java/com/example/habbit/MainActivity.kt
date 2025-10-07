package com.example.habbit

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.habbit.ui.AddActionSheet
import com.example.habbit.ui.NewGoodHabitSheet
import com.example.habbit.ui.NewBadHabitSheet
import com.example.habbit.ui.DraggableFloatingActionButton
import com.example.habbit.data.SessionManager
import android.view.View
import android.util.Log

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup navigation after view is created
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val bottomBar = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomBar)
        val centerFab = findViewById<DraggableFloatingActionButton>(R.id.centerFab)
        Log.d("MainActivity", "FAB found: ${centerFab != null}")
        bottomBar.setupWithNavController(navController)

        // Hide bottom bar and FAB on onboarding/auth/splash/add screens
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val session = SessionManager(this)
            val hide = when (destination.id) {
                R.id.splashFragment,
                R.id.onboarding1Fragment,
                R.id.onboarding2Fragment,
                R.id.onboarding3Fragment,
                R.id.loginEmailFragment,
                R.id.signupFragment,
                R.id.createAccount1Fragment,
                R.id.createAccount2Fragment,
                R.id.createAccount3Fragment,
                R.id.addHabitFragment,
                R.id.createCustomHabitFragment,
                R.id.addGoalFragment,
                R.id.habitDetailsFragment,
                R.id.habitReminderFragment,
                R.id.calendarViewFragment -> true
                else -> false
            }
            
            // Only show FAB and bottom bar if user is authenticated
            val isAuthenticated = session.isLoggedIn && session.accountCreated
            Log.d("MainActivity", "Destination: ${destination.id}, Hide: $hide, Authenticated: $isAuthenticated")
            Log.d("MainActivity", "isLoggedIn: ${session.isLoggedIn}, accountCreated: ${session.accountCreated}")
            
            val fabVisibility = if (hide || !isAuthenticated) View.GONE else View.VISIBLE
            Log.d("MainActivity", "Setting FAB visibility to: $fabVisibility")
            
            bottomBar.visibility = if (hide || !isAuthenticated) View.GONE else View.VISIBLE
            centerFab.visibility = fabVisibility
        }

        centerFab.setOnClickListener {
            Log.d("MainActivity", "FAB clicked!")
            val session = SessionManager(this)
            Log.d("MainActivity", "FAB - isLoggedIn: ${session.isLoggedIn}, accountCreated: ${session.accountCreated}")
            if (!session.isLoggedIn || !session.accountCreated) {
                Log.d("MainActivity", "FAB - User not authenticated, redirecting to login")
                // Redirect to login if not authenticated
                navController.navigate(R.id.loginEmailFragment)
                return@setOnClickListener
            }
            
            Log.d("MainActivity", "FAB - User authenticated, showing add action sheet")
            
            val sheet = AddActionSheet(
                onNewGoodHabit = {
                    NewGoodHabitSheet().show(supportFragmentManager, "new_good_habit")
                },
                onQuitBadHabit = {
                    NewBadHabitSheet().show(supportFragmentManager, "new_bad_habit")
                },
                onAddGoal = {
                    navController.navigate(R.id.addGoalFragment)
                },
                onEmoji = { emoji ->
                    // forward to viewmodel via a retained fragment or HomeFragment; simplest: use activityViewModels in HomeFragment
                    (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment)
                        .navController.currentBackStackEntry?.savedStateHandle?.set("add_mood", emoji)
                }
            )
            sheet.show(supportFragmentManager, "add_actions")
        }
    }
}