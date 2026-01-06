package com.example.labexam03.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.labexam03.models.Habit
import com.example.labexam03.models.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class PreferencesManager(context: Context) {
    private val sharedPref: SharedPreferences = context.getSharedPreferences("wellness_app", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Habits management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPref.edit().putString("habits", json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = sharedPref.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Mood entries management
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        sharedPref.edit().putString("mood_entries", json).apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val json = sharedPref.getString("mood_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Hydration settings
    fun setHydrationInterval(intervalMinutes: Int) {
        sharedPref.edit().putInt("hydration_interval", intervalMinutes).apply()
    }

    fun getHydrationInterval(): Int {
        return sharedPref.getInt("hydration_interval", 60) // default 60 minutes
    }

    fun setHydrationEnabled(enabled: Boolean) {
        sharedPref.edit().putBoolean("hydration_enabled", enabled).apply()
    }

    fun isHydrationEnabled(): Boolean {
        return sharedPref.getBoolean("hydration_enabled", false)
    }

    // Habit reminder settings
    fun setHabitReminderInterval(intervalMinutes: Int) {
        sharedPref.edit().putInt("habit_reminder_interval", intervalMinutes).apply()
    }

    fun getHabitReminderInterval(): Int {
        return sharedPref.getInt("habit_reminder_interval", 15) // default 15 minutes
    }

    fun setHabitReminderEnabled(enabled: Boolean) {
        sharedPref.edit().putBoolean("habit_reminder_enabled", enabled).apply()
    }

    fun isHabitReminderEnabled(): Boolean {
        return sharedPref.getBoolean("habit_reminder_enabled", false)
    }

    fun saveActiveHabitReminder(habitName: String) {
        sharedPref.edit().putString("active_habit_reminder", habitName).apply()
    }

    fun getActiveHabitReminder(): String {
        return sharedPref.getString("active_habit_reminder", "") ?: ""
    }

    // Step counter
    fun saveStepCount(steps: Int) {
        sharedPref.edit().putInt("step_count", steps).apply()
    }

    fun getStepCount(): Int {
        return sharedPref.getInt("step_count", 0)
    }

    // User Authentication Methods
    fun saveUserData(name: String, email: String, password: String) {
        sharedPref.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_password", password)
            putBoolean("user_registered", true)
            apply()
        }
    }

    fun getUserName(): String {
        return sharedPref.getString("user_name", "") ?: ""
    }

    fun getUserEmail(): String {
        return sharedPref.getString("user_email", "") ?: ""
    }

    fun getUserPassword(): String {
        return sharedPref.getString("user_password", "") ?: ""
    }

    fun isUserRegistered(): Boolean {
        return sharedPref.getBoolean("user_registered", false)
    }

    fun setLoggedIn(isLoggedIn: Boolean) {
        sharedPref.edit().putBoolean("is_logged_in", isLoggedIn).apply()
    }

    fun isLoggedIn(): Boolean {
        return sharedPref.getBoolean("is_logged_in", false)
    }

    fun logout() {
        sharedPref.edit().putBoolean("is_logged_in", false).apply()
    }

    fun clearAllUserData() {
        sharedPref.edit().clear().apply()
    }
}