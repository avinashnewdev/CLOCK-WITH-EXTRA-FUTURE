package com.avinash.chronos.ui.glance

import android.content.Context
import android.graphics.Color as AndroidColor
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.avinash.chronos.MainActivity
import com.avinash.chronos.R
import com.avinash.chronos.data.LocalStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Glance layout with TextClock interoperability for live time updates. */
class FitClockGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val preferences = context.getSharedPreferences("chronos_native_v1", Context.MODE_PRIVATE)
        val isDark = preferences.getString("theme", "light") == "dark"
        val backgroundColor = if (isDark) Color(0xFF1C1C1B) else Color(0xFFF7F6F3)
        val textColor = if (isDark) AndroidColor.parseColor("#F3F2EE") else AndroidColor.parseColor("#151515")
        val mutedColor = if (isDark) AndroidColor.parseColor("#A5A39D") else AndroidColor.parseColor("#77756E")
        val accentColor = runCatching {
            AndroidColor.parseColor(preferences.getString("accent", "#F2601F") ?: "#F2601F")
        }.getOrDefault(AndroidColor.parseColor("#F2601F"))
        val format24 = preferences.getString("clockFormat", "12") == "24"
        val showSeconds = preferences.getBoolean("clockSeconds", false)
        val timePattern = when {
            format24 && showSeconds -> "HH:mm:ss"
            format24 -> "HH:mm"
            showSeconds -> "h:mm:ss a"
            else -> "h:mm a"
        }
        val dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
        val enabledAlarms = runCatching { LocalStore.alarms(context).count { it.enabled } }.getOrDefault(0)
        val liveClock = RemoteViews(context.packageName, R.layout.fitclock_glance_live_clock).apply {
            setCharSequence(R.id.fitclock_glance_live_clock, "setFormat12Hour", timePattern)
            setCharSequence(R.id.fitclock_glance_live_clock, "setFormat24Hour", timePattern)
            setTextColor(R.id.fitclock_glance_live_clock, textColor)
            setTextViewTextSize(R.id.fitclock_glance_live_clock, android.util.TypedValue.COMPLEX_UNIT_SP, if (showSeconds) 27f else 33f)
        }

        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(backgroundColor))
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Text("FITCLOCK", style = TextStyle(color = ColorProvider(Color(accentColor)), fontSize = 10.sp))
                AndroidRemoteViews(liveClock, modifier = GlanceModifier.fillMaxWidth().height(54.dp))
                Text(dateText, style = TextStyle(color = ColorProvider(Color(mutedColor)), fontSize = 11.sp))
                Text("Active alarms: $enabledAlarms", style = TextStyle(color = ColorProvider(Color(mutedColor)), fontSize = 11.sp))
                Button("Open Clock", onClick = actionStartActivity<MainActivity>(), modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }
}

class FitClockGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FitClockGlanceWidget()
}
