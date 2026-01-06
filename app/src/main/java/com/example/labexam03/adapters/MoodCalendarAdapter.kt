package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.fragments.MoodJournalFragment
import java.text.SimpleDateFormat
import java.util.*

class MoodCalendarAdapter(
    private val calendarDays: List<MoodJournalFragment.CalendarDay>
) : RecyclerView.Adapter<MoodCalendarAdapter.CalendarDayViewHolder>() {

    class CalendarDayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDayNumber: TextView = itemView.findViewById(R.id.tvDayNumber)
        val tvMoodEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarDayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return CalendarDayViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarDayViewHolder, position: Int) {
        val calendarDay = calendarDays[position]

        // Debug log
        android.util.Log.d("CalendarAdapter", "Binding position $position, isEmpty: ${calendarDay.isEmpty}")

        // Handle empty days (before first day of month)
        if (calendarDay.isEmpty) {
            holder.tvDayNumber.text = ""
            holder.tvMoodEmoji.visibility = View.INVISIBLE
            holder.tvDayNumber.background = null
            holder.tvDayNumber.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.text_primary)
            )
            return
        }

        // Format day number (1-31)
        val dateFormat = SimpleDateFormat("d", Locale.getDefault())
        val dayNumber = dateFormat.format(calendarDay.date)
        holder.tvDayNumber.text = dayNumber

        // Debug log
        android.util.Log.d("CalendarAdapter", "Day $dayNumber, mood: ${calendarDay.moodEmoji}")

        // Reset text color to default
        holder.tvDayNumber.setTextColor(
            ContextCompat.getColor(holder.itemView.context, R.color.text_primary)
        )

        // Set mood emoji or hide if no mood data
        if (calendarDay.moodEmoji != null) {
            holder.tvMoodEmoji.text = calendarDay.moodEmoji
            holder.tvMoodEmoji.visibility = View.VISIBLE

            // Add background color based on mood
            when (calendarDay.moodEmoji) {
                "😄", "😊" -> {
                    holder.tvDayNumber.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.context, R.color.mood_happy)
                    )
                }
                "😐" -> {
                    holder.tvDayNumber.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.context, R.color.mood_neutral)
                    )
                }
                "😔", "😢", "😡" -> {
                    holder.tvDayNumber.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.context, R.color.mood_sad)
                    )
                }
                else -> {
                    holder.tvDayNumber.setBackgroundResource(R.drawable.calendar_day_bg)
                }
            }
        } else {
            holder.tvMoodEmoji.visibility = View.INVISIBLE
            holder.tvDayNumber.setBackgroundResource(R.drawable.calendar_day_bg)
        }

        // Highlight today's date
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val currentDay = Calendar.getInstance().apply {
            time = calendarDay.date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Compare dates
        if (currentDay.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            currentDay.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            holder.tvDayNumber.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.primary_light)
            )
            holder.tvDayNumber.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.white)
            )
        }
    }

    override fun getItemCount(): Int = calendarDays.size
}