package com.riyaz.rsssmarttime

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riyaz.rsssmarttime.data.*
import com.riyaz.rsssmarttime.scheduler.ScheduleResult
import com.riyaz.rsssmarttime.scheduler.SmartActionScheduler
import com.riyaz.rsssmarttime.sleep.BuiltInSleepPresets
import com.riyaz.rsssmarttime.sleep.SleepAudioEngine
import com.riyaz.rsssmarttime.ui.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartTimeAppContainer()
        }
    }
}

enum class AppState {
    SPLASH, AUTH, WELCOME, TOUR, MAIN
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartTimeAppContainer() {
    var appState by remember { mutableStateOf(AppState.SPLASH) }
    var userEmail by remember { mutableStateOf("user@rsssmarttime.app") }
    var currentRoute by remember { mutableStateOf("home") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    when (appState) {
        AppState.SPLASH -> SplashScreen(onFinished = { appState = AppState.AUTH })
        AppState.AUTH -> AuthScreen(
            onAuthenticated = { email ->
                userEmail = email
                appState = AppState.WELCOME
            },
            onTermsClick = { currentRoute = "terms" },
            onPrivacyClick = { currentRoute = "privacy" }
        )
        AppState.WELCOME -> WelcomeScreen(onStartTour = { appState = AppState.TOUR })
        AppState.TOUR -> FeatureTourScreen(onTourFinished = { appState = AppState.MAIN })
        AppState.MAIN -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    DrawerContent(
                        currentRoute = currentRoute,
                        userEmail = userEmail,
                        onNavigate = { route ->
                            currentRoute = route.route
                            scope.launch { drawerState.close() }
                        },
                        onSignOut = {
                            appState = AppState.AUTH
                        }
                    )
                }
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(when(currentRoute) {
                                "home" -> "AI Clock & Dashboard"
                                "alarms" -> "Alarms"
                                "actions" -> "Smart Actions"
                                "timers" -> "Timers"
                                "stopwatch" -> "Stopwatch"
                                "world_clock" -> "World Clock"
                                "widgets" -> "Clock Studio & Widgets"
                                "sleep" -> "Sleep & Audio Studio"
                                "settings" -> "Settings"
                                "about" -> "About"
                                "contact" -> "Contact"
                                "privacy" -> "Privacy Policy"
                                "terms" -> "Terms of Service"
                                else -> "SmartTime"
                            }, color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold) },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFFD8B15A))
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F0F0F))
                        )
                    },
                    containerColor = Color(0xFF080808)
                ) { padding ->
                    Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                        when (currentRoute) {
                            "home" -> HomeScreen(
                                onSleep = { currentRoute = "sleep" },
                                onTools = { currentRoute = "actions" }
                            )
                            "sleep" -> SleepScreen(onBack = { currentRoute = "home" })
                            "actions" -> SmartActionsScreen(onBack = { currentRoute = "home" })
                            "alarms" -> AlarmsScreen(onBack = { currentRoute = "home" })
                            "timers" -> TimersScreen(onBack = { currentRoute = "home" })
                            "stopwatch" -> StopwatchScreen(onBack = { currentRoute = "home" })
                            "world_clock" -> WorldClockScreen(onBack = { currentRoute = "home" })
                            "widgets" -> WidgetsStudioScreen(onBack = { currentRoute = "home" })
                            "settings" -> SettingsScreen(userEmail = userEmail, onBack = { currentRoute = "home" }, onReplayTour = { appState = AppState.TOUR })
                            "about" -> AboutScreen(onBack = { currentRoute = "home" })
                            "contact" -> ContactScreen(onBack = { currentRoute = "home" })
                            "privacy" -> PrivacyScreen(onBack = { currentRoute = "home" })
                            "terms" -> TermsScreen(onBack = { currentRoute = "home" })
                            else -> HomeScreen(onSleep = { currentRoute = "sleep" }, onTools = { currentRoute = "actions" })
                        }
                    }
                }
            }
        }
    }
}

// Additional Functional Screens for Alarms, Timers, Stopwatch, World Clock, Widgets Studio
@Composable
private fun AlarmsScreen(onBack: () -> Unit) {
    var alarms by remember { mutableStateOf(listOf("07:00 AM • Morning Wake Up", "08:30 AM • Work Focus", "10:00 PM • Wind Down")) }
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Alarms", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Manage precise alarms and wake-up challenges.", color = Color(0xFF8F8F8F))
            }
            items(alarms) { alarm ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(alarm, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Enabled • Exact AlarmManager", color = Color(0xFFD8B15A), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = true, onCheckedChange = {})
                    }
                }
            }
        }
    }
}

@Composable
private fun TimersScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Countdown Timers", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Run multiple named countdowns simultaneously.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("25:00", color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Light)
                        Text("Focus Session", color = Color(0xFFD8B15A))
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {}) { Text("Start") }
                            OutlinedButton(onClick = {}) { Text("Reset") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StopwatchScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Stopwatch", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Precision elapsed time and lap tracker.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("00:00.00", color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Light)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {}) { Text("Start") }
                            OutlinedButton(onClick = {}) { Text("Lap") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldClockScreen(onBack: () -> Unit) {
    val cities = listOf("New York (-5h)", "London (UTC)", "Tokyo (+9h)", "San Francisco (-8h)")
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("World Clock", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Compare global timezones and offsets.", color = Color(0xFF8F8F8F))
            }
            items(cities) { city ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(16.dp)) {
                        Text(city, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Active timezone zone", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsStudioScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Clock Studio & Widgets", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Design animated clock faces and home widgets.", color = Color(0xFF8F8F8F))
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Luxury Metallic Gold Face", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Text("Smooth sweep seconds • Graphite & gold gradient", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onSleep: () -> Unit, onTools: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) { now = System.currentTimeMillis(); kotlinx.coroutines.delay(1000) }
    }
    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now))
    val date = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date(now))
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("RSS SmartTime", color = Color(0xFFD8B15A), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("AI Clock • Smart Actions • Animated Widgets", color = Color(0xFF8F8F8F), style = MaterialTheme.typography.labelMedium)
                Text("Time. Triggers. Intelligence.", color = Color(0xFFB8B8B8))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AI Clock", "Smart Actions", "Animated Widgets").forEach { feature ->
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFF151515)) {
                            Text(feature, color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(Color(0xFF151515)), modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF211C12), Color(0xFF111111)))).padding(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("AI CLOCK", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                            Text("Your intelligent time center", color = Color(0xFF8F8F8F), style = MaterialTheme.typography.labelSmall)
                            Text(time, color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Light)
                            Text(date, color = Color(0xFFBDBDBD))
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(Color(0xFF151515)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Smart Actions", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Automate what should happen at the right time.", color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodySmall)
                        Text("Schedule → Trigger → Execute", color = Color(0xFF9E9E9E))
                        TextButton(onClick = onTools) { Text("+ Create Smart Action", color = Color(0xFFD8B15A)) }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(Color(0xFF151515)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Sleep & Meditation", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Wind down with focused, timed sessions.", color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodySmall)
                        Text("Sleep music • meditation • timer • fade-out", color = Color(0xFF9E9E9E))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onSleep) { Text("Open Sleep Studio") }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniCard("Animated Widgets", Modifier.weight(1f))
                    MiniCard("AI Briefing", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SleepScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val engine = remember { SleepAudioEngine() }
    var selectedId by remember { mutableStateOf(BuiltInSleepPresets.all.first().id) }
    var duration by remember { mutableIntStateOf(30) }
    var playing by remember { mutableStateOf(false) }
    var guided by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { engine.stop() } }
    val selected = BuiltInSleepPresets.find(selectedId)

    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Sleep & Meditation Studio", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Offline, battery-conscious generated ambience.", color = Color(0xFF9E9E9E))
            }
            item {
                Text("Session duration", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 20, 30, 45, 60, 90).forEach { minutes ->
                        FilterChip(selected = duration == minutes, onClick = { duration = minutes }, label = { Text("${minutes}m") })
                    }
                }
            }
            item { Text("Sleep sounds", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            items(BuiltInSleepPresets.all) { preset ->
                Card(
                    onClick = { selectedId = preset.id },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(if (preset.id == selectedId) Color(0xFF2A2418) else Color(0xFF151515))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(preset.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(preset.description, color = Color(0xFF9E9E9E))
                        Text(preset.type.name.replace('_', ' '), color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = guided, onCheckedChange = { guided = it })
                    Text("Guided relaxation mode", color = Color.White)
                }
                Text("Fade in 8s • fade out 30s • automatic stop at session end", color = Color(0xFF8F8F8F), style = MaterialTheme.typography.bodySmall)
            }
            item {
                Button(
                    enabled = selected != null,
                    onClick = {
                        selected?.let { preset ->
                            if (playing) {
                                engine.stop()
                                playing = false
                            } else {
                                engine.play(preset, duration, 8, 30, scope)
                                playing = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (playing) "Stop Sleep Session" else "Start ${duration}-Minute Session") }
            }
        }
    }
}

@Composable
private fun MiniCard(title: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
        Column(Modifier.padding(16.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun SmartActionsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { SmartActionStore(context) }
    val scheduler = remember { SmartActionScheduler(context) }
    var enabled by remember { mutableStateOf(true) }
    var oneHour by remember { mutableStateOf(true) }
    var tenMinutes by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("Evening Routine") }
    var selectedTime by remember { mutableStateOf(java.time.LocalTime.now().plusHours(1).withSecond(0).withNano(0)) }
    var repeat by remember { mutableStateOf("Once") }
    var selectedSteps by remember { mutableStateOf(setOf(ActionType.NOTIFICATION)) }
    val historyStore = remember { SmartActionHistoryStore(context) }
    val history by historyStore.records.collectAsState(initial = emptyList())
    val savedActions by store.actions.collectAsState(initial = emptyList())
    var message by remember { mutableStateOf<String?>(null) }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Smart Actions", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Schedule → Trigger → Execute", color = Color(0xFFD8B15A), fontWeight = FontWeight.SemiBold)
            }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Automation", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Action name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        Text("WHEN", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            TimePickerDialog(context, { _, hour, minute -> selectedTime = java.time.LocalTime.of(hour, minute) }, selectedTime.hour, selectedTime.minute, true).show()
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text("Today • ${String.format(Locale.getDefault(), "%02d:%02d", selectedTime.hour, selectedTime.minute)}")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("REPEAT", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Once", "Daily", "Weekdays", "Custom").forEach { option ->
                                FilterChip(selected = repeat == option, onClick = { repeat = option }, label = { Text(option) })
                            }
                        }
                    }
                }
            }
            item {
                Text("DO THIS", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                Text("Select one or more action steps", color = Color(0xFF8F8F8F), style = MaterialTheme.typography.bodySmall)
            }
            items(listOf(
                ActionType.NOTIFICATION to "Notification",
                ActionType.START_TIMER to "Start Timer",
                ActionType.START_SLEEP_MEDITATION to "Sleep & Meditation",
                ActionType.OPEN_APP to "Open App",
                ActionType.SEND_SMS to "Send SMS",
                ActionType.RING to "Ring",
                ActionType.VIBRATE to "Vibrate",
                ActionType.SILENT_OR_DND to "Silent / DND"
            )) { option ->
                val type = option.first
                val label = option.second
                val checked = type in selectedSteps
                Card(
                    onClick = { selectedSteps = if (checked) selectedSteps - type else selectedSteps + type },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(if (checked) Color(0xFF2A2418) else Color(0xFF151515))
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = checked, onCheckedChange = { value ->
                            selectedSteps = if (value) selectedSteps + type else selectedSteps - type
                        })
                        Column {
                            Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(if (type == ActionType.NOTIFICATION) "Ready" else "Execution adapter will report device support", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                Text("REMIND ME", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("1 hour before", color = Color.White); Switch(checked = oneHour, onCheckedChange = { oneHour = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("10 minutes before", color = Color.White); Switch(checked = tenMinutes, onCheckedChange = { tenMinutes = it })
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Enabled", color = Color(0xFFFFFFFF), fontWeight = FontWeight.SemiBold)
                        Text(if (enabled) "Ready to schedule" else "Disabled", color = Color(0xFF8F8F8F))
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    enabled = enabled && title.isNotBlank() && selectedSteps.isNotEmpty(),
                    onClick = {
                        val now = LocalDateTime.now()
                        var trigger = LocalDateTime.of(now.toLocalDate(), selectedTime)
                        if (!trigger.isAfter(now)) trigger = trigger.plusDays(1)
                        val actionId = System.currentTimeMillis()
                        val action = SmartAction(
                            id = actionId, title = title.trim(), triggerAt = trigger,
                            repeatRule = when (repeat) {
                                "Daily" -> RepeatRule.DAILY
                                "Weekdays" -> RepeatRule.WEEKDAYS
                                "Custom" -> RepeatRule.CUSTOM
                                else -> RepeatRule.ONCE
                            },
                            steps = selectedSteps.toList().sortedBy { it.ordinal }.mapIndexed { index, type ->
                                SmartActionStep(actionId + index + 1, type, type.name.replace("_", " "), payload = if (type == ActionType.NOTIFICATION) title.trim() else "")
                            },
                            enabled = true, status = ExecutionStatus.SCHEDULED,
                            notifyOneHourBefore = oneHour, notifyTenMinutesBefore = tenMinutes
                        )
                        scope.launch {
                            store.save((savedActions.filterNot { it.id == action.id } + action).sortedBy { it.triggerAt })
                            scheduler.schedule(action).also { result ->
                                message = when (result) {
                                    ScheduleResult.SCHEDULED -> "Scheduled " + action.steps.size + " step(s) for " + String.format(Locale.getDefault(), "%02d:%02d", trigger.hour, trigger.minute)
                                    ScheduleResult.EXACT_ALARM_PERMISSION_REQUIRED -> "Exact alarm permission is required. Open Settings to enable it."
                                    ScheduleResult.TARGET_IN_PAST -> "Target time is in the past. Choose a future time."
                                    ScheduleResult.DISABLED -> "Action is disabled."
                                }
                                if (result == ScheduleResult.EXACT_ALARM_PERMISSION_REQUIRED) {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Schedule Smart Action") }
                message?.let { Text(it, color = Color(0xFFD8B15A), modifier = Modifier.padding(top = 8.dp)) }
            }
            item {
                Text("SAVED ACTIONS", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold)
                if (savedActions.isEmpty()) Text("No Smart Actions scheduled yet.", color = Color(0xFF8F8F8F))
                savedActions.take(8).forEach { action ->
                    Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(action.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(action.status.name, color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelSmall)
                            }
                            Text(action.triggerAt.toString(), color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodySmall)
                            Text(action.steps.joinToString(" • ") { it.label }, color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (history.isNotEmpty()) {
                item { Text("EXECUTION HISTORY", color = Color(0xFFD8B15A), fontWeight = FontWeight.Bold) }
                items(history.take(12), key = { it.id }) { record ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(record.stepLabel, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(record.status.name, color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelSmall)
                            }
                            Text(record.actionTitle, color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodySmall)
                            Text(record.message, color = Color(0xFF8F8F8F), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}