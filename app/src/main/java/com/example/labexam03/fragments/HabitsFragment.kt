package com.example.labexam03.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labexam03.R
import com.example.labexam03.adapters.HabitsAdapter
import com.example.labexam03.models.Habit
import com.example.labexam03.utils.PreferencesManager
import com.google.android.material.floatingactionbutton.FloatingActionButton


class HabitsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var adapter: HabitsAdapter
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rvHabits)
        fabAddHabit = view.findViewById(R.id.fabAddHabit)

        preferencesManager = PreferencesManager(requireContext())

        setupRecyclerView()
        loadHabits()

        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = HabitsAdapter(habits) { habit, action ->
            when (action) {
                "increment" -> incrementHabit(habit)
                "edit" -> showEditHabitDialog(habit)
                "delete" -> showDeleteConfirmationDialog(habit)
            }
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadHabits() {
        habits.clear()
        habits.addAll(preferencesManager.getHabits())
        adapter.updateHabits(habits)

        // Show empty state if no habits
        if (habits.isEmpty()) {
            showEmptyState()
        } else {
            hideEmptyState()
        }
    }

    private fun showEmptyState() {
        // You can add an empty state view here
        // For now, we'll just keep the RecyclerView empty
    }

    private fun hideEmptyState() {
        // Hide empty state if you implemented one
    }

    private fun incrementHabit(habit: Habit) {
        val updatedHabit = habit.copy(currentCount = (habit.currentCount + 1).coerceAtMost(habit.targetCount))
        updateHabit(updatedHabit)

        // Show completion message if target reached
        if (updatedHabit.currentCount >= updatedHabit.targetCount) {
            showCompletionMessage(updatedHabit.name)
        }
    }

    private fun showCompletionMessage(habitName: String) {
        android.widget.Toast.makeText(
            requireContext(),
            "🎉 $habitName completed for today!",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.etTargetCount)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val newHabit = Habit(
                        name = name,
                        targetCount = targetCount,
                        color = android.graphics.Color.BLUE,
                        icon = getHabitIcon(name)
                    )
                    addHabit(newHabit)
                } else {
                    showError("Please enter a habit name")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.etTargetCount)

        etHabitName.setText(habit.name)
        etTargetCount.setText(habit.targetCount.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        targetCount = targetCount,
                        icon = getHabitIcon(name)
                    )
                    updateHabit(updatedHabit)
                } else {
                    showError("Please enter a habit name")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                deleteHabit(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getHabitIcon(habitName: String): String {
        return when {
            habitName.contains("water", ignoreCase = true) -> "💧"
            habitName.contains("meditate", ignoreCase = true) -> "🧘"
            habitName.contains("walk", ignoreCase = true) || habitName.contains("step", ignoreCase = true) -> "🚶"
            habitName.contains("exercise", ignoreCase = true) || habitName.contains("workout", ignoreCase = true) -> "💪"
            habitName.contains("read", ignoreCase = true) -> "📚"
            habitName.contains("sleep", ignoreCase = true) -> "😴"
            habitName.contains("fruit", ignoreCase = true) || habitName.contains("vegetable", ignoreCase = true) -> "🍎"
            else -> "✅"
        }
    }

    private fun addHabit(habit: Habit) {
        habits.add(habit)
        preferencesManager.saveHabits(habits)
        adapter.updateHabits(habits)
        showSuccess("Habit added successfully!")
    }

    private fun updateHabit(updatedHabit: Habit) {
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            preferencesManager.saveHabits(habits)
            adapter.updateHabits(habits)
            showSuccess("Habit updated successfully!")
        }
    }

    private fun deleteHabit(habit: Habit) {
        habits.removeAll { it.id == habit.id }
        preferencesManager.saveHabits(habits)
        adapter.updateHabits(habits)
        showSuccess("Habit deleted successfully!")

        // Show empty state if no habits left
        if (habits.isEmpty()) {
            showEmptyState()
        }
    }

    private fun showSuccess(message: String) {
        android.widget.Toast.makeText(
            requireContext(),
            message,
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(
            requireContext(),
            message,
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun showDailyProgress() {
        val habits = preferencesManager.getHabits()
        val totalHabits = habits.size
        val completedToday = habits.count { it.currentCount >= it.targetCount }

        // Show progress in a snackbar or update UI
        val progressText = "Today: $completedToday/$totalHabits habits completed"

        // You can add a progress bar at the top of your habits fragment
        // or show a daily summary dialog
        android.widget.Toast.makeText(
            requireContext(),
            progressText,
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }
}