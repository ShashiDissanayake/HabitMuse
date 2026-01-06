// MoodChartFragment.kt - Updated to include calendar below chart
package com.example.labexam03.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.adapters.MoodCalendarAdapter
import com.example.labexam03.utils.PreferencesManager
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodChartFragment : Fragment() {

    private lateinit var preferencesManager: PreferencesManager
    private lateinit var lineChart: LineChart
    private lateinit var tvNoData: TextView
    private lateinit var rvMoodCalendar: RecyclerView
    private lateinit var tvCalendarNoData: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        lineChart = view.findViewById(R.id.lineChart)
        tvNoData = view.findViewById(R.id.tvNoData)
        rvMoodCalendar = view.findViewById(R.id.rvMoodCalendar)
        tvCalendarNoData = view.findViewById(R.id.tvCalendarNoData)

        setupChart()
        displayWeeklyMoodTrend()
        setupCalendar()
    }

    private fun setupChart() {
        lineChart.setBackgroundColor(Color.WHITE)
        lineChart.setDrawGridBackground(false)
        lineChart.setNoDataText("No weekly mood data available")
        lineChart.setNoDataTextColor(Color.GRAY)
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.legend.isEnabled = false

        val xAxis: XAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(true)
        xAxis.gridColor = Color.parseColor("#E3F2FD")
        xAxis.gridLineWidth = 1.5f
        xAxis.granularity = 1f
        xAxis.textColor = Color.BLACK
        xAxis.axisLineColor = Color.BLACK
        xAxis.axisLineWidth = 2f
        xAxis.setLabelCount(7, true)
        xAxis.valueFormatter = object : ValueFormatter() {
            private val format = SimpleDateFormat("MMM dd", Locale.getDefault())
            override fun getFormattedValue(value: Float): String {
                return if (value >= 0 && value < 7) {
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.DAY_OF_YEAR, -6 + value.toInt())
                    format.format(calendar.time)
                } else ""
            }
        }

        val leftAxis: YAxis = lineChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.gridColor = Color.parseColor("#E3F2FD")
        leftAxis.gridLineWidth = 1.5f
        leftAxis.axisMinimum = 1f
        leftAxis.axisMaximum = 6f
        leftAxis.granularity = 1f
        leftAxis.textColor = Color.BLACK
        leftAxis.axisLineColor = Color.BLACK
        leftAxis.axisLineWidth = 2f
        leftAxis.setLabelCount(6, true)
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)

        val rightAxis: YAxis = lineChart.axisRight
        rightAxis.isEnabled = false

        lineChart.setDrawBorders(false)
        lineChart.animateXY(1000, 1000)
    }

    private fun displayWeeklyMoodTrend() {
        val moodEntries = preferencesManager.getMoodEntries()
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<Long>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            calendar.set(Calendar.HOUR_OF_DAY, 12)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            last7Days.add(calendar.timeInMillis)
        }

        val weeklyMoodData = last7Days.mapIndexed { index, date ->
            val dayEntries = moodEntries.filter { isSameDay(it.timestamp, date) }
            if (dayEntries.isNotEmpty()) {
                Entry(index.toFloat(), dayEntries.map { moodToValue(it.moodEmoji) }.average().toFloat())
            } else {
                Entry(index.toFloat(), Float.NaN)
            }
        }

        val validEntries = weeklyMoodData.filter { !it.y.isNaN() }

        if (validEntries.isEmpty()) {
            lineChart.visibility = View.GONE
            tvNoData.visibility = View.VISIBLE
            return
        }

        lineChart.visibility = View.VISIBLE
        tvNoData.visibility = View.GONE

        val dataSet = LineDataSet(validEntries, "Weekly Mood")
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.lineWidth = 3f
        dataSet.setCircleColor(Color.parseColor("#2196F3"))
        dataSet.circleRadius = 6f
        dataSet.setDrawCircleHole(true)
        dataSet.circleHoleRadius = 3f
        dataSet.circleHoleColor = Color.WHITE
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.cubicIntensity = 0.2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#802196F3")
        dataSet.fillAlpha = 100
        dataSet.setDrawValues(true)
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f

        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.xAxis.axisMinimum = 0f
        lineChart.xAxis.axisMaximum = 6f
        lineChart.invalidate()
    }

    private fun setupCalendar() {
        val moodEntries = preferencesManager.getMoodEntries()
        val calendarDays = generateCalendarData(moodEntries)

        rvMoodCalendar.visibility = View.VISIBLE
        tvCalendarNoData.visibility = View.GONE

        rvMoodCalendar.layoutManager = GridLayoutManager(requireContext(), 7)
        rvMoodCalendar.adapter = MoodCalendarAdapter(calendarDays)

        val hasMoodData = calendarDays.any { it.moodEmoji != null && !it.isEmpty }
        if (!hasMoodData) {
            android.widget.Toast.makeText(
                requireContext(),
                "No mood entries yet. Start logging to see them on the calendar!",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun generateCalendarData(moodEntries: List<com.example.labexam03.models.MoodEntry>): List<MoodJournalFragment.CalendarDay> {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<MoodJournalFragment.CalendarDay>()

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        for (i in 1 until firstDayOfWeek) {
            days.add(MoodJournalFragment.CalendarDay(date = Date(0), moodEmoji = null, isEmpty = true))
        }

        val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        for (day in 1..maxDaysInMonth) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val dayStart = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val dayEnd = calendar.timeInMillis

            val dayMood = moodEntries
                .filter { it.timestamp >= dayStart && it.timestamp <= dayEnd }
                .maxByOrNull { it.timestamp }
                ?.moodEmoji

            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            days.add(
                MoodJournalFragment.CalendarDay(
                    date = calendar.time,
                    moodEmoji = dayMood,
                    isEmpty = false
                )
            )
        }

        return days
    }

    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun moodToValue(moodEmoji: String): Int {
        return when (moodEmoji) {
            "😢", "😡" -> 1
            "😔" -> 2
            "😐" -> 3
            "😊" -> 4
            "😄" -> 5
            "🎯" -> 3
            else -> 3
        }
    }
}