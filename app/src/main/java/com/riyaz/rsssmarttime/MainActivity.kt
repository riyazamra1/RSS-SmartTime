package com.riyaz.rsssmarttime

import android.app.TimePickerDialog
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riyaz.rsssmarttime.data.ActionType
import com.riyaz.rsssmarttime.data.ExecutionStatus
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.data.SmartActionStep
import com.riyaz.rsssmarttime.data.SmartActionStore
import com.riyaz.rsssmarttime.data.SmartActionHistoryStore
import com.riyaz.rsssmarttime.scheduler.ScheduleResult
import com.riyaz.rsssmarttime.scheduler.SmartActionScheduler
import com.riyaz.rsssmarttime.sleep.BuiltInSleepPresets
import com.riyaz.rsssmarttime.sleep.SleepAudioEngine
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartTimeApp() }
    }
}

@Composable
private fun SmartTimeApp() {
    var page by remember { mutableStateOf("home") }
    when (page) {
        "sleep" -> SleepScreen(onBack = { page = "home" })
        "tools" -> ToolsScreen(onBack = { page = "home" }, onSmartActions = { page = "actions" })
        "actions" -> SmartActionsScreen(onBack = { page = "tools" })
        else -> HomeScreen(onSleep = { page = "sleep" }, onTools = { page = "tools" })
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
            item {
                Text("AI Sleep Session", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Local-first session layer is ready for guided narration and richer licensed/generated tracks.", color = Color(0xFF9E9E9E))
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
private fun ToolsScreen(onBack: () -> Unit, onSmartActions: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                TextButton(onClick = onBack) { Text("← Back", color = Color(0xFFD8B15A)) }
                Text("Smart Time Tools", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Build the schedule, then let SmartTime execute it.", color = Color(0xFF9E9E9E))
            }
            item { ToolCard("Smart Actions", "Schedule → Trigger → Execute", "Create automated time-based action sequences.", onClick = onSmartActions) }
            item { ToolCard("Alarms", "Wake & reminder scheduling", "Configure repeat rules, sound, vibration, snooze and challenges.") }
            item { ToolCard("Timer", "Multiple countdown timers", "Run named timers independently with background completion alerts.") }
            item { ToolCard("Stopwatch", "Precision elapsed time", "Start, pause, resume, reset and record laps.") }
            item { ToolCard("World Clock", "Time zones at a glance", "Compare cities and reorder your saved clocks.") }
        }
    }
}

@Composable
private fun ToolCard(title: String, subtitle: String, description: String, onClick: () -> Unit = {}) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(Color(0xFF151515))) {
        Column(Modifier.padding(20.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Text(description, color = Color(0xFF9E9E9E))
            TextButton(onClick = onClick) { Text("Open", color = Color(0xFFD8B15A)) }
        }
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
                                "Daily" -> com.riyaz.rsssmarttime.data.RepeatRule.DAILY
                                "Weekdays" -> com.riyaz.rsssmarttime.data.RepeatRule.WEEKDAYS
                                "Custom" -> com.riyaz.rsssmarttime.data.RepeatRule.CUSTOM
                                else -> com.riyaz.rsssmarttime.data.RepeatRule.ONCE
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