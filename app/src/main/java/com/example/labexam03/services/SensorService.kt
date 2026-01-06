package com.example.labexam03.services

import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.widget.Toast
import com.example.labexam03.utils.PreferencesManager

class SensorService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var preferencesManager: PreferencesManager

    // Step counter variables
    private var stepSensor: Sensor? = null
    private var initialSteps = 0f

    // Shake detection variables
    private var accelerometer: Sensor? = null
    private var lastUpdate: Long = 0
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private val shakeThreshold = 800

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        preferencesManager = PreferencesManager(this)

        setupStepCounter()
        setupShakeDetection()
    }

    private fun setupStepCounter() {
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun setupShakeDetection() {
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    // Corrected method name - should be onSensorChanged, not onSensorEvent
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (event.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> handleStepCount(event.values[0])
                Sensor.TYPE_ACCELEROMETER -> detectShake(event)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Optional: Handle accuracy changes if needed
    }

    private fun handleStepCount(steps: Float) {
        if (initialSteps == 0f) {
            initialSteps = steps
        }

        val currentSteps = (steps - initialSteps).toInt()
        preferencesManager.saveStepCount(currentSteps)

        // Update step-based habits automatically
        updateStepHabits(currentSteps)
    }

    private fun updateStepHabits(currentSteps: Int) {
        val habits = preferencesManager.getHabits().toMutableList()
        var updated = false

        habits.forEachIndexed { index, habit ->
            if (habit.name.contains("step", ignoreCase = true) ||
                habit.name.contains("walk", ignoreCase = true)) {
                val updatedHabit = habit.copy(currentCount = currentSteps.coerceAtMost(habit.targetCount))
                habits[index] = updatedHabit
                updated = true
            }
        }

        if (updated) {
            preferencesManager.saveHabits(habits)

            // Update widget if step habit was updated
            updateWidget()
        }
    }

    private fun detectShake(event: SensorEvent) {
        val currentTime = System.currentTimeMillis()
        if ((currentTime - lastUpdate) > 100) {
            val timeDifference = (currentTime - lastUpdate)
            lastUpdate = currentTime

            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val speed = Math.abs(x + y + z - lastX - lastY - lastZ) / timeDifference * 10000

            if (speed > shakeThreshold) {
                // Shake detected - quick mood entry
                showQuickMoodDialog()
            }

            lastX = x
            lastY = y
            lastZ = z
        }
    }

    private fun showQuickMoodDialog() {
        // Since we're in a service, we can't show a dialog directly
        // Instead, we'll show a toast and add a quick mood entry
        Toast.makeText(this, "Shake detected! Quick mood entry added", Toast.LENGTH_SHORT).show()

        // Automatically add a "Shake" mood entry
        val moodEntry = com.example.labexam03.models.MoodEntry(
            moodEmoji = "🎯",
            note = "Quick entry via shake"
        )
        val currentEntries = preferencesManager.getMoodEntries().toMutableList()
        currentEntries.add(moodEntry)
        preferencesManager.saveMoodEntries(currentEntries)

        // Update widget
        updateWidget()
    }

    private fun updateWidget() {
        // This would update the widget if you have one
        // You can broadcast an intent to update the widget
        val updateIntent = Intent("UPDATE_WIDGET")
        sendBroadcast(updateIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}