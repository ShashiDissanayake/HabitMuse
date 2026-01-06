package com.example.labexam03

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.labexam03.adapters.ViewPagerAdapter
import com.example.labexam03.fragments.*
import com.example.labexam03.services.SensorService
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var bottomNavigation: BottomNavigationView

    private val NOTIFICATION_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewPager = findViewById(R.id.viewPager)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupViewPager()
        setupNavigation()
        requestNotificationPermission()
        startSensorService()
    }

    private fun setupViewPager() {
        val adapter = ViewPagerAdapter(this)
        adapter.addFragment(HomeFragment(), "Home")
        adapter.addFragment(HabitsFragment(), "Habits")
        adapter.addFragment(MoodJournalFragment(), "Mood")
        adapter.addFragment(HydrationFragment(), "Hydration")
        adapter.addFragment(MoodChartFragment(), "Charts")

        viewPager.adapter = adapter
        viewPager.isUserInputEnabled = false
    }

    private fun setupNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> viewPager.currentItem = 0
                R.id.nav_habits -> viewPager.currentItem = 1
                R.id.nav_mood -> viewPager.currentItem = 2
                R.id.nav_hydration -> viewPager.currentItem = 3
                R.id.nav_charts -> viewPager.currentItem = 4
            }
            true
        }
    }

    private fun requestNotificationPermission() {
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Notification permission denied. Reminders won't work.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun startSensorService() {
        val intent = Intent(this, SensorService::class.java)
        startService(intent)
    }
}