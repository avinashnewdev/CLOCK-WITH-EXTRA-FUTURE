package com.avinash.chronos.ui

import com.avinash.chronos.alarm.TapClickSound

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import com.avinash.chronos.localization.ChronosLanguageProvider
import com.avinash.chronos.localization.ChronosText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.WidgetDesignItem

class WidgetConfigActivity : ComponentActivity() {
    private var widgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(Activity.RESULT_CANCELED)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        val provider = ComponentName(this, ChronosClockWidgetProvider::class.java)
        if (widgetId !in AppWidgetManager.getInstance(this).getAppWidgetIds(provider)) {
            finish()
            return
        }

        val savedDesigns = LocalStore.widgetDesigns(this)
        val designs = if (savedDesigns.isEmpty()) {
            listOf(WidgetDesignItem(id = 0L, type = "digital"))
        } else savedDesigns
        val preferences = getSharedPreferences(ChronosClockWidgetProvider.PREFERENCES, MODE_PRIVATE)
        val currentId = preferences.getLong(ChronosClockWidgetProvider.designKey(widgetId), designs.first().id)

        setContent {
            ChronosLanguageProvider(language = LocalStore.getString(this, "language", "hi")) {
                MaterialTheme {
                    WidgetConfigScreen(
                    designs = designs,
                    initialSelection = currentId,
                    onCancel = { finish() },
                    onConfirm = { designId ->
                        preferences.edit()
                            .putLong(ChronosClockWidgetProvider.designKey(widgetId), designId)
                            .apply()
                        AppWidgetManager.getInstance(this).updateAppWidget(
                            widgetId,
                            ChronosClockWidgetProvider.createRemoteViews(this, widgetId)
                        )
                        setResult(
                            Activity.RESULT_OK,
                            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                        )
                        finish()
                    }
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetConfigScreen(
    designs: List<WidgetDesignItem>,
    initialSelection: Long,
    onCancel: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var selectedId by remember { mutableStateOf(
        designs.firstOrNull { it.id == initialSelection }?.id ?: designs.first().id
    ) }
    val selected = designs.firstOrNull { it.id == selectedId } ?: designs.first()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFECEBE7)
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Configure FITCLOCK widget", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFF151515))
            Text("Choose one of your saved widget designs for this home-screen instance.",
                color = Color(0xFF77756F), fontSize = 13.sp)

            designs.forEach { design ->
                val isSelected = design.id == selectedId
                val bg = runCatching { Color(android.graphics.Color.parseColor(design.background)) }.getOrDefault(Color.White)
                val fg = runCatching { Color(android.graphics.Color.parseColor(design.textColor)) }.getOrDefault(Color.DarkGray)
                val fontFamily = when (design.font) {
                    "Georgia" -> FontFamily.Serif
                    "monospace" -> FontFamily.Monospace
                    "system-ui" -> FontFamily.Default
                    else -> FontFamily.SansSerif
                }
                val fontWeight = when (design.fontWeight) {
                    200 -> FontWeight.ExtraLight
                    300 -> FontWeight.Light
                    500 -> FontWeight.Medium
                    700 -> FontWeight.Bold
                    else -> FontWeight.Normal
                }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { TapClickSound.play(); selectedId = design.id },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFF2601F)) else null
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { TapClickSound.play(); selectedId = design.id })
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "#${design.id} · ${design.type.replaceFirstChar(Char::uppercase)} · ${design.size}",
                                color = Color(0xFF151515), fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                            )
                            Surface(
                                color = bg.copy(alpha = design.backgroundAlpha.coerceIn(0, 100) / 100f),
                                shape = RoundedCornerShape(design.radius.coerceIn(0, 48).dp),
                                border = if (design.borderWidth > 0) androidx.compose.foundation.BorderStroke(
                                    design.borderWidth.coerceIn(1, 4).dp,
                                    runCatching { Color(android.graphics.Color.parseColor(design.borderColor)) }.getOrDefault(Color.Black)
                                ) else null
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        when (design.type) {
                                            "date" -> "Wed, 30 Dec"
                                            "alarm" -> "Next alarm"
                                            "timer" -> "Timer"
                                            "stopwatch" -> "Stopwatch"
                                            "steps", "fitness" -> "8,000"
                                            "battery" -> "Battery"
                                            "world" -> "World clock"
                                            else -> "10:45"
                                        },
                                        color = fg,
                                        fontSize = design.fontSize.coerceIn(16, 48).sp,
                                        fontWeight = fontWeight,
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        when (design.type) {
                                            "clockdate" -> "Wed, 30 Dec"
                                            "clockwx" -> "Weather"
                                            "steps" -> "Daily goal · 8,000"
                                            "fitness" -> "2.40 km"
                                            else -> design.tapAction.replaceFirstChar(Char::uppercase)
                                        },
                                        color = fg.copy(alpha = .75f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.size(2.dp))
            Button(
                onClick = { TapClickSound.play(); onConfirm(selectedId) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add widget") }
            TextButton(onClick = { TapClickSound.play(); onCancel() }, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}
