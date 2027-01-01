package com.avinash.chronos

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import android.net.Uri
import android.os.Build
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.VideoView
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import com.avinash.chronos.localization.ChronosLanguageProvider
import com.avinash.chronos.localization.ChronosManropeFontFamily
import com.avinash.chronos.localization.ChronosText as Text
import com.avinash.chronos.localization.localizeChronosText
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.avinash.chronos.health.HealthConnectRepository
import com.avinash.chronos.alarm.AlarmRingService
import com.avinash.chronos.alarm.AlarmScheduler
import com.avinash.chronos.alarm.TimerCountdownNotifications
import com.avinash.chronos.alarm.TimerAudioPreviewer
import com.avinash.chronos.alarm.GeneratedAlarmTunes
import com.avinash.chronos.alarm.TapClickSound
import com.avinash.chronos.alarm.RingingActivity
import com.avinash.chronos.calendar.EventScheduler
import com.avinash.chronos.calendar.CalendarProviderRepository
import com.avinash.chronos.data.AlarmHistoryItem
import com.avinash.chronos.data.AlarmItem
import com.avinash.chronos.data.CalendarEventItem
import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.HabitItem
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.SleepItem
import com.avinash.chronos.data.StopwatchResult
import com.avinash.chronos.data.ReminderItem
import com.avinash.chronos.data.HydrationSettings
import com.avinash.chronos.data.SleepScheduleSettings
import com.avinash.chronos.data.StepDayRecord
import com.avinash.chronos.sleep.SleepScheduleScheduler
import com.avinash.chronos.sleep.SleepSoundService
import com.avinash.chronos.walk.WalkTrackingService
import com.avinash.chronos.ui.ChronosClockWidgetProvider
import com.avinash.chronos.reminders.ReminderScheduler
import com.avinash.chronos.reminders.HabitReminderScheduler
import com.avinash.chronos.data.TimerItem
import com.avinash.chronos.data.WorkoutItem
import com.avinash.chronos.data.WorkoutSession
import com.avinash.chronos.data.WidgetDesignItem
import com.avinash.chronos.data.persistence.FitClockSettingsViewModel
import com.avinash.chronos.data.WalkRoutePoint
import com.avinash.chronos.data.WalkSessionSnapshot
import com.avinash.chronos.data.WalkHistoryItem
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.layer.LineLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.DefaultMapRuntime
import org.maplibre.compose.offline.DownloadProgress
import org.maplibre.compose.offline.DownloadStatus
import org.maplibre.compose.offline.OfflinePackDefinition
import org.maplibre.compose.offline.OfflineStorageState
import org.maplibre.compose.offline.offlineStorage
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.geojson.BoundingBox
import com.avinash.chronos.steps.StepTrackingService
import com.avinash.chronos.weather.WeatherRepository
import com.avinash.chronos.voice.VoiceCommand
import com.avinash.chronos.voice.VoiceCommandParser
import com.avinash.chronos.voice.StopwatchAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

private val AppBg = Color(0xFFECEBE7)
private val AppSurface = Color(0xFFF7F6F3)
private val AppInk = Color(0xFF151515)
private val AppMuted = Color(0xFF8A8880)
private val DefaultAccent = Color(0xFFF2601F)
private val GeneratedTuneChoices = listOf(
    "sunrise_bells" to "Sunrise Bells",
    "morning_walk" to "Morning Walk",
    "calm_waves" to "Calm Waves",
    "pulse_run" to "Pulse Run",
    "glass_drops" to "Glass Drops",
    "night_echo" to "Night Echo",
    "ocean_breeze" to "Ocean Breeze",
    "quick_step" to "Quick Step",
    "crystal_path" to "Crystal Path",
    "soft_landing" to "Soft Landing"
)
private val DarkBg = Color(0xFF121211)
private val DarkSurface = Color(0xFF1C1C1B)
private val DarkInk = Color(0xFFF3F2EE)

private val PreferredWorldCities = listOf(
    "Pune" to "Asia/Kolkata",
    "London" to "Europe/London",
    "New York" to "America/New_York",
    "Tokyo" to "Asia/Tokyo",
    "Sydney" to "Australia/Sydney",
    "Dubai" to "Asia/Dubai",
    "Berlin" to "Europe/Berlin",
    "Singapore" to "Asia/Singapore"
)
private val WorldCityOptions: List<Pair<String, String>> by lazy {
    val zones = ZoneId.getAvailableZoneIds()
    val featured = PreferredWorldCities.filter { it.second in zones }
    val featuredZones = featured.mapTo(hashSetOf()) { it.second }
    val remaining = zones.asSequence()
        .filter { zone ->
            zone.contains('/') &&
                !zone.startsWith("Etc/") &&
                !zone.startsWith("SystemV/") &&
                !zone.startsWith("posix/") &&
                !zone.startsWith("right/")
        }
        .filterNot { it in featuredZones }
        .map { zone -> zone.substringAfterLast('/').replace('_', ' ') to zone }
        .sortedWith(compareBy<Pair<String, String>> { it.first.lowercase(Locale.ROOT) }.thenBy { it.second })
        .toList()
    featured + remaining
}

private fun worldCityName(zone: String): String =
    WorldCityOptions.firstOrNull { it.second == zone }?.first
        ?: zone.substringAfterLast('/').replace('_', ' ')


private fun showLocalizedToast(context: Context, message: String, duration: Int) {
    Toast.makeText(context, localizeChronosText(context, message), duration).show()
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val settingsViewModel: FitClockSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val widgetLaunch = intent?.hasExtra("widget_tab") == true || intent?.hasExtra("widget_page") == true
        renderForIntent(intent, showStartupSplash = savedInstanceState == null && !widgetLaunch)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        renderForIntent(intent, showStartupSplash = false)
    }

    private fun renderForIntent(source: Intent?, showStartupSplash: Boolean) {
        val tab = source?.getStringExtra("widget_tab") ?: "Clock"
        val page = source?.getStringExtra("widget_page") ?: "Clock"
        setContent {
            ChronosApp(
                initialTab = tab,
                initialPage = page,
                showStartupSplash = showStartupSplash,
                settingsViewModel = settingsViewModel
            )
        }
    }

    override fun onResume() {
        super.onResume()
        val trackingEnabled = LocalStore.getBoolean(this, "tracking", false)
        val motionPrivacyEnabled = LocalStore.getBoolean(this, "privacyMotion", true)
        val recognitionGranted = Build.VERSION.SDK_INT < 29 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        if (CoreLogic.shouldRestoreStepTracking(trackingEnabled, motionPrivacyEnabled, recognitionGranted)) {
            runCatching {
                ContextCompat.startForegroundService(this, Intent(this, StepTrackingService::class.java))
            }
        }
        LocalStore.archiveStepDayIfNeeded(this)
        LocalStore.events(this).forEach { EventScheduler.schedule(this, it) }
        LocalStore.timers(this).filter { it.running && it.endAtMs > 0L }.forEach { timer ->
            AlarmScheduler.scheduleAt(this, timer.id, maxOf(timer.endAtMs, System.currentTimeMillis() + 1_000L), timer.label)
        }
        TimerCountdownNotifications.sync(this, LocalStore.timers(this))
        LocalStore.habits(this).forEach { HabitReminderScheduler.schedule(this, it) }
        LocalStore.reminders(this).filter { it.enabled }.forEach { ReminderScheduler.scheduleDaily(this, it) }
        val hydration = LocalStore.hydrationSettings(this)
        if (hydration.enabled) ReminderScheduler.scheduleHydration(this, hydration)
        SleepScheduleScheduler.rescheduleNextDay(this)
        ChronosClockWidgetProvider.refreshAll(this)
    }
}

@Composable
private fun ChronosApp(
    initialTab: String = "Clock",
    initialPage: String = "Clock",
    showStartupSplash: Boolean = false,
    settingsViewModel: FitClockSettingsViewModel
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var startupSplashVisible by remember { mutableStateOf(showStartupSplash) }
    val primaryTabs = listOf("Clock", "Calendar", "Health", "Habits", "Widgets", "Settings")
    val safeInitialTab = initialTab.takeIf { it in primaryTabs } ?: "Clock"
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val selectedTab = currentBackStackEntry?.arguments?.getString("primaryTab") ?: safeInitialTab
    fun navigateToPrimaryTab(tab: String) {
        if (tab !in primaryTabs || tab == selectedTab) return
        // All six tabs share one parameterized destination. Do not combine
        // launchSingleTop/restoreState here: Navigation can restore the previous
        // argument bundle for that shared destination, leaving the requested tab
        // uncomposed even though the bottom-nav click was accepted.
        navController.navigate("tab/$tab") {
            launchSingleTop = false
            restoreState = false
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = false
            }
        }
    }
    var clockPage by remember { mutableStateOf(if (safeInitialTab == "Clock") initialPage else "Clock") }
    var healthPage by remember { mutableStateOf(if (safeInitialTab == "Health") initialPage else "Steps") }
    var language by remember { mutableStateOf(LocalStore.getString(context, "language", "hi")) }
    var theme by remember { mutableStateOf(LocalStore.getString(context, "theme", "light")) }
    var accentHex by remember { mutableStateOf(LocalStore.getString(context, "accent", "#F2601F")) }
    var clockFont by remember { mutableStateOf(LocalStore.getString(context, "clockFont", "Manrope")) }
    var clockSize by remember { mutableIntStateOf(LocalStore.getInt(context, "clockSize", 64).coerceIn(40, 96)) }
    var clockDisplayMode by remember { mutableStateOf(LocalStore.getString(context, "clockDisplayMode", "digital")) }
    var analogStyle by remember { mutableIntStateOf(LocalStore.getInt(context, "analogStyle", 1).coerceIn(1, 3)) }
    var timeFormat by remember { mutableStateOf(LocalStore.getString(context, "clockFormat", "12")) }
    var showSeconds by remember { mutableStateOf(LocalStore.getBoolean(context, "clockSeconds", true)) }
    var emergencyMessage by remember { mutableStateOf(LocalStore.getString(context, "emergencyMessage", "")) }
    var emergencyContact by remember { mutableStateOf(LocalStore.getString(context, "emergencyContact", "")) }
    var batterySaver by remember { mutableStateOf(LocalStore.getBoolean(context, "batterySaver", false)) }
    var privacyMotion by remember { mutableStateOf(LocalStore.getBoolean(context, "privacyMotion", true)) }
    var privacyGps by remember { mutableStateOf(LocalStore.getBoolean(context, "privacyGps", true)) }
    var privacyWeather by remember { mutableStateOf(LocalStore.getBoolean(context, "privacyWeather", true)) }
    var privacyVoice by remember { mutableStateOf(LocalStore.getBoolean(context, "privacyVoice", true)) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var alarms by remember { mutableStateOf(LocalStore.alarms(context)) }
    var timers by remember { mutableStateOf(LocalStore.timers(context)) }
    var habits by remember { mutableStateOf(LocalStore.habits(context)) }
    var events by remember { mutableStateOf(LocalStore.events(context)) }
    var workouts by remember { mutableStateOf(LocalStore.workouts(context)) }
    var widgetDesigns by remember { mutableStateOf(LocalStore.widgetDesigns(context)) }
    var activeWorkout by remember { mutableStateOf(LocalStore.workoutSession(context)) }
    var sleepHistory by remember { mutableStateOf(LocalStore.sleepHistory(context)) }
    var sleepSettings by remember { mutableStateOf(LocalStore.sleepSchedule(context)) }
    var sleepSoundPlaying by remember { mutableStateOf(false) }
    var reminders by remember { mutableStateOf(LocalStore.reminders(context)) }
    var hydrationSettings by remember { mutableStateOf(LocalStore.hydrationSettings(context)) }
    var tracking by remember { mutableStateOf(LocalStore.getBoolean(context, "tracking", false)) }
    var stepCount by remember { mutableLongStateOf(LocalStore.mergedStepTotalForDate(context, LocalDate.now(), LocalStore.getLong(context, StepTrackingService.KEY_DAILY, 0L))) }
    var stepHistory by remember { mutableStateOf(LocalStore.stepHistory(context)) }
    var walkingSeconds by remember { mutableLongStateOf(LocalStore.getLong(context, "step_walk_seconds", 0L)) }
    var runningSeconds by remember { mutableLongStateOf(LocalStore.getLong(context, "step_run_seconds", 0L)) }
    var stepActivityState by remember { mutableStateOf(LocalStore.getString(context, "step_activity_state", "idle")) }
    var stepDetectorAvailable by remember { mutableStateOf(LocalStore.getBoolean(context, "step_detector_available", false)) }
    var stepFallbackActive by remember { mutableStateOf(LocalStore.getBoolean(context, "step_fallback_active", false)) }
    var inactivityReminderEnabled by remember { mutableStateOf(LocalStore.getBoolean(context, "inactivityReminderEnabled", false)) }
    var inactivityReminderMinutes by remember { mutableIntStateOf(LocalStore.getInt(context, "inactivityReminderMinutes", 60).coerceIn(30, 180)) }
    var healthConnectSteps by remember { mutableStateOf<Long?>(null) }
    var healthConnectHeartRate by remember { mutableStateOf<Long?>(null) }
    var healthConnectOxygenSaturation by remember { mutableStateOf<Double?>(null) }
    var healthConnectStatus by remember { mutableStateOf("Not connected") }
    var healthConnectBusy by remember { mutableStateOf(false) }
    var defaultTimerTone by remember { mutableStateOf(LocalStore.getString(context, "defaultTimerTone", "chime")) }
    var defaultTimerVibration by remember { mutableStateOf(LocalStore.getBoolean(context, "defaultTimerVibration", true)) }
    var defaultTimerVolume by remember { mutableIntStateOf(LocalStore.getInt(context, "defaultTimerVolume", 50)) }
    var defaultTimerDuration by remember { mutableIntStateOf(LocalStore.getInt(context, "defaultTimerDuration", 30)) }
    var timerHours by remember { mutableStateOf("0") }
    var timerMinutes by remember { mutableStateOf("5") }
    var timerSeconds by remember { mutableStateOf("0") }
    var timerTone by remember { mutableStateOf(LocalStore.getString(context, "timerFormTone", "def")) }
    var timerCustomAudioUri by remember { mutableStateOf(LocalStore.getString(context, "timerFormCustomAudioUri", "")) }
    var timerVibrationMode by remember { mutableStateOf(LocalStore.getString(context, "timerFormVibrationMode", "def")) }
    var timerVolume by remember { mutableIntStateOf(LocalStore.getInt(context, "timerFormVolume", defaultTimerVolume)) }
    var timerSoundDuration by remember { mutableIntStateOf(LocalStore.getInt(context, "timerFormDuration", -1)) }
    var timerRepeat by remember { mutableIntStateOf(0) }
    var focusWorkMinutes by remember { mutableIntStateOf(25) }
    var timerPresets by remember { mutableStateOf(LocalStore.timerPresets(context)) }
    var customPresetMinutes by remember { mutableStateOf("") }
    var stopwatchRunning by remember { mutableStateOf(false) }
    var stopwatchBase by remember { mutableLongStateOf(0L) }
    var stopwatchAccumulated by remember { mutableLongStateOf(LocalStore.stopwatchDraftElapsed(context)) }
    var stopwatchElapsed by remember { mutableLongStateOf(LocalStore.stopwatchDraftElapsed(context)) }
    var laps by remember { mutableStateOf(LocalStore.stopwatchDraftLaps(context)) }
    var stopwatchSaved by remember { mutableStateOf(LocalStore.stopwatchHistory(context)) }
    var showAlarmDialog by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitItem?>(null) }
    var showEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventItem?>(null) }
    var fullScreenClock by remember { mutableStateOf(false) }
    var nightMode by remember { mutableStateOf(false) }
    var weatherCity by remember { mutableStateOf(LocalStore.getString(context, "weatherCity", "Pune")) }
    var weatherText by remember { mutableStateOf("Weather has not been loaded") }
    var weatherForecastText by remember { mutableStateOf("") }
    var weatherBusy by remember { mutableStateOf(false) }
    var worldInput by remember { mutableStateOf("") }
    var worldCities by remember { mutableStateOf(LocalStore.worldCities(context)) }
    var newHabitName by remember { mutableStateOf("") }
    var newEventName by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var sleepStart by remember { mutableLongStateOf(LocalStore.getLong(context, "sleepStart", 0L)) }
    var bodyAge by remember { mutableStateOf(LocalStore.getString(context, "age", "25")) }
    var bodyHeight by remember { mutableStateOf(LocalStore.getString(context, "height", "170")) }
    var bodyWeight by remember { mutableStateOf(LocalStore.getString(context, "weight", "65")) }
    var dailyGoal by remember { mutableStateOf(LocalStore.getString(context, "goal", "8000")) }
    var breathMinutes by remember { mutableStateOf(1) }
    var breathRunning by remember { mutableStateOf(false) }
    var breathSeconds by remember { mutableLongStateOf(0L) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var pendingBackupUri by remember { mutableStateOf<Uri?>(null) }

    val appScope = rememberCoroutineScope()
    val loadHealthConnectVitals: () -> Unit = {
        appScope.launch {
            healthConnectBusy = true
            val result = runCatching { HealthConnectRepository.readTodayVitals(context) }
            result.onSuccess { vitals ->
                healthConnectSteps = vitals.steps
                healthConnectHeartRate = vitals.averageHeartRateBpm
                healthConnectOxygenSaturation = vitals.latestOxygenSaturationPercent
                healthConnectStatus = if (vitals.steps == null && vitals.averageHeartRateBpm == null &&
                    vitals.latestOxygenSaturationPercent == null
                ) "No permitted Health Connect records are available today."
                else "Updated from Health Connect"
            }.onFailure { error ->
                healthConnectStatus = error.message ?: "Unable to read Health Connect records."
            }
            healthConnectBusy = false
        }
    }
    val healthConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.intersect(HealthConnectRepository.readPermissions).isNotEmpty()) {
            healthConnectStatus = "Permission granted. Reading today's health records..."
            loadHealthConnectVitals()
        } else {
            healthConnectStatus = "Health data access was not granted. Phone step tracking remains separate."
            healthConnectBusy = false
        }
    }
    val connectHealthConnect: () -> Unit = {
        appScope.launch {
            when (HealthConnectRepository.sdkStatus(context)) {
                HealthConnectClient.SDK_AVAILABLE -> {
                    val permissionCheck = runCatching {
                        HealthConnectRepository.grantedReadPermissions(context)
                    }
                    permissionCheck.onSuccess { grantedPermissions ->
                        val missingPermissions = HealthConnectRepository.readPermissions - grantedPermissions
                        if (missingPermissions.isEmpty()) {
                            loadHealthConnectVitals()
                        } else {
                            healthConnectBusy = true
                            healthConnectStatus = "Choose which Health Connect records FITCLOCK may read."
                            healthConnectPermissionLauncher.launch(missingPermissions)
                        }
                    }.onFailure { error ->
                        healthConnectStatus = error.message ?: "Unable to check Health Connect permission."
                    }
                }
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                    healthConnectStatus = "Install or update Health Connect, then try again."
                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                        setPackage("com.android.vending")
                        data = Uri.parse(
                            "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
                        )
                        putExtra("overlay", true)
                        putExtra("callerId", context.packageName)
                    }
                    runCatching { context.startActivity(installIntent) }.onFailure {
                        healthConnectStatus = "Health Connect is missing or needs an update. Install it from Google Play."
                    }
                }
                else -> {
                    healthConnectStatus = "Health Connect is not available on this Android device."
                }
            }
        }
    }
    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = theme == "dark" || (theme == "system" && isSystemDark) || nightMode
    val accent = remember(accentHex) {
        try { Color(android.graphics.Color.parseColor(accentHex)) } catch (_: Exception) { DefaultAccent }
    }
    val colors = if (isDark) darkColorScheme(
        primary = accent, secondary = accent, background = DarkBg, surface = DarkSurface,
        onBackground = DarkInk, onSurface = DarkInk
    ) else lightColorScheme(
        primary = accent, secondary = accent, background = AppBg, surface = AppSurface,
        onBackground = AppInk, onSurface = AppInk
    )

    LaunchedEffect(Unit) {
        data class RefreshSnapshot(
            val atMs: Long,
            val steps: Long,
            val history: List<StepDayRecord>,
            val walkingSeconds: Long,
            val runningSeconds: Long,
            val activityState: String,
            val stepDetectorAvailable: Boolean,
            val stepFallbackActive: Boolean,
            val timers: List<TimerItem>
        )

        while (true) {
            // SharedPreferences JSON decoding and timer persistence must not run on
            // the UI thread. The one-second clock refresh used to parse step-minute
            // buckets and histories on main, causing thousands of skipped emulator
            // frames and starving navigation/instrumentation gestures.
            val snapshot = withContext(Dispatchers.IO) {
                val refreshedAt = System.currentTimeMillis()
                LocalStore.archiveStepDayIfNeeded(context)
                val refreshedSteps = LocalStore.mergedStepTotalForDate(
                    context,
                    LocalDate.now(),
                    LocalStore.getLong(context, StepTrackingService.KEY_DAILY, 0L)
                )
                val refreshedHistory = LocalStore.stepHistory(context)
                val refreshedWalkingSeconds = LocalStore.getLong(context, "step_walk_seconds", 0L)
                val refreshedRunningSeconds = LocalStore.getLong(context, "step_run_seconds", 0L)
                val refreshedActivityState = LocalStore.getString(context, "step_activity_state", "idle")
                val refreshedDetectorAvailable = LocalStore.getBoolean(context, "step_detector_available", false)
                val refreshedFallbackActive = LocalStore.getBoolean(context, "step_fallback_active", false)
                val storedTimers = LocalStore.timers(context)
                val refreshedTimers = storedTimers.map { timer ->
                    if (timer.running) {
                        val left = (timer.endAtMs - refreshedAt).coerceAtLeast(0L)
                        if (left == 0L) timer.copy(running = false, remainingMs = 0L)
                        else timer.copy(remainingMs = left)
                    } else timer
                }
                if (refreshedTimers != storedTimers) {
                    LocalStore.saveTimers(context, refreshedTimers)
                }
                RefreshSnapshot(
                    atMs = refreshedAt,
                    steps = refreshedSteps,
                    history = refreshedHistory,
                    walkingSeconds = refreshedWalkingSeconds,
                    runningSeconds = refreshedRunningSeconds,
                    activityState = refreshedActivityState,
                    stepDetectorAvailable = refreshedDetectorAvailable,
                    stepFallbackActive = refreshedFallbackActive,
                    timers = refreshedTimers
                )
            }

            now = snapshot.atMs
            stepCount = snapshot.steps
            stepHistory = snapshot.history
            walkingSeconds = snapshot.walkingSeconds
            runningSeconds = snapshot.runningSeconds
            stepActivityState = snapshot.activityState
            stepDetectorAvailable = snapshot.stepDetectorAvailable
            stepFallbackActive = snapshot.stepFallbackActive
            if (snapshot.timers != timers) timers = snapshot.timers
            delay(1000)
        }
    }
    LaunchedEffect(tracking, inactivityReminderEnabled, privacyMotion) {
        if (tracking && inactivityReminderEnabled && privacyMotion) ReminderScheduler.scheduleInactivity(context)
        else ReminderScheduler.cancelInactivity(context)
    }
    LaunchedEffect(stopwatchRunning) {
        var lastPersistAt = SystemClock.elapsedRealtime()
        while (stopwatchRunning) {
            val elapsed = stopwatchAccumulated + (SystemClock.elapsedRealtime() - stopwatchBase)
            stopwatchElapsed = elapsed
            val elapsedNow = SystemClock.elapsedRealtime()
            if (elapsedNow - lastPersistAt >= 5_000L) {
                LocalStore.saveStopwatchDraft(context, elapsed, LocalStore.stopwatchDraftLaps(context))
                lastPersistAt = elapsedNow
            }
            delay(50)
        }
    }
    LaunchedEffect(breathRunning) {
        while (breathRunning && breathSeconds < breathMinutes * 60L) {
            delay(1000); breathSeconds++
        }
        if (breathSeconds >= breathMinutes * 60L) breathRunning = false
    }
    LaunchedEffect(fullScreenClock) {
        if (activity != null) {
            if (fullScreenClock) activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) TimerCountdownNotifications.sync(context, LocalStore.timers(context))
    }
    val stepPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            LocalStore.putBoolean(context, "tracking", true)
            LocalStore.putLong(context, "lastStepAtMs", System.currentTimeMillis())
            tracking = true
            ContextCompat.startForegroundService(context, Intent(context, StepTrackingService::class.java))
        } else showLocalizedToast(context, "Step tracking permission was not granted", Toast.LENGTH_LONG)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val output = requireNotNull(context.contentResolver.openOutputStream(uri)) {
                    "Could not open the selected backup destination."
                }
                output.use { it.write(LocalStore.exportJson(context).toByteArray(Charsets.UTF_8)) }
            }
                .onSuccess { showLocalizedToast(context, "Chronos backup exported", Toast.LENGTH_SHORT) }
                .onFailure { showLocalizedToast(context, "Backup could not be written", Toast.LENGTH_LONG) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            pendingBackupUri = uri
            showRestoreConfirm = true
        }
    }
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()?.lowercase(Locale.getDefault()).orEmpty()
        when (val command = VoiceCommandParser.parse(spoken)) {
            is VoiceCommand.StartTimer -> {
                addTimer(
                    context, command.durationMs, timers, timerRepeat, timerTone, timerVibrationMode,
                    timerVolume, timerSoundDuration
                ) { timers = it }
                navigateToPrimaryTab("Clock")
                clockPage = "Timer"
                showLocalizedToast(context, "Voice timer started", Toast.LENGTH_SHORT)
            }
            is VoiceCommand.SetAlarm -> {
                addAlarm(
                    context,
                    AlarmItem(hour = command.hour, minute = command.minute, label = "Voice alarm", repeat = "once"),
                    alarms
                ) { alarms = it }
                navigateToPrimaryTab("Clock")
                clockPage = "Alarm"
                showLocalizedToast(context, "Voice alarm set", Toast.LENGTH_SHORT)
            }
            is VoiceCommand.Stopwatch -> {
                navigateToPrimaryTab("Clock")
                clockPage = "Stopwatch"
                when (command.action) {
                    StopwatchAction.START -> {
                        if (!stopwatchRunning) {
                            stopwatchBase = SystemClock.elapsedRealtime()
                            stopwatchRunning = true
                        }
                        showLocalizedToast(context, "Stopwatch started", Toast.LENGTH_SHORT)
                    }
                    StopwatchAction.PAUSE -> {
                        if (stopwatchRunning) {
                            val elapsed = stopwatchAccumulated +
                                (SystemClock.elapsedRealtime() - stopwatchBase).coerceAtLeast(0L)
                            stopwatchElapsed = elapsed
                            stopwatchAccumulated = elapsed
                            stopwatchRunning = false
                            LocalStore.saveStopwatchDraft(context, elapsed, laps)
                        }
                        showLocalizedToast(context, "Stopwatch paused", Toast.LENGTH_SHORT)
                    }
                    StopwatchAction.LAP -> {
                        if (stopwatchRunning) {
                            val elapsed = stopwatchAccumulated +
                                (SystemClock.elapsedRealtime() - stopwatchBase).coerceAtLeast(0L)
                            stopwatchElapsed = elapsed
                            laps = laps + elapsed
                            LocalStore.saveStopwatchDraft(context, elapsed, laps)
                            showLocalizedToast(context, "Lap recorded", Toast.LENGTH_SHORT)
                        } else {
                            showLocalizedToast(context, "Start the stopwatch before recording a lap", Toast.LENGTH_SHORT)
                        }
                    }
                    StopwatchAction.RESET -> {
                        stopwatchRunning = false
                        stopwatchBase = 0L
                        stopwatchAccumulated = 0L
                        stopwatchElapsed = 0L
                        laps = emptyList()
                        LocalStore.clearStopwatchDraft(context)
                        showLocalizedToast(context, "Stopwatch reset", Toast.LENGTH_SHORT)
                    }
                }
            }
            null -> if (spoken.isNotBlank()) {
                showLocalizedToast(context, "Command not understood", Toast.LENGTH_SHORT)
            }
        }
    }

    ChronosLanguageProvider(language = language) {
        MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize(), color = colors.background) {
            Box(
                Modifier.fillMaxSize().pointerInput(context) {
                    val clickSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        // This is a passive app-wide sound observer. Observe in Final so
                        // child controls (tabs, buttons, switches) process the tap first.
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Final
                        )
                        var moved = false
                        var pressed = true
                        while (pressed) {
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                pressed = false
                            } else {
                                if ((change.position - down.position).getDistance() > clickSlop) moved = true
                                pressed = change.pressed
                            }
                        }
                        if (!moved) TapClickSound.play()
                    }
                }
            ) {
            Column(Modifier.fillMaxSize()) {
                if (!fullScreenClock) {
                    TopHeader(
                        title = selectedTab,
                        isDark = isDark,
                        accent = accent,
                        fullScreen = fullScreenClock,
                        onFullScreen = { fullScreenClock = !fullScreenClock },
                        onThemeToggle = {
                            theme = if (isDark) "light" else "dark"
                            LocalStore.putString(context, "theme", theme)
                            settingsViewModel.updateStringPreference("theme", theme)
                        }
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    NavHost(
                        navController = navController,
                        startDestination = "tab/$safeInitialTab",
                        enterTransition = { EnterTransition.None },
                        exitTransition = { ExitTransition.None },
                        popEnterTransition = { EnterTransition.None },
                        popExitTransition = { ExitTransition.None },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(
                            route = "tab/{primaryTab}",
                            arguments = listOf(navArgument("primaryTab") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val primaryTab = backStackEntry.arguments
                                ?.getString("primaryTab")
                                ?.takeIf { it in primaryTabs }
                                ?: "Clock"
                            when (primaryTab) {
                        "Clock" -> ClockTab(
                            page = clockPage, onPage = { clockPage = it }, now = now,
                            clockFont = clockFont, clockSize = clockSize,
                            timeFormat = timeFormat, showSeconds = showSeconds,
                            clockDisplayMode = clockDisplayMode,
                            onClockDisplayMode = { mode ->
                                clockDisplayMode = mode
                                LocalStore.putString(context, "clockDisplayMode", mode)
                            },
                            analogStyle = analogStyle,
                            onAnalogStyle = { style ->
                                analogStyle = style.coerceIn(1, 3)
                                LocalStore.putInt(context, "analogStyle", analogStyle)
                            },
                            weatherAllowed = privacyWeather, voiceAllowed = privacyVoice,
                            isDark = isDark, accent = accent, fullScreen = fullScreenClock,
                            onFullScreen = { fullScreenClock = !fullScreenClock },
                            nightMode = nightMode, onNightMode = { nightMode = !nightMode },
                            weatherCity = weatherCity, onWeatherCity = { city ->
                                weatherCity = city
                                LocalStore.putString(context, "weatherCity", city)
                            },
                            weatherText = weatherText, weatherForecastText = weatherForecastText, weatherBusy = weatherBusy,
                            onWeather = {
                                if (!privacyWeather) {
                                    showLocalizedToast(context, "Weather is disabled in Privacy settings", Toast.LENGTH_SHORT)
                                } else {
                                    weatherBusy = true
                                    // Open-Meteo is a public API; no secret key is embedded in the app.
                                    val city = weatherCity
                                    appScope.launch(Dispatchers.IO) {
                                        val result = runCatching { WeatherRepository.currentForCity(context, city) }
                                        withContext(Dispatchers.Main) {
                                            result.onSuccess { weather ->
                                                val cacheNote = when {
                                                    weather.isStale -> " · offline cached"
                                                    weather.fromCache -> " · cached"
                                                    else -> ""
                                                }
                                                weatherText = "${weather.city}: ${weather.temperatureC}°C · ${weather.condition} · Wind ${weather.windKmh} km/h · Humidity ${weather.humidity?.let { "$it%" } ?: "—"}$cacheNote"
                                                weatherForecastText = weather.forecast.take(7).joinToString("\n") { day ->
                                                    "${day.date} · ${day.condition} · ${day.lowC}°–${day.highC}°C · Rain ${day.precipitationChance?.let { "$it%" } ?: "—"}"
                                                }
                                            }.onFailure { error ->
                                                weatherText = error.message ?: "Weather unavailable. Check internet and try again."
                                            }
                                            weatherBusy = false
                                        }
                                    }
                                }
                            },
                            onVoice = {
                                if (!privacyVoice) {
                                    showLocalizedToast(context, "Voice is disabled in Privacy settings", Toast.LENGTH_SHORT)
                                } else {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == "en") "en-IN" else "hi-IN")
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, localizeChronosText("Try: timer five minutes, timer one hour thirty minutes, alarm at seven thirty pm, stopwatch start", language))
                                    }
                                    runCatching { voiceLauncher.launch(intent) }.onFailure {
                                        showLocalizedToast(context, "Speech recognition is not available", Toast.LENGTH_LONG)
                                    }
                                }
                            },
                            alarms = alarms, alarmHistory = LocalStore.alarmHistory(context), onAddAlarm = { editingAlarm = null; showAlarmDialog = true }, onEditAlarm = { editingAlarm = it; showAlarmDialog = true },
                            onToggleAlarm = { item ->
                                val updated = item.copy(enabled = !item.enabled)
                                updateAlarm(context, updated, alarms) { alarms = it }
                            }, onDeleteAlarm = { item ->
                                AlarmScheduler.cancel(context, item.id)
                                val updated = alarms.filterNot { it.id == item.id }
                                alarms = updated; LocalStore.saveAlarms(context, updated)
                            }, onSkipAlarm = { item ->
                                updateAlarm(context, item.copy(skipNext = !item.skipNext), alarms) { alarms = it }
                            }, habits = habits, timers = timers,
                            timerHours = timerHours, onTimerHours = { timerHours = it.filter(Char::isDigit).take(2) },
                            timerMinutes = timerMinutes, onTimerMinutes = { timerMinutes = it.filter(Char::isDigit).take(2) },
                            timerSeconds = timerSeconds, onTimerSeconds = { timerSeconds = it.filter(Char::isDigit).take(2) },
                            timerTone = timerTone, onTimerTone = { timerTone = it; LocalStore.putString(context, "timerFormTone", it) },
                            timerCustomAudioUri = timerCustomAudioUri,
                            onTimerCustomAudioUri = { timerCustomAudioUri = it; LocalStore.putString(context, "timerFormCustomAudioUri", it) },
                            timerVibrationMode = timerVibrationMode, onTimerVibrationMode = { timerVibrationMode = it; LocalStore.putString(context, "timerFormVibrationMode", it) },
                            timerVolume = timerVolume, onTimerVolume = { timerVolume = it; LocalStore.putInt(context, "timerFormVolume", it) },
                            timerSoundDuration = timerSoundDuration, onTimerSoundDuration = { timerSoundDuration = it; LocalStore.putInt(context, "timerFormDuration", it) },
                            timerRepeat = timerRepeat, onTimerRepeat = { timerRepeat = it },
                            timerPresets = timerPresets, customPresetMinutes = customPresetMinutes,
                            onCustomPresetMinutes = { customPresetMinutes = it.filter(Char::isDigit).take(4) },
                            onSavePreset = {
                                val minutes = customPresetMinutes.toIntOrNull()
                                if (minutes != null && minutes in 1..1440 && minutes !in timerPresets) {
                                    timerPresets = (timerPresets + minutes).sorted()
                                    LocalStore.saveTimerPresets(context, timerPresets)
                                    customPresetMinutes = ""
                                }
                            },
                            onAddTimer = { durationMs ->
                                addTimer(context, durationMs, timers, timerRepeat, timerTone, timerVibrationMode,
                                    timerVolume, timerSoundDuration, timerCustomAudioUri) { timers = it }
                                TimerCountdownNotifications.sync(context, LocalStore.timers(context))
                                if (!AlarmScheduler.canSchedule(context)) {
                                    AlarmScheduler.requestPermission(context)
                                    showLocalizedToast(context, "Allow Alarms & reminders for exact timer alerts", Toast.LENGTH_LONG)
                                }
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            focusWorkMinutes = focusWorkMinutes,
                            onFocusWorkMinutes = { selected ->
                                focusWorkMinutes = selected
                                timers = timers.map { if (it.focusMode) it.copy(focusWorkMinutes = selected) else it }
                                LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            },
                            onStartFocus = {
                                addFocusTimer(context, focusWorkMinutes, timers) { timers = it }
                                TimerCountdownNotifications.sync(context, LocalStore.timers(context))
                                if (!AlarmScheduler.canSchedule(context)) {
                                    AlarmScheduler.requestPermission(context)
                                    showLocalizedToast(context, "Allow Alarms & reminders to receive timer alerts", Toast.LENGTH_LONG)
                                }
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            onStopFocus = {
                                timers.filter { it.focusMode }.forEach {
                                    AlarmScheduler.cancel(context, it.id)
                                    TimerCountdownNotifications.cancel(context, it.id)
                                }
                                AlarmRingService.stop(context)
                                context.getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
                                timers = timers.filterNot { it.focusMode }
                                LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            },
                            onPauseTimer = { item ->
                                AlarmScheduler.cancel(context, item.id)
                                val remaining = (item.endAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
                                val updated = item.copy(running = false, remainingMs = remaining)
                                timers = timers.map { if (it.id == item.id) updated else it }; LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onResumeTimer = { item ->
                                val updated = item.copy(running = true, endAtMs = System.currentTimeMillis() + item.remainingMs)
                                timers = timers.map { if (it.id == item.id) updated else it }; LocalStore.saveTimers(context, timers)
                                AlarmScheduler.scheduleAt(context, updated.id, updated.endAtMs, updated.label)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onResetTimer = { item ->
                                AlarmScheduler.cancel(context, item.id)
                                val updated = item.copy(running = false, endAtMs = 0L, remainingMs = item.durationMs)
                                timers = timers.map { if (it.id == item.id) updated else it }; LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onExtendTimer = { item ->
                                val updated = if (item.running) item.copy(endAtMs = item.endAtMs + 60_000L, remainingMs = item.remainingMs + 60_000L)
                                    else item.copy(remainingMs = item.remainingMs + 60_000L)
                                timers = timers.map { if (it.id == item.id) updated else it }; LocalStore.saveTimers(context, timers)
                                if (updated.running) AlarmScheduler.scheduleAt(context, updated.id, updated.endAtMs, updated.label)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onUpdateTimer = { updated ->
                                timers = timers.map { if (it.id == updated.id) updated else it }
                                LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onDeleteTimer = { item ->
                                AlarmScheduler.cancel(context, item.id)
                                TimerCountdownNotifications.cancel(context, item.id)
                                if (item.focusMode) {
                                    AlarmRingService.stop(context)
                                    context.getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
                                }
                                timers = timers.filterNot { it.id == item.id }; LocalStore.saveTimers(context, timers)
                                TimerCountdownNotifications.sync(context, timers)
                            }, onPreviewTimerTone = { tone, volume -> previewTimerTone(context, if (tone == "def") defaultTimerTone else tone, volume) },
                            stopwatchElapsed = stopwatchElapsed, stopwatchRunning = stopwatchRunning,
                            stopwatchLaps = laps, stopwatchSaved = stopwatchSaved,
                            onStopwatchStart = { stopwatchBase = SystemClock.elapsedRealtime(); stopwatchRunning = true },
                            onStopwatchPause = {
                                stopwatchAccumulated = stopwatchElapsed
                                stopwatchRunning = false
                                LocalStore.saveStopwatchDraft(context, stopwatchElapsed, laps)
                            },
                            onStopwatchLap = {
                                laps = laps + stopwatchElapsed
                                LocalStore.saveStopwatchDraft(context, stopwatchElapsed, laps)
                            },
                            onStopwatchReset = {
                                stopwatchRunning = false
                                stopwatchAccumulated = 0L
                                stopwatchElapsed = 0L
                                laps = emptyList()
                                LocalStore.clearStopwatchDraft(context)
                            },
                            onStopwatchStopSave = {
                                if (stopwatchRunning) {
                                    stopwatchAccumulated = stopwatchElapsed
                                    stopwatchRunning = false
                                }
                                if (stopwatchElapsed > 0L) {
                                    val splits = CoreLogic.stopwatchLapSplits(laps)
                                    val saved = StopwatchResult(elapsedMs = stopwatchElapsed, lapSplitsMs = splits)
                                    stopwatchSaved = listOf(saved) + stopwatchSaved
                                    LocalStore.saveStopwatchHistory(context, stopwatchSaved)
                                    LocalStore.saveStopwatchDraft(context, stopwatchElapsed, laps)
                                    showLocalizedToast(context, "Stopwatch result saved", Toast.LENGTH_SHORT)
                                }
                            },
                            onStopwatchShare = {
                                val last = stopwatchSaved.firstOrNull()
                                if (last == null) {
                                    showLocalizedToast(context, "Save a stopwatch result first", Toast.LENGTH_SHORT)
                                } else {
                                    val text = buildString {
                                        append("FITCLOCK stopwatch\nTotal: ${formatStopwatch(last.elapsedMs)}\n")
                                        append("Laps: ${last.lapSplitsMs.size}\n")
                                        append("Best: ${last.bestLapMs?.let(::formatStopwatch) ?: "-"}\n")
                                        append("Worst: ${last.worstLapMs?.let(::formatStopwatch) ?: "-"}")
                                    }
                                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                                    context.startActivity(Intent.createChooser(send, "Share stopwatch result"))
                                }
                            },
                            onClearStopwatchHistory = {
                                stopwatchSaved = emptyList()
                                LocalStore.saveStopwatchHistory(context, emptyList())
                            },
                            worldInput = worldInput, onWorldInput = { worldInput = it },
                            worldCities = worldCities,
                            onAddWorld = { zone ->
                                if (zone !in worldCities && worldCities.size < 50) {
                                    worldCities = worldCities + zone
                                    LocalStore.saveWorldCities(context, worldCities)
                                }
                                worldInput = ""
                            },
                            onRemoveWorld = { zone ->
                                worldCities = worldCities - zone
                                LocalStore.saveWorldCities(context, worldCities)
                            }
                        )
                        "Calendar" -> CalendarTab(
                            events = events,
                            onAdd = { date -> eventDate = date; editingEvent = null; showEventDialog = true },
                            onEdit = { event -> eventDate = event.date; editingEvent = event; showEventDialog = true },
                            onDelete = { event ->
                                EventScheduler.cancel(context, event.id)
                                events = events.filterNot { it.id == event.id }
                                LocalStore.saveEvents(context, events)
                            }
                        )
                        "Health" -> HealthTab(
                            page = healthPage,
                            onPage = { healthPage = it },
                            stepCount = stepCount,
                            healthConnectSteps = healthConnectSteps,
                            healthConnectHeartRate = healthConnectHeartRate,
                            healthConnectOxygenSaturation = healthConnectOxygenSaturation,
                            healthConnectStatus = healthConnectStatus,
                            healthConnectBusy = healthConnectBusy,
                            onConnectHealthConnect = connectHealthConnect,
                            goal = dailyGoal.toIntOrNull() ?: 8000,
                            stepHistory = stepHistory,
                            walkingSeconds = walkingSeconds,
                            runningSeconds = runningSeconds,
                            currentStepActivity = stepActivityState,
                            stepDetectorAvailable = stepDetectorAvailable,
                            stepFallbackActive = stepFallbackActive,
                            onResetTodaySteps = {
                                LocalStore.resetTodaySteps(context)
                                stepCount = 0L
                                walkingSeconds = 0L
                                runningSeconds = 0L
                                stepActivityState = "idle"
                            },
                            onClearStepHistory = {
                                LocalStore.clearStepHistory(context)
                                stepHistory = emptyList()
                            },
                            tracking = tracking,
                            onTracking = { enabled ->
                                if (enabled) {
                                    if (Build.VERSION.SDK_INT >= 29 &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        stepPermission.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    } else {
                                        tracking = true
                                        LocalStore.putBoolean(context, "tracking", true)
                                        LocalStore.putLong(context, "lastStepAtMs", System.currentTimeMillis())
                                        ContextCompat.startForegroundService(context, Intent(context, StepTrackingService::class.java))
                                    }
                                } else {
                                    tracking = false
                                    LocalStore.putBoolean(context, "tracking", false)
                                    LocalStore.putBoolean(context, "step_needs_baseline", true)
                                    context.stopService(Intent(context, StepTrackingService::class.java))
                                }
                            },
                            inactivityReminderEnabled = inactivityReminderEnabled,
                            inactivityReminderMinutes = inactivityReminderMinutes,
                            onInactivityReminderChange = { enabled, minutes ->
                                inactivityReminderEnabled = enabled
                                inactivityReminderMinutes = minutes.coerceIn(30, 180)
                                LocalStore.putBoolean(context, "inactivityReminderEnabled", enabled)
                                LocalStore.putInt(context, "inactivityReminderMinutes", inactivityReminderMinutes)
                                if (enabled) {
                                    LocalStore.putLong(context, "lastStepAtMs", System.currentTimeMillis())
                                    if (Build.VERSION.SDK_INT >= 33 &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            age = bodyAge,
                            weight = bodyWeight,
                            height = bodyHeight,
                            onProfile = { age, weight, height ->
                                bodyAge = age
                                bodyWeight = weight
                                bodyHeight = height
                                LocalStore.putString(context, "age", age)
                                LocalStore.putString(context, "weight", weight)
                                LocalStore.putString(context, "height", height)
                            },
                            workouts = workouts,
                            activeWorkout = activeWorkout,
                            nowMs = now,
                            onStartWorkout = { type, label, met ->
                                val session = WorkoutSession(
                                    type = type,
                                    label = label,
                                    met = met,
                                    startedAtMs = System.currentTimeMillis()
                                )
                                activeWorkout = session
                                LocalStore.saveWorkoutSession(context, session)
                            },
                            onFinishWorkout = {
                                activeWorkout?.let { session ->
                                    val elapsedMs = (System.currentTimeMillis() - session.startedAtMs).coerceAtLeast(0L)
                                    val minutes = (elapsedMs / 60_000.0).roundToInt().toLong()
                                    val kcal = CoreLogic.estimateWorkoutCalories(
                                        bodyWeight.toDoubleOrNull() ?: 65.0,
                                        elapsedMs / 60_000.0,
                                        session.met
                                    )
                                    val entry = WorkoutItem(
                                        type = session.type,
                                        label = session.label,
                                        durationMinutes = minutes,
                                        calories = kcal,
                                        startedAtMs = session.startedAtMs,
                                        durationMs = elapsedMs
                                    )
                                    workouts = listOf(entry) + workouts
                                    LocalStore.saveWorkouts(context, workouts)
                                }
                                activeWorkout = null
                                LocalStore.saveWorkoutSession(context, null)
                            },
                            breathMinutes = breathMinutes,
                            onBreathMinutes = { value ->
                                breathMinutes = value.coerceIn(1, 5)
                                breathSeconds = 0L
                                breathRunning = false
                            },
                            breathRunning = breathRunning,
                            breathSeconds = breathSeconds,
                            onBreathToggle = {
                                if (breathRunning) {
                                    breathRunning = false
                                } else {
                                    if (breathSeconds >= breathMinutes * 60L) breathSeconds = 0L
                                    breathRunning = true
                                }
                            },
                            sleepStart = sleepStart,
                            sleepHistory = sleepHistory,
                            sleepSettings = sleepSettings,
                            nightMode = nightMode,
                            onNightMode = { nightMode = it },
                            onSaveSleepSettings = { settings ->
                                sleepSettings = settings
                                LocalStore.saveSleepSchedule(context, settings)
                                SleepScheduleScheduler.schedule(context, settings)
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            onCreateWakeAlarm = { time ->
                                val parts = time.split(":")
                                val hour = parts.getOrNull(0)?.toIntOrNull() ?: 6
                                val minute = parts.getOrNull(1)?.toIntOrNull() ?: 30
                                if (!AlarmScheduler.canSchedule(context)) {
                                    AlarmScheduler.requestPermission(context)
                                    showLocalizedToast(context, "Allow exact alarms before adding the wake-up alarm", Toast.LENGTH_LONG)
                                } else {
                                    val wakeAlarm = AlarmItem(
                                        hour = hour, minute = minute, label = "Sleep wake-up",
                                        repeat = "daily", tone = "rise", vibration = true,
                                        smartWakeMinutes = 20, snoozeMinutes = 5, autoStopMinutes = 10
                                    )
                                    val existing = alarms.firstOrNull { it.label == "Sleep wake-up" }
                                    if (existing == null) addAlarm(context, wakeAlarm, alarms) { alarms = it }
                                    else updateAlarm(context, wakeAlarm.copy(id = existing.id), alarms) { alarms = it }
                                    showLocalizedToast(context, "Daily wake-up alarm saved", Toast.LENGTH_SHORT)
                                }
                            },
                            sleepSoundPlaying = sleepSoundPlaying,
                            onSleepSoundStart = { kind, minutes ->
                                val intent = Intent(context, SleepSoundService::class.java)
                                    .putExtra(SleepSoundService.EXTRA_KIND, kind)
                                    .putExtra(SleepSoundService.EXTRA_MINUTES, minutes)
                                ContextCompat.startForegroundService(context, intent)
                                sleepSoundPlaying = true
                            },
                            onSleepSoundStop = {
                                SleepSoundService.stop(context)
                                sleepSoundPlaying = false
                            },
                            onSleepStart = {
                                sleepStart = System.currentTimeMillis()
                                LocalStore.putLong(context, "sleepStart", sleepStart)
                            },
                            onSleepFinish = {
                                if (sleepStart > 0L) {
                                    val endedAt = System.currentTimeMillis()
                                    val item = SleepItem(
                                        startAtMs = sleepStart,
                                        endAtMs = endedAt,
                                        durationMinutes = ((endedAt - sleepStart).coerceAtLeast(0L) / 60_000L)
                                    )
                                    sleepHistory = listOf(item) + sleepHistory
                                    LocalStore.saveSleepHistory(context, sleepHistory)
                                    sleepStart = 0L
                                    LocalStore.putLong(context, "sleepStart", 0L)
                                }
                            },
                            reminders = reminders,
                            hydrationSettings = hydrationSettings,
                            onAddReminder = { item ->
                                reminders = reminders + item
                                LocalStore.saveReminders(context, reminders)
                                ReminderScheduler.scheduleDaily(context, item)
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            onDeleteReminder = { item ->
                                ReminderScheduler.cancelDaily(context, item.id)
                                reminders = reminders.filterNot { it.id == item.id }
                                LocalStore.saveReminders(context, reminders)
                            },
                            onUpdateReminder = { item ->
                                reminders = reminders.map { if (it.id == item.id) item else it }
                                LocalStore.saveReminders(context, reminders)
                                if (item.enabled) {
                                    ReminderScheduler.scheduleDaily(context, item)
                                    if (Build.VERSION.SDK_INT >= 33 &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReminderScheduler.cancelDaily(context, item.id)
                                }
                            },
                            onHydrationSettings = { enabled, interval ->
                                hydrationSettings = if (enabled) HydrationSettings(
                                    enabled = true,
                                    intervalMinutes = interval,
                                    nextAtMs = System.currentTimeMillis() + interval * 60_000L
                                ) else HydrationSettings(enabled = false, intervalMinutes = interval)
                                LocalStore.saveHydrationSettings(context, hydrationSettings)
                                if (enabled) ReminderScheduler.scheduleHydration(context, hydrationSettings)
                                else ReminderScheduler.cancelHydration(context)
                                if (enabled && Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        )
                        "Habits" -> HabitsTab(
                            habits = habits,
                            onAdd = { editingHabit = null; showHabitDialog = true },
                            onEdit = { editingHabit = it; showHabitDialog = true },
                            onToggle = { selected ->
                                habits = habits.map { if (it.id == selected.id) it.toggledToday() else it }
                                LocalStore.saveHabits(context, habits)
                            },
                            onArchive = { selected ->
                                val updated = selected.copy(archived = !selected.archived)
                                habits = habits.map { if (it.id == selected.id) updated else it }
                                LocalStore.saveHabits(context, habits)
                                HabitReminderScheduler.schedule(context, updated)
                            }
                        )
                        "Widgets" -> WidgetsTab(
                            widgets = widgetDesigns,
                            nowMs = now,
                            stepCount = stepCount,
                            goal = dailyGoal.toIntOrNull() ?: 8000,
                            alarms = alarms,
                            timers = timers,
                            stopwatchElapsed = stopwatchElapsed,
                            weatherText = weatherText,
                            worldCities = worldCities,
                            heightCm = bodyHeight,
                            onWidgetsChange = { updated ->
                                widgetDesigns = updated
                                LocalStore.saveWidgetDesigns(context, updated)
                                ChronosClockWidgetProvider.refreshAll(context)
                            },
                            onTapAction = { action ->
                                when (action) {
                                    "alarm" -> { navigateToPrimaryTab("Clock"); clockPage = "Alarm" }
                                    "timer" -> { navigateToPrimaryTab("Clock"); clockPage = "Timer" }
                                    "sw" -> { navigateToPrimaryTab("Clock"); clockPage = "Stopwatch" }
                                    "walk" -> { navigateToPrimaryTab("Health"); healthPage = "Steps" }
                                }
                            },
                            onAddNative = {
                                showLocalizedToast(context, "Long-press the Android home screen and choose the FITCLOCK clock widget.", Toast.LENGTH_LONG)
                            }
                        )
                        "Settings" -> SettingsTab(
                            clockFont = clockFont,
                            onClockFont = { clockFont = it; LocalStore.putString(context, "clockFont", it) },
                            clockSize = clockSize,
                            onClockSize = { clockSize = it; LocalStore.putInt(context, "clockSize", it) },
                            timeFormat = timeFormat,
                            onTimeFormat = { timeFormat = it; LocalStore.putString(context, "clockFormat", it) },
                            showSeconds = showSeconds,
                            onShowSeconds = { showSeconds = it; LocalStore.putBoolean(context, "clockSeconds", it) },
                            emergencyMessage = emergencyMessage,
                            onEmergencyMessage = { emergencyMessage = it; LocalStore.putString(context, "emergencyMessage", it) },
                            emergencyContact = emergencyContact,
                            onEmergencyContact = { emergencyContact = it; LocalStore.putString(context, "emergencyContact", it) },
                            batterySaver = batterySaver,
                            onBatterySaver = { batterySaver = it; LocalStore.putBoolean(context, "batterySaver", it) },
                            privacyMotion = privacyMotion,
                            onPrivacyMotion = { enabled ->
                                privacyMotion = enabled
                                LocalStore.putBoolean(context, "privacyMotion", enabled)
                                if (enabled) {
                                    if (Build.VERSION.SDK_INT >= 29 &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                                    ) stepPermission.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    else {
                                        tracking = true
                                        LocalStore.putBoolean(context, "tracking", true)
                                        LocalStore.putLong(context, "lastStepAtMs", System.currentTimeMillis())
                                        ContextCompat.startForegroundService(context, Intent(context, StepTrackingService::class.java))
                                    }
                                } else {
                                    tracking = false
                                    LocalStore.putBoolean(context, "tracking", false)
                                    context.stopService(Intent(context, StepTrackingService::class.java))
                                    if (LocalStore.walkSnapshot(context).active) {
                                        context.startService(Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_PAUSE))
                                    }
                                }
                            },
                            privacyGps = privacyGps,
                            onPrivacyGps = { enabled ->
                                privacyGps = enabled
                                LocalStore.putBoolean(context, "privacyGps", enabled)
                                if (!enabled && LocalStore.walkSnapshot(context).active) {
                                    context.startService(Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_PAUSE))
                                }
                            },
                            privacyWeather = privacyWeather,
                            onPrivacyWeather = { enabled ->
                                privacyWeather = enabled
                                LocalStore.putBoolean(context, "privacyWeather", enabled)
                            },
                            privacyVoice = privacyVoice,
                            onPrivacyVoice = { enabled ->
                                privacyVoice = enabled
                                LocalStore.putBoolean(context, "privacyVoice", enabled)
                            },
                            defaultTimerTone = defaultTimerTone,
                            onDefaultTimerTone = { defaultTimerTone = it; LocalStore.putString(context, "defaultTimerTone", it) },
                            defaultTimerVibration = defaultTimerVibration,
                            onDefaultTimerVibration = { defaultTimerVibration = it; LocalStore.putBoolean(context, "defaultTimerVibration", it) },
                            defaultTimerVolume = defaultTimerVolume,
                            onDefaultTimerVolume = { defaultTimerVolume = it; LocalStore.putInt(context, "defaultTimerVolume", it) },
                            defaultTimerDuration = defaultTimerDuration,
                            onDefaultTimerDuration = { defaultTimerDuration = it; LocalStore.putInt(context, "defaultTimerDuration", it) },
                            language = language,
                            onLanguage = {
                                language = it
                                LocalStore.putString(context, "language", it)
                                settingsViewModel.updateStringPreference("language", it)
                                ChronosClockWidgetProvider.refreshAll(context)
                            },
                            theme = theme,
                            onTheme = {
                                theme = it
                                LocalStore.putString(context, "theme", it)
                                settingsViewModel.updateStringPreference("theme", it)
                            },
                            accentHex = accentHex,
                            onAccent = {
                                accentHex = it
                                LocalStore.putString(context, "accent", it)
                                settingsViewModel.updateStringPreference("accent", it)
                            },
                            weight = bodyWeight,
                            height = bodyHeight,
                            goal = dailyGoal,
                            onProfile = { weight, height, goal ->
                                bodyWeight = weight
                                bodyHeight = height
                                dailyGoal = goal
                                LocalStore.putString(context, "weight", weight)
                                LocalStore.putString(context, "height", height)
                                LocalStore.putString(context, "goal", goal)
                            },
                            canScheduleAlarms = AlarmScheduler.canSchedule(context),
                            onAlarmPermission = { AlarmScheduler.requestPermission(context) },
                            onExport = { exportLauncher.launch("chronos-backup.json") },
                            onImport = { importLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
                            onClear = { showClearConfirm = true },
                            onNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        )
                }
                        }
                    }
                if (!fullScreenClock) BottomNavigation(selectedTab, accent, isDark, onSelect = ::navigateToPrimaryTab)
            }
        }
    
                if (startupSplashVisible) {
                    StartupSplashScreen(onFinished = { startupSplashVisible = false })
                }
            }
            }
    }

    if (showAlarmDialog) {
        AlarmEditorDialog(initial = editingAlarm, onDismiss = { showAlarmDialog = false }, onSave = { item ->
            if (!AlarmScheduler.canSchedule(context)) {
                AlarmScheduler.requestPermission(context)
                showLocalizedToast(context, "Allow Alarms & reminders, then save the alarm again", Toast.LENGTH_LONG)
            } else {
                if (editingAlarm == null) addAlarm(context, item, alarms) { alarms = it }
                else updateAlarm(context, item, alarms) { alarms = it }
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            editingAlarm = null
            showAlarmDialog = false
        })
    }
    if (showHabitDialog) {
        HabitEditorDialog(initial = editingHabit, onDismiss = { showHabitDialog = false }, onSave = { item ->
            habits = if (editingHabit == null) habits + item else habits.map { if (it.id == item.id) item else it }
            LocalStore.saveHabits(context, habits)
            HabitReminderScheduler.schedule(context, item)
            if (item.reminderTime.isNotBlank() && Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            editingHabit = null
            showHabitDialog = false
        }, onDelete = { item ->
            HabitReminderScheduler.cancel(context, item.id)
            habits = habits.filterNot { it.id == item.id }
            LocalStore.saveHabits(context, habits)
            editingHabit = null
            showHabitDialog = false
        })
    }
    if (showEventDialog) {
        EventEditorDialog(
            initial = editingEvent,
            defaultDate = eventDate,
            onDismiss = { showEventDialog = false },
            onSave = { item ->
                events = if (editingEvent == null) events + item else events.map { if (it.id == item.id) item else it }
                LocalStore.saveEvents(context, events)
                EventScheduler.schedule(context, item)
                if (!item.allDay && !AlarmScheduler.canSchedule(context)) {
                    AlarmScheduler.requestPermission(context)
                    showLocalizedToast(context, "Allow exact alarms to receive calendar reminders", Toast.LENGTH_LONG)
                }
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                editingEvent = null
                showEventDialog = false
            },
            onDelete = { item ->
                EventScheduler.cancel(context, item.id)
                events = events.filterNot { it.id == item.id }
                LocalStore.saveEvents(context, events)
                editingEvent = null
                showEventDialog = false
            }
        )
    }
    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false; pendingBackupUri = null },
            title = { Text("Restore backup?") },
            text = { Text("This replaces all current FITCLOCK data and settings on this device. Export a backup of your current data first if you need to keep it.") },
            confirmButton = {
                TextButton(onClick = {
                    showRestoreConfirm = false
                    val uri = pendingBackupUri
                    pendingBackupUri = null
                    val result = runCatching {
                        val backupText = uri?.let { selected ->
                            context.contentResolver.openInputStream(selected)?.use { input ->
                                val output = ByteArrayOutputStream()
                                val buffer = ByteArray(8192)
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    require(output.size() + count <= MAX_BACKUP_BYTES) {
                                        "Backup files must be 10 MB or smaller."
                                    }
                                    output.write(buffer, 0, count)
                                }
                                output.toString(Charsets.UTF_8.name())
                            }
                        } ?: error("Could not read the selected backup file.")

                        val oldAlarms = LocalStore.alarms(context)
                        val oldTimers = LocalStore.timers(context)
                        val oldEvents = LocalStore.events(context)
                        val oldReminders = LocalStore.reminders(context)
                        val oldHabits = LocalStore.habits(context)

                        // Import validates the entire file before replacing local preferences.
                        LocalStore.importJson(context, backupText)

                        // Stop live sessions immediately so old sensors cannot write into restored data.
                        AlarmRingService.stop(context)
                        context.getSystemService(android.app.NotificationManager::class.java)
                            ?.cancel(AlarmRingService.NOTIFICATION_ID)
                        context.stopService(Intent(context, StepTrackingService::class.java))
                        context.stopService(Intent(context, WalkTrackingService::class.java))

                        oldAlarms.forEach { AlarmScheduler.cancel(context, it.id) }
                        oldTimers.forEach {
                            AlarmScheduler.cancel(context, it.id)
                            TimerCountdownNotifications.cancel(context, it.id)
                        }
                        oldEvents.forEach { EventScheduler.cancel(context, it.id) }
                        oldReminders.forEach { ReminderScheduler.cancelDaily(context, it.id) }
                        oldHabits.forEach { HabitReminderScheduler.cancel(context, it.id) }
                        ReminderScheduler.cancelHydration(context)

                        LocalStore.alarms(context).filter { it.enabled }.forEach { AlarmScheduler.schedule(context, it) }
                        val restoreNow = System.currentTimeMillis()
                        LocalStore.timers(context).filter { it.running && it.endAtMs > 0L }.forEach { timer ->
                            AlarmScheduler.scheduleAt(
                                context,
                                timer.id,
                                maxOf(timer.endAtMs, restoreNow + 1_000L),
                                timer.label
                            )
                        }
                        TimerCountdownNotifications.sync(context, LocalStore.timers(context))
                        LocalStore.events(context).forEach { EventScheduler.schedule(context, it) }
                        LocalStore.habits(context).forEach { HabitReminderScheduler.schedule(context, it) }
                        LocalStore.reminders(context).filter { it.enabled }.forEach { ReminderScheduler.scheduleDaily(context, it) }
                        val restoredHydration = LocalStore.hydrationSettings(context)
                        if (restoredHydration.enabled) ReminderScheduler.scheduleHydration(context, restoredHydration)
                        SleepScheduleScheduler.rescheduleNextDay(context)

                        ChronosClockWidgetProvider.refreshAll(context)
                    }
                    result.onSuccess {
                        showLocalizedToast(context, "Backup restored. App data refreshed.", Toast.LENGTH_LONG)
                        activity?.recreate()
                    }.onFailure {
                        showLocalizedToast(context, "Restore failed: ${it.message ?: "Invalid backup"}", Toast.LENGTH_LONG)
                    }
                }) { Text("Restore", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false; pendingBackupUri = null }) { Text("Cancel") }
            }
        )
    }
    if (showClearConfirm) {
        AlertDialog(onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all app data?") },
            text = { Text("This removes alarms, timers, steps, habits, events, workouts and sleep history from this device.") },
            confirmButton = { TextButton(onClick = {
                alarms.forEach { AlarmScheduler.cancel(context, it.id) }
                timers.forEach { AlarmScheduler.cancel(context, it.id) }
                AlarmRingService.stop(context)
                context.getSystemService(android.app.NotificationManager::class.java)?.cancel(AlarmRingService.NOTIFICATION_ID)
                LocalStore.reset(context)
                alarms = emptyList()
                timers = emptyList()
                habits = emptyList()
                events = emptyList()
                workouts = emptyList()
                sleepHistory = emptyList()
                tracking = false
                context.stopService(Intent(context, StepTrackingService::class.java))
                stopwatchRunning = false
                stopwatchBase = 0L
                stopwatchAccumulated = 0L
                stopwatchElapsed = 0L
                laps = emptyList()
                sleepStart = 0L
                language = "hi"
                theme = "light"
                accentHex = "#F2601F"
                bodyWeight = "65"
                bodyHeight = "170"
                dailyGoal = "8000"
                LocalStore.putBoolean(context, "step_needs_baseline", true)
                showClearConfirm = false
                showLocalizedToast(context, "App data cleared", Toast.LENGTH_SHORT)
            }) { Text("Clear data", color = accent) } },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") } })
    }
    }
}


@Composable
private fun StartupSplashScreen(onFinished: () -> Unit) {
    val backgroundArgb = android.graphics.Color.rgb(236, 235, 231)
    Box(Modifier.fillMaxSize().background(Color(0xFFECEBE7))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                FrameLayout(viewContext).apply {
                    setBackgroundColor(backgroundArgb)
                    val poster = ImageView(viewContext).apply {
                        setImageResource(R.drawable.chronos_logo)
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        val inset = (32 * resources.displayMetrics.density).roundToInt()
                        setPadding(inset, inset, inset, inset)
                    }
                    addView(
                        poster,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )
                    val video = VideoView(viewContext).apply {
                        visibility = View.INVISIBLE
                        keepScreenOn = true
                        setOnPreparedListener { player ->
                            player.isLooping = false
                            visibility = View.VISIBLE
                            start()
                        }
                        setOnCompletionListener { onFinished() }
                        setOnErrorListener { _, _, _ ->
                            onFinished()
                            true
                        }
                    }
                    addView(
                        video,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )
                    video.setVideoURI(
                        Uri.parse("android.resource://${viewContext.packageName}/${R.raw.chronos_splash}")
                    )
                }
            }
        )
        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(18.dp),
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(20.dp)
        ) {
            TextButton(onClick = onFinished) {
                Text("Skip", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

private fun addAlarm(context: Context, alarm: AlarmItem, current: List<AlarmItem>, update: (List<AlarmItem>) -> Unit) {
    val next = current + alarm
    update(next); LocalStore.saveAlarms(context, next); AlarmScheduler.schedule(context, alarm)
}
private fun updateAlarm(context: Context, alarm: AlarmItem, current: List<AlarmItem>, update: (List<AlarmItem>) -> Unit) {
    val next = current.map { if (it.id == alarm.id) alarm else it }
    update(next); LocalStore.saveAlarms(context, next)
    if (alarm.enabled) AlarmScheduler.schedule(context, alarm) else AlarmScheduler.cancel(context, alarm.id)
}
private fun addTimer(
    context: Context,
    durationMs: Long,
    current: List<TimerItem>,
    repeatCount: Int,
    tone: String,
    vibrationMode: String,
    volume: Int,
    soundDurationSeconds: Int,
    customAudioUri: String = "",
    update: (List<TimerItem>) -> Unit
) {
    val duration = durationMs.coerceIn(1_000L, 86_400_000L)
    val item = TimerItem(
        label = formatCountdown(duration),
        durationMs = duration,
        endAtMs = System.currentTimeMillis() + duration,
        remainingMs = duration,
        running = true,
        repeatRemaining = repeatCount,
        tone = tone,
        vibrationMode = vibrationMode,
        volume = volume.coerceIn(10, 100),
        soundDurationSeconds = soundDurationSeconds.coerceIn(-1, 3600),
        customAudioUri = customAudioUri
    )
    val next = current + item
    update(next); LocalStore.saveTimers(context, next)
    AlarmScheduler.scheduleAt(context, item.id, item.endAtMs, item.label)
}
private fun addFocusTimer(
    context: Context,
    workMinutes: Int,
    current: List<TimerItem>,
    update: (List<TimerItem>) -> Unit
) {
    current.filter { it.focusMode }.forEach { AlarmScheduler.cancel(context, it.id) }
    val minutes = if (workMinutes == 50) 50 else 25
    val duration = minutes * 60_000L
    val item = TimerItem(
        label = "Focus · Work",
        durationMs = duration,
        endAtMs = System.currentTimeMillis() + duration,
        remainingMs = duration,
        running = true,
        repeatRemaining = -1,
        tone = "rise",
        vibrationMode = "on",
        volume = 50,
        soundDurationSeconds = 120,
        focusMode = true,
        focusPhase = "work",
        focusWorkMinutes = minutes,
        focusCycles = 0
    )
    val next = current.filterNot { it.focusMode } + item
    update(next)
    LocalStore.saveTimers(context, next)
    AlarmScheduler.scheduleAt(context, item.id, item.endAtMs, item.label)
}

private fun previewTimerTone(context: Context, tone: String, volume: Int) {
    if (GeneratedAlarmTunes.isGenerated(tone)) {
        TimerAudioPreviewer.playGenerated(context, tone, volume) {
            showLocalizedToast(context, "Could not preview this generated tune", Toast.LENGTH_LONG)
        }
        return
    }
    runCatching {
        val generator = ToneGenerator(AudioManager.STREAM_ALARM, volume.coerceIn(10, 100))
        val kind = when (tone) {
            "beep" -> ToneGenerator.TONE_PROP_BEEP
            "pulse" -> ToneGenerator.TONE_PROP_PROMPT
            "rise" -> ToneGenerator.TONE_DTMF_5
            else -> ToneGenerator.TONE_PROP_ACK
        }
        generator.startTone(kind, 1100)
        Handler(Looper.getMainLooper()).postDelayed({ runCatching { generator.release() } }, 1200L)
    }
}
private fun formatStopwatch(ms: Long): String {
    val minutes = ms / 60_000; val seconds = (ms / 1000) % 60; val centis = (ms / 10) % 100
    return "%02d:%02d.%02d".format(minutes, seconds, centis)
}

@Composable
private fun TopHeader(
    title: String,
    isDark: Boolean,
    accent: Color,
    fullScreen: Boolean,
    onFullScreen: () -> Unit,
    onThemeToggle: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 22.dp, end = 18.dp, top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onFullScreen,
                modifier = Modifier.size(42.dp).background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    if (fullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    contentDescription = if (fullScreen) "Exit full screen clock" else "Full screen clock",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onThemeToggle,
                modifier = Modifier.size(42.dp).background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDark) "Switch to light theme" else "Switch to dark theme",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun FavoriteShortcut(
    title: String,
    detail: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            Modifier.fillMaxWidth().padding(11.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(32.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { icon() }
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(detail, fontSize = 10.sp, color = AppMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TimerDialPreview(totalSeconds: Long, accent: Color) {
    val seconds = totalSeconds.coerceAtLeast(0L)
    val hours = seconds / 3600L
    val minutes = (seconds / 60L) % 60L
    val remainingSeconds = seconds % 60L
    val label = if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, remainingSeconds)
    } else {
        "%02d:%02d".format(minutes, remainingSeconds)
    }
    val progress = (seconds.toFloat() / 3600f).coerceIn(0f, 1f)
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val tick = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.34f)

    Box(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(188.dp)) {
            val ringWidth = 10.dp.toPx()
            val radius = size.minDimension / 2f - ringWidth / 2f
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = track,
                radius = radius,
                center = center,
                style = Stroke(width = ringWidth)
            )
            for (index in 0 until 60) {
                val major = index % 5 == 0
                val angle = Math.toRadians(index * 6.0 - 90.0)
                val outer = radius - 1.dp.toPx()
                val inner = outer - if (major) 9.dp.toPx() else 4.dp.toPx()
                val start = androidx.compose.ui.geometry.Offset(
                    center.x + kotlin.math.cos(angle).toFloat() * inner,
                    center.y + kotlin.math.sin(angle).toFloat() * inner
                )
                val end = androidx.compose.ui.geometry.Offset(
                    center.x + kotlin.math.cos(angle).toFloat() * outer,
                    center.y + kotlin.math.sin(angle).toFloat() * outer
                )
                drawLine(color = tick, start = start, end = end, strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx())
            }
            if (progress > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = ringWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 24.sp, fontWeight = FontWeight.Light, letterSpacing = (-0.7).sp)
            Text("min : sec", fontSize = 11.sp, color = AppMuted)
        }
    }
}

@Composable
private fun BottomNavigation(selected: String, accent: Color, isDark: Boolean, onSelect: (String) -> Unit) {
    val items = listOf(
        "Clock" to Icons.Rounded.AccessTime,
        "Calendar" to Icons.Rounded.CalendarMonth,
        "Health" to Icons.Rounded.DirectionsWalk,
        "Habits" to Icons.Rounded.CheckCircle,
        "Widgets" to Icons.Rounded.Widgets,
        "Settings" to Icons.Rounded.Settings
    )
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().coerceAtMost(8.dp)),
        shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 12.dp
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            items.forEach { (label, icon) ->
                val active = selected == label
                Column(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("chronos-primary-tab-$label")
                        .clickable { onSelect(label) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icon, contentDescription = label, tint = if (active) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .7f), modifier = Modifier.size(21.dp))
                    Text(label, fontSize = 9.sp, color = if (active) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .72f), fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun AnalogClockFace(nowMs: Long, style: Int, accent: Color, showSeconds: Boolean) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurface.copy(alpha = .24f)
    Canvas(Modifier.fillMaxWidth().height(232.dp).padding(8.dp)) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val radius = minOf(size.width, size.height) / 2f - 8.dp.toPx()
        val ringColor = if (style == 2) accent else muted
        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = if (style == 3) 3.dp.toPx() else 2.dp.toPx())
        )
        for (index in 0 until 60) {
            val major = index % 5 == 0
            val angle = Math.toRadians(index * 6.0 - 90.0)
            val outer = radius - 1.dp.toPx()
            val inner = outer - if (major) 13.dp.toPx() else 6.dp.toPx()
            val start = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * inner,
                center.y + kotlin.math.sin(angle).toFloat() * inner
            )
            val end = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * outer,
                center.y + kotlin.math.sin(angle).toFloat() * outer
            )
            drawLine(
                color = if (major) onSurface else muted,
                start = start,
                end = end,
                strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx()
            )
        }
        val time = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
        val hour = time.get(java.util.Calendar.HOUR).toDouble()
        val minute = time.get(java.util.Calendar.MINUTE).toDouble()
        val second = time.get(java.util.Calendar.SECOND).toDouble()
        fun hand(angleDegrees: Double, length: Float, width: Float, color: Color) {
            val angle = Math.toRadians(angleDegrees - 90.0)
            val end = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * radius * length,
                center.y + kotlin.math.sin(angle).toFloat() * radius * length
            )
            drawLine(
                color = color,
                start = center,
                end = end,
                strokeWidth = width,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        hand(hour * 30.0 + minute * 0.5, .43f, if (style == 3) 7.dp.toPx() else 5.dp.toPx(), onSurface)
        hand(minute * 6.0 + second * 0.1, .66f, if (style == 3) 5.dp.toPx() else 3.dp.toPx(), onSurface)
        if (showSeconds) hand(second * 6.0, .82f, 1.5.dp.toPx(), accent)
        drawCircle(accent, radius = 5.dp.toPx(), center = center)
    }
}

@Composable
private fun ClockTab(
    page: String, onPage: (String) -> Unit, now: Long, isDark: Boolean, accent: Color,
    clockFont: String, clockSize: Int, timeFormat: String, showSeconds: Boolean,
    clockDisplayMode: String, onClockDisplayMode: (String) -> Unit,
    analogStyle: Int, onAnalogStyle: (Int) -> Unit,
    weatherAllowed: Boolean, voiceAllowed: Boolean,
    fullScreen: Boolean, onFullScreen: () -> Unit, nightMode: Boolean, onNightMode: () -> Unit,
    weatherCity: String, onWeatherCity: (String) -> Unit, weatherText: String, weatherForecastText: String, weatherBusy: Boolean,
    onWeather: () -> Unit, onVoice: () -> Unit,
    alarms: List<AlarmItem>, alarmHistory: List<AlarmHistoryItem>, onAddAlarm: () -> Unit, onEditAlarm: (AlarmItem) -> Unit, onToggleAlarm: (AlarmItem) -> Unit,
    onDeleteAlarm: (AlarmItem) -> Unit, onSkipAlarm: (AlarmItem) -> Unit,
    habits: List<HabitItem>,
    timers: List<TimerItem>,
    timerHours: String, onTimerHours: (String) -> Unit,
    timerMinutes: String, onTimerMinutes: (String) -> Unit,
    timerSeconds: String, onTimerSeconds: (String) -> Unit,
    timerTone: String, onTimerTone: (String) -> Unit,
    timerCustomAudioUri: String, onTimerCustomAudioUri: (String) -> Unit,
    timerVibrationMode: String, onTimerVibrationMode: (String) -> Unit,
    timerVolume: Int, onTimerVolume: (Int) -> Unit,
    timerSoundDuration: Int, onTimerSoundDuration: (Int) -> Unit,
    timerRepeat: Int, onTimerRepeat: (Int) -> Unit,
    timerPresets: List<Int>, customPresetMinutes: String, onCustomPresetMinutes: (String) -> Unit,
    focusWorkMinutes: Int, onFocusWorkMinutes: (Int) -> Unit,
    onStartFocus: () -> Unit, onStopFocus: () -> Unit,
    onSavePreset: () -> Unit,
    onAddTimer: (Long) -> Unit,
    onPauseTimer: (TimerItem) -> Unit, onResumeTimer: (TimerItem) -> Unit,
    onResetTimer: (TimerItem) -> Unit, onExtendTimer: (TimerItem) -> Unit,
    onUpdateTimer: (TimerItem) -> Unit, onDeleteTimer: (TimerItem) -> Unit,
    onPreviewTimerTone: (String, Int) -> Unit,
    stopwatchElapsed: Long, stopwatchRunning: Boolean,
    stopwatchLaps: List<Long>, stopwatchSaved: List<StopwatchResult>,
    onStopwatchStart: () -> Unit, onStopwatchPause: () -> Unit, onStopwatchLap: () -> Unit,
    onStopwatchReset: () -> Unit, onStopwatchStopSave: () -> Unit, onStopwatchShare: () -> Unit,
    onClearStopwatchHistory: () -> Unit,
    worldInput: String, onWorldInput: (String) -> Unit, worldCities: List<String>,
    onAddWorld: (String) -> Unit, onRemoveWorld: (String) -> Unit
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val timerAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val permission = runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (permission.isSuccess) {
                TimerAudioPreviewer.stop()
                onTimerCustomAudioUri(uri.toString())
                onTimerTone("custom")
            } else {
                showLocalizedToast(context, "Could not keep access to this audio file", Toast.LENGTH_LONG)
            }
        }
    }
    val pages = listOf("Clock", "Alarm", "Timer", "Stopwatch", "World")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Clock")) {
        SegmentedTabs(pages, page, accent, onPage)
        when (page) {
            "Clock" -> {
                val date = java.text.SimpleDateFormat("EEEE, d MMMM yyyy", locale).format(java.util.Date(now))
                val timePattern = when (timeFormat) {
                    "24" -> if (showSeconds) "HH:mm:ss" else "HH:mm"
                    else -> if (showSeconds) "hh:mm:ss a" else "hh:mm a"
                }
                val clockFamily = when (clockFont) {
                    "Georgia" -> FontFamily.Serif
                    "monospace" -> FontFamily.Monospace
                    "system-ui" -> FontFamily.Default
                    else -> ChronosManropeFontFamily
                }
                CardSurface {
                    Text(date, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .62f), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip("Digital", clockDisplayMode == "digital", accent) {
                            onClockDisplayMode("digital")
                        }
                        FilterChip("Analog", clockDisplayMode == "analog", accent) {
                            onClockDisplayMode("analog")
                        }
                    }
                    if (clockDisplayMode == "analog") {
                        AnalogClockFace(nowMs = now, style = analogStyle, accent = accent, showSeconds = showSeconds)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..3).forEach { style ->
                                FilterChip("Style $style", analogStyle == style, accent) { onAnalogStyle(style) }
                            }
                        }
                    } else {
                        Text(java.text.SimpleDateFormat(timePattern, locale).format(java.util.Date(now)),
                            fontSize = clockSize.coerceIn(40, 96).sp, fontWeight = FontWeight.Light,
                            fontFamily = clockFamily, letterSpacing = (-2).sp, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Local time · ${ZoneId.systemDefault().id}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f), fontSize = 11.sp)
                        TextButton(onClick = onFullScreen) { Text(if (fullScreen) "Exit full screen" else "Full screen", color = accent) }
                    }
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Night mode", fontSize = 14.sp)
                        Switch(checked = nightMode, onCheckedChange = { onNightMode() })
                    }
                }
                val activeHabits = habits.filterNot { it.archived }
                CardSurface {
                    Text("Favorites", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FavoriteShortcut(
                            title = "Alarm",
                            detail = "${alarms.count { it.enabled }} on",
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Rounded.Alarm, contentDescription = null, tint = accent) },
                            onClick = { onPage("Alarm") }
                        )
                        FavoriteShortcut(
                            title = "Timer",
                            detail = "${timers.count { it.running }} running",
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent) },
                            onClick = { onPage("Timer") }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FavoriteShortcut(
                            title = "Stopwatch",
                            detail = when {
                                stopwatchRunning -> "Running"
                                stopwatchElapsed > 0L -> "Paused"
                                else -> "Ready"
                            },
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = accent) },
                            onClick = { onPage("Stopwatch") }
                        )
                        FavoriteShortcut(
                            title = "Habits",
                            detail = "${activeHabits.count { it.doneToday }}/${activeHabits.size} done today",
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent) },
                            onClick = { onPage("Habits") }
                        )
                    }
                }
                CardSurface {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Cloud, contentDescription = null, tint = accent)
                        Spacer(Modifier.width(8.dp)); Text("Weather", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(value = weatherCity, onValueChange = onWeatherCity, label = { Text("City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    PrimaryButton(label = if (!weatherAllowed) "Weather disabled" else if (weatherBusy) "Loading weather..." else "Get weather", accent = accent, enabled = weatherAllowed && !weatherBusy, onClick = onWeather)
                    Text(if (weatherAllowed) weatherText else "Weather access is off in Privacy settings.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))
                    if (weatherAllowed && weatherForecastText.isNotBlank()) {
                        Text("7-day forecast", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(weatherForecastText, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .78f))
                    }
                    Text("Weather data: Open-Meteo", fontSize = 10.sp, color = AppMuted)
                }
                CardSurface {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = accent)
                        Spacer(Modifier.width(8.dp)); Text("Voice commands", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("English, Hinglish and Hindi: timer five minutes / paanch minute ka timer, alarm 7 am / subah 7 baje alarm, stopwatch start, pause, lap or reset. Speech recognition availability depends on the Android device.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .7f))
                    PrimaryButton(if (voiceAllowed) "Speak a command" else "Voice disabled", accent, enabled = voiceAllowed, onClick = onVoice)
                }
            }
            "Alarm" -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarms", modifier = Modifier.testTag("chronos-destination-content-Alarm"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    PrimaryButton("+ New alarm", accent, onClick = onAddAlarm, compact = true)
                }
                if (alarms.isEmpty()) EmptyHint("No alarms yet. Add your first alarm.")
                alarms.sortedWith(compareBy<AlarmItem> { it.hour }.thenBy { it.minute }).forEach { item ->
                    CardSurface {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text("%02d:%02d".format(item.hour, item.minute), fontSize = 30.sp, fontWeight = FontWeight.Light)
                                Text(item.label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
                                Text(
                                    (when (item.repeat) {
                                        "daily" -> "Daily"
                                        "date" -> "Once · ${item.date}"
                                        "weekdays" -> "Weekdays"
                                        "custom" -> "Custom days"
                                        else -> "Once"
                                    }) + if (item.skipNext) " · Next skipped" else "",
                                    fontSize = 11.sp, color = AppMuted
                                )
                                Text(
                                    "${item.tone.replaceFirstChar { it.uppercase() }} · ${if (item.vibration) "Vibration" else "No vibration"} · ${item.challenge}",
                                    fontSize = 10.sp, color = AppMuted
                                )
                            }
                            Switch(checked = item.enabled, onCheckedChange = { onToggleAlarm(item) })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onSkipAlarm(item) }) { Text(if (item.skipNext) "Cancel skip" else "Skip next", color = accent) }
                            TextButton(onClick = { onEditAlarm(item) }) { Text("Edit", color = accent) }
                            TextButton(onClick = { onDeleteAlarm(item) }) { Text("Delete", color = accent) }
                        }
                    }
                }
                CardSurface {
                    Text("Alarm history", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    if (alarmHistory.isEmpty()) EmptyHint("No alarm history yet.")
                    alarmHistory.take(20).forEach { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.label, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text(item.time, color = AppMuted, fontSize = 11.sp)
                            }
                            Text(item.status, color = accent, fontSize = 11.sp)
                        }
                    }
                }
                Text("For reliable delivery, allow Alarms & reminders and notification access in Android settings.", color = AppMuted, fontSize = 11.sp)
            }
            "Timer" -> {
                val h = timerHours.toIntOrNull() ?: -1
                val minute = timerMinutes.toIntOrNull() ?: -1
                val second = timerSeconds.toIntOrNull() ?: -1
                val totalSeconds = h * 3600L + minute * 60L + second
                val validTimer = h in 0..24 && minute in 0..59 && second in 0..59 &&
                    totalSeconds in 1L..86_400L && (h < 24 || (minute == 0 && second == 0))
                CardSurface {
                    Text("Custom timer (1 second to 24 hours)", modifier = Modifier.testTag("chronos-destination-content-Timer"), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    TimerDialPreview(totalSeconds = totalSeconds, accent = accent)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(timerHours, onTimerHours, label = { Text("Hours") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(timerMinutes, onTimerMinutes, label = { Text("Minutes") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(timerSeconds, onTimerSeconds, label = { Text("Seconds") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    if (!validTimer) Text("Hours 0–24, minutes/seconds 0–59. Minimum 1 second; maximum 24 hours.",
                        color = MaterialTheme.colorScheme.error, fontSize = 11.sp)

                    Text("Tune", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (listOf("def" to "Default", "chime" to "Chime", "beep" to "Beep", "pulse" to "Pulse", "rise" to "Rising") + GeneratedTuneChoices).forEach { (key, label) ->
                            FilterChip(label, timerTone == key, accent) { onTimerTone(key) }
                        }
                        FilterChip("My audio file", timerTone == "custom", accent) {
                            if (timerCustomAudioUri.isNotBlank()) onTimerTone("custom")
                            else timerAudioPicker.launch(arrayOf("audio/*"))
                        }
                    }
                    if (timerTone == "custom") {
                        OutlinedButton(
                            onClick = { timerAudioPicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (timerCustomAudioUri.isBlank()) "Choose audio file" else "Change audio file") }
                        if (timerCustomAudioUri.isNotBlank()) {
                            Text("Custom audio selected", color = AppMuted, fontSize = 11.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = {
                                if (timerTone == "custom") {
                                    TimerAudioPreviewer.play(context, timerCustomAudioUri, timerVolume) {
                                        showLocalizedToast(context, "Could not play this audio file", Toast.LENGTH_LONG)
                                    }
                                } else onPreviewTimerTone(timerTone, timerVolume)
                            },
                            enabled = timerTone != "custom" || timerCustomAudioUri.isNotBlank()
                        ) { Text("Preview tune") }
                        Text("Vibration", fontSize = 12.sp, color = AppMuted)
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("def" to "Default", "on" to "On", "off" to "Off").forEach { (key, label) ->
                            FilterChip(label, timerVibrationMode == key, accent) { onTimerVibrationMode(key) }
                        }
                    }

                    Text("Sound duration", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-1 to "Default", 10 to "10 sec", 30 to "30 sec", 60 to "1 min", 0 to "Until stop").forEach { (value, label) ->
                            FilterChip(label, timerSoundDuration == value, accent) { onTimerSoundDuration(value) }
                        }
                    }
                    Text("Volume · $timerVolume%", fontSize = 12.sp, color = AppMuted)
                    Slider(value = timerVolume.toFloat(), onValueChange = { onTimerVolume(it.roundToInt()) }, valueRange = 10f..100f, steps = 17)
                    Text("Repeat timer", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "No repeat", 1 to "1 more", 3 to "3 more", -1 to "Forever").forEach { (value, label) ->
                            FilterChip(label, timerRepeat == value, accent) { onTimerRepeat(value) }
                        }
                    }
                    PrimaryButton("Start timer", accent, enabled = validTimer, onClick = { onAddTimer(totalSeconds * 1000L) })
                }

                CardSurface {
                    Text("Presets (minutes)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        timerPresets.forEach { minutes -> FilterChip("$minutes min", false, accent) { onAddTimer(minutes * 60_000L) } }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(customPresetMinutes, onCustomPresetMinutes, label = { Text("Custom minutes (1–1440)") },
                            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onSavePreset, enabled = (customPresetMinutes.toIntOrNull() ?: 0) in 1..1440) { Text("Save") }
                    }
                }

                val activeFocus = timers.firstOrNull { it.focusMode }
                CardSurface {
                    Text("Focus (Pomodoro)", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip("Work 25 min", focusWorkMinutes == 25, accent) { onFocusWorkMinutes(25) }
                        FilterChip("Work 50 min", focusWorkMinutes == 50, accent) { onFocusWorkMinutes(50) }
                    }
                    if (activeFocus == null) {
                        PrimaryButton("Start focus", accent, onClick = onStartFocus)
                    } else {
                        val remaining = if (activeFocus.running) (activeFocus.endAtMs - now).coerceAtLeast(0L) else activeFocus.remainingMs
                        Text(
                            "${if (activeFocus.focusPhase == "work") "Work" else "Break"} running · ${formatCountdown(remaining)} left · ${activeFocus.focusCycles} cycles",
                            color = AppMuted, fontSize = 12.sp
                        )
                        OutlinedButton(onClick = onStopFocus, modifier = Modifier.fillMaxWidth()) { Text("Stop focus") }
                    }
                    Text("Work ends with a 5-minute break. The next work cycle starts automatically.",
                        color = AppMuted, fontSize = 11.sp)
                }

                timers.filterNot { it.focusMode }.forEach { timer ->
                    val rem = if (timer.running) (timer.endAtMs - now).coerceAtLeast(0L) else timer.remainingMs
                    val repeatLabel = when {
                        timer.focusMode -> "${timer.focusCycles} focus cycles complete"
                        timer.repeatRemaining == -1 -> "Repeats continuously"
                        timer.repeatRemaining == 0 -> "No repeat"
                        else -> "${timer.repeatRemaining} repeats left"
                    }
                    CardSurface {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(timer.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(repeatLabel, fontSize = 11.sp, color = AppMuted)
                            }
                            Text(formatCountdown(rem), fontSize = 30.sp, fontWeight = FontWeight.Light)
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (listOf("def" to "Default", "chime" to "Chime", "beep" to "Beep", "pulse" to "Pulse", "rise" to "Rising") + GeneratedTuneChoices).forEach { (key, label) ->
                                FilterChip(label, timer.tone == key, accent) { onUpdateTimer(timer.copy(tone = key)) }
                            }
                            if (timer.customAudioUri.isNotBlank()) {
                                FilterChip("My audio file", timer.tone == "custom", accent) {
                                    onUpdateTimer(timer.copy(tone = "custom"))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                if (timer.tone == "custom") {
                                    TimerAudioPreviewer.play(context, timer.customAudioUri, timer.volume) {
                                        showLocalizedToast(context, "Could not play this audio file", Toast.LENGTH_LONG)
                                    }
                                } else onPreviewTimerTone(timer.tone, timer.volume)
                            }) { Text("Preview") }
                            OutlinedButton(onClick = { onExtendTimer(timer) }) { Text("+1 min") }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onResetTimer(timer) }, modifier = Modifier.weight(1f)) { Text("Reset") }
                            if (timer.running) OutlinedButton(onClick = { onPauseTimer(timer) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Pause, null); Text("Pause")
                            } else PrimaryButton("Resume", accent, modifier = Modifier.weight(1f), onClick = { onResumeTimer(timer) }, compact = true)
                            TextButton(onClick = { onDeleteTimer(timer) }) { Text("Delete", color = accent) }
                        }
                    }
                }
                if (timers.isEmpty()) EmptyHint("No active timers.")
            }
            "Stopwatch" -> {
                val lapSplits = CoreLogic.stopwatchLapSplits(stopwatchLaps)
                val bestLap = lapSplits.takeIf { it.size > 1 }?.minOrNull()
                val worstLap = lapSplits.takeIf { it.size > 1 }?.maxOrNull()
                CardSurface {
                    Text("Stopwatch", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(formatStopwatch(stopwatchElapsed), fontSize = 48.sp, fontWeight = FontWeight.Light,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (stopwatchRunning) OutlinedButton(onClick = onStopwatchPause, modifier = Modifier.weight(1f)) { Icon(Icons.Rounded.Pause, null); Text("Pause") }
                        else PrimaryButton(if (stopwatchElapsed == 0L) "Start" else "Resume", accent, modifier = Modifier.weight(1f), onClick = onStopwatchStart)
                        OutlinedButton(onClick = onStopwatchLap, enabled = stopwatchRunning, modifier = Modifier.weight(1f)) { Text("Lap") }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onStopwatchReset, enabled = !stopwatchRunning && stopwatchElapsed > 0L, modifier = Modifier.weight(1f)) { Text("Reset") }
                        PrimaryButton("Stop & save", accent, enabled = stopwatchElapsed > 0L, modifier = Modifier.weight(1f), onClick = onStopwatchStopSave)
                    }
                    OutlinedButton(onClick = onStopwatchShare, enabled = stopwatchSaved.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Share, null, tint = accent); Text("Share last result")
                    }
                }
                CardSurface {
                    Text("Lap details", modifier = Modifier.testTag("chronos-destination-content-Stopwatch"), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    if (lapSplits.size > 1) {
                        Text("Average lap · ${formatStopwatch(lapSplits.average().toLong())}", color = AppMuted, fontSize = 11.sp)
                    }
                    if (stopwatchLaps.isEmpty()) EmptyHint("Lap times will appear here.")
                    stopwatchLaps.forEachIndexed { index, total ->
                        val split = lapSplits[index]
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Lap ${index + 1}", color = AppMuted, fontSize = 12.sp)
                            Text(formatStopwatch(split), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(formatStopwatch(total), fontSize = 12.sp)
                            when (split) {
                                bestLap -> Text("Best", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                worstLap -> Text("Worst", color = AppMuted, fontSize = 10.sp)
                                else -> Spacer(Modifier.width(32.dp))
                            }
                        }
                    }
                }
                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Saved results", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = onClearStopwatchHistory, enabled = stopwatchSaved.isNotEmpty()) { Text("Clear", color = accent) }
                    }
                    if (stopwatchSaved.isEmpty()) EmptyHint("No saved stopwatch results yet.")
                    stopwatchSaved.take(20).forEach { result ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Text(formatStopwatch(result.elapsedMs), fontSize = 22.sp, fontWeight = FontWeight.Medium)
                            Text("${result.lapSplitsMs.size} laps · Best ${result.bestLapMs?.let(::formatStopwatch) ?: "-"} · Worst ${result.worstLapMs?.let(::formatStopwatch) ?: "-"}",
                                color = AppMuted, fontSize = 11.sp)
                            Text(java.text.SimpleDateFormat("d MMM yyyy, HH:mm", locale).format(java.util.Date(result.savedAtMs)),
                                color = AppMuted, fontSize = 10.sp)
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
                    }
                }
            }
            "World" -> {
                val query = worldInput.trim()
                val suggestions = WorldCityOptions.asSequence().filter { (city, zone) ->
                    zone !in worldCities && (
                        query.isBlank() ||
                        city.contains(query, ignoreCase = true) ||
                        zone.contains(query, ignoreCase = true)
                    )
                }.take(if (query.isBlank()) 8 else 30).toList()
                CardSurface {
                    Text("World clock", modifier = Modifier.testTag("chronos-destination-content-World"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = worldInput,
                        onValueChange = onWorldInput,
                        label = { Text("Search city") },
                        placeholder = { Text("Pune, London, New York...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Supported cities", color = AppMuted, fontSize = 11.sp)
                    if (suggestions.isEmpty()) {
                        EmptyHint(if (worldCities.size >= 50) "City limit reached. Remove one city to add another." else "No matching city or time zone.")
                    } else {
                        suggestions.forEach { (city, zone) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { onAddWorld(zone) }.padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(city, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Text(zone, color = AppMuted, fontSize = 10.sp)
                                }
                                TextButton(onClick = { onAddWorld(zone) }) { Text("Add", color = accent) }
                            }
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .06f))
                        }
                    }
                    Text("Times use Android's current time-zone rules, including daylight-saving changes.",
                        fontSize = 10.sp, color = AppMuted)
                }
                if (worldCities.isEmpty()) EmptyHint("Add a city to start your world clock.")
                worldCities.forEach { zone ->
                    val instant = java.time.Instant.ofEpochMilli(now)
                    val cityTime = runCatching { java.time.ZonedDateTime.ofInstant(instant, ZoneId.of(zone)) }.getOrNull()
                    val localTime = java.time.ZonedDateTime.ofInstant(instant, ZoneId.systemDefault())
                    val offsetHours = cityTime?.let {
                        (it.offset.totalSeconds - localTime.offset.totalSeconds) / 3600.0
                    } ?: 0.0
                    val offsetLabel = if (offsetHours % 1.0 == 0.0) {
                        String.format(locale, "%+.0f h", offsetHours)
                    } else {
                        String.format(locale, "%+.1f h", offsetHours)
                    }
                    val isDay = cityTime?.hour?.let { it in 6..17 } ?: false
                    CardSurface {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(worldCityName(zone), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${if (isDay) "Day" else "Night"} · $offsetLabel vs local time",
                                    color = AppMuted, fontSize = 11.sp
                                )
                                Text(zone, color = AppMuted, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(cityTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "--:--",
                                    fontSize = 25.sp, fontWeight = FontWeight.Light)
                                Text(cityTime?.format(DateTimeFormatter.ofPattern("EEE, d MMM")) ?: "",
                                    color = AppMuted, fontSize = 10.sp)
                            }
                            TextButton(onClick = { onRemoveWorld(zone) }) { Text("×", color = accent, fontSize = 20.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkRouteMap(
    points: List<WalkRoutePoint>,
    accent: Color,
    height: androidx.compose.ui.unit.Dp = 220.dp
) {
    val validPoints = remember(points) {
        points.filter { point ->
            point.latitude.isFinite() && point.latitude in -90.0..90.0 &&
                point.longitude.isFinite() && point.longitude in -180.0..180.0
        }
    }
    val routeGeoJson = remember(validPoints) { CoreLogic.walkRouteGeoJson(validPoints) }
    if (routeGeoJson == null) {
        WalkRoutePreview(points, accent, height)
        return
    }

    val minLatitude = validPoints.minOfOrNull { it.latitude } ?: 0.0
    val maxLatitude = validPoints.maxOfOrNull { it.latitude } ?: 0.0
    val minLongitude = validPoints.minOfOrNull { it.longitude } ?: 0.0
    val maxLongitude = validPoints.maxOfOrNull { it.longitude } ?: 0.0
    val centerLatitude = (minLatitude + maxLatitude) / 2.0
    val centerLongitude = (minLongitude + maxLongitude) / 2.0
    val latitudeSpan = maxLatitude - minLatitude
    val longitudeSpan = (maxLongitude - minLongitude) * kotlin.math.cos(Math.toRadians(centerLatitude))
    val routeSpan = maxOf(latitudeSpan, longitudeSpan).coerceAtLeast(0.0002)
    val routeZoom = (14.0 - kotlin.math.ln(routeSpan / 0.002) / kotlin.math.ln(2.0)).coerceIn(10.0, 18.0)
    val cameraCenter = Position(latitude = centerLatitude, longitude = centerLongitude)
    val cameraPosition = CameraPosition(center = cameraCenter, zoom = routeZoom)
    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        initialCameraPosition = cameraPosition
    ) {
        val routeSource = rememberGeoJsonSource(GeoJsonData.JsonString(routeGeoJson))
        LineLayer(
            id = "fitclock-walk-route-outline",
            source = routeSource
        ) {
            color = const(Color.White)
            width = const(7.dp)
        }
        LineLayer(
            id = "fitclock-walk-route-line",
            source = routeSource
        ) {
            color = const(accent)
            width = const(4.dp)
        }
    }

    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(14.dp))) {
        MaplibreMap(state = mapState, modifier = Modifier.fillMaxSize())
        TextButton(
            onClick = { mapState.moveCamera(CameraUpdate(center = cameraCenter, zoom = routeZoom)) },
            modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)
        ) { Text("Fit route", color = Color(0xFF202020), fontSize = 11.sp) }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.92f)).padding(horizontal = 5.dp, vertical = 3.dp)
        ) {
            Text("© OpenMapTiles · © OpenStreetMap contributors", color = Color(0xFF333333), fontSize = 8.sp)
        }
    }
}

@OptIn(org.maplibre.compose.ExperimentalMaplibreComposeApi::class)
@Composable
private fun WalkOfflineMapCard(points: List<WalkRoutePoint>, accent: Color, allowDownload: Boolean) {
    val validPoints = remember(points) {
        points.filter { point ->
            point.latitude.isFinite() && point.latitude in -85.0..85.0 &&
                point.longitude.isFinite() && point.longitude in -180.0..180.0
        }
    }
    val hasRoute = validPoints.size >= 2
    if (!hasRoute) {
        // Do not initialize MapLibre's offline storage until there is a route to save.
        // The empty-route state is the normal first-run experience and should stay lightweight.
        CardSurface {
            Text("Offline map", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Save the latest recorded GPS route area to use the same map without an internet connection.",
                fontSize = 11.sp, color = AppMuted
            )
            Text("No recorded GPS route is available yet.", color = AppMuted, fontSize = 11.sp)
        }
        return
    }
    val offlineStorage = remember { DefaultMapRuntime.instance.offlineStorage }
    val offlineState by offlineStorage.state.collectAsState()
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val minLatitude = validPoints.minOf { it.latitude }
    val maxLatitude = validPoints.maxOf { it.latitude }
    val minLongitude = validPoints.minOf { it.longitude }
    val maxLongitude = validPoints.maxOf { it.longitude }
    val latitudeSpan = maxLatitude - minLatitude
    val longitudeSpan = maxLongitude - minLongitude
    val areaFits = hasRoute && latitudeSpan <= 0.30 && longitudeSpan <= 0.30
    val centerLatitude = (minLatitude + maxLatitude) / 2.0
    val centerLongitude = (minLongitude + maxLongitude) / 2.0
    val latitudePadding = maxOf(latitudeSpan * 0.12, 0.002)
    val longitudePadding = maxOf(longitudeSpan * 0.12, 0.002)
    val bounds = remember(validPoints) {
        BoundingBox(
            west = (minLongitude - longitudePadding).coerceIn(-180.0, 180.0),
            south = (minLatitude - latitudePadding).coerceIn(-85.0, 85.0),
            east = (maxLongitude + longitudePadding).coerceIn(-180.0, 180.0),
            north = (maxLatitude + latitudePadding).coerceIn(-85.0, 85.0)
        )
    }
    val packName = remember(validPoints) {
        String.format(Locale.US, "FITCHRONOS WALK %.5f,%.5f", centerLatitude, centerLongitude)
    }
    val packs = (offlineState as? OfflineStorageState.Ready)?.packs.orEmpty()
    var hasMatchingPack = false
    packs.forEach { pack ->
        val metadata by pack.metadata.collectAsState()
        if (metadata?.decodeToString() == packName) hasMatchingPack = true
    }

    CardSurface {
        Text("Offline map", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Save the latest recorded GPS route area to use the same map without an internet connection.",
            fontSize = 11.sp, color = AppMuted
        )
        when (offlineState) {
            OfflineStorageState.Loading -> Text("Loading offline map storage…", color = AppMuted, fontSize = 11.sp)
            is OfflineStorageState.Failed -> Text(
                "Offline storage unavailable: " +
                    ((offlineState as OfflineStorageState.Failed).cause.message ?: "Unknown error"),
                color = MaterialTheme.colorScheme.error, fontSize = 11.sp
            )
            is OfflineStorageState.Ready -> {
                if (!hasRoute) {
                    Text("No recorded GPS route is available yet.", color = AppMuted, fontSize = 11.sp)
                } else if (!allowDownload) {
                    Text("Finish the walking session before saving its offline map.", color = AppMuted, fontSize = 11.sp)
                } else if (!areaFits) {
                    Text(
                        "This route covers a large area. Record a shorter route to download it as one offline map.",
                        color = MaterialTheme.colorScheme.error, fontSize = 11.sp
                    )
                } else if (!hasMatchingPack) {
                    PrimaryButton(
                        if (creating) "Preparing offline map…" else "Download route map",
                        accent,
                        enabled = !creating,
                        onClick = {
                            creating = true
                            errorMessage = null
                            scope.launch {
                                try {
                                    val pack = offlineStorage.create(
                                        definition = OfflinePackDefinition.TilePyramid(
                                            styleUrl = "https://tiles.openfreemap.org/styles/liberty",
                                            bounds = bounds,
                                            pixelRatio = density,
                                            minZoom = 10.0,
                                            maxZoom = 14.0
                                        ),
                                        metadata = packName.encodeToByteArray()
                                    )
                                    offlineStorage.resume(pack)
                                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    errorMessage = failure.message ?: "Could not prepare the offline map."
                                } finally {
                                    creating = false
                                }
                            }
                        }
                    )
                } else {
                    Text("This route area is saved on this device.", color = AppMuted, fontSize = 11.sp)
                }
            }
            else -> Text("Offline map storage is unavailable.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        }
        errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }

        if (packs.isNotEmpty()) {
            Text("Saved map areas", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            packs.forEach { pack ->
                key(pack) {
                    val metadata by pack.metadata.collectAsState()
                    val progress by pack.downloadProgress.collectAsState()
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(metadata?.decodeToString() ?: "Saved route area", fontSize = 11.sp)
                        when (progress) {
                            is DownloadProgress.Healthy -> {
                                val healthy = progress as DownloadProgress.Healthy
                                val fraction = if (healthy.requiredResourceCount > 0L) {
                                    (healthy.completedResourceCount.toFloat() / healthy.requiredResourceCount).coerceIn(0f, 1f)
                                } else 0f
                                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                                val progressLabel = when (healthy.status) {
                                    DownloadStatus.Complete -> "Ready for offline use"
                                    DownloadStatus.Paused -> "Paused · " + healthy.completedResourceCount + " resources saved"
                                    DownloadStatus.Downloading -> "Downloading · " + healthy.completedResourceCount + " resources saved"
                                    else -> "Checking map resources"
                                }
                                Text(progressLabel, color = AppMuted, fontSize = 10.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (healthy.status == DownloadStatus.Paused) {
                                        TextButton(onClick = { offlineStorage.resume(pack) }) { Text("Resume") }
                                    } else if (healthy.status == DownloadStatus.Downloading) {
                                        TextButton(onClick = { offlineStorage.pause(pack) }) { Text("Pause") }
                                    }
                                    TextButton(onClick = {
                                        scope.launch {
                                            runCatching { offlineStorage.delete(pack) }
                                                .onFailure { errorMessage = it.message ?: "Could not delete this map." }
                                        }
                                    }) {
                                        Text("Delete", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            is DownloadProgress.Error -> {
                                Text("Download failed: " + (progress as DownloadProgress.Error).message,
                                    color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                TextButton(onClick = { offlineStorage.resume(pack) }) { Text("Retry") }
                            }
                            DownloadProgress.NotReported -> Text("Waiting for download status…", color = AppMuted, fontSize = 10.sp)
                            DownloadProgress.Deleted -> Unit
                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkRoutePreview(
    points: List<WalkRoutePoint>,
    accent: Color,
    height: androidx.compose.ui.unit.Dp = 132.dp
) {
    if (points.isEmpty()) return
    val minLatitude = points.minOf { it.latitude }
    val maxLatitude = points.maxOf { it.latitude }
    val minLongitude = points.minOf { it.longitude }
    val maxLongitude = points.maxOf { it.longitude }
    val latitudeSpan = (maxLatitude - minLatitude).coerceAtLeast(0.00001)
    val longitudeSpan = (maxLongitude - minLongitude).coerceAtLeast(0.00001)

    Canvas(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.035f))) {
        val inset = 16.dp.toPx()
        val usableWidth = (size.width - inset * 2).coerceAtLeast(1f)
        val usableHeight = (size.height - inset * 2).coerceAtLeast(1f)
        val path = Path()
        points.forEachIndexed { index, point ->
            val x = inset + ((point.longitude - minLongitude) / longitudeSpan).toFloat() * usableWidth
            val y = inset + (1f - ((point.latitude - minLatitude) / latitudeSpan).toFloat()) * usableHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, accent, style = Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        val first = points.first()
        val last = points.last()
        val startX = inset + ((first.longitude - minLongitude) / longitudeSpan).toFloat() * usableWidth
        val startY = inset + (1f - ((first.latitude - minLatitude) / latitudeSpan).toFloat()) * usableHeight
        val endX = inset + ((last.longitude - minLongitude) / longitudeSpan).toFloat() * usableWidth
        val endY = inset + (1f - ((last.latitude - minLatitude) / latitudeSpan).toFloat()) * usableHeight
        drawCircle(Color(0xFF2E9D65), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(startX, startY))
        drawCircle(Color(0xFFE05B4D), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(endX, endY))
    }
}

@Composable
private fun HealthTab(
    page: String, onPage: (String) -> Unit, stepCount: Long,
    healthConnectSteps: Long?, healthConnectHeartRate: Long?, healthConnectOxygenSaturation: Double?,
    healthConnectStatus: String, healthConnectBusy: Boolean,
    onConnectHealthConnect: () -> Unit, goal: Int,
    stepHistory: List<StepDayRecord>,
    walkingSeconds: Long, runningSeconds: Long,
    currentStepActivity: String, stepDetectorAvailable: Boolean, stepFallbackActive: Boolean,
    onResetTodaySteps: () -> Unit, onClearStepHistory: () -> Unit,
    tracking: Boolean, onTracking: (Boolean) -> Unit,
    inactivityReminderEnabled: Boolean, inactivityReminderMinutes: Int,
    onInactivityReminderChange: (Boolean, Int) -> Unit,
    age: String, weight: String, height: String, onProfile: (String, String, String) -> Unit,
    workouts: List<WorkoutItem>, activeWorkout: WorkoutSession?, nowMs: Long,
    onStartWorkout: (String, String, Double) -> Unit, onFinishWorkout: () -> Unit,
    breathMinutes: Int, onBreathMinutes: (Int) -> Unit,
    breathRunning: Boolean, breathSeconds: Long, onBreathToggle: () -> Unit,
    sleepStart: Long, sleepHistory: List<SleepItem>,
    sleepSettings: SleepScheduleSettings,
    nightMode: Boolean, onNightMode: (Boolean) -> Unit,
    onSaveSleepSettings: (SleepScheduleSettings) -> Unit,
    onCreateWakeAlarm: (String) -> Unit,
    sleepSoundPlaying: Boolean,
    onSleepSoundStart: (String, Int) -> Unit, onSleepSoundStop: () -> Unit,
    onSleepStart: () -> Unit, onSleepFinish: () -> Unit,
    reminders: List<ReminderItem>, hydrationSettings: HydrationSettings,
    onAddReminder: (ReminderItem) -> Unit, onDeleteReminder: (ReminderItem) -> Unit,
    onUpdateReminder: (ReminderItem) -> Unit,
    onHydrationSettings: (Boolean, Int) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var stepReportDays by remember { mutableIntStateOf(7) }
    var showClearStepHistory by remember { mutableStateOf(false) }
    var walkSnapshot by remember { mutableStateOf(WalkSessionSnapshot()) }
    var walkHistory by remember { mutableStateOf(emptyList<WalkHistoryItem>()) }
    val walkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (locationGranted) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_START)
            )
        }
    }
    LaunchedEffect(page) {
        if (page == "Steps") {
            while (true) {
                val latestWalkData = withContext(Dispatchers.IO) {
                    LocalStore.walkSnapshot(context) to LocalStore.walkHistory(context)
                }
                walkSnapshot = latestWalkData.first
                walkHistory = latestWalkData.second
                delay(1000L)
            }
        }
    }
    val pages = listOf("Steps", "Fitness", "Breathing", "Sleep", "Reminders")
    var workoutType by remember { mutableStateOf("walking") }
    var workoutCustomName by remember { mutableStateOf("") }
    var reminderText by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("13:00") }
    var editingReminder by remember { mutableStateOf<ReminderItem?>(null) }
    var editReminderText by remember { mutableStateOf("") }
    var editReminderTime by remember { mutableStateOf("13:00") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Health")) {
        SegmentedTabs(pages, page, accent, onPage)
        when (page) {
            "Steps" -> HealthPageContent {
                CardSurface {
                    Text("GPS walking session", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (!walkSnapshot.active) "Track distance, steps, duration and estimated calories."
                        else if (walkSnapshot.paused) "Walking session paused"
                        else "GPS session active · keep FITCLOCK running in the notification area",
                        fontSize = 12.sp, color = AppMuted
                    )
                    val offlineRoutePoints = if (walkSnapshot.routePoints.size >= 2) {
                        walkSnapshot.routePoints
                    } else {
                        walkHistory.firstOrNull { it.routePoints.size >= 2 }?.routePoints.orEmpty()
                    }
                    if (walkSnapshot.routePoints.isNotEmpty()) {
                        Text("GPS route trace · ${walkSnapshot.routePoints.size} points", color = AppMuted, fontSize = 10.sp)
                        WalkRouteMap(walkSnapshot.routePoints, accent)
                    }
                    WalkOfflineMapCard(offlineRoutePoints, accent, allowDownload = !walkSnapshot.active)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("DISTANCE", color = AppMuted, fontSize = 10.sp)
                            Text(String.format(locale, "%.2f km", walkSnapshot.distanceMeters / 1000.0), fontSize = 22.sp)
                        }
                        Column {
                            Text("STEPS", color = AppMuted, fontSize = 10.sp)
                            Text(walkSnapshot.steps.toString(), fontSize = 22.sp)
                        }
                        Column {
                            Text("TIME", color = AppMuted, fontSize = 10.sp)
                            Text(formatStopwatch(walkSnapshot.elapsedMs), fontSize = 18.sp)
                        }
                    }
                    if (!walkSnapshot.active) {
                        PrimaryButton("Start walking", accent, onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) {
                                ContextCompat.startForegroundService(context,
                                    Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_START))
                            } else {
                                walkPermissionLauncher.launch(arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACTIVITY_RECOGNITION
                                ))
                            }
                        })
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (walkSnapshot.paused) {
                                PrimaryButton("Resume", accent, modifier = Modifier.weight(1f), onClick = {
                                    ContextCompat.startForegroundService(context,
                                        Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_RESUME))
                                })
                            } else {
                                OutlinedButton(onClick = {
                                    context.startService(Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_PAUSE))
                                }, modifier = Modifier.weight(1f)) { Text("Pause") }
                            }
                            OutlinedButton(onClick = {
                                context.startService(Intent(context, WalkTrackingService::class.java).setAction(WalkTrackingService.ACTION_FINISH))
                            }, modifier = Modifier.weight(1f)) { Text("Finish") }
                        }
                    }
                    Text("GPS needs location permission. Step count uses the device step detector when available.",
                        fontSize = 10.sp, color = AppMuted)
                }
                if (walkHistory.isNotEmpty()) {
                    CardSurface {
                        Text("Walking history", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        walkHistory.take(10).forEach { session ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                                Text(java.text.SimpleDateFormat("d MMM yyyy, HH:mm", locale).format(java.util.Date(session.startedAtMs)),
                                    fontWeight = FontWeight.Medium, fontSize = 12.sp)
                                val walkSummary = String.format(
                                    locale, "%.2f km · %d steps · %.0f kcal · %s",
                                    session.distanceMeters / 1000.0, session.steps, session.calories, formatStopwatch(session.elapsedMs)
                                )
                                val averageSpeed = CoreLogic.averageWalkSpeedKmh(session.distanceMeters, session.elapsedMs)
                                Text(
                                    averageSpeed?.let { "$walkSummary · avg %.1f km/h".format(locale, it) } ?: walkSummary,
                                    color = AppMuted, fontSize = 11.sp
                                )
                                if (session.routePoints.size >= 2) {
                                    WalkRoutePreview(session.routePoints, accent, height = 104.dp)
                                    Text("Saved GPS route · ${session.routePoints.size} points", color = AppMuted, fontSize = 10.sp)
                                }
                            }
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                        }
                    }
                }

                CardSurface {
                    Text("Today's steps", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(142.dp), contentAlignment = Alignment.Center) {
                            val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f)
                            Canvas(Modifier.fillMaxSize()) {
                                drawArc(trackColor, -90f, 360f, false,
                                    style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round))
                                drawArc(accent, -90f, (stepCount.toFloat() / goal.coerceAtLeast(1) * 360f).coerceIn(0f, 360f), false,
                                    style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stepCount.toString(), fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                                Text("steps", fontSize = 11.sp, color = AppMuted)
                            }
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(Modifier.weight(1f)) {
                            val estimatedKm = stepCount * (height.toDoubleOrNull() ?: 170.0) * 0.415 / 100000.0
                            Text("${"%.2f".format(estimatedKm)} km", fontSize = 22.sp, fontWeight = FontWeight.Light)
                            Text("Estimated distance", fontSize = 11.sp, color = AppMuted)
                            Spacer(Modifier.height(10.dp))
                            Text("Goal $goal", fontSize = 14.sp)
                            Text("${(stepCount * 100 / goal.coerceAtLeast(1)).coerceAtMost(100)}% complete", fontSize = 11.sp, color = AppMuted)
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Phone step tracking", fontWeight = FontWeight.SemiBold)
                            Text("Uses the hardware step counter; no demo values are added.", fontSize = 11.sp, color = AppMuted)
                        }
                        Switch(checked = tracking, onCheckedChange = onTracking)
                    }
                    if (tracking) Text("Tracking service is active. Android may show an ongoing notification.", fontSize = 11.sp, color = accent)
                    else Text("Carry your phone with you. If this device has no step-counter sensor, tracking remains unavailable.", fontSize = 11.sp, color = AppMuted)
                }
                CardSurface {
                    val wearLastSync = LocalStore.getLong(context, "wear_last_sync_at_ms", 0L)
                    val wearPeerName = LocalStore.getString(context, "wear_peer_name", "")
                    Text("Wear OS watch", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            wearLastSync > 0L -> "Watch data received · ${SimpleDateFormat("MMM d, h:mm a", locale).format(Date(wearLastSync))}"
                            LocalStore.getBoolean(context, "wear_peer_connected", false) -> "${wearPeerName.ifBlank { "Watch" }} connected · waiting for step data"
                            else -> "No watch step data synced yet."
                        },
                        color = AppMuted, fontSize = 11.sp
                    )
                    Text("Watch and phone steps are merged per minute using the higher source count, never added together.", color = AppMuted, fontSize = 10.sp)
                }
                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Health Connect", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("Today's steps, heart rate and SpO₂ · read-only", fontSize = 11.sp, color = AppMuted)
                        }
                        TextButton(onClick = onConnectHealthConnect, enabled = !healthConnectBusy) {
                            Text(if (healthConnectBusy) "Syncing..." else if (
                                healthConnectSteps == null && healthConnectHeartRate == null &&
                                healthConnectOxygenSaturation == null
                            ) "Connect" else "Refresh", color = accent)
                        }
                    }
                    Text(
                        healthConnectSteps?.let { "$it steps" } ?: "No steps record today",
                        fontSize = 24.sp, fontWeight = FontWeight.Medium
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Average heart rate", color = AppMuted, fontSize = 11.sp)
                            Text(healthConnectHeartRate?.let { "$it bpm" } ?: "No heart-rate record today",
                                fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Latest oxygen saturation", color = AppMuted, fontSize = 11.sp)
                            Text(healthConnectOxygenSaturation?.let {
                                String.format(locale, "%.1f%%", it)
                            } ?: "No SpO₂ record today", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Text(healthConnectStatus, color = AppMuted, fontSize = 11.sp)
                    Text(
                        "Values come only from records shared with Health Connect. Missing records stay blank; nothing is estimated or added to phone steps.",
                        color = AppMuted, fontSize = 10.sp
                    )
                }

                val weightKg = weight.toDoubleOrNull() ?: 65.0
                val strideMeters = (height.toDoubleOrNull() ?: 170.0) * 0.415 / 100.0
                val estimatedDistanceKm = stepCount * strideMeters / 1000.0
                val activeSeconds = walkingSeconds + runningSeconds
                val estimatedSpeed = if (activeSeconds > 0L) estimatedDistanceKm / (activeSeconds / 3600.0) else 0.0
                val estimatedCalories = (
                    3.5 * weightKg * walkingSeconds + 9.8 * weightKg * runningSeconds
                ) / 3600.0
                CardSurface {
                    Text("Activity data", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Walking", fontSize = 12.sp, color = AppMuted)
                            Text("${walkingSeconds / 60} min", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Running", fontSize = 12.sp, color = AppMuted)
                            Text("${runningSeconds / 60} min", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Calories", fontSize = 12.sp, color = AppMuted)
                            Text("${estimatedCalories.roundToInt()} kcal", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Activity: ${when (currentStepActivity) { "walk" -> "Walking"; "run" -> "Running"; else -> "Idle" }}",
                            color = accent, fontSize = 12.sp)
                        Text("Average speed · ${"%.1f".format(estimatedSpeed)} km/h",
                            color = AppMuted, fontSize = 11.sp)
                    }
                    when {
                        !tracking -> Text("Turn on phone step tracking to measure walk/run cadence.",
                            color = AppMuted, fontSize = 10.sp)
                        !stepDetectorAvailable -> Text("Walking/running cadence unavailable: this phone does not expose a hardware step-detector sensor, or Motion permission is off.",
                            color = AppMuted, fontSize = 10.sp)
                        stepFallbackActive -> Text("Accelerometer fallback is active. Step totals and cadence may vary with phone placement and movement.",
                            color = AppMuted, fontSize = 10.sp)
                        else -> Text("Cadence uses real hardware step-detector events. Distance and calories are estimates, not medical measurements.",
                            color = AppMuted, fontSize = 10.sp)
                    }
                }

                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Inactivity reminder", fontWeight = FontWeight.SemiBold)
                            Text("Remind me when no movement is detected during my waking hours.", color = AppMuted, fontSize = 11.sp)
                        }
                        Switch(checked = inactivityReminderEnabled, onCheckedChange = { onInactivityReminderChange(it, inactivityReminderMinutes) })
                    }
                    if (inactivityReminderEnabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30, 60, 90, 120).forEach { minutes ->
                                FilterChip("$minutes min", inactivityReminderMinutes == minutes, accent) { onInactivityReminderChange(true, minutes) }
                            }
                        }
                        Text("Only runs while step tracking is on. Uses your saved sleep schedule and never bypasses Do Not Disturb.", color = AppMuted, fontSize = 10.sp)
                    }
                }

                val reportRows = (0 until stepReportDays).map { offset ->
                    val day = LocalDate.now().minusDays(offset.toLong())
                    val count = if (offset == 0) stepCount else {
                        stepHistory.firstOrNull { it.date == day.toString() }?.steps ?: 0L
                    }
                    day to count
                }.reversed()
                val reportTotal = reportRows.sumOf { it.second }
                val reportAverage = if (reportRows.isEmpty()) 0L else reportTotal / reportRows.size
                val reportGoalDays = reportRows.count { it.second >= goal }
                val reportMax = maxOf(goal.toLong(), reportRows.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Reports", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            FilterChip("Weekly", stepReportDays == 7, accent) { stepReportDays = 7 }
                            FilterChip("Monthly", stepReportDays == 30, accent) { stepReportDays = 30 }
                        }
                    }
                    Text("Average ${reportAverage} steps · Total ${reportTotal} · Goal met ${reportGoalDays} days",
                        color = AppMuted, fontSize = 11.sp)
                    reportRows.forEach { (date, count) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                date.format(DateTimeFormatter.ofPattern(if (stepReportDays == 7) "EEE" else "d")),
                                color = AppMuted, fontSize = 10.sp, modifier = Modifier.width(28.dp)
                            )
                            Box(
                                Modifier.weight(1f).height(9.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                            ) {
                                Box(
                                    Modifier.fillMaxWidth((count.toFloat() / reportMax).coerceIn(0f, 1f))
                                        .fillMaxHeight().clip(CircleShape).background(accent)
                                )
                            }
                            Text(count.toString(), fontSize = 10.sp, color = AppMuted, modifier = Modifier.width(48.dp), textAlign = TextAlign.End)
                        }
                    }
                    Text("Only recorded phone-sensor days are shown; missing days are zero, not estimated.",
                        color = AppMuted, fontSize = 10.sp)
                }

                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Activity history", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { showClearStepHistory = true }, enabled = stepHistory.isNotEmpty()) {
                            Text("Clear history", color = accent)
                        }
                    }
                    val activityRows = listOf(LocalDate.now().toString() to stepCount) + stepHistory.take(6).map { it.date to it.steps }
                    if (activityRows.all { it.second == 0L }) EmptyHint("No recorded activity history yet.")
                    activityRows.forEach { (dateText, count) ->
                        val record = stepHistory.firstOrNull { it.date == dateText }
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    runCatching { LocalDate.parse(dateText).format(DateTimeFormatter.ofPattern("EEE, d MMM")) }.getOrDefault(dateText),
                                    fontSize = 12.sp
                                )
                                if (record != null && (record.walkingSeconds > 0L || record.runningSeconds > 0L)) {
                                    Text("Walk ${record.walkingSeconds / 60}m · Run ${record.runningSeconds / 60}m",
                                        color = AppMuted, fontSize = 10.sp)
                                }
                            }
                            Text("$count steps", color = AppMuted, fontSize = 12.sp)
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                    }
                }

                CardSurface {
                    Text("Reset", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedButton(onClick = onResetTodaySteps, modifier = Modifier.fillMaxWidth()) {
                        Text("Reset today's steps")
                    }
                    Text("Only today's count resets. Previous daily history stays saved.",
                        color = AppMuted, fontSize = 10.sp)
                }

                if (showClearStepHistory) {
                    AlertDialog(
                        onDismissRequest = { showClearStepHistory = false },
                        title = { Text("Clear activity history?") },
                        text = { Text("Past daily step records will be deleted. Today's live count will remain.") },
                        confirmButton = {
                            TextButton(onClick = {
                                onClearStepHistory()
                                showClearStepHistory = false
                            }) { Text("Clear", color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showClearStepHistory = false }) { Text("Cancel") }
                        }
                    )
                }
            }
            "Fitness" -> HealthPageContent {
                var localAge by remember(age) { mutableStateOf(age) }
                var localWeight by remember(weight) { mutableStateOf(weight) }
                var localHeight by remember(height) { mutableStateOf(height) }
                val parsedWeight = localWeight.toDoubleOrNull()
                val parsedHeight = localHeight.toDoubleOrNull()
                val bmi = if (parsedWeight != null && parsedHeight != null) CoreLogic.bmiValue(parsedWeight, parsedHeight) else null
                val stepLength = parsedHeight?.let(CoreLogic::estimatedStepLengthCm)
                CardSurface {
                    Text("Body profile", modifier = Modifier.testTag("chronos-destination-content-Fitness"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            localAge, { localAge = it.filter(Char::isDigit).take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            localWeight, { localWeight = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        localHeight, { localHeight = it.filter(Char::isDigit).take(3) },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (bmi != null) {
                        Text("BMI estimate: ${"%.1f".format(bmi)} · ${CoreLogic.bmiCategory(bmi)}",
                            fontSize = 14.sp)
                    } else {
                        Text("Enter a valid weight and height to calculate BMI.", color = AppMuted, fontSize = 12.sp)
                    }
                    if (stepLength != null) {
                        Text("Estimated step length: ${"%.0f".format(stepLength)} cm (height based)",
                            color = AppMuted, fontSize = 11.sp)
                    }
                    PrimaryButton(
                        "Save profile", accent,
                        enabled = (localAge.toIntOrNull() ?: 0) in 1..120 && bmi != null,
                        onClick = { onProfile(localAge, localWeight, localHeight) }
                    )
                    Text("BMI is an estimate and not a medical diagnosis.", color = AppMuted, fontSize = 10.sp)
                }

                val activeElapsedMs = activeWorkout?.let { (nowMs - it.startedAtMs).coerceAtLeast(0L) } ?: 0L
                val weekStart = LocalDate.now().minusDays(6)
                val weeklyWorkouts = workouts.filter { item ->
                    runCatching { LocalDate.parse(item.date) }.getOrNull()?.let { !it.isBefore(weekStart) } == true
                }
                val weeklyWorkoutCalories = weeklyWorkouts.sumOf { it.calories }
                val today = LocalDate.now()
                val weeklyStepHistory = stepHistory.filter { record ->
                    runCatching { LocalDate.parse(record.date) }.getOrNull()?.let {
                        !it.isBefore(weekStart) && it.isBefore(today)
                    } == true
                }
                val safeWeightKg = parsedWeight ?: Double.NaN
                val weeklyStepCalories = CoreLogic.estimateStepCalories(
                    safeWeightKg, walkingSeconds, runningSeconds
                ) + weeklyStepHistory.sumOf { record ->
                    CoreLogic.estimateStepCalories(
                        safeWeightKg, record.walkingSeconds, record.runningSeconds
                    )
                }
                val weeklyTotalCalories = weeklyWorkoutCalories + weeklyStepCalories
                CardSurface {
                    Text("Workout", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    if (activeWorkout == null) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("walking" to "Walking", "running" to "Running", "cycling" to "Cycling", "custom" to "Custom").forEach { (key, label) ->
                                FilterChip(label, workoutType == key, accent) { workoutType = key }
                            }
                        }
                        if (workoutType == "custom") {
                            OutlinedTextField(
                                workoutCustomName, { workoutCustomName = it },
                                label = { Text("Custom workout name") },
                                singleLine = true, modifier = Modifier.fillMaxWidth()
                            )
                        }
                        val defaultLabel = when (workoutType) {
                            "walking" -> "Walking"
                            "running" -> "Running"
                            "cycling" -> "Cycling"
                            else -> workoutCustomName.trim().ifBlank { "Custom workout" }
                        }
                        val met = when (workoutType) {
                            "walking" -> 3.5
                            "running" -> 9.8
                            "cycling" -> 7.5
                            else -> 5.0
                        }
                        Text("Calories are estimated from MET, body weight and elapsed time.", color = AppMuted, fontSize = 11.sp)
                        PrimaryButton(
                            "Start workout", accent,
                            enabled = workoutType != "custom" || workoutCustomName.isNotBlank(),
                            onClick = { onStartWorkout(workoutType, defaultLabel, met) }
                        )
                    } else {
                        Text(activeWorkout.label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Workout in progress", color = AppMuted, fontSize = 12.sp)
                        Text(formatStopwatch(activeElapsedMs), fontSize = 36.sp, fontWeight = FontWeight.Light)
                        Text("MET ${"%.1f".format(activeWorkout.met)} · ${activeWorkout.type.replaceFirstChar(Char::uppercase)}",
                            color = AppMuted, fontSize = 11.sp)
                        PrimaryButton("Finish & save workout", accent, onClick = onFinishWorkout)
                    }
                }

                CardSurface {
                    Text("Weekly calories · last 7 days", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("Workout · $weeklyWorkoutCalories kcal", fontSize = 15.sp)
                    Text("Steps se · ${weeklyStepCalories.roundToInt()} kcal", fontSize = 15.sp)
                    Text("Total · ${weeklyTotalCalories.roundToInt()} kcal", fontSize = 28.sp, fontWeight = FontWeight.Light, color = accent)
                    Text("${weeklyWorkouts.size} workouts recorded", color = AppMuted, fontSize = 11.sp)
                    Text("Step calories are estimates based on walking/running activity time and body weight.",
                        color = AppMuted, fontSize = 10.sp)
                }

                CardSurface {
                    Text("Workout history", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    if (workouts.isEmpty()) EmptyHint("No workouts recorded yet.")
                    workouts.take(10).forEach { item ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                            Text(item.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                "${item.date} · ${(item.durationMs / 60_000.0).roundToInt()} min · ${item.calories} kcal",
                                color = AppMuted, fontSize = 11.sp
                            )
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                    }
                }
            }
            "Breathing" -> HealthPageContent {
                val phase = CoreLogic.breathingPhaseIndex(breathSeconds)
                val phaseLabel = if (!breathRunning) "Ready" else listOf("Inhale", "Hold", "Exhale")[phase]
                val scaleTarget = when {
                    !breathRunning -> 1f
                    phase == 2 -> 0.8f
                    else -> 1.08f
                }
                val scale by animateFloatAsState(
                    targetValue = scaleTarget,
                    animationSpec = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
                    label = "breathingScale"
                )
                CardSurface {
                    Text("Guided breathing", modifier = Modifier.testTag("chronos-destination-content-Breathing"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size((150 * scale).dp)
                                .background(accent.copy(alpha = .16f), CircleShape)
                                .border(2.dp, accent, CircleShape)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = localizeChronosText(context, "Guided breathing circle")
                                    stateDescription = localizeChronosText(context, phaseLabel)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (!breathRunning) "Breathe" else phaseLabel, fontSize = 19.sp, color = accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(1, 3, 5).forEach { FilterChip("$it min", breathMinutes == it, accent) { onBreathMinutes(it) } } }
                    PrimaryButton(if (breathRunning) "Pause" else "Start breathing", accent, onClick = onBreathToggle)
                    Text("Cycle: 4 seconds inhale · 4 seconds hold · 4 seconds exhale", fontSize = 11.sp, color = AppMuted)
                    Text("Elapsed ${breathSeconds}s", fontSize = 12.sp, color = AppMuted)
                }
            }
            "Sleep" -> HealthPageContent {
                var bedtime by remember(sleepSettings.bedtime) { mutableStateOf(sleepSettings.bedtime) }
                var wakeTime by remember(sleepSettings.wakeTime) { mutableStateOf(sleepSettings.wakeTime) }
                var reminderLead by remember(sleepSettings.reminderLeadMinutes) { mutableIntStateOf(sleepSettings.reminderLeadMinutes) }
                var sleepGoal by remember(sleepSettings.sleepGoalHours) { mutableIntStateOf(sleepSettings.sleepGoalHours) }
                var soundKind by remember { mutableStateOf("white") }
                var soundTimer by remember { mutableIntStateOf(0) }
                LaunchedEffect(sleepSoundPlaying, soundTimer) {
                    if (sleepSoundPlaying && soundTimer > 0) {
                        delay(soundTimer * 60_000L)
                        onSleepSoundStop()
                    }
                }

                CardSurface {
                    Text("Bedtime & sleep schedule", modifier = Modifier.testTag("chronos-destination-content-Sleep"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Target bedtime and wake-up time", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Bedtime", fontSize = 11.sp, color = AppMuted)
                            OutlinedButton(onClick = {
                                val t = runCatching { java.time.LocalTime.parse(bedtime) }.getOrDefault(java.time.LocalTime.of(23, 0))
                                TimePickerDialog(context, { _, h, min -> bedtime = "%02d:%02d".format(h, min) }, t.hour, t.minute, true).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(bedtime) }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Wake-up", fontSize = 11.sp, color = AppMuted)
                            OutlinedButton(onClick = {
                                val t = runCatching { java.time.LocalTime.parse(wakeTime) }.getOrDefault(java.time.LocalTime.of(6, 30))
                                TimePickerDialog(context, { _, h, min -> wakeTime = "%02d:%02d".format(h, min) }, t.hour, t.minute, true).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(wakeTime) }
                        }
                    }
                    Text("Sleep goal", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6, 7, 8, 9, 10).forEach { hours ->
                            FilterChip("$hours hours", sleepGoal == hours, accent) { sleepGoal = hours }
                        }
                    }
                    Text("Bedtime reminder", fontSize = 12.sp, color = AppMuted)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Off", 15 to "15 min", 30 to "30 min", 60 to "1 hour").forEach { (value, label) ->
                            FilterChip(label, reminderLead == value, accent) { reminderLead = value }
                        }
                    }
                    PrimaryButton("Save sleep schedule", accent, onClick = {
                        onSaveSleepSettings(SleepScheduleSettings(
                            bedtime = bedtime, wakeTime = wakeTime,
                            reminderLeadMinutes = reminderLead, sleepGoalHours = sleepGoal
                        ))
                    })
                    OutlinedButton(onClick = { onCreateWakeAlarm(wakeTime) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Alarm, null, tint = accent)
                        Text("Create daily wake-up alarm")
                    }
                    Text("A daily wake alarm is created with a 20-minute Smart Wake window when motion tracking is available.",
                        fontSize = 11.sp, color = AppMuted)
                }

                CardSurface {
                    Text("Sleep log", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (sleepStart > 0L) "Sleep session started ${java.text.SimpleDateFormat("hh:mm a", locale).format(java.util.Date(sleepStart))}" else "Record when you go to sleep and wake up.", fontSize = 13.sp, color = AppMuted)
                    PrimaryButton(if (sleepStart > 0L) "Wake up and save" else "Went to sleep", accent, onClick = { if (sleepStart > 0L) onSleepFinish() else onSleepStart() })
                    Text("Target: $sleepGoal hours", color = AppMuted, fontSize = 11.sp)
                }

                CardSurface {
                    Text("Sleep sounds", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("white" to "White noise", "brown" to "Brown noise", "rain" to "Rain").forEach { (key, label) ->
                            FilterChip(label, soundKind == key, accent) { soundKind = key }
                        }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "No timer", 15 to "15 min", 30 to "30 min", 60 to "60 min").forEach { (value, label) ->
                            FilterChip(label, soundTimer == value, accent) { soundTimer = value }
                        }
                    }
                    PrimaryButton(
                        if (sleepSoundPlaying) "Stop sleep sound" else "Play sleep sound",
                        accent,
                        onClick = {
                            if (sleepSoundPlaying) onSleepSoundStop()
                            else onSleepSoundStart(soundKind, soundTimer)
                        }
                    )
                    Text("Sound continues in the background and stops automatically when its timer ends.",
                        fontSize = 11.sp, color = AppMuted)
                }

                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Night mode (screen dim)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Switch(checked = nightMode, onCheckedChange = onNightMode)
                    }
                }

                val sleepSummary = CoreLogic.sleepSummary(
                    sleepHistory,
                    java.time.Instant.now(),
                    ZoneId.systemDefault(),
                    sleepGoal
                )
                CardSurface {
                    Text("7-day sleep summary", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Average per recorded night", color = AppMuted, fontSize = 11.sp)
                            Text(
                                sleepSummary.averageMinutesPerNight?.let { "${it / 60}h ${it % 60}m" } ?: "—",
                                fontSize = 19.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Goal nights", color = AppMuted, fontSize = 11.sp)
                            Text(
                                "${sleepSummary.goalNights}/${sleepSummary.nightsRecorded}",
                                fontSize = 19.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        "Last recorded night: " + (sleepSummary.latestNightMinutes?.let {
                            "${it / 60}h ${it % 60}m"
                        } ?: "—"),
                        color = AppMuted, fontSize = 11.sp
                    )
                    Text(
                        "Calculated from completed sleep logs only. No sleep stages or sensor-based sleep score are inferred.",
                        color = AppMuted, fontSize = 10.sp
                    )
                }

                Text("Sleep history", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                if (sleepHistory.isEmpty()) EmptyHint("No sleep sessions recorded yet.")
                sleepHistory.take(30).forEach { item ->
                    CardSurface {
                        Text("${item.durationMinutes / 60}h ${item.durationMinutes % 60}m", fontSize = 22.sp)
                        Text(java.text.SimpleDateFormat("d MMM yyyy", locale).format(java.util.Date(item.endAtMs)), color = AppMuted, fontSize = 11.sp)
                        Text("Goal ${sleepGoal}h · ${if (item.durationMinutes >= sleepGoal * 60) "Goal reached" else "Below goal"}",
                            color = AppMuted, fontSize = 11.sp)
                    }
                }
            }
            "Reminders" -> HealthPageContent {
                CardSurface {
                    Text("Custom reminders", modifier = Modifier.testTag("chronos-destination-content-Reminders"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            OutlinedTextField(reminderText, { reminderText = it }, label = { Text("Reminder text") },
                                singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedButton(onClick = {
                            val parsed = runCatching { java.time.LocalTime.parse(reminderTime) }.getOrDefault(java.time.LocalTime.of(13, 0))
                            TimePickerDialog(context, { _, hour, minute ->
                                reminderTime = "%02d:%02d".format(hour, minute)
                            }, parsed.hour, parsed.minute, true).show()
                        }) { Text(reminderTime) }
                    }
                    PrimaryButton("Add reminder", accent, enabled = reminderText.isNotBlank(), onClick = {
                        if (reminderText.isNotBlank()) {
                            onAddReminder(ReminderItem(time = reminderTime, text = reminderText.trim()))
                            reminderText = ""
                        }
                    })
                    if (reminders.isEmpty()) EmptyHint("No reminders created yet.")
                    reminders.forEach { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text(if (item.enabled) "Every day · ${item.time}" else "Paused · ${item.time}", color = AppMuted, fontSize = 11.sp)
                            }
                            Switch(checked = item.enabled, onCheckedChange = { enabled ->
                                onUpdateReminder(item.copy(enabled = enabled))
                            })
                            TextButton(onClick = {
                                editingReminder = item
                                editReminderText = item.text
                                editReminderTime = item.time
                            }) { Text("Edit", color = accent) }
                            TextButton(onClick = { onDeleteReminder(item) }) { Text("Delete", color = accent) }
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                    }
                    editingReminder?.let { item ->
                        AlertDialog(
                            onDismissRequest = { editingReminder = null },
                            title = { Text("Edit reminder") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = editReminderText,
                                        onValueChange = { editReminderText = it.take(120) },
                                        label = { Text("Reminder text") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(onClick = {
                                        val parsed = runCatching { java.time.LocalTime.parse(editReminderTime) }
                                            .getOrDefault(java.time.LocalTime.of(13, 0))
                                        TimePickerDialog(context, { _, hour, minute ->
                                            editReminderTime = "%02d:%02d".format(hour, minute)
                                        }, parsed.hour, parsed.minute, true).show()
                                    }) { Text(editReminderTime) }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    val validTime = runCatching { java.time.LocalTime.parse(editReminderTime) }.getOrNull()
                                    if (validTime != null && editReminderText.isNotBlank()) {
                                        onUpdateReminder(item.copy(text = editReminderText.trim(), time = editReminderTime))
                                        editingReminder = null
                                    }
                                }) { Text("Save") }
                            },
                            dismissButton = {
                                TextButton(onClick = { editingReminder = null }) { Text("Cancel") }
                            }
                        )
                    }
                }
                CardSurface {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Hydration reminder", fontWeight = FontWeight.SemiBold)
                            Text("Repeat water reminders while enabled.", color = AppMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = hydrationSettings.enabled,
                            onCheckedChange = { onHydrationSettings(it, hydrationSettings.intervalMinutes) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 90).forEach { minutes ->
                            FilterChip("$minutes min", hydrationSettings.intervalMinutes == minutes, accent) {
                                onHydrationSettings(hydrationSettings.enabled, minutes)
                            }
                        }
                    }
                    Text("Interval selected: every ${hydrationSettings.intervalMinutes} minutes", fontSize = 11.sp, color = AppMuted)
                    Text("Notifications use Android's local scheduler and are restored after device reboot.", fontSize = 11.sp, color = AppMuted)
                }
            }
        }
    }
}

@Composable
private fun CalendarTab(
    events: List<CalendarEventItem>,
    onAdd: (String) -> Unit,
    onEdit: (CalendarEventItem) -> Unit,
    onDelete: (CalendarEventItem) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var view by remember { mutableStateOf("day") }
    var search by remember { mutableStateOf("") }
    var deviceEvents by remember { mutableStateOf(emptyList<CalendarEventItem>()) }
    var calendarSyncBusy by remember { mutableStateOf(false) }
    var calendarSyncMessage by remember { mutableStateOf("Device calendar is read-only. Sync a month to show its events here.") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary
    val selected = runCatching { LocalDate.parse(selectedDate) }.getOrDefault(LocalDate.now())
    fun syncDeviceMonth() {
        val requestedMonth = month
        scope.launch {
            calendarSyncBusy = true
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    CalendarProviderRepository.queryEvents(
                        context, requestedMonth.atDay(1), requestedMonth.plusMonths(1).atDay(1)
                    )
                }
            }
            result.onSuccess { loaded ->
                deviceEvents = loaded
                calendarSyncMessage = "Read-only device events · ${loaded.size} occurrence(s) for ${requestedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))}."
            }.onFailure { error ->
                calendarSyncMessage = error.message ?: "Could not read device calendar."
            }
            calendarSyncBusy = false
        }
    }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) syncDeviceMonth()
        else calendarSyncMessage = "Calendar permission was denied. Local events still work normally."
    }
    fun requestDeviceCalendarSync() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED) {
            syncDeviceMonth()
        } else {
            calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
        }
    }
    val displayedEvents = events + deviceEvents
    val visibleDates = when (view) {
        "week" -> {
            val start = selected.minusDays((selected.dayOfWeek.value % 7).toLong())
            (0..6).map { start.plusDays(it.toLong()) }
        }
        "month" -> (1..month.lengthOfMonth()).map { month.atDay(it) }
        else -> listOf(selected)
    }
    fun eventsOn(date: LocalDate): List<CalendarEventItem> =
        displayedEvents.filter { CoreLogic.eventOccursOn(it, date) }
            .sortedWith(compareByDescending<CalendarEventItem> { it.allDay }.thenBy { it.startTime })
    val query = search.trim().lowercase(locale)
    val rangeEvents = visibleDates.flatMap { date -> eventsOn(date).filter { query.isBlank() || it.title.lowercase(locale).contains(query) }.map { date to it } }
    val upcoming = (0..29).asSequence()
        .flatMap { offset ->
            val date = LocalDate.now().plusDays(offset.toLong())
            eventsOn(date).asSequence().map { date to it }
        }
        .filter { query.isBlank() || it.second.title.lowercase(locale).contains(query) }
        .take(6).toList()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Calendar")) {
        CardSurface {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Row {
                    TextButton(onClick = { month = month.minusMonths(1); selectedDate = month.atDay(1).toString(); deviceEvents = emptyList(); calendarSyncMessage = "Sync the selected month to refresh device events." }) { Text("‹", color = accent, fontSize = 22.sp) }
                    TextButton(onClick = { month = month.plusMonths(1); selectedDate = month.atDay(1).toString(); deviceEvents = emptyList(); calendarSyncMessage = "Sync the selected month to refresh device events." }) { Text("›", color = accent, fontSize = 22.sp) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(it, color = AppMuted, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            val firstOffset = month.atDay(1).dayOfWeek.value % 7
            val slots = ((firstOffset + month.lengthOfMonth() + 6) / 7) * 7
            (0 until slots step 7).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    (0..6).forEach { col ->
                        val day = row + col - firstOffset + 1
                        if (day in 1..month.lengthOfMonth()) {
                            val date = month.atDay(day)
                            val isSelected = selectedDate == date.toString()
                            val hasEvent = eventsOn(date).isNotEmpty()
                            Box(
                                Modifier.weight(1f).padding(2.dp).height(38.dp).clip(CircleShape)
                                    .background(if (isSelected) accent else Color.Transparent)
                                    .clickable { selectedDate = date.toString(); month = YearMonth.from(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(day.toString(), color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                if (hasEvent) Box(
                                    Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp).size(4.dp)
                                        .clip(CircleShape).background(if (isSelected) Color.White else accent)
                                )
                            }
                        } else Spacer(Modifier.weight(1f).height(38.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { selectedDate = LocalDate.now().toString(); month = YearMonth.now() }) { Text("Today", color = accent) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("day", "week", "month").forEach { mode ->
                        FilterChip(mode.replaceFirstChar(Char::uppercase), view == mode, accent) { view = mode }
                    }
                }
            }
        }

        CardSurface {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                label = { Text("Search events") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (view == "day") "Events" else if (view == "week") "Week events" else "Month events",
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (view == "day") selectedDate else if (view == "week") "${visibleDates.first()} – ${visibleDates.last()}" else month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        color = AppMuted, fontSize = 11.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { requestDeviceCalendarSync() }, enabled = !calendarSyncBusy) {
                        Text(if (calendarSyncBusy) "Syncing…" else "Sync device", color = accent, fontSize = 11.sp)
                    }
                    PrimaryButton("+ Add", accent, onClick = { onAdd(selectedDate) }, compact = true)
                }
            }
            Text(calendarSyncMessage, fontSize = 10.sp, color = AppMuted)
            if (rangeEvents.isEmpty()) EmptyHint(if (query.isBlank()) "No events in this range." else "No matching events.")
            rangeEvents.forEach { (date, event) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = event.id >= 0L) { onEdit(event) }.padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(
                        runCatching { Color(android.graphics.Color.parseColor(event.color)) }.getOrDefault(accent)
                    ))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(event.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            if (event.important) Text("  Important", color = accent, fontSize = 10.sp)
                        }
                        Text(
                            "${if (event.allDay) "All day" else "${event.startTime}–${event.endTime}"} · ${event.category} · ${event.repeat}",
                            color = AppMuted, fontSize = 11.sp
                        )
                        if (view != "day") Text(date.toString(), color = AppMuted, fontSize = 10.sp)
                    }
                    if (event.id >= 0L) TextButton(onClick = { onDelete(event) }) { Text("Delete", color = accent) }
                    else Text("Device", color = AppMuted, fontSize = 10.sp)
                }
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
            }
        }

        CardSurface {
            Text("Upcoming · next 30 days", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            if (upcoming.isEmpty()) EmptyHint("No upcoming events.")
            upcoming.forEach { (date, event) ->
                Row(
                    Modifier.fillMaxWidth().clickable { selectedDate = date.toString(); month = YearMonth.from(date); if (event.id >= 0L) onEdit(event) }
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(event.title, fontWeight = FontWeight.Medium)
                        Text("${date.format(DateTimeFormatter.ofPattern("d MMM"))} · ${if (event.allDay) "All day" else event.startTime}",
                            color = AppMuted, fontSize = 11.sp)
                    }
                    if (event.important) Text("Important", color = accent, fontSize = 10.sp)
                }
            }
        }
        Text("FITCLOCK events stay on-device. Device calendar entries are read-only imports and are never edited or deleted here.", fontSize = 11.sp, color = AppMuted)
    }
}

@Composable
private fun EventEditorDialog(
    initial: CalendarEventItem?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (CalendarEventItem) -> Unit,
    onDelete: (CalendarEventItem) -> Unit
) {
    val context = LocalContext.current
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var date by remember(initial?.id) { mutableStateOf(initial?.date ?: defaultDate) }
    var allDay by remember(initial?.id) { mutableStateOf(initial?.allDay ?: false) }
    var startTime by remember(initial?.id) { mutableStateOf(initial?.startTime ?: "09:00") }
    var endTime by remember(initial?.id) { mutableStateOf(initial?.endTime ?: "10:00") }
    var repeat by remember(initial?.id) { mutableStateOf(initial?.repeat ?: "none") }
    var reminder by remember(initial?.id) { mutableStateOf((initial?.reminderMinutes ?: 15).toString()) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "Personal") }
    var important by remember(initial?.id) { mutableStateOf(initial?.important ?: false) }
    var description by remember(initial?.id) { mutableStateOf(initial?.description.orEmpty()) }
    var colorHex by remember(initial?.id) { mutableStateOf(initial?.color ?: "#F2601F") }
    val categories = listOf("Personal", "Work", "Health", "Family", "Study", "Other")
    val colors = listOf("#F2601F", "#6F8F72", "#64748B", "#8B6DB0", "#D97757", "#1E8E5A", "#0EA5E9", "#F4D03F")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New event" else "Edit event") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Event title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Date", fontSize = 11.sp, color = AppMuted)
                        Text(date, fontSize = 14.sp)
                    }
                    OutlinedButton(onClick = {
                        val parsed = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
                        DatePickerDialog(context, { _, year, month, day ->
                            date = LocalDate.of(year, month + 1, day).toString()
                        }, parsed.year, parsed.monthValue - 1, parsed.dayOfMonth).show()
                    }) { Text("Choose date") }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("All day")
                    Switch(checked = allDay, onCheckedChange = { allDay = it })
                }
                if (!allDay) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Start", color = AppMuted, fontSize = 11.sp)
                            OutlinedButton(onClick = {
                                val parsed = runCatching { java.time.LocalTime.parse(startTime) }.getOrDefault(java.time.LocalTime.of(9, 0))
                                TimePickerDialog(context, { _, h, min -> startTime = "%02d:%02d".format(h, min) }, parsed.hour, parsed.minute, true).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(startTime) }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("End", color = AppMuted, fontSize = 11.sp)
                            OutlinedButton(onClick = {
                                val parsed = runCatching { java.time.LocalTime.parse(endTime) }.getOrDefault(java.time.LocalTime.of(10, 0))
                                TimePickerDialog(context, { _, h, min -> endTime = "%02d:%02d".format(h, min) }, parsed.hour, parsed.minute, true).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(endTime) }
                        }
                    }
                }
                Text("Repeat", fontSize = 12.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to "None", "daily" to "Daily", "weekly" to "Weekly", "monthly" to "Monthly", "yearly" to "Yearly").forEach { (key, label) ->
                        FilterChip(label, repeat == key, MaterialTheme.colorScheme.primary) { repeat = key }
                    }
                }
                Text("Reminder · minutes before event", fontSize = 12.sp, color = AppMuted)
                OutlinedTextField(reminder, { reminder = it.filter(Char::isDigit).take(4) },
                    label = { Text("0 = at start") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                Text("Category", fontSize = 12.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { FilterChip(it, category == it, MaterialTheme.colorScheme.primary) { category = it } }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Important event")
                    Switch(checked = important, onCheckedChange = { important = it })
                }
                OutlinedTextField(description, { description = it }, label = { Text("Description") },
                    minLines = 2, modifier = Modifier.fillMaxWidth())
                Text("Color", fontSize = 12.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    colors.forEach { hex ->
                        Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .then(if (colorHex == hex) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { colorHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val rem = reminder.toIntOrNull() ?: 15
                if (title.isBlank() || rem !in 0..1440 || (!allDay && endTime < startTime)) {
                    showLocalizedToast(context, "Check title, reminder and event times", Toast.LENGTH_SHORT)
                } else {
                    onSave(CalendarEventItem(
                        id = initial?.id ?: System.currentTimeMillis(),
                        title = title.trim(),
                        date = date,
                        category = category,
                        description = description.trim(),
                        startTime = if (allDay) "" else startTime,
                        endTime = if (allDay) "" else endTime,
                        repeat = repeat,
                        reminderMinutes = rem,
                        allDay = allDay,
                        important = important,
                        color = colorHex
                    ))
                }
            }) { Text("Save", color = MaterialTheme.colorScheme.primary) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = { onDelete(initial) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}


@Composable
private fun HabitsTab(
    habits: List<HabitItem>,
    onAdd: () -> Unit,
    onEdit: (HabitItem) -> Unit,
    onToggle: (HabitItem) -> Unit,
    onArchive: (HabitItem) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val active = habits.filterNot { it.archived }
    val done = active.count { it.doneToday }
    val percent = if (active.isEmpty()) 0 else (done * 100f / active.size).roundToInt()
    var view by remember { mutableStateOf("active") }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    val categories = listOf("Health", "Fitness", "Study", "Work", "Personal Development", "Sleep", "Meditation", "Water Drinking", "Reading", "Custom")
    val visible = (if (view == "active") active else habits.filter { it.archived })
        .let { list -> categoryFilter?.let { cat -> list.filter { it.category == cat } } ?: list }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Habits")) {
        CardSurface {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Today's progress", fontSize = 12.sp, color = AppMuted)
                    Text("$percent%", fontSize = 38.sp, fontWeight = FontWeight.Light)
                    Text("$done / ${active.size} completed", fontSize = 13.sp, color = AppMuted)
                }
                PrimaryButton("+", accent, modifier = Modifier.width(54.dp), compact = false, onClick = onAdd)
            }
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))) {
                Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(accent, CircleShape))
            }
        }

        CardSurface {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row {
                    TextButton(onClick = { month = month.minusMonths(1) }) { Text("‹", color = accent, fontSize = 22.sp) }
                    TextButton(onClick = { if (month < YearMonth.now()) month = month.plusMonths(1) }, enabled = month < YearMonth.now()) { Text("›", color = accent, fontSize = 22.sp) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(it, color = AppMuted, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            val offset = month.atDay(1).dayOfWeek.value - 1
            val slots = ((offset + month.lengthOfMonth() + 6) / 7) * 7
            var completedDays = 0
            var missedDays = 0
            repeat(slots / 7) { week ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { weekday ->
                        val dayNumber = week * 7 + weekday - offset + 1
                        if (dayNumber in 1..month.lengthOfMonth()) {
                            val date = month.atDay(dayNumber)
                            val key = date.toString()
                            val required = active.filter { habit ->
                                runCatching { LocalDate.parse(habit.startDate) }.getOrDefault(date) <= date
                            }
                            val allDone = required.isNotEmpty() && required.all { key in it.completedDays }
                            val missed = !allDone && date < LocalDate.now() && required.isNotEmpty()
                            if (allDone) completedDays++
                            if (missed) missedDays++
                            Box(
                                Modifier.weight(1f).padding(2.dp).height(34.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (allDone) accent else if (missed) MaterialTheme.colorScheme.error.copy(alpha = .10f) else MaterialTheme.colorScheme.onSurface.copy(alpha = .035f))
                                    .then(if (date == LocalDate.now()) Modifier.border(1.dp, accent, RoundedCornerShape(10.dp)) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (allDone) "✓" else if (missed) "×" else "", color = if (allDone) Color.White else MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Spacer(Modifier.weight(1f).height(34.dp))
                        }
                    }
                }
            }
            Text("$completedDays / ${month.lengthOfMonth()} days completed · $missedDays missed", color = AppMuted, fontSize = 11.sp)
            Text("Days are marked complete only when every active habit created by that date was completed.", color = AppMuted, fontSize = 10.sp)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip("Active", view == "active", accent) { view = "active" }
            FilterChip("Archive", view == "archive", accent) { view = "archive" }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip("All", categoryFilter == null, accent) { categoryFilter = null }
            categories.forEach { category ->
                FilterChip(category, categoryFilter == category, accent) {
                    categoryFilter = if (categoryFilter == category) null else category
                }
            }
        }

        visible.forEach { habit ->
            val startDate = runCatching { LocalDate.parse(habit.startDate) }.getOrDefault(LocalDate.now())
            val stats = CoreLogic.habitStreakStats(habit.completedDays, startDate)
            val habitColor = runCatching { Color(android.graphics.Color.parseColor(habit.color)) }.getOrDefault(accent)
            CardSurface {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (stats.completedToday) habitColor else MaterialTheme.colorScheme.onSurface.copy(alpha = .07f))
                            .clickable(enabled = view == "active") { onToggle(habit) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (stats.completedToday) Icon(Icons.Rounded.CheckCircle, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(habit.name, fontWeight = FontWeight.SemiBold)
                        Text(habit.category + " · " + habit.frequency.replaceFirstChar { it.uppercase() } + " · " + habit.priority,
                            fontSize = 11.sp, color = habitColor)
                        Text("Streak ${stats.currentStreak} · Best ${stats.longestStreak} · ${stats.completionPercent30Days}% (30 days)",
                            fontSize = 11.sp, color = AppMuted)
                        if (habit.reminderTime.isNotBlank()) Text("Reminder · ${habit.reminderTime}", fontSize = 10.sp, color = AppMuted)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onEdit(habit) }) { Text("Edit", color = accent) }
                    TextButton(onClick = { onArchive(habit) }) { Text(if (habit.archived) "Restore" else "Archive", color = accent) }
                }
            }
        }
        if (visible.isEmpty()) EmptyHint(if (view == "archive") "Archive is empty." else "No habits here. Add your first habit.")
    }
}

@Composable
private fun WidgetsTab(
    widgets: List<WidgetDesignItem>,
    nowMs: Long,
    stepCount: Long,
    goal: Int,
    alarms: List<AlarmItem>,
    timers: List<TimerItem>,
    stopwatchElapsed: Long,
    weatherText: String,
    worldCities: List<String>,
    heightCm: String,
    onWidgetsChange: (List<WidgetDesignItem>) -> Unit,
    onTapAction: (String) -> Unit,
    onAddNative: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val locale = LocalConfiguration.current.locales[0]
    val types = listOf(
        "digital" to "Digital clock", "analog" to "Analog clock", "date" to "Date",
        "clockdate" to "Clock + Date", "clockwx" to "Clock + Weather", "alarm" to "Next alarm",
        "timer" to "Timer countdown", "stopwatch" to "Stopwatch", "steps" to "Step counter",
        "fitness" to "Steps + KM", "battery" to "Battery", "world" to "World clock"
    )
    val palette = listOf("#FFFFFF", "#F7F6F3", "#151515", "#252525", "#ECEBE7", "#DDE8E0", "#E8E2F2", "#F2601F")
    var newType by remember { mutableStateOf("digital") }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    val selected = widgets.firstOrNull { it.id == selectedId } ?: widgets.firstOrNull()
    val widgetContext = LocalContext.current
    var widgetPreviewBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(selected?.backgroundImageUri) {
        val imageUri = selected?.backgroundImageUri.orEmpty()
        widgetPreviewBitmap = if (imageUri.isBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                widgetContext.contentResolver.openInputStream(Uri.parse(imageUri))?.use {
                    BitmapFactory.decodeStream(it)
                }
            }.getOrNull()
        }
    }
    val batteryIntent = remember(widgetContext) {
        runCatching { widgetContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }.getOrNull()
    }
    val batteryLevel = batteryIntent?.let {
        val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else null
    }
    fun changeSelected(transform: (WidgetDesignItem) -> WidgetDesignItem) {
        val current = selected ?: return
        onWidgetsChange(widgets.map { if (it.id == current.id) transform(it) else it })
    }
    val widgetImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val result = runCatching {
                val bytes = widgetContext.contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= 400_000) { "Choose an image smaller than 400 KB." }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: error("Could not read the selected image.")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                require(bounds.outWidth > 0 && bounds.outHeight > 0) { "The selected file is not a supported image." }
                require(bounds.outWidth.toLong() * bounds.outHeight.toLong() <= 20_000_000L) {
                    "Image dimensions must not exceed 20 megapixels."
                }
                val current = selected ?: error("Select a widget design first.")
                widgetContext.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                changeSelected { it.copy(backgroundImageUri = uri.toString()) }
                current.backgroundImageUri.takeIf { it.isNotBlank() && it != uri.toString() }?.let { old ->
                    runCatching {
                        widgetContext.contentResolver.releasePersistableUriPermission(
                            Uri.parse(old), Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }
                ChronosClockWidgetProvider.refreshAll(widgetContext)
            }
            result.onSuccess {
                showLocalizedToast(widgetContext, "Widget background image saved", Toast.LENGTH_SHORT)
            }.onFailure {
                showLocalizedToast(widgetContext, it.message ?: "Image could not be added", Toast.LENGTH_LONG)
            }
        }
    }
    val timePattern = if (selected?.format24Hour == true) {
        if (selected.showSeconds) "HH:mm:ss" else "HH:mm"
    } else {
        if (selected?.showSeconds == true) "hh:mm:ss a" else "hh:mm a"
    }
    val timeText = java.text.SimpleDateFormat(timePattern, locale).format(java.util.Date(nowMs))
    val dateText = java.text.SimpleDateFormat("EEE, d MMM", locale).format(java.util.Date(nowMs))
    val background = selected?.let {
        runCatching { Color(android.graphics.Color.parseColor(it.background)) }.getOrDefault(Color.White)
    } ?: Color.White
    val foreground = selected?.let {
        runCatching { Color(android.graphics.Color.parseColor(it.textColor)) }.getOrDefault(Color.DarkGray)
    } ?: Color.DarkGray
    val borderColor = selected?.let {
        runCatching { Color(android.graphics.Color.parseColor(it.borderColor)) }.getOrDefault(Color.Black)
    } ?: Color.Black
    val typeLabel = selected?.let { item -> types.firstOrNull { it.first == item.type }?.second ?: item.type } ?: ""

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Widgets")) {
        CardSurface {
            Text("Widgets · customization", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Create separate designs and keep each widget's settings independent.", color = AppMuted, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("New widget type", color = AppMuted, fontSize = 11.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        types.forEach { (key, label) -> FilterChip(label, newType == key, accent) { newType = key } }
                    }
                }
            }
            PrimaryButton("Add new widget", accent, onClick = {
                val id = (widgets.maxOfOrNull { it.id } ?: 0L) + 1L
                val item = WidgetDesignItem(id = id, type = newType)
                onWidgetsChange(widgets + item)
                selectedId = id
            })
        }

        CardSurface {
            Text("Saved designs", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            if (widgets.isEmpty()) EmptyHint("No widget designs yet. Add your first design above.")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                widgets.forEach { item ->
                    FilterChip("#${item.id} · ${types.firstOrNull { it.first == item.type }?.second ?: item.type}",
                        selected?.id == item.id, accent) { selectedId = item.id }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        selected?.let { current ->
                            val id = (widgets.maxOfOrNull { it.id } ?: 0L) + 1L
                            onWidgetsChange(widgets + current.copy(id = id))
                            selectedId = id
                        }
                    },
                    enabled = selected != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Duplicate") }
                OutlinedButton(
                    onClick = {
                        selected?.let { current ->
                            val remaining = widgets.filterNot { it.id == current.id }
                            onWidgetsChange(remaining)
                            selectedId = remaining.firstOrNull()?.id
                        }
                    },
                    enabled = selected != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Delete") }
            }
        }

        if (selected != null) {
            val item = selected
            val previewWidth = when (item.size) { "S" -> 150.dp; "L" -> 286.dp; else -> 250.dp }
            val previewHeight = when (item.size) { "S" -> 140.dp; "L" -> 190.dp; else -> 135.dp }
            val weight = when (item.fontWeight) {
                200 -> FontWeight.ExtraLight
                300 -> FontWeight.Light
                500 -> FontWeight.Medium
                700 -> FontWeight.Bold
                else -> FontWeight.Normal
            }
            val font = when (item.font) {
                "Georgia" -> FontFamily.Serif
                "monospace" -> FontFamily.Monospace
                "system-ui" -> FontFamily.Default
                else -> ChronosManropeFontFamily
            }
            val showAnalog = item.type == "analog" ||
                (item.design == "analog" && item.type in listOf("digital", "clockdate", "clockwx"))
            val activeAlarm = alarms.filter { it.enabled }.minByOrNull { it.hour * 60 + it.minute }
            val activeTimer = timers.firstOrNull { it.running }
            val primaryText: String
            val secondaryText: String
            when (item.type) {
                "digital", "analog" -> {
                    primaryText = timeText
                    secondaryText = if (item.showDate) dateText else ""
                }
                "date" -> {
                    primaryText = java.text.SimpleDateFormat("EEEE, d MMMM", locale).format(java.util.Date(nowMs))
                    secondaryText = ""
                }
                "clockdate" -> {
                    primaryText = timeText
                    secondaryText = if (item.showDate) dateText else ""
                }
                "clockwx" -> {
                    primaryText = timeText
                    secondaryText = if (item.showWeather) weatherText else ""
                }
                "alarm" -> {
                    primaryText = "Next alarm"
                    secondaryText = activeAlarm?.let { "%02d:%02d · %s".format(it.hour, it.minute, it.label) } ?: "No alarm scheduled"
                }
                "timer" -> {
                    primaryText = activeTimer?.let { formatCountdown((it.endAtMs - nowMs).coerceAtLeast(0L)) } ?: "No timer"
                    secondaryText = activeTimer?.label ?: "No active timer"
                }
                "stopwatch" -> {
                    primaryText = formatStopwatch(stopwatchElapsed)
                    secondaryText = "Stopwatch"
                }
                "steps" -> {
                    primaryText = stepCount.toString()
                    secondaryText = "Daily goal · $goal"
                }
                "fitness" -> {
                    val km = stepCount * (heightCm.toDoubleOrNull()?.let { it * 0.415 } ?: 70.55) / 100000.0
                    primaryText = stepCount.toString()
                    secondaryText = "${"%.2f".format(km)} km estimated"
                }
                "battery" -> {
                    primaryText = batteryLevel?.let { "$it%" } ?: "Unavailable"
                    secondaryText = "Phone battery"
                }
                "world" -> {
                    primaryText = worldCities.take(3).joinToString("   ") { city ->
                        val localTime = runCatching {
                            java.time.ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMs), ZoneId.of(city))
                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                        }.getOrDefault("--:--")
                        "$city $localTime"
                    }
                    secondaryText = "World clock"
                }
                else -> {
                    primaryText = timeText
                    secondaryText = ""
                }
            }
            val secondary = buildList {
                if (secondaryText.isNotBlank()) add(secondaryText)
                if (item.showSteps && item.type in listOf("digital", "analog", "date", "clockdate", "clockwx")) add("$stepCount steps")
            }
            CardSurface {
                Text("Live preview · $typeLabel", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.width(previewWidth).height(previewHeight)
                            .shadow(if (item.shadow) 8.dp else 0.dp, RoundedCornerShape(item.radius.dp))
                            .clip(RoundedCornerShape(item.radius.dp))
                            .background(background.copy(alpha = if (widgetPreviewBitmap == null) item.backgroundAlpha.coerceIn(0, 100) / 100f else 1f))
                            .then(if (item.borderWidth > 0) Modifier.border(item.borderWidth.dp, borderColor, RoundedCornerShape(item.radius.dp)) else Modifier)
                            .clickable { onTapAction(item.tapAction) },
                        contentAlignment = Alignment.Center
                    ) {
                        widgetPreviewBitmap?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = item.backgroundAlpha.coerceIn(0, 100) / 100f
                            )
                        }
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (showAnalog) {
                                WidgetAnalogFace(nowMs = nowMs, color = foreground, size = if (item.size == "S") 82.dp else 94.dp)
                            } else {
                                Text(
                                    primaryText,
                                    color = foreground,
                                    fontSize = (if (item.type == "date") item.fontSize * .6f else item.fontSize.toFloat()).sp,
                                    fontWeight = weight,
                                    fontFamily = font,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                            secondary.take(if (item.size == "S") 1 else 2).forEach { line ->
                                Text(line, color = foreground.copy(alpha = .8f), fontSize = 11.sp, fontFamily = font, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
                Text("Tap action: ${item.tapAction} · Refresh: ${item.refresh}", color = AppMuted, fontSize = 10.sp)
            }

            CardSurface {
                Text("Size & design", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("S", "M", "L").forEach { value -> FilterChip(value, item.size == value, accent) { changeSelected { it.copy(size = value) } } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("digital" to "Digital", "analog" to "Analog").forEach { (value, label) ->
                        FilterChip(label, item.design == value, accent) { changeSelected { it.copy(design = value) } }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("stack" to "Stack", "row" to "Row").forEach { (value, label) ->
                        FilterChip(label, item.layout == value, accent) { changeSelected { it.copy(layout = value) } }
                    }
                }
            }

            CardSurface {
                Text("Background image", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (item.backgroundImageUri.isBlank()) "No image selected. Use a PNG, JPEG or WebP image up to 400 KB."
                    else "A custom background image is saved for this design.",
                    color = AppMuted,
                    fontSize = 11.sp
                )
                OutlinedButton(
                    onClick = { widgetImageLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp")) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Choose background image") }
                if (item.backgroundImageUri.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                widgetContext.contentResolver.releasePersistableUriPermission(
                                    Uri.parse(item.backgroundImageUri), Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            }
                            changeSelected { it.copy(backgroundImageUri = "") }
                            ChronosClockWidgetProvider.refreshAll(widgetContext)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Remove background image") }
                }
            }

            CardSurface {
                Text("Colors & transparency", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Background", fontSize = 11.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(hex)))
                                .then(if (item.background.equals(hex, true)) Modifier.border(2.dp, accent, CircleShape) else Modifier)
                                .clickable { changeSelected { it.copy(background = hex) } }
                        )
                    }
                }
                Text("Text colour", fontSize = 11.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(hex)))
                                .then(if (item.textColor.equals(hex, true)) Modifier.border(2.dp, accent, CircleShape) else Modifier)
                                .clickable { changeSelected { it.copy(textColor = hex) } }
                        )
                    }
                }
                Text("Border colour", fontSize = 11.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(hex)))
                                .then(if (item.borderColor.equals(hex, true)) Modifier.border(2.dp, accent, CircleShape) else Modifier)
                                .clickable { changeSelected { it.copy(borderColor = hex) } }
                        )
                    }
                }
                Text("Background opacity · ${item.backgroundAlpha}%", color = AppMuted, fontSize = 11.sp)
                Slider(value = item.backgroundAlpha.toFloat(), onValueChange = { value -> changeSelected { it.copy(backgroundAlpha = value.roundToInt()) } }, valueRange = 0f..100f)
            }

            CardSurface {
                Text("Typography & shape", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Font", color = AppMuted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Manrope", "Georgia", "monospace", "system-ui").forEach { value ->
                        FilterChip(value, item.font == value, accent) { changeSelected { it.copy(font = value) } }
                    }
                }
                Text("Font size · ${item.fontSize}", color = AppMuted, fontSize = 11.sp)
                Slider(value = item.fontSize.toFloat(), onValueChange = { value -> changeSelected { it.copy(fontSize = value.roundToInt()) } }, valueRange = 20f..96f)
                Text("Font weight", color = AppMuted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(200 to "Light", 300 to "Regular", 500 to "Medium", 700 to "Bold").forEach { (value, label) ->
                        FilterChip(label, item.fontWeight == value, accent) { changeSelected { it.copy(fontWeight = value) } }
                    }
                }
                Text("Corner radius · ${item.radius}", color = AppMuted, fontSize = 11.sp)
                Slider(value = item.radius.toFloat(), onValueChange = { value -> changeSelected { it.copy(radius = value.roundToInt()) } }, valueRange = 0f..48f)
                Text("Border width · ${item.borderWidth}", color = AppMuted, fontSize = 11.sp)
                Slider(value = item.borderWidth.toFloat(), onValueChange = { value -> changeSelected { it.copy(borderWidth = value.roundToInt()) } }, valueRange = 0f..4f, steps = 3)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Shadow")
                    Switch(checked = item.shadow, onCheckedChange = { value -> changeSelected { it.copy(shadow = value) } })
                }
            }

            CardSurface {
                Text("Content & behavior", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                listOf(
                    "Show date" to item.showDate,
                    "Show seconds" to item.showSeconds,
                    "24-hour format" to item.format24Hour,
                    "Show weather" to item.showWeather,
                    "Show steps" to item.showSteps
                ).forEach { (label, checked) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(label, fontSize = 13.sp)
                        Switch(checked = checked, onCheckedChange = { value ->
                            changeSelected { current ->
                                when (label) {
                                    "Show date" -> current.copy(showDate = value)
                                    "Show seconds" -> current.copy(showSeconds = value)
                                    "24-hour format" -> current.copy(format24Hour = value)
                                    "Show weather" -> current.copy(showWeather = value)
                                    else -> current.copy(showSteps = value)
                                }
                            }
                        })
                    }
                }
                Text("Tap action", color = AppMuted, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to "None", "alarm" to "Alarm", "timer" to "Timer", "sw" to "Stopwatch", "walk" to "Steps").forEach { (value, label) ->
                        FilterChip(label, item.tapAction == value, accent) { changeSelected { it.copy(tapAction = value) } }
                    }
                }
                Text("Refresh", color = AppMuted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("sec" to "Every second", "min" to "Every minute").forEach { (value, label) ->
                        FilterChip(label, item.refresh == value, accent) { changeSelected { it.copy(refresh = value) } }
                    }
                }
            }
        }

        CardSurface {
            Text("Android home-screen widget", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("The launcher widget is a separate Android AppWidget. Add it from the launcher widget picker; preview designs above are saved independently in FITCLOCK.",
                color = AppMuted, fontSize = 11.sp)
            PrimaryButton("How to add", accent, onClick = onAddNative)
        }
    }
}

@Composable
private fun WidgetAnalogFace(nowMs: Long, color: Color, size: androidx.compose.ui.unit.Dp) {
    val date = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
    val hour = date.get(java.util.Calendar.HOUR).toFloat() + date.get(java.util.Calendar.MINUTE) / 60f
    val minute = date.get(java.util.Calendar.MINUTE).toFloat() + date.get(java.util.Calendar.SECOND) / 60f
    val second = date.get(java.util.Calendar.SECOND).toFloat()
    Canvas(Modifier.size(size)) {
        val center = androidx.compose.ui.geometry.Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension * .46f
        drawCircle(color.copy(alpha = .35f), radius = radius, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
        fun hand(angle: Float, length: Float, stroke: Float, tint: Color) {
            val radians = Math.toRadians((angle - 90f).toDouble())
            val end = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(radians).toFloat() * radius * length,
                center.y + kotlin.math.sin(radians).toFloat() * radius * length
            )
            drawLine(tint, center, end, strokeWidth = stroke.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        hand(hour * 30f, .53f, 4f, color)
        hand(minute * 6f, .76f, 2.5f, color)
        hand(second * 6f, .88f, 1f, Color(0xFFF2601F))
        drawCircle(color, radius = 3.dp.toPx(), center = center)
    }
}

@Composable
private fun SettingsTab(
    clockFont: String, onClockFont: (String) -> Unit,
    clockSize: Int, onClockSize: (Int) -> Unit,
    timeFormat: String, onTimeFormat: (String) -> Unit,
    showSeconds: Boolean, onShowSeconds: (Boolean) -> Unit,
    emergencyMessage: String, onEmergencyMessage: (String) -> Unit,
    emergencyContact: String, onEmergencyContact: (String) -> Unit,
    batterySaver: Boolean, onBatterySaver: (Boolean) -> Unit,
    privacyMotion: Boolean, onPrivacyMotion: (Boolean) -> Unit,
    privacyGps: Boolean, onPrivacyGps: (Boolean) -> Unit,
    privacyWeather: Boolean, onPrivacyWeather: (Boolean) -> Unit,
    privacyVoice: Boolean, onPrivacyVoice: (Boolean) -> Unit,
    defaultTimerTone: String, onDefaultTimerTone: (String) -> Unit,
    defaultTimerVibration: Boolean, onDefaultTimerVibration: (Boolean) -> Unit,
    defaultTimerVolume: Int, onDefaultTimerVolume: (Int) -> Unit,
    defaultTimerDuration: Int, onDefaultTimerDuration: (Int) -> Unit,
    language: String, onLanguage: (String) -> Unit, theme: String, onTheme: (String) -> Unit,
    accentHex: String, onAccent: (String) -> Unit, weight: String, height: String, goal: String,
    onProfile: (String, String, String) -> Unit, canScheduleAlarms: Boolean, onAlarmPermission: () -> Unit,
    onExport: () -> Unit, onImport: () -> Unit, onClear: () -> Unit, onNotificationPermission: () -> Unit
) {
    var localWeight by remember(weight) { mutableStateOf(weight) }
    var localHeight by remember(height) { mutableStateOf(height) }
    var localGoal by remember(goal) { mutableStateOf(goal) }
    var localAccent by remember(accentHex) { mutableStateOf(accentHex) }
    var localEmergencyMessage by remember(emergencyMessage) { mutableStateOf(emergencyMessage) }
    var localEmergencyContact by remember(emergencyContact) { mutableStateOf(emergencyContact) }
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 20.dp).testTag("chronos-primary-content-Settings")) {
        CardSurface {
            Text("Appearance", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Language", fontSize = 12.sp, color = AppMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip("Hinglish", language == "hi", accent) { onLanguage("hi") }; FilterChip("English", language == "en", accent) { onLanguage("en") } }
            Text("Theme", fontSize = 12.sp, color = AppMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("light", "dark", "system").forEach { FilterChip(it.replaceFirstChar(Char::uppercase), theme == it, accent) { onTheme(it) } } }
            OutlinedTextField(localAccent, { localAccent = it }, label = { Text("Accent colour (HEX)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            PrimaryButton("Apply accent", accent, onClick = { if (localAccent.matches(Regex("#[0-9a-fA-F]{6}"))) onAccent(localAccent) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("#F2601F", "#6F8F72", "#64748B", "#8B6DB0").forEach { hex ->
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(hex))).clickable { localAccent = hex; onAccent(hex) })
            } }
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
            Text("Clock font", fontSize = 12.sp, color = AppMuted)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Manrope", "Georgia", "monospace", "system-ui").forEach { value ->
                    FilterChip(value, clockFont == value, accent) { onClockFont(value) }
                }
            }
            Text("Clock size · $clockSize", color = AppMuted, fontSize = 11.sp)
            Slider(value = clockSize.toFloat(), onValueChange = { onClockSize(it.roundToInt()) }, valueRange = 40f..96f)
        }
        CardSurface {
            Text("Timer defaults", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Used by timers that keep the Default option selected.", color = AppMuted, fontSize = 11.sp)
            Text("Default tune", fontSize = 12.sp, color = AppMuted)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (listOf("chime" to "Chime", "beep" to "Beep", "pulse" to "Pulse", "rise" to "Rising") + GeneratedTuneChoices).forEach { (key, label) ->
                    FilterChip(label, defaultTimerTone == key, accent) { onDefaultTimerTone(key) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Default vibration", fontSize = 13.sp)
                Switch(checked = defaultTimerVibration, onCheckedChange = onDefaultTimerVibration)
            }
            Text("Default volume · $defaultTimerVolume%", fontSize = 12.sp, color = AppMuted)
            Slider(value = defaultTimerVolume.toFloat(), onValueChange = { onDefaultTimerVolume(it.roundToInt()) }, valueRange = 10f..100f, steps = 17)
            Text("Default sound duration", fontSize = 12.sp, color = AppMuted)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(10 to "10 sec", 30 to "30 sec", 60 to "1 min", 0 to "Until stop").forEach { (value, label) ->
                    FilterChip(label, defaultTimerDuration == value, accent) { onDefaultTimerDuration(value) }
                }
            }
        }
        CardSurface {
            Text("Clock preferences", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Time format", color = AppMuted, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip("12 hour", timeFormat == "12", accent) { onTimeFormat("12") }
                FilterChip("24 hour", timeFormat == "24", accent) { onTimeFormat("24") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show seconds", fontSize = 13.sp)
                Switch(checked = showSeconds, onCheckedChange = onShowSeconds)
            }
        }
        CardSurface {
            Text("Preferences", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(localWeight, { localWeight = it }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(localHeight, { localHeight = it }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(localGoal, { localGoal = it }, label = { Text("Daily step goal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            PrimaryButton("Save preferences", accent, onClick = { onProfile(localWeight, localHeight, localGoal) })
            OutlinedTextField(
                value = localEmergencyMessage,
                onValueChange = { localEmergencyMessage = it.take(180) },
                label = { Text("Emergency message") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { onEmergencyMessage(localEmergencyMessage) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save emergency message") }
            OutlinedTextField(
                value = localEmergencyContact,
                onValueChange = { value -> localEmergencyContact = value.filter { it in '0'..'9' || it in "+ -()" }.take(24) },
                label = { Text("Emergency contact (phone number)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Use 7–15 digits, with an optional country code.", color = AppMuted, fontSize = 10.sp)
            OutlinedButton(
                onClick = { onEmergencyContact(localEmergencyContact) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save emergency contact") }
        }
        CardSurface {
            Text("Privacy & battery", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Battery saver")
                    Text("Reduce app refresh work while enabled.", color = AppMuted, fontSize = 10.sp)
                }
                Switch(checked = batterySaver, onCheckedChange = onBatterySaver)
            }
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .08f))
            listOf(
                "Motion / steps" to privacyMotion,
                "GPS route" to privacyGps,
                "Weather" to privacyWeather,
                "Voice" to privacyVoice
            ).forEach { (label, checked) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(label, fontSize = 13.sp)
                    Switch(checked = checked, onCheckedChange = { value ->
                        when (label) {
                            "Motion / steps" -> onPrivacyMotion(value)
                            "GPS route" -> onPrivacyGps(value)
                            "Weather" -> onPrivacyWeather(value)
                            else -> onPrivacyVoice(value)
                        }
                    })
                }
            }
            Text("Turning a source off prevents FITCLOCK from using that sensor or data source. Android permission settings still apply.",
                fontSize = 10.sp, color = AppMuted)
        }
        CardSurface {
            Text("Permissions", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text(if (canScheduleAlarms) "Exact alarms: allowed" else "Exact alarms: permission required", fontSize = 13.sp, color = if (canScheduleAlarms) accent else MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onAlarmPermission, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Alarm, null); Text("Manage Alarms & reminders") }
            OutlinedButton(onClick = onNotificationPermission, modifier = Modifier.fillMaxWidth()) { Text("Allow notifications") }
        }
        CardSurface {
            Text("Data and privacy", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("App records are stored locally. Backup export is manual. Weather is fetched from Open-Meteo when requested.", fontSize = 12.sp, color = AppMuted)
            Text("Backup is an unencrypted JSON file and may include personal settings, profile and health/activity history. Keep it private.", fontSize = 11.sp, color = AppMuted)
            PrimaryButton("Export backup (JSON)", accent, onClick = onExport)
            OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text("Restore backup (JSON)") }
            OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text("Clear app data", color = accent) }
        }
    }
}

@Composable
private fun AlarmEditorDialog(
    initial: AlarmItem?,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    val context = LocalContext.current
    var label by remember(initial?.id) { mutableStateOf(initial?.label ?: "") }
    var time by remember(initial?.id) { mutableStateOf("%02d:%02d".format(initial?.hour ?: 7, initial?.minute ?: 0)) }
    var repeat by remember(initial?.id) { mutableStateOf(initial?.repeat ?: "custom") }
    var daysMask by remember(initial?.id) { mutableIntStateOf(initial?.daysMask ?: ((1 shl 2) or (1 shl 3) or (1 shl 4) or (1 shl 5) or (1 shl 6))) }
    var date by remember(initial?.id) { mutableStateOf(initial?.date ?: LocalDate.now().toString()) }
    var tone by remember(initial?.id) { mutableStateOf(initial?.tone?.takeIf { it in (listOf("chime", "beep", "pulse", "rise", "custom") + GeneratedTuneChoices.map { option -> option.first }) } ?: "chime") }
    var volume by remember(initial?.id) { mutableIntStateOf(initial?.toneVolume ?: 40) }
    var fade by remember(initial?.id) { mutableIntStateOf(initial?.fadeInSeconds ?: 30) }
    var vibration by remember(initial?.id) { mutableStateOf(initial?.vibration ?: true) }
    var vibrationPattern by remember(initial?.id) { mutableStateOf(initial?.vibrationPattern ?: "short") }
    var snooze by remember(initial?.id) { mutableIntStateOf(initial?.snoozeMinutes ?: 5) }
    var autoStop by remember(initial?.id) { mutableIntStateOf(initial?.autoStopMinutes ?: 10) }
    var smartWake by remember(initial?.id) { mutableIntStateOf(initial?.smartWakeMinutes ?: 0) }
    var challenge by remember(initial?.id) { mutableStateOf(initial?.challenge ?: "none") }
    var customAudio by remember(initial?.id) { mutableStateOf(initial?.customAudioUri ?: "") }
    var error by remember { mutableStateOf("") }
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val tonePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            customAudio = uri.toString()
            tone = "custom"
        }
    }
    val pieces = time.split(":")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New alarm" else "Edit alarm") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(label, { label = it }, label = { Text("Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = {
                    val h = pieces.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
                    val min = pieces.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    TimePickerDialog(context, { _, hour, minute -> time = "%02d:%02d".format(hour, minute) }, h, min, true).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("Time · $time") }
                Text("Repeat", color = AppMuted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("custom" to "Custom days", "daily" to "Daily", "date" to "Specific date").forEach { (key, text) ->
                        FilterChip(text, repeat == key, MaterialTheme.colorScheme.primary) { repeat = key }
                    }
                }
                if (repeat == "custom") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        days.forEachIndexed { index, day ->
                            val bit = 1 shl (index + 1)
                            FilterChip(day, daysMask and bit != 0, MaterialTheme.colorScheme.primary) {
                                daysMask = if (daysMask and bit != 0) daysMask and bit.inv() else daysMask or bit
                            }
                        }
                    }
                }
                if (repeat == "date") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(date, fontSize = 13.sp)
                        OutlinedButton(onClick = {
                            val d = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
                            DatePickerDialog(context, { _, year, month, day -> date = LocalDate.of(year, month + 1, day).toString() },
                                d.year, d.monthValue - 1, d.dayOfMonth).show()
                        }) { Text("Choose date") }
                    }
                }
                Text("Tune", color = AppMuted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("chime" to "Chime", "beep" to "Beep", "pulse" to "Pulse", "rise" to "Rising", "custom" to "My audio") + GeneratedTuneChoices).forEach { (key, text) ->
                        FilterChip(text, tone == key, MaterialTheme.colorScheme.primary) { tone = key }
                    }
                }
                if (tone == "custom") {
                    OutlinedButton(onClick = { tonePicker.launch(arrayOf("audio/*")) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (customAudio.isBlank()) "Choose audio file" else "Change audio file")
                    }
                } else {
                    OutlinedButton(onClick = { previewTimerTone(context, tone, volume) }, modifier = Modifier.fillMaxWidth()) { Text("Preview tune") }
                }
                Text("Volume · $volume%", color = AppMuted, fontSize = 12.sp)
                Slider(value = volume.toFloat(), onValueChange = { volume = it.roundToInt() }, valueRange = 10f..100f, steps = 17)
                Text("Volume fade-in", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(0 to "Instant", 15 to "15s", 30 to "30s", 60 to "1m").forEach { (v, text) ->
                        FilterChip(text, fade == v, MaterialTheme.colorScheme.primary) { fade = v }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibration")
                    Switch(checked = vibration, onCheckedChange = { vibration = it })
                }
                Text("Vibration pattern", color = AppMuted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("short" to "Short", "long" to "Long", "pulse" to "Pulse", "heart" to "Heartbeat").forEach { (v, text) ->
                        FilterChip(text, vibrationPattern == v, MaterialTheme.colorScheme.primary) { vibrationPattern = v }
                    }
                }
                Text("Snooze", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(5, 10, 15).forEach { v -> FilterChip("$v min", snooze == v, MaterialTheme.colorScheme.primary) { snooze = v } }
                }
                Text("Auto-stop", color = AppMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(5, 10, 15).forEach { v -> FilterChip("$v min", autoStop == v, MaterialTheme.colorScheme.primary) { autoStop = v } }
                }
                Text("Smart wake-up window", color = AppMuted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(0, 20, 30, 45).forEach { v -> FilterChip(if (v == 0) "Off" else "$v min", smartWake == v, MaterialTheme.colorScheme.primary) { smartWake = v } }
                }
                Text("Dismiss challenge", color = AppMuted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("none" to "Button", "math" to "Math", "shake" to "Shake", "walk" to "20 steps").forEach { (v, text) ->
                        FilterChip(text, challenge == v, MaterialTheme.colorScheme.primary) { challenge = v }
                    }
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parts = time.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull()
                val minute = parts.getOrNull(1)?.toIntOrNull()
                if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59 ||
                    (repeat == "custom" && daysMask == 0) ||
                    (repeat == "date" && runCatching { LocalDate.parse(date) }.getOrNull() == null) ||
                    (tone == "custom" && customAudio.isBlank())
                ) {
                    error = "Check time, repeat days and tune selection"
                } else {
                    onSave(AlarmItem(
                        id = initial?.id ?: System.currentTimeMillis(),
                        hour = hour, minute = minute,
                        label = label.ifBlank { "Alarm" },
                        repeat = repeat, daysMask = if (repeat == "custom") daysMask else 0,
                        date = if (repeat == "date") date else "",
                        tone = tone,
                        enabled = initial?.enabled ?: true,
                        snoozeMinutes = snooze, vibration = vibration,
                        skipNext = initial?.skipNext ?: false,
                        toneVolume = volume, fadeInSeconds = fade,
                        vibrationPattern = vibrationPattern, autoStopMinutes = autoStop,
                        smartWakeMinutes = smartWake, challenge = challenge, customAudioUri = customAudio
                    ))
                }
            }) { Text("Save", color = MaterialTheme.colorScheme.primary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun HealthPageContent(content: @Composable () -> Unit) {
    content()
}

@Composable
private fun HabitEditorDialog(
    initial: HabitItem?,
    onDismiss: () -> Unit,
    onSave: (HabitItem) -> Unit,
    onDelete: (HabitItem) -> Unit
) {
    val context = LocalContext.current
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "Health") }
    var priority by remember(initial?.id) { mutableStateOf(initial?.priority ?: "Medium") }
    var frequency by remember(initial?.id) { mutableStateOf(initial?.frequency ?: "daily") }
    var reminder by remember(initial?.id) { mutableStateOf(initial?.reminderTime.orEmpty()) }
    var colorHex by remember(initial?.id) { mutableStateOf(initial?.color ?: "#F2601F") }
    val categories = listOf("Health", "Fitness", "Study", "Work", "Personal Development", "Sleep", "Meditation", "Water Drinking", "Reading", "Custom")
    val colors = listOf("#F2601F", "#6F8F72", "#64748B", "#8B6DB0", "#D97757", "#1E8E5A", "#0EA5E9", "#F4D03F")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New habit" else "Edit habit") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Habit name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Category", fontSize = 12.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { FilterChip(it, category == it, MaterialTheme.colorScheme.primary) { category = it } }
                }
                Text("Priority", fontSize = 12.sp, color = AppMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Low", "Medium", "High").forEach { FilterChip(it, priority == it, MaterialTheme.colorScheme.primary) { priority = it } }
                }
                Text("Frequency", fontSize = 12.sp, color = AppMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("daily", "weekly", "monthly").forEach { FilterChip(it.replaceFirstChar { c -> c.uppercase() }, frequency == it, MaterialTheme.colorScheme.primary) { frequency = it } }
                }
                Text("Reminder time", fontSize = 12.sp, color = AppMuted)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(reminder, { reminder = it.take(5) }, label = { Text("HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = {
                        val parsed = runCatching { java.time.LocalTime.parse(reminder) }.getOrDefault(java.time.LocalTime.of(8, 0))
                        TimePickerDialog(context, { _, hour, minute -> reminder = "%02d:%02d".format(hour, minute) }, parsed.hour, parsed.minute, true).show()
                    }) { Text("Pick") }
                }
                Text("Colour", fontSize = 12.sp, color = AppMuted)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { hex ->
                        val selected = colorHex == hex
                        Box(
                            Modifier.size(30.dp).clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { colorHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onSave(HabitItem(
                        id = initial?.id ?: System.currentTimeMillis(),
                        name = name.trim(),
                        category = category,
                        priority = priority,
                        archived = initial?.archived ?: false,
                        completedDays = initial?.completedDays ?: emptySet(),
                        startDate = initial?.startDate ?: LocalDate.now().toString(),
                        frequency = frequency,
                        reminderTime = reminder,
                        color = colorHex
                    ))
                }
            }) { Text("Save", color = MaterialTheme.colorScheme.primary) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = { onDelete(initial) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
private fun TextEntryDialog(title: String, placeholder: String, value: String, onValue: (String) -> Unit,
                            onDismiss: () -> Unit, onSave: () -> Unit, secondary: String? = null, onSecondary: (() -> Unit)? = null) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) },
        text = { Column {
            OutlinedTextField(value, onValue, label = { Text(placeholder) }, singleLine = true)
            if (secondary != null && onSecondary != null) TextButton(onClick = onSecondary) { Text(secondary, color = MaterialTheme.colorScheme.primary) }
        } },
        confirmButton = { TextButton(onClick = onSave) { Text("Save", color = MaterialTheme.colorScheme.primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun CardSurface(content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}

@Composable
private fun SegmentedTabs(items: List<String>, selectedTab: String, accent: Color, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth()
        .testTag("chronos-segmented-tabs")
        .horizontalScroll(rememberScrollState())
        .padding(top = 4.dp, bottom = 8.dp)
        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .06f), RoundedCornerShape(24.dp)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        items.forEach { item ->
            val active = item == selectedTab
            Box(Modifier.clip(RoundedCornerShape(20.dp)).background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
                .selectable(selected = active, role = Role.Tab, onClick = { onSelect(item) })
                // Keep the test tag inside the selectable semantics node so merged
                // accessibility/test semantics expose both the tag and selected state.
                .testTag("chronos-segment-$item")
                .padding(horizontal = 15.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                Text(item, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))
            }
        }
    }
}

@Composable
private fun PrimaryButton(label: String, accent: Color, modifier: Modifier = Modifier, enabled: Boolean = true, compact: Boolean = false, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth().height(if (compact) 42.dp else 52.dp), enabled = enabled,
        shape = RoundedCornerShape(if (compact) 16.dp else 18.dp), colors = ButtonDefaults.buttonColors(containerColor = accent),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(if (selected) accent.copy(alpha = .14f) else MaterialTheme.colorScheme.onSurface.copy(alpha = .05f))
        .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Text(label, color = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .72f), fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(text, modifier = Modifier.fillMaxWidth().padding(18.dp), color = AppMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
}

private fun formatCountdown(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0L)
    val h = total / 3600; val m = (total % 3600) / 60; val s = total % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
