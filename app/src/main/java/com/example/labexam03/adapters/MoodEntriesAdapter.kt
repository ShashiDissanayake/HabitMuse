package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.models.MoodEntry

import java.text.SimpleDateFormat
import java.util.*
//Manages mood history list
class MoodEntriesAdapter(
    private var moodEntries: List<MoodEntry>
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMoodEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
        val tvMoodDate: TextView = itemView.findViewById(R.id.tvMoodDate)
        val tvMoodNote: TextView = itemView.findViewById(R.id.tvMoodNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val moodEntry = moodEntries[position]

        holder.tvMoodEmoji.text = moodEntry.moodEmoji
        holder.tvMoodDate.text = formatDate(moodEntry.timestamp)
        holder.tvMoodNote.text = if (moodEntry.note.isNotEmpty()) {
            moodEntry.note
        } else {
            "No note"
        }
    }

    override fun getItemCount(): Int = moodEntries.size

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun updateEntries(newEntries: List<MoodEntry>) {
        moodEntries = newEntries
        notifyDataSetChanged()
    }
}