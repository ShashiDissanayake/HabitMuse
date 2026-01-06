package com.example.labexam03.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.content.ContextCompat
import com.example.labexam03.R
import com.example.labexam03.models.Habit


class HabitsAdapter(
    private var habits: List<Habit>,
    private val onHabitAction: (Habit, String) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHabitName: TextView = itemView.findViewById(R.id.tvHabitName)
        val tvHabitIcon: TextView = itemView.findViewById(R.id.tvHabitIcon)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)
        val tvProgress: TextView = itemView.findViewById(R.id.tvProgress)
        val btnIncrement: Button = itemView.findViewById(R.id.btnIncrement)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]

        holder.tvHabitName.text = habit.name
        holder.tvHabitIcon.text = habit.icon
        holder.tvProgress.text = "${habit.currentCount}/${habit.targetCount}"

        holder.progressBar.max = habit.targetCount
        holder.progressBar.progress = habit.currentCount

        // Change progress bar color based on completion
        if (habit.currentCount >= habit.targetCount) {
            holder.progressBar.progressDrawable.setColorFilter(
                ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_dark),
                android.graphics.PorterDuff.Mode.SRC_IN
            )
        } else {
            holder.progressBar.progressDrawable.setColorFilter(
                ContextCompat.getColor(holder.itemView.context, android.R.color.holo_blue_dark),
                android.graphics.PorterDuff.Mode.SRC_IN
            )
        }

        // Increment button
        holder.btnIncrement.setOnClickListener {
            onHabitAction(habit, "increment")
        }

        // Edit button
        holder.btnEdit.setOnClickListener {
            onHabitAction(habit, "edit")
        }

        // Delete button
        holder.btnDelete.setOnClickListener {
            onHabitAction(habit, "delete")
        }

        // Long press on item for quick edit
        holder.itemView.setOnLongClickListener {
            onHabitAction(habit, "edit")
            true
        }
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}