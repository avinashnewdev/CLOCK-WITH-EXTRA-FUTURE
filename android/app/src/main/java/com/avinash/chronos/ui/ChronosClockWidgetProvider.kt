package com.avinash.chronos.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.avinash.chronos.MainActivity
import com.avinash.chronos.R
import com.avinash.chronos.alarm.AlarmScheduler
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.WidgetDesignItem
import com.avinash.chronos.localization.localizeChronosText
import com.avinash.chronos.steps.StepTrackingService
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class ChronosClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> manager.updateAppWidget(id, createRemoteViews(context, id)) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        prefs.edit().apply { appWidgetIds.forEach { remove(designKey(it)) } }.apply()
        super.onDeleted(context, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        manager.updateAppWidget(appWidgetId, createRemoteViews(context, appWidgetId))
        super.onAppWidgetOptionsChanged(context, manager, appWidgetId, newOptions)
    }

    companion object {
        const val PREFERENCES = "fitclock_home_widgets"
        fun designKey(appWidgetId: Int) = "design_$appWidgetId"

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, ChronosClockWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(provider)
            if (ids.isNotEmpty()) ChronosClockWidgetProvider().onUpdate(context, manager, ids)
        }

        fun createRemoteViews(context: Context, appWidgetId: Int): RemoteViews {
            val prefs = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val designId = prefs.getLong(designKey(appWidgetId), 0L)
            val design = LocalStore.widgetDesigns(context).firstOrNull { it.id == designId }
                ?: WidgetDesignItem(id = 0L)

            val views = RemoteViews(context.packageName, R.layout.chronos_clock_widget)
            val now = System.currentTimeMillis()
            val dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(now))
            val clock24 = if (design.showSeconds) "HH:mm:ss" else "HH:mm"
            val clock12 = if (design.showSeconds) "h:mm:ss a" else "h:mm a"
            views.setCharSequence(R.id.widget_clock, "setFormat12Hour", clock12)
            views.setCharSequence(R.id.widget_clock, "setFormat24Hour", clock24)

            val clockDesign = design.type in listOf("digital", "analog", "clockdate", "clockwx")
            val useAnalog = clockDesign && design.design == "analog"
            views.setViewVisibility(R.id.widget_clock, if (clockDesign && !useAnalog) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_analog, if (useAnalog) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_primary, if (clockDesign) View.GONE else View.VISIBLE)

            val primary: String
            var secondary = ""
            when (design.type) {
                "digital", "analog" -> {
                    primary = ""
                    if (design.showDate) secondary = dateText
                }
                "date" -> {
                    primary = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(now))
                }
                "clockdate" -> {
                    primary = ""
                    if (design.showDate) secondary = dateText
                }
                "clockwx" -> {
                    primary = ""
                    if (design.showWeather) secondary = "Weather · open FITCLOCK"
                }
                "alarm" -> {
                    primary = "Next alarm"
                    val next = LocalStore.alarms(context)
                        .filter { it.enabled }
                        .mapNotNull { alarm -> AlarmScheduler.nextTriggerMillis(alarm, now)?.let { it to alarm } }
                        .minByOrNull { it.first }
                    secondary = next?.let { (at, alarm) ->
                        "${SimpleDateFormat("EEE h:mm a", Locale.getDefault()).format(Date(at))} · ${alarm.label}"
                    } ?: "No alarm scheduled"
                }
                "timer" -> {
                    val timer = LocalStore.timers(context).firstOrNull { it.running }
                    primary = timer?.let { formatDuration((it.endAtMs - now).coerceAtLeast(0L)) } ?: "No timer"
                    secondary = timer?.label ?: "No active timer"
                }
                "stopwatch" -> {
                    primary = formatStopwatch(LocalStore.stopwatchDraftElapsed(context))
                    secondary = "Stopwatch"
                }
                "steps" -> {
                    val steps = LocalStore.getLong(context, StepTrackingService.KEY_DAILY, 0L)
                    val goal = LocalStore.getString(context, "goal", "8000")
                    primary = steps.toString()
                    secondary = "Daily goal · $goal"
                }
                "fitness" -> {
                    val steps = LocalStore.getLong(context, StepTrackingService.KEY_DAILY, 0L)
                    val height = LocalStore.getString(context, "height", "170").toDoubleOrNull() ?: 170.0
                    val km = steps * height * 0.415 / 100000.0
                    primary = steps.toString()
                    secondary = String.format(Locale.getDefault(), "%.2f km · estimated", km)
                }
                "battery" -> {
                    val battery = runCatching {
                        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    }.getOrNull()
                    val level = battery?.getIntExtra("level", -1) ?: -1
                    val scale = battery?.getIntExtra("scale", -1) ?: -1
                    primary = if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "Unavailable"
                    secondary = "Phone battery"
                }
                "world" -> {
                    val cities = LocalStore.worldCities(context).take(3)
                    primary = cities.take(2).joinToString("   ") { zone ->
                        runCatching {
                            ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), ZoneId.of(zone))
                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                        }.getOrDefault("--:--")
                    }
                    secondary = cities.take(2).joinToString(" · ") { worldCityName(it) }
                }
                else -> {
                    primary = SimpleDateFormat(clock12, Locale.getDefault()).format(Date(now))
                }
            }

            val localizedPrimary = localizeChronosText(context, primary)
            val localizedSecondary = localizeChronosText(context, secondary)
            views.setTextViewText(R.id.widget_primary, localizedPrimary)
            views.setTextViewText(R.id.widget_date, localizedSecondary)
            views.setViewVisibility(R.id.widget_date, if (localizedSecondary.isBlank()) View.GONE else View.VISIBLE)
            val accessibilitySummary = listOf(localizedPrimary, localizedSecondary)
                .filter { it.isNotBlank() }
                .joinToString(separator = ". ")
            views.setContentDescription(R.id.widget_root, accessibilitySummary)

            val textColor = parseColor(design.textColor, Color.DKGRAY)
            views.setTextColor(R.id.widget_clock, textColor)
            views.setTextColor(R.id.widget_primary, textColor)
            views.setTextColor(R.id.widget_date, textColor)
            val mainSize = when (design.size) {
                "S" -> (design.fontSize * 0.68f).coerceIn(16f, 36f)
                "L" -> (design.fontSize * 1.12f).coerceIn(22f, 64f)
                else -> design.fontSize.coerceIn(18, 52).toFloat()
            }
            views.setTextViewTextSize(R.id.widget_clock, 2, mainSize)
            views.setTextViewTextSize(R.id.widget_primary, 2, mainSize)
            views.setTextViewTextSize(R.id.widget_date, 2, if (design.size == "S") 10f else 12f)

            val bg = parseColor(design.background, Color.WHITE)
            val alpha = design.backgroundAlpha.coerceIn(0, 100) * 255 / 100
            val backgroundWithAlpha = Color.argb(alpha, Color.red(bg), Color.green(bg), Color.blue(bg))
            val imageBitmap = decodeWidgetBackground(context, design.backgroundImageUri)
            views.setInt(R.id.widget_root, "setBackgroundColor", if (imageBitmap == null) backgroundWithAlpha else bg)
            if (imageBitmap != null) {
                views.setImageViewBitmap(R.id.widget_background, imageBitmap)
                views.setInt(R.id.widget_background, "setImageAlpha", alpha)
                views.setViewVisibility(R.id.widget_background, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_background, View.GONE)
            }
            views.setInt(
                R.id.widget_content,
                "setOrientation",
                if (design.layout == "row") android.widget.LinearLayout.HORIZONTAL else android.widget.LinearLayout.VERTICAL
            )
            val padding = (if (design.size == "S") 8f else if (design.size == "L") 18f else 14f) *
                context.resources.displayMetrics.density
            views.setViewPadding(R.id.widget_content, padding.toInt(), padding.toInt(), padding.toInt(), padding.toInt())

            val launch = Intent(context, MainActivity::class.java).apply {
                val (tab, page) = when (design.tapAction) {
                    "alarm" -> "Clock" to "Alarm"
                    "timer" -> "Clock" to "Timer"
                    "sw" -> "Clock" to "Stopwatch"
                    "walk" -> "Health" to "Steps"
                    else -> "Clock" to "Clock"
                }
                putExtra("widget_tab", tab)
                putExtra("widget_page", page)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            val pending = PendingIntent.getActivity(
                context,
                appWidgetId,
                launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            views.setOnClickPendingIntent(R.id.widget_clock, pending)
            views.setOnClickPendingIntent(R.id.widget_primary, pending)
            return views
        }

        private fun decodeWidgetBackground(context: Context, uriValue: String): Bitmap? {
            if (uriValue.isBlank()) return null
            return runCatching {
                val uri = Uri.parse(uriValue)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                } ?: return null
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
                var sample = 1
                while (bounds.outWidth / sample > 640 || bounds.outHeight / sample > 640) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
            }.getOrNull()
        }

        private fun worldCityName(zone: String): String =
            zone.substringAfterLast('/').replace('_', ' ')

        private fun parseColor(value: String, fallback: Int): Int =
            runCatching { Color.parseColor(value) }.getOrDefault(fallback)

        private fun formatDuration(ms: Long): String {
            val totalSeconds = ms / 1000L
            return "%02d:%02d:%02d".format(
                totalSeconds / 3600L,
                (totalSeconds % 3600L) / 60L,
                totalSeconds % 60L
            )
        }

        private fun formatStopwatch(ms: Long): String = formatDuration(ms)
    }
}
