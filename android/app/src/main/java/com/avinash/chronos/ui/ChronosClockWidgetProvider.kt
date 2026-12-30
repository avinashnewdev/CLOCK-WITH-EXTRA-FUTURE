package com.avinash.chronos.ui

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.avinash.chronos.MainActivity
import com.avinash.chronos.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChronosClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.chronos_clock_widget)
            views.setTextViewText(R.id.widget_date, SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date()))
            val launch = Intent(context, MainActivity::class.java)
            val pi = android.app.PendingIntent.getActivity(context, 0, launch,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_clock, pi)
            manager.updateAppWidget(id, views)
        }
    }
}
