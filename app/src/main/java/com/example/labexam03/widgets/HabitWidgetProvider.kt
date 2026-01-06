// widgets/HabitWidgetProvider.kt
package com.example.labexam03.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.labexam03.R
import com.example.labexam03.utils.PreferencesManager

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val preferencesManager = PreferencesManager(context)
        val habits = preferencesManager.getHabits()

        val views = RemoteViews(context.packageName, R.layout.widget_habits)

        if (habits.isEmpty()) {
            views.setTextViewText(R.id.widgetTitle, "No Habits Today")
            views.setTextViewText(R.id.widgetProgress, "Add some habits!")
            views.setProgressBar(R.id.widgetProgressBar, 100, 0, false)
        } else {
            val totalHabits = habits.size
            val completedHabits = habits.count { it.currentCount >= it.targetCount }
            val completionPercentage = if (totalHabits > 0) {
                (completedHabits * 100) / totalHabits
            } else 0

            views.setTextViewText(R.id.widgetTitle, "Today's Progress")
            views.setTextViewText(R.id.widgetProgress, "$completedHabits/$totalHabits habits completed")
            views.setProgressBar(R.id.widgetProgressBar, 100, completionPercentage, false)
            views.setTextViewText(R.id.widgetPercentage, "$completionPercentage%")
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}