package com.example.habbit.ui

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.example.habbit.R
import android.content.SharedPreferences

class DraggableFloatingActionButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var isDragging = false
    private var initialX = 0f
    private var initialY = 0f
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    init {
        setupFab()
        // Restore saved position after layout is complete
        post {
            restorePosition()
        }
    }

    private fun setupFab() {
        // Set background color to light purple (matching the image)
        setBackgroundColor(Color.parseColor("#E9EEFF"))
        
        // Set size
        layoutParams = ViewGroup.LayoutParams(64.dpToPx(), 64.dpToPx())
        
        // Add shadow/elevation for floating effect
        elevation = 16f
        translationZ = 16f
        
        // Create plus icon
        val plusIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_plus_dark_purple)
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.CENTER
            }
        }
        
        addView(plusIcon)
        
        // Set corner radius for rounded square appearance
        clipToOutline = true
        outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, outline: android.graphics.Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, 16f)
            }
        }
        
        // Add subtle scale animation on press
        setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            }
            false // Let the drag handling take over
        }
        
        // Also set a regular click listener as backup
        setOnClickListener {
            android.util.Log.d("DraggableFAB", "Direct click listener triggered")
            performClick()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.rawX
                lastTouchY = event.rawY
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                initialX = x
                initialY = y
                isDragging = false
                return true
            }
            
            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.rawX - lastTouchX
                val deltaY = event.rawY - lastTouchY
                
                // Check if we should start dragging (higher threshold to prioritize clicks)
                if (!isDragging && (Math.abs(deltaX) > 25 || Math.abs(deltaY) > 25)) {
                    isDragging = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                
                if (isDragging) {
                    val newX = x + deltaX
                    val newY = y + deltaY
                    
                    // Keep FAB within screen boundaries
                    val parentWidth = (parent as? ViewGroup)?.width ?: 0
                    val parentHeight = (parent as? ViewGroup)?.height ?: 0
                    
                    val constrainedX = newX.coerceIn(0f, (parentWidth - width).toFloat())
                    val constrainedY = newY.coerceIn(0f, (parentHeight - height).toFloat())
                    
                    // Smooth movement with animation
                    animate()
                        .x(constrainedX)
                        .y(constrainedY)
                        .setDuration(0)
                        .start()
                    
                    lastTouchX = event.rawX
                    lastTouchY = event.rawY
                }
                return true
            }
            
            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                
                // If we didn't drag much, treat it as a click
                if (!isDragging && Math.abs(event.rawX - initialTouchX) < 25 && 
                    Math.abs(event.rawY - initialTouchY) < 25) {
                    android.util.Log.d("DraggableFAB", "Performing click - not dragging")
                    performClick()
                } else if (isDragging) {
                    android.util.Log.d("DraggableFAB", "Was dragging, saving position")
                    // Save position when dragging stops
                    savePosition()
                }
                
                isDragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun Int.dpToPx(): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
    
    /**
     * Reset the FAB to center position with animation
     */
    fun resetToCenter() {
        val parentWidth = (parent as? ViewGroup)?.width ?: 0
        val parentHeight = (parent as? ViewGroup)?.height ?: 0
        
        val centerX = (parentWidth - width) / 2f
        val centerY = (parentHeight - height) / 2f
        
        animate()
            .x(centerX)
            .y(centerY)
            .setDuration(300)
            .start()
    }
    
    /**
     * Get current position as a percentage of screen
     */
    fun getPositionPercentage(): Pair<Float, Float> {
        val parentWidth = (parent as? ViewGroup)?.width ?: 1
        val parentHeight = (parent as? ViewGroup)?.height ?: 1
        
        val xPercent = x / (parentWidth - width)
        val yPercent = y / (parentHeight - height)
        
        return Pair(xPercent, yPercent)
    }
    
    /**
     * Save current position to SharedPreferences
     */
    private fun savePosition() {
        val prefs = context.getSharedPreferences("fab_position", Context.MODE_PRIVATE)
        val position = getPositionPercentage()
        prefs.edit()
            .putFloat("fab_x_percent", position.first)
            .putFloat("fab_y_percent", position.second)
            .apply()
    }
    
    /**
     * Restore saved position from SharedPreferences
     */
    private fun restorePosition() {
        val prefs = context.getSharedPreferences("fab_position", Context.MODE_PRIVATE)
        val xPercent = prefs.getFloat("fab_x_percent", 0.5f) // Default to center
        val yPercent = prefs.getFloat("fab_y_percent", 0.5f) // Default to center
        
        val parentWidth = (parent as? ViewGroup)?.width ?: 0
        val parentHeight = (parent as? ViewGroup)?.height ?: 0
        
        if (parentWidth > 0 && parentHeight > 0) {
            val targetX = xPercent * (parentWidth - width)
            val targetY = yPercent * (parentHeight - height)
            
            // Set position without animation for initial load
            x = targetX
            y = targetY
        }
    }
}
