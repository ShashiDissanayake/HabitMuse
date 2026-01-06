package com.example.labexam03.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.labexam03.R
import com.example.labexam03.utils.PreferencesManager
import com.example.labexam03.workers.HabitReminderWorker
import com.example.labexam03.workers.HydrationWorker
import java.util.concurrent.TimeUnit

class HydrationFragment : Fragment() {

    private lateinit var workManager: WorkManager
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var spInterval: Spinner
    private lateinit var spHabit: Spinner
    private lateinit var spHabitInterval: Spinner
    private lateinit var btnQuickReminder: Button
    private lateinit var tvReminderStatus: TextView
    private lateinit var tvHydrationStatus: TextView
    private lateinit var btnSetHydrationReminder: Button

    private var selectedHabit: String = ""
    private var isHydrationReminderActive = false
    private var isHabitReminderActive = false
    private var isInitializing = true // Flag to prevent auto-scheduling

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        workManager = WorkManager.getInstance(requireContext())
        preferencesManager = PreferencesManager(requireContext())

        // Initialize views
        spInterval = view.findViewById(R.id.spInterval)
        spHabit = view.findViewById(R.id.spHabit)
        spHabitInterval = view.findViewById(R.id.spHabitInterval)
        btnQuickReminder = view.findViewById(R.id.btnQuickReminder)
        tvReminderStatus = view.findViewById(R.id.tvReminderStatus)
        tvHydrationStatus = view.findViewById(R.id.tvHydrationStatus)
        btnSetHydrationReminder = view.findViewById(R.id.btnSetHydrationReminder)

        setupIntervalSelector()
        setupHabitSelector()
        setupHabitIntervalSelector()
        setupHydrationReminderButton()
        setupQuickReminder()

        updateReminderStatus()
        updateHydrationStatus()

        // Load saved state
        isHydrationReminderActive = preferencesManager.isHydrationEnabled()
        isHabitReminderActive = preferencesManager.isHabitReminderEnabled()

        // Mark initialization complete after a short delay
        view.postDelayed({
            isInitializing = false
        }, 500)
    }

    private fun setupIntervalSelector() {
        val intervals = arrayOf("1 minute", "30 minutes", "1 hour", "2 hours", "3 hours")

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intervals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spInterval.adapter = adapter

        // Load saved interval
        val savedInterval = preferencesManager.getHydrationInterval()
        val position = when (savedInterval) {
            1 -> 0
            30 -> 1
            60 -> 2
            120 -> 3
            180 -> 4
            else -> 2
        }
        spInterval.setSelection(position, false) // false prevents triggering listener

        spInterval.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!isInitializing) {
                    val intervalMinutes = when (position) {
                        0 -> 1
                        1 -> 30
                        2 -> 60
                        3 -> 120
                        4 -> 180
                        else -> 60
                    }
                    preferencesManager.setHydrationInterval(intervalMinutes)
                    updateHydrationStatus()

                    // Only reschedule if reminder is already active
                    if (isHydrationReminderActive) {
                        scheduleHydrationReminder(intervalMinutes)
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupHabitSelector() {
        val habits = preferencesManager.getHabits()
        val habitNames = if (habits.isNotEmpty()) {
            habits.map { it.name }
        } else {
            listOf("No habits available")
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, habitNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spHabit.adapter = adapter

        spHabit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!isInitializing) {
                    selectedHabit = habitNames[position]
                    updateReminderStatus()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Set default selection
        if (habitNames.isNotEmpty() && habitNames[0] != "No habits available") {
            selectedHabit = habitNames[0]
        }
    }

    private fun setupHabitIntervalSelector() {
        val intervals = arrayOf("1 minute", "15 minutes", "30 minutes", "1 hour", "2 hours", "3 hours")

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intervals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spHabitInterval.adapter = adapter

        // Load saved habit interval
        val savedInterval = preferencesManager.getHabitReminderInterval()
        val position = when (savedInterval) {
            1 -> 0
            15 -> 1
            30 -> 2
            60 -> 3
            120 -> 4
            180 -> 5
            else -> 1 // default to 15 minutes
        }
        spHabitInterval.setSelection(position, false)

        spHabitInterval.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!isInitializing) {
                    val intervalMinutes = when (position) {
                        0 -> 1
                        1 -> 15
                        2 -> 30
                        3 -> 60
                        4 -> 120
                        5 -> 180
                        else -> 15
                    }
                    preferencesManager.setHabitReminderInterval(intervalMinutes)

                    // Update status text immediately
                    updateReminderStatus()

                    // Only reschedule if reminder is already active
                    if (isHabitReminderActive && selectedHabit.isNotEmpty()) {
                        scheduleHabitReminder(intervalMinutes)
                        showAlert("Habit reminder interval updated to ${getIntervalText(intervalMinutes)}")
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun getIntervalText(minutes: Int): String {
        return when (minutes) {
            1 -> "1 minute"
            15 -> "15 minutes"
            30 -> "30 minutes"
            60 -> "1 hour"
            120 -> "2 hours"
            180 -> "3 hours"
            else -> "$minutes minutes"
        }
    }

    private fun setupHydrationReminderButton() {
        btnSetHydrationReminder.setOnClickListener {
            if (!isHydrationReminderActive) {
                // Start hydration reminder
                val intervalMinutes = when (spInterval.selectedItemPosition) {
                    0 -> 1
                    1 -> 30
                    2 -> 60
                    3 -> 120
                    4 -> 180
                    else -> 60
                }
                scheduleHydrationReminder(intervalMinutes)
                isHydrationReminderActive = true
                preferencesManager.setHydrationEnabled(true)
                btnSetHydrationReminder.text = "Stop Hydration Reminder"
                btnSetHydrationReminder.setBackgroundColor(resources.getColor(R.color.error, null))
                showAlert("Hydration reminder started!")
            } else {
                // Stop hydration reminder
                cancelHydrationReminder()
                isHydrationReminderActive = false
                preferencesManager.setHydrationEnabled(false)
                btnSetHydrationReminder.text = "Start Hydration Reminder"
                btnSetHydrationReminder.setBackgroundColor(resources.getColor(R.color.primary_dark, null))
                showAlert("Hydration reminder stopped")
            }
            updateHydrationStatus()
        }

        // Set initial button state
        if (isHydrationReminderActive) {
            btnSetHydrationReminder.text = "Stop Hydration Reminder"
            btnSetHydrationReminder.setBackgroundColor(resources.getColor(R.color.error, null))
        }
    }

    private fun setupQuickReminder() {
        btnQuickReminder.setOnClickListener {
            if (selectedHabit.isEmpty() || selectedHabit == "No habits available") {
                showAlert("Please create a habit first before setting reminders")
                return@setOnClickListener
            }

            if (!isHabitReminderActive) {
                // Start habit reminder
                val intervalMinutes = when (spHabitInterval.selectedItemPosition) {
                    0 -> 1
                    1 -> 15
                    2 -> 30
                    3 -> 60
                    4 -> 120
                    5 -> 180
                    else -> 15
                }
                scheduleHabitReminder(intervalMinutes)
                isHabitReminderActive = true
                preferencesManager.setHabitReminderEnabled(true)
                preferencesManager.saveActiveHabitReminder(selectedHabit)
                btnQuickReminder.text = "Stop Habit Reminder"
                btnQuickReminder.setBackgroundColor(resources.getColor(R.color.error, null))
                showAlert("Habit reminder started for: $selectedHabit")
            } else {
                // Stop habit reminder
                cancelHabitReminder()
                isHabitReminderActive = false
                preferencesManager.setHabitReminderEnabled(false)
                preferencesManager.saveActiveHabitReminder("")
                btnQuickReminder.text = "Start Habit Reminder"
                btnQuickReminder.setBackgroundColor(resources.getColor(R.color.primary_light, null))
                showAlert("Habit reminder stopped")
            }
            updateReminderStatus()
        }

        // Set initial button state
        if (isHabitReminderActive) {
            btnQuickReminder.text = "Stop Habit Reminder"
            btnQuickReminder.setBackgroundColor(resources.getColor(R.color.error, null))
        }
    }

    private fun scheduleHabitReminder(intervalMinutes: Int) {
        if (selectedHabit.isEmpty() || selectedHabit == "No habits available") {
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        // Pass habit name to the worker
        val data = androidx.work.Data.Builder()
            .putString("habit_name", selectedHabit)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<HabitReminderWorker>(
            intervalMinutes.toLong(), TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setInputData(data)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "habit_reminder",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun cancelHabitReminder() {
        workManager.cancelUniqueWork("habit_reminder")
    }

    private fun scheduleHydrationReminder(intervalMinutes: Int) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val hydrationWork = PeriodicWorkRequestBuilder<HydrationWorker>(
            intervalMinutes.toLong(), TimeUnit.MINUTES
        ).setConstraints(constraints).build()

        workManager.enqueueUniquePeriodicWork(
            "hydration_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            hydrationWork
        )
    }

    private fun cancelHydrationReminder() {
        workManager.cancelUniqueWork("hydration_reminder")
    }

    private fun updateReminderStatus() {
        val intervalMinutes = when (spHabitInterval.selectedItemPosition) {
            0 -> 1
            1 -> 15
            2 -> 30
            3 -> 60
            4 -> 120
            5 -> 180
            else -> 15
        }

        val intervalText = getIntervalText(intervalMinutes)

        if (isHabitReminderActive && selectedHabit.isNotEmpty() && selectedHabit != "No habits available") {
            tvReminderStatus.text = "✅ Active habit reminder:\n\"$selectedHabit\"\n(Every $intervalText)"
            tvReminderStatus.setBackgroundColor(resources.getColor(R.color.success, null))
            tvReminderStatus.setTextColor(resources.getColor(R.color.text_primary, null))
        } else {
            tvReminderStatus.text = "⚠️ Habit reminders are OFF. Select habit, interval, and click 'Start' to enable."
            tvReminderStatus.setBackgroundColor(resources.getColor(R.color.warning, null))
            tvReminderStatus.setTextColor(resources.getColor(R.color.text_primary, null))
        }
    }

    private fun updateHydrationStatus() {
        val selectedPosition = spInterval.selectedItemPosition
        val intervalText = when (selectedPosition) {
            0 -> "1 minute"
            1 -> "30 minutes"
            2 -> "1 hour"
            3 -> "2 hours"
            4 -> "3 hours"
            else -> "1 hour"
        }

        if (isHydrationReminderActive) {
            tvHydrationStatus.text = "✅ Hydration reminders active for every $intervalText"
            tvHydrationStatus.setBackgroundColor(resources.getColor(R.color.success, null))
            tvHydrationStatus.setTextColor(resources.getColor(R.color.text_primary, null))
        } else {
            tvHydrationStatus.text = "⚠¸ Hydration reminders are OFF. Select interval and click 'Start' to enable."
            tvHydrationStatus.setBackgroundColor(resources.getColor(R.color.warning, null))
            tvHydrationStatus.setTextColor(resources.getColor(R.color.text_primary, null))
        }
    }

    private fun showAlert(message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Reminder")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}