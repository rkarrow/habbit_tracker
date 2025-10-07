package com.example.habbit.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.habbit.MainActivity
import com.example.habbit.R
import com.example.habbit.data.AppDatabase
import com.example.habbit.data.Habit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitReminderService : BroadcastReceiver() {
    
    companion object {
        const val CHANNEL_ID = "habit_reminders"
        const val NOTIFICATION_ID = 1001
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.intent.action.BOOT_COMPLETED" || 
            intent.action == "com.example.habbit.HABIT_REMINDER") {
            
            CoroutineScope(Dispatchers.IO).launch {
                val database = AppDatabase.getInstance(context)
                val habitDao = database.habitDao()
                val reminderDao = database.habitReminderDao()
                
                val enabledReminders = reminderDao.getEnabledReminders()
                
                for (reminder in enabledReminders) {
                    val habit = habitDao.getHabitById(reminder.habitId)
                    if (habit != null && habit.isActive) {
                        showNotification(context, habit, reminder.message)
                    }
                }
            }
        }
    }
    
    private fun showNotification(context: Context, habit: Habit, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for your habits"
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent for when notification is tapped
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_24)
            .setContentTitle("Time for ${habit.name}!")
            .setContentText(message.ifEmpty { "Don't forget to complete your habit today!" })
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(habit.id.toInt(), notification)
    }
}






