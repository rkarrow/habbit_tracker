package com.example.habbit.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.habbit.R
import com.example.habbit.data.MoodLog
import com.example.habbit.data.MoodTypes
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodAnalyticsFragment : Fragment() {

    private val viewModel: HabitViewModel by activityViewModels()
    private lateinit var moodChart: LineChart
    private lateinit var moodDistributionChart: PieChart
    private lateinit var moodBarChart: BarChart
    private lateinit var insightsText: TextView
    private lateinit var averageMoodText: TextView
    private lateinit var totalMoodsText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_analytics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val backButton = view.findViewById<TextView>(R.id.backButton)
        moodChart = view.findViewById(R.id.moodChart)
        moodDistributionChart = view.findViewById(R.id.moodDistributionChart)
        moodBarChart = view.findViewById(R.id.moodBarChart)
        insightsText = view.findViewById(R.id.insightsText)
        averageMoodText = view.findViewById(R.id.averageMoodText)
        totalMoodsText = view.findViewById(R.id.totalMoodsText)
        
        // Back button functionality
        backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        setupChart()
        setupDistributionChart()
        setupBarChart()
        
        viewModel.allMoods.observe(viewLifecycleOwner) { moods ->
            updateChart(moods)
            updateDistributionChart(moods)
            updateBarChart(moods)
            updateInsights(moods)
        }
    }

    private fun setupChart() {
        moodChart.description.isEnabled = false
        moodChart.setTouchEnabled(true)
        moodChart.isDragEnabled = true
        moodChart.setScaleEnabled(true)
        moodChart.setPinchZoom(true)
        moodChart.setBackgroundColor(Color.WHITE)
        
        // Configure X-axis
        val xAxis = moodChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val date = Date(value.toLong())
                return SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
            }
        }
        
        // Configure Y-axis
        val leftAxis = moodChart.axisLeft
        leftAxis.setDrawGridLines(false)
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 5f
        leftAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return when (value.toInt()) {
                    1 -> "😢"
                    2 -> "😐"
                    3 -> "😊"
                    4 -> "😄"
                    5 -> "🤩"
                    else -> ""
                }
            }
        }
        
        moodChart.axisRight.isEnabled = false
        moodChart.legend.isEnabled = false
    }

    private fun setupDistributionChart() {
        moodDistributionChart.description.isEnabled = false
        moodDistributionChart.setTouchEnabled(true)
        moodDistributionChart.setUsePercentValues(true)
        moodDistributionChart.setDrawEntryLabels(false)
        moodDistributionChart.setDrawHoleEnabled(true)
        moodDistributionChart.setHoleColor(Color.TRANSPARENT)
        moodDistributionChart.setTransparentCircleColor(Color.TRANSPARENT)
        moodDistributionChart.setTransparentCircleAlpha(110)
        moodDistributionChart.setHoleRadius(58f)
        moodDistributionChart.setTransparentCircleRadius(61f)
        moodDistributionChart.setDrawCenterText(true)
        moodDistributionChart.setCenterText("Mood\nDistribution")
        moodDistributionChart.setCenterTextColor(Color.WHITE)
        moodDistributionChart.setCenterTextSize(12f)
        moodDistributionChart.legend.isEnabled = false
    }

    private fun setupBarChart() {
        moodBarChart.description.isEnabled = false
        moodBarChart.setTouchEnabled(true)
        moodBarChart.setDragEnabled(true)
        moodBarChart.setScaleEnabled(true)
        moodBarChart.setPinchZoom(true)
        moodBarChart.setBackgroundColor(Color.TRANSPARENT)
        
        val xAxis = moodBarChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return getMoodEmoji(value.toInt())
            }
        }
        
        val leftAxis = moodBarChart.axisLeft
        leftAxis.setDrawGridLines(false)
        leftAxis.axisMinimum = 0f
        
        moodBarChart.axisRight.isEnabled = false
        moodBarChart.legend.isEnabled = false
    }

    private fun updateChart(moods: List<MoodLog>) {
        if (moods.isEmpty()) return
        
        val entries = mutableListOf<Entry>()
        val sortedMoods = moods.sortedBy { it.createdAt }
        
        sortedMoods.forEachIndexed { index, mood ->
            val moodValue = getMoodValue(mood.emoji)
            entries.add(Entry(index.toFloat(), moodValue.toFloat()))
        }
        
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#4C6FFF")
            setCircleColor(Color.parseColor("#4C6FFF"))
            lineWidth = 3f
            circleRadius = 6f
            setDrawCircleHole(false)
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
        }
        
        val lineData = LineData(dataSet)
        moodChart.data = lineData
        moodChart.invalidate()
    }

    private fun updateDistributionChart(moods: List<MoodLog>) {
        if (moods.isEmpty()) return
        
        val moodCounts = mutableMapOf<String, Int>()
        moods.forEach { mood ->
            moodCounts[mood.emoji] = moodCounts.getOrDefault(mood.emoji, 0) + 1
        }
        
        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()
        
        moodCounts.forEach { (emoji, count) ->
            entries.add(PieEntry(count.toFloat(), emoji))
            colors.add(getMoodColor(emoji))
        }
        
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            setDrawValues(true)
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }
        
        val pieData = PieData(dataSet)
        pieData.setValueFormatter(PercentFormatter(moodDistributionChart))
        moodDistributionChart.data = pieData
        moodDistributionChart.invalidate()
    }

    private fun updateBarChart(moods: List<MoodLog>) {
        if (moods.isEmpty()) return
        
        val moodCounts = mutableMapOf<Int, Int>()
        moods.forEach { mood ->
            val moodValue = getMoodValue(mood.emoji)
            moodCounts[moodValue] = moodCounts.getOrDefault(moodValue, 0) + 1
        }
        
        val entries = mutableListOf<BarEntry>()
        for (i in 1..5) {
            entries.add(BarEntry(i.toFloat(), moodCounts.getOrDefault(i, 0).toFloat()))
        }
        
        val dataSet = BarDataSet(entries, "").apply {
            color = Color.parseColor("#4C6FFF")
            setDrawValues(true)
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }
        
        val barData = BarData(dataSet)
        barData.barWidth = 0.5f
        moodBarChart.data = barData
        moodBarChart.invalidate()
    }

    private fun getMoodValue(emoji: String): Int {
        val moodType = MoodTypes.getMoodByEmoji(emoji)
        return moodType?.value ?: 3 // Default neutral if not found
    }

    private fun updateInsights(moods: List<MoodLog>) {
        if (moods.isEmpty()) {
            insightsText.text = "Start logging your moods to see insights!"
            averageMoodText.text = "No data yet"
            totalMoodsText.text = "0 moods logged"
            return
        }

        val moodValues = moods.map { getMoodValue(it.emoji) }
        val average = moodValues.average()
        val total = moods.size
        
        // Calculate insights
        val insights = generateInsights(moods, average)
        
        insightsText.text = insights
        averageMoodText.text = "Average: ${getMoodEmoji(average.toInt())}"
        totalMoodsText.text = "$total moods logged"
    }

    private fun generateInsights(moods: List<MoodLog>, average: Double): String {
        val recentMoods = moods.takeLast(7) // Last 7 moods
        val recentAverage = recentMoods.map { getMoodValue(it.emoji) }.average()
        
        val insights = mutableListOf<String>()
        
        when {
            recentAverage > 4.0 -> insights.add("🌟 You've been feeling amazing lately!")
            recentAverage > 3.0 -> insights.add("😊 Your mood has been positive recently")
            recentAverage > 2.0 -> insights.add("😐 You've been feeling neutral lately")
            else -> insights.add("💙 Consider taking some time for self-care")
        }
        
        // Check for patterns
        val happyMoods = moods.count { getMoodValue(it.emoji) >= 4 }
        val totalMoods = moods.size
        
        if (totalMoods >= 10) {
            val happyPercentage = (happyMoods.toDouble() / totalMoods) * 100
            when {
                happyPercentage > 70 -> insights.add("🎉 You're a very positive person!")
                happyPercentage > 50 -> insights.add("😊 You tend to have more good days")
                happyPercentage < 30 -> insights.add("💪 Consider activities that boost your mood")
            }
        }
        
        // Time-based insights
        val todayMoods = moods.filter { 
            val today = Calendar.getInstance()
            val moodDate = Calendar.getInstance().apply { timeInMillis = it.createdAt }
            today.get(Calendar.DAY_OF_YEAR) == moodDate.get(Calendar.DAY_OF_YEAR) &&
            today.get(Calendar.YEAR) == moodDate.get(Calendar.YEAR)
        }
        
        if (todayMoods.isNotEmpty()) {
            val todayAverage = todayMoods.map { getMoodValue(it.emoji) }.average()
            when {
                todayAverage > 4.0 -> insights.add("✨ Today has been fantastic for you!")
                todayAverage > 3.0 -> insights.add("😊 You're having a good day today")
                else -> insights.add("🌅 Tomorrow is a new opportunity for a great day")
            }
        }
        
        return insights.joinToString("\n\n")
    }

    private fun getMoodEmoji(value: Int): String {
        return when (value) {
            1 -> "😢"
            2 -> "😐"
            3 -> "😊"
            4 -> "😄"
            5 -> "🤩"
            else -> "😊"
        }
    }

    private fun getMoodColor(emoji: String): Int {
        val moodType = MoodTypes.getMoodByEmoji(emoji)
        return if (moodType != null) {
            Color.parseColor(moodType.color)
        } else {
            Color.parseColor("#66BB6A") // Default green
        }
    }
}
