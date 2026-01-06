package com.example.labexam03.fragments

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.adapters.MoodCalendarAdapter
import com.example.labexam03.utils.PreferencesManager
import java.text.SimpleDateFormat
import java.util.*

class MoodCalendarFragment : DialogFragment() {

    private lateinit var preferencesManager: PreferencesManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: View

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.fragment_mood_calendar, null)

        builder.setView(view)
            .setTitle("Mood Calendar")
            .setPositiveButton("Close") { dialog, _ ->
                dialog.dismiss()
            }

        return builder.create()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferencesManager = PreferencesManager(requireContext())

        recyclerView = view.findViewById(R.id.rvMoodCalendar)
        tvNoData = view.findViewById(R.id.tvNoData)

        setupCalendar()
    }

    private fun setupCalendar() {
        val moodEntries = preferencesManager.getMoodEntries()
        val calendarDays = generateCalendarData(moodEntries)

        val hasMoodData = calendarDays.any { it.moodEmoji != null }

        if (!hasMoodData) {
            recyclerView.visibility = View.GONE
            tvNoData.visibility = View.VISIBLE
            return
        }

        recyclerView.visibility = View.VISIBLE
        tvNoData.visibility = View.GONE

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 7)
        recyclerView.adapter = MoodCalendarAdapter(calendarDays)
    }

    private fun generateCalendarData(moodEntries: List<com.example.labexam03.models.MoodEntry>): List<MoodJournalFragment.CalendarDay> {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<MoodJournalFragment.CalendarDay>()

        for (i in 29 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)

            val dayStart = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            val dayEnd = calendar.timeInMillis

            val dayMood = moodEntries
                .filter { it.timestamp in dayStart until dayEnd }
                .maxByOrNull { it.timestamp }
                ?.moodEmoji

            days.add(
                MoodJournalFragment.CalendarDay(
                    date = Date(dayStart),
                    moodEmoji = dayMood
                )
            )
        }

        return days
    }


}