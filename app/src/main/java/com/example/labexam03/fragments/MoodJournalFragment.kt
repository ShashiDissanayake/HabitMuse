package com.example.labexam03.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.adapters.MoodCalendarAdapter
import com.example.labexam03.adapters.MoodEntriesAdapter
import com.example.labexam03.models.MoodEntry
import com.example.labexam03.utils.PreferencesManager
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddMood: Button
    private lateinit var btnSwitchView: Button
    private lateinit var btnShareMood: Button
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var adapter: MoodEntriesAdapter
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rvMoodEntries)
        btnAddMood = view.findViewById(R.id.btnAddMood)
        btnSwitchView = view.findViewById(R.id.btnSwitchView)
        btnShareMood = view.findViewById(R.id.btnShareMood)

        preferencesManager = PreferencesManager(requireContext())

        setupRecyclerView()
        loadMoodEntries()
        setupViewSwitcher()
        setupShareButton()

        btnAddMood.setOnClickListener {
            showMoodSelectionDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = MoodEntriesAdapter(moodEntries)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadMoodEntries() {
        moodEntries.clear()
        moodEntries.addAll(preferencesManager.getMoodEntries().sortedByDescending { it.timestamp })
        adapter.updateEntries(moodEntries)
    }

    private fun showMoodSelectionDialog() {
        val moods = arrayOf(
            "😊 Happy",
            "😄 Very Happy",
            "😐 Neutral",
            "😔 Sad",
            "😢 Very Sad",
            "😡 Angry"
        )

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.how_are_you_feeling)
            .setItems(moods) { _, which ->
                val selectedMood = when (which) {
                    0 -> "😊"
                    1 -> "😄"
                    2 -> "😐"
                    3 -> "😔"
                    4 -> "😢"
                    5 -> "😡"
                    else -> "😐"
                }
                showMoodNoteDialog(selectedMood)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showMoodNoteDialog(moodEmoji: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_mood_note, null)
        val etMoodNote = dialogView.findViewById<EditText>(R.id.etMoodNote)

        AlertDialog.Builder(requireContext())
            .setTitle("Add a note (optional)")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val note = etMoodNote.text.toString()
                saveMoodEntry(moodEmoji, note)
            }
            .setNegativeButton("Skip") { _, _ ->
                saveMoodEntry(moodEmoji, "")
            }
            .show()
    }

    private fun saveMoodEntry(moodEmoji: String, note: String) {
        val entry = MoodEntry(moodEmoji = moodEmoji, note = note)
        moodEntries.add(0, entry)
        preferencesManager.saveMoodEntries(moodEntries)
        adapter.updateEntries(moodEntries)
    }

    private fun setupViewSwitcher() {
        btnSwitchView.setOnClickListener {
            showCalendarDialog()
        }
    }

    private fun setupShareButton() {
        btnShareMood.setOnClickListener {
            shareMoodSummary()
        }
    }

    private fun shareMoodSummary() {
        if (moodEntries.isEmpty()) {
            android.widget.Toast.makeText(
                requireContext(),
                "No mood entries to share",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }

        val summary = buildMoodSummary()
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Mood Journal Summary")
            putExtra(Intent.EXTRA_TEXT, summary)
        }

        startActivity(Intent.createChooser(shareIntent, "Share Mood Summary via"))
    }

    private fun buildMoodSummary(): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        val weekAgo = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -7)
        }

        val recentMoods = moodEntries.filter {
            it.timestamp >= weekAgo.timeInMillis
        }

        val moodCounts = mutableMapOf<String, Int>()
        recentMoods.forEach { entry ->
            val moodType = getMoodType(entry.moodEmoji)
            moodCounts[moodType] = moodCounts.getOrDefault(moodType, 0) + 1
        }

        val sb = StringBuilder()
        sb.append("📊 My Mood Journal Summary\n\n")
        sb.append("Period: Last 7 Days\n")
        sb.append("Total Entries: ${recentMoods.size}\n\n")

        if (moodCounts.isNotEmpty()) {
            sb.append("Mood Breakdown:\n")
            moodCounts.forEach { (mood, count) ->
                val percentage = (count * 100) / recentMoods.size
                sb.append("• $mood: $count times ($percentage%)\n")
            }
        }

        sb.append("\nRecent Entries:\n")
        recentMoods.take(5).forEach { entry ->
            sb.append("${entry.moodEmoji} ${dateFormat.format(Date(entry.timestamp))}")
            if (entry.note.isNotEmpty()) {
                sb.append(" - ${entry.note}")
            }
            sb.append("\n")
        }

        sb.append("\nShared from HabitMuse App 💜")

        return sb.toString()
    }

    private fun getMoodType(emoji: String): String {
        return when (emoji) {
            "😄" -> "Very Happy"
            "😊" -> "Happy"
            "😐" -> "Neutral"
            "😔" -> "Sad"
            "😢" -> "Very Sad"
            "😡" -> "Angry"
            "🎯" -> "Quick Entry"
            else -> "Other"
        }
    }

    private fun showCalendarDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.fragment_mood_calendar, null)

        val calendarRecyclerView = dialogView.findViewById<RecyclerView>(R.id.rvMoodCalendar)
        val tvNoData = dialogView.findViewById<View>(R.id.tvNoData)

        val moodEntries = preferencesManager.getMoodEntries()
        val calendarDays = generateCalendarData(moodEntries)

        // Always show calendar with days, even without mood data
        calendarRecyclerView.visibility = View.VISIBLE
        tvNoData.visibility = View.GONE

        // Setup RecyclerView
        calendarRecyclerView.layoutManager = GridLayoutManager(requireContext(), 7)
        calendarRecyclerView.adapter = MoodCalendarAdapter(calendarDays)

        // Show no data message only if we want to (optional)
        val hasMoodData = calendarDays.any { it.moodEmoji != null && !it.isEmpty }
        if (!hasMoodData) {
            // You can show a subtle message but still show the calendar
            android.widget.Toast.makeText(
                requireContext(),
                "No mood entries yet. Start logging to see them on the calendar!",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Mood Calendar - Current Month")
            .setView(dialogView)
            .setPositiveButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun generateCalendarData(moodEntries: List<MoodEntry>): List<CalendarDay> {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<CalendarDay>()

        // Set to first day of current month
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        // Get the day of week for first day (Sunday = 1, Monday = 2, etc.)
        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        // Debug log
        android.util.Log.d("MoodCalendar", "First day of week: $firstDayOfWeek")

        // Add empty cells before the first day of month
        // Sunday = 1, so we need (firstDayOfWeek - 1) empty cells
        for (i in 1 until firstDayOfWeek) {
            days.add(CalendarDay(date = Date(0), moodEmoji = null, isEmpty = true))
        }

        // Get maximum days in current month
        val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Debug log
        android.util.Log.d("MoodCalendar", "Max days in month: $maxDaysInMonth")
        android.util.Log.d("MoodCalendar", "Empty cells added: ${firstDayOfWeek - 1}")

        // Add all days of the month
        for (day in 1..maxDaysInMonth) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val dayStart = calendar.timeInMillis

            // Set to end of day (23:59:59.999)
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val dayEnd = calendar.timeInMillis

            // Find mood entries for this day
            val dayMood = moodEntries
                .filter { it.timestamp >= dayStart && it.timestamp <= dayEnd }
                .maxByOrNull { it.timestamp }
                ?.moodEmoji

            // Reset calendar to start of day for the date
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            days.add(
                CalendarDay(
                    date = calendar.time,
                    moodEmoji = dayMood,
                    isEmpty = false
                )
            )
        }

        // Debug log
        android.util.Log.d("MoodCalendar", "Total calendar items: ${days.size}")

        return days
    }

    data class CalendarDay(
        val date: Date,
        val moodEmoji: String?,
        val isEmpty: Boolean = false
    )
}