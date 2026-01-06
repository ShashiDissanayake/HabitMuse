// HomeFragment.kt - Updated to show recent moods
package com.example.labexam03.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.labexam03.R
import com.example.labexam03.utils.PreferencesManager
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        updateHomeDisplay()
    }

    override fun onResume() {
        super.onResume()
        updateHomeDisplay()
    }

    private fun updateHomeDisplay() {
        val habits = preferencesManager.getHabits()
        val moodEntries = preferencesManager.getMoodEntries()

        val totalHabits = habits.size
        val completedHabits = habits.count { it.currentCount >= it.targetCount }
        val completionPercentage = if (totalHabits > 0) {
            (completedHabits * 100) / totalHabits
        } else 0

        // Updated to match new layout IDs
        val tvPercentage = view?.findViewById<TextView>(R.id.tvPercentage)
        val tvHabitsCount = view?.findViewById<TextView>(R.id.tvHabitsCompleted)
        val circularProgress = view?.findViewById<ProgressBar>(R.id.circularProgress)
        val tvMood = view?.findViewById<TextView>(R.id.tvMood)
        val tvStreak = view?.findViewById<TextView>(R.id.tvStreak)
        val llRecentMoods = view?.findViewById<LinearLayout>(R.id.llRecentMoods)

        tvPercentage?.text = "$completionPercentage%"
        tvHabitsCount?.text = "$completedHabits of $totalHabits habits"
        circularProgress?.progress = completionPercentage

        val todayMood = getTodayMood(moodEntries)
        tvMood?.text = todayMood ?: "Neutral"

        // You can implement streak calculation based on your needs
        val streak = calculateStreak(habits)
        tvStreak?.text = streak.toString()

        // Display recent moods
        llRecentMoods?.removeAllViews()
        displayRecentMoods(llRecentMoods, moodEntries)
    }

    private fun displayRecentMoods(container: LinearLayout?, moodEntries: List<com.example.labexam03.models.MoodEntry>) {
        container ?: return

        val recentMoods = moodEntries.sortedByDescending { it.timestamp }.take(5)

        if (recentMoods.isEmpty()) {
            val noMoodText = TextView(requireContext()).apply {
                text = "No mood entries yet"
                textSize = 14f
                setTextColor(resources.getColor(R.color.text_secondary, null))
                setPadding(0, 16, 0, 16)
            }
            container.addView(noMoodText)
            return
        }

        val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())

        recentMoods.forEach { entry ->
            val moodItemView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_mood_entry_simple, container, false)

            val tvEmoji = moodItemView.findViewById<TextView>(R.id.tvMoodEmojiSimple)
            val tvDate = moodItemView.findViewById<TextView>(R.id.tvMoodDateSimple)
            val tvNote = moodItemView.findViewById<TextView>(R.id.tvMoodNoteSimple)

            tvEmoji.text = entry.moodEmoji
            tvDate.text = dateFormat.format(Date(entry.timestamp))
            tvNote.text = entry.note.ifEmpty { "No note" }

            container.addView(moodItemView)
        }
    }

    private fun getTodayMood(moodEntries: List<com.example.labexam03.models.MoodEntry>): String? {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val today = calendar.timeInMillis

        return moodEntries
            .filter { it.timestamp >= today }
            .maxByOrNull { it.timestamp }
            ?.moodEmoji
    }

    private fun calculateStreak(habits: List<com.example.labexam03.models.Habit>): Int {
        // Basic streak calculation - you can enhance this based on your requirements
        return habits.count { it.currentCount >= it.targetCount }
    }
}