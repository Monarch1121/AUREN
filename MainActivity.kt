package com.auren.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val NightBg = Color(0xFF080B16)
private val NightPanel = Color(0xFF12182A)
private val NightPanel2 = Color(0xFF19223A)
private val Violet = Color(0xFF9B62FF)
private val Cyan = Color(0xFF58D9E8)
private val Muted = Color(0xFF9AA6C1)
private val LightBg = Color(0xFFF0EDF5)
private val LightPanel = Color(0xDDFBFAFF)
private val Ink = Color(0xFF202033)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AurenApp() }
    }
}

private enum class Page { HOME, TASKS, CALENDAR, CHAT, SETTINGS }

@Composable
fun AurenApp() {
    var isLight by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(Page.HOME) }
    var showQuickChat by remember { mutableStateOf(false) }
    var tasks by remember {
        mutableStateOf(
            listOf(
                TaskItem("Finish mathematics assignment", "Today", true, "High"),
                TaskItem("Review physics notes", "Today", false, "Medium"),
                TaskItem("Prepare chemistry revision", "Tomorrow", false, "Medium"),
                TaskItem("Read 30 pages", "Dec 4", false, "Low"),
                TaskItem("Workout", "Dec 4", false, "Medium")
            )
        )
    }
    val bg = if (isLight) LightBg else NightBg
    val panel = if (isLight) LightPanel else NightPanel
    val text = if (isLight) Ink else Color(0xFFF4F2FF)
    val secondary = if (isLight) Color(0xFF77748A) else Muted

    MaterialTheme(
        colorScheme = if (isLight) lightColorScheme(
            primary = Violet, background = LightBg, surface = LightPanel,
            onBackground = Ink, onSurface = Ink
        ) else darkColorScheme(
            primary = Violet, background = NightBg, surface = NightPanel,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Box(Modifier.fillMaxSize().background(bg)) {
            Column(Modifier.fillMaxSize()) {
                TopBar(isLight, text, secondary, onTheme = { isLight = !isLight })
                AnimatedContent(targetState = page, label = "page") { target ->
                    when (target) {
                        Page.HOME -> HomeScreen(
                            isLight, panel, text, secondary, tasks,
                            onToggle = { item ->
                                tasks = tasks.map { if (it.title == item.title) it.copy(done = !it.done) else it }
                            },
                            onTasks = { page = Page.TASKS },
                            onChat = { page = Page.CHAT }
                        )
                        Page.TASKS -> TasksScreen(isLight, panel, text, secondary, tasks,
                            onToggle = { item -> tasks = tasks.map { if (it.title == item.title) it.copy(done = !it.done) else it } },
                            onAdd = { tasks = tasks + TaskItem("New task", "Today", false, "Medium") })
                        Page.CALENDAR -> CalendarScreen(isLight, panel, text, secondary)
                        Page.CHAT -> ChatScreen(isLight, panel, text, secondary)
                        Page.SETTINGS -> SettingsScreen(isLight, panel, text, secondary, onTheme = { isLight = !isLight })
                    }
                }
            }
            if (page != Page.CHAT) {
                FloatingAssistant(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 84.dp),
                    onClick = { showQuickChat = true }
                )
            }
            if (showQuickChat) {
                QuickChatOverlay(
                    isLight, panel, text, secondary,
                    onClose = { showQuickChat = false },
                    onExpand = { showQuickChat = false; page = Page.CHAT }
                )
            }
            BottomBar(page, isLight, text) { page = it }
        }
    }
}

data class TaskItem(val title: String, val due: String, val done: Boolean, val priority: String)

@Composable
private fun TopBar(isLight: Boolean, text: Color, secondary: Color, onTheme: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Good morning,", color = secondary, fontSize = 13.sp)
            Text("Alex  ✦", color = text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("FOCUS  •  PLAN  •  EXECUTE", color = secondary, fontSize = 9.sp, letterSpacing = 1.4.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("07:45", color = text, fontSize = 29.sp, fontWeight = FontWeight.Light)
            Text("TUESDAY  •  DEC 02", color = secondary, fontSize = 9.sp)
            IconButton(onClick = onTheme, modifier = Modifier.size(30.dp)) {
                Icon(if (isLight) Icons.Default.DarkMode else Icons.Default.LightMode, null, tint = Violet)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    isLight: Boolean, panel: Color, text: Color, secondary: Color, tasks: List<TaskItem>,
    onToggle: (TaskItem) -> Unit, onTasks: () -> Unit, onChat: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(isLight, panel, Modifier.weight(1.05f)) {
                    Column {
                        SectionTitle("TODAY'S FOCUS", secondary)
                        Text("3h 20m", color = text, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
                        Text("Planned focus time", color = secondary, fontSize = 11.sp)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { 0.42f }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                            color = Violet, trackColor = if (isLight) Color(0xFFE2D9F2) else NightPanel2
                        )
                    }
                }
                GlassCard(isLight, panel, Modifier.weight(0.95f)) {
                    Column {
                        SectionTitle("WEATHER", secondary)
                        Text("24°", color = text, fontSize = 31.sp)
                        Text("Partly cloudy", color = secondary, fontSize = 11.sp)
                        Text("↑ 28°    ↓ 18°", color = Cyan, fontSize = 10.sp)
                    }
                }
            }
        }
        item {
            GlassCard(isLight, panel) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("TODAY'S SCHEDULE", secondary)
                    Text("VIEW ALL", color = Violet, fontSize = 10.sp, modifier = Modifier.clickable(onClick = onTasks))
                }
                ScheduleRow("09:00", "Physics lecture", "Quantum mechanics", Violet)
                ScheduleRow("11:00", "Project work", "AUREN development", Cyan)
                ScheduleRow("15:00", "Study session", "Mathematics", Color(0xFF70D69A))
            }
        }
        item {
            GlassCard(isLight, panel) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("MY TASKS", secondary)
                    Text("SEE ALL  →", color = Violet, fontSize = 10.sp, modifier = Modifier.clickable(onClick = onTasks))
                }
                tasks.take(4).forEach { task ->
                    TaskRow(task, text, secondary, onToggle)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(isLight, panel, Modifier.weight(1f)) {
                    SectionTitle("FOCUS TIMER", secondary)
                    FocusTimer(isLight, text, secondary)
                }
                GlassCard(isLight, panel, Modifier.weight(1f)) {
                    SectionTitle("QUICK NOTES", secondary)
                    Text("• Revise thermodynamics", color = text, fontSize = 12.sp)
                    Text("• Finish AUREN prototype", color = text, fontSize = 12.sp)
                    Text("• Plan tomorrow", color = text, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Open assistant  ↗", color = Violet, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onChat))
                }
            }
        }
        item {
            GlassCard(isLight, panel) {
                SectionTitle("HABIT TRACKER", secondary)
                HabitRow("Study", listOf(true, true, true, true, false, false, false), Violet, text)
                HabitRow("Exercise", listOf(true, true, false, true, false, false, false), Color(0xFFFFA45E), text)
                HabitRow("Read", listOf(false, true, true, false, false, false, false), Cyan, text)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, secondary: Color) {
    Text(title, color = secondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun GlassCard(
    isLight: Boolean, panel: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit
) {
    val border = if (isLight) Color.White.copy(alpha = 0.85f) else Color(0xFF65719A).copy(alpha = 0.24f)
    Column(
        modifier.clip(RoundedCornerShape(22.dp))
            .background(if (isLight) Brush.linearGradient(listOf(Color.White.copy(.92f), Color(0xFFE9E5F3).copy(.88f))) else Brush.linearGradient(listOf(Color(0xFF19213A), Color(0xFF101626))))
            .border(1.dp, border, RoundedCornerShape(22.dp))
            .padding(14.dp),
        content = content
    )
}

@Composable
private fun ScheduleRow(time: String, title: String, subtitle: String, accent: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(34.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Text(time, color = accent, fontSize = 10.sp)
    }
}

@Composable
private fun TaskRow(task: TaskItem, text: Color, secondary: Color, onToggle: (TaskItem) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onToggle(task) }.padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.done, onCheckedChange = { onToggle(task) },
            modifier = Modifier.size(28.dp),
            colors = CheckboxDefaults.colors(checkedColor = Violet, uncheckedColor = secondary)
        )
        Spacer(Modifier.width(8.dp))
        Text(task.title, color = if (task.done) secondary else text, fontSize = 12.sp,
            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(task.due, color = secondary, fontSize = 10.sp)
    }
}

@Composable
private fun FocusTimer(isLight: Boolean, text: Color, secondary: Color) {
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
        if (seconds == 0) running = false
    }
    val mins = seconds / 60
    val secs = seconds % 60
    Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { seconds / (25f * 60f) },
            modifier = Modifier.size(112.dp),
            color = Violet, trackColor = if (isLight) Color(0xFFE4D9F4) else NightPanel2,
            strokeWidth = 7.dp
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("%02d:%02d".format(mins, secs), color = text, fontSize = 20.sp)
            Text("FOCUS", color = secondary, fontSize = 9.sp)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { running = !running }) {
            Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Violet)
        }
        IconButton(onClick = { running = false; seconds = 25 * 60 }) {
            Icon(Icons.Default.Refresh, null, tint = secondary)
        }
    }
}

@Composable
private fun HabitRow(name: String, days: List<Boolean>, accent: Color, text: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = text, fontSize = 11.sp, modifier = Modifier.width(68.dp))
        days.forEach { done ->
            Box(
                Modifier.weight(1f).padding(horizontal = 2.dp).aspectRatio(1f).clip(CircleShape)
                    .background(if (done) accent else Color.Transparent)
                    .border(1.dp, if (done) accent else Muted.copy(.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
            }
        }
    }
}

@Composable
private fun TasksScreen(
    isLight: Boolean, panel: Color, text: Color, secondary: Color, tasks: List<TaskItem>,
    onToggle: (TaskItem) -> Unit, onAdd: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("My Tasks", color = text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text("Add task")
            }
        }
        Text("${tasks.count { !it.done }} remaining • ${tasks.count { it.done }} completed", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        GlassCard(isLight, panel) {
            tasks.forEach { TaskRow(it, text, secondary, onToggle) }
        }
    }
}

@Composable
private fun CalendarScreen(isLight: Boolean, panel: Color, text: Color, secondary: Color) {
    var selected by remember { mutableIntStateOf(2) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Calendar", color = text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        GlassCard(isLight, panel) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("December 2026", color = text, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.ChevronRight, null, tint = Violet)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("M","T","W","T","F","S","S").forEach { Text(it, color = secondary, modifier = Modifier.weight(1f), fontSize = 11.sp) }
            }
            for (week in 0..4) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (day in 1..7) {
                        val number = week * 7 + day
                        Box(
                            Modifier.weight(1f).padding(vertical = 6.dp).size(34.dp)
                                .clip(CircleShape)
                                .background(if (number == selected) Violet else Color.Transparent)
                                .clickable { selected = number },
                            contentAlignment = Alignment.Center
                        ) { Text(number.toString(), color = if (number == selected) Color.White else text, fontSize = 12.sp) }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(isLight, panel) {
            SectionTitle("SELECTED DAY", secondary)
            Text("Study session", color = text, fontWeight = FontWeight.Medium)
            Text("15:00 – Mathematics revision", color = secondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ChatScreen(isLight: Boolean, panel: Color, text: Color, secondary: Color) {
    var input by remember { mutableStateOf("") }
    var attachment by remember { mutableStateOf<Uri?>(null) }
    val messages = remember { mutableStateListOf("Hi. I'm AUREN. I can help organise your workspace and manage your day.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        attachment = uri
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        Text("AUREN Assistant", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Your workspace intelligence", color = secondary, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                messages.forEachIndexed { index, message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (index == 0) Arrangement.Start else Arrangement.End) {
                        Surface(color = panel, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, Violet.copy(.25f))) {
                            Text(message, color = text, modifier = Modifier.padding(13.dp), fontSize = 13.sp)
                        }
                    }
                }
                attachment?.let {
                    Text("Attached: ${it.lastPathSegment ?: "file"}", color = Cyan, fontSize = 11.sp)
                }
            }
            item {
                Text("Try: “Plan my afternoon around my deadlines.”", color = secondary, fontSize = 11.sp)
            }
        }
        Surface(color = panel, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Violet.copy(.35f))) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { picker.launch(arrayOf("image/*", "application/pdf", "text/plain")) }) {
                    Icon(Icons.Default.AttachFile, "Attach image or document", tint = Violet)
                }
                BasicTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    textStyle = androidx.compose.ui.text.TextStyle(color = text, fontSize = 13.sp),
                    cursorBrush = SolidColor(Violet),
                    decorationBox = { inner ->
                        if (input.isEmpty()) Text("Message AUREN...", color = secondary, fontSize = 13.sp)
                        inner()
                    }
                )
                IconButton(onClick = {
                    if (input.isNotBlank()) {
                        messages.add(input)
                        messages.add("This prototype UI is ready for the Gemini agent connection. No real action has been executed yet.")
                        input = ""
                    }
                }) { Icon(Icons.Default.Send, null, tint = Violet) }
            }
        }
        Spacer(Modifier.height(72.dp))
    }
}

@Composable
private fun FloatingAssistant(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pulse = rememberInfiniteTransition(label = "orb")
    val scale by pulse.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(modifier.size(58.dp).scale(scale).clip(CircleShape)
        .background(Brush.linearGradient(listOf(Violet, Color(0xFF4C8BFF), Cyan)))
        .border(1.dp, Color.White.copy(.65f), CircleShape)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(27.dp))
    }
}

@Composable
private fun QuickChatOverlay(
    isLight: Boolean, panel: Color, text: Color, secondary: Color, onClose: () -> Unit, onExpand: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(.38f)).clickable { onClose() }, contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(26.dp))
                .background(panel).border(1.dp, Violet.copy(.45f), RoundedCornerShape(26.dp))
                .clickable(enabled = false) {}.padding(18.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("AUREN", color = text, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = secondary) }
            }
            Text("What would you like to organise?", color = secondary, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onExpand, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                Text("Open full assistant")
            }
        }
    }
}

@Composable
private fun BottomBar(page: Page, isLight: Boolean, text: Color, onNavigate: (Page) -> Unit) {
    val surface = if (isLight) Color(0xF2FFFFFF) else Color(0xF2161D31)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)
            .navigationBarsPadding().clip(RoundedCornerShape(24.dp))
            .background(surface).border(1.dp, Violet.copy(.25f), RoundedCornerShape(24.dp))
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val entries = listOf(
            Triple(Page.HOME, Icons.Default.Dashboard, "Home"),
            Triple(Page.TASKS, Icons.Default.Checklist, "Tasks"),
            Triple(Page.CALENDAR, Icons.Default.CalendarMonth, "Calendar"),
            Triple(Page.CHAT, Icons.Default.Forum, "AI"),
            Triple(Page.SETTINGS, Icons.Default.Settings, "Settings")
        )
        entries.forEach { (target, icon, label) ->
            val selected = page == target
            Column(
                Modifier.clip(RoundedCornerShape(14.dp)).clickable { onNavigate(target) }.padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = if (selected) Violet else text.copy(.65f), modifier = Modifier.size(21.dp))
                Text(label, color = if (selected) Violet else text.copy(.65f), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    isLight: Boolean, panel: Color, text: Color, secondary: Color, onTheme: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Settings", color = text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        GlassCard(isLight, panel) {
            SectionTitle("APPEARANCE", secondary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if (isLight) "Liquid Glass" else "Obsidian Neon", color = text)
                    Text("Switch visual theme", color = secondary, fontSize = 11.sp)
                }
                Switch(checked = isLight, onCheckedChange = { onTheme() })
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(isLight, panel) {
            SectionTitle("ABOUT", secondary)
            Text("AUREN UI Prototype 0.1.0", color = text, fontSize = 13.sp)
            Text("AI integration, cloud sync and persistent storage are not connected in this prototype.", color = secondary, fontSize = 11.sp)
        }
    }
}
