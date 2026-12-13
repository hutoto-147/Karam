package com.hutoto.karam

import android.app.Activity
import android.app.TimePickerDialog
import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hutoto.karam.data.local.*
import com.hutoto.karam.data.preferences.KaramPreferences
import com.hutoto.karam.data.preferences.KaramPreferencesStore
import com.hutoto.karam.domain.*
import com.hutoto.karam.notifications.ReminderScheduler
import com.hutoto.karam.ui.theme.KaramTheme
import com.hutoto.karam.ui.theme.LocalKaramColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.room.withTransaction
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class MainActivity : androidx.fragment.app.FragmentActivity() {
    private var unlocked by mutableStateOf(false)
    override fun onStop() {
        super.onStop()
        if (appLockEnabled(this)) unlocked = false
    }
    fun setAppLock(enabled: Boolean, onResult: (Boolean) -> Unit) {
        if (!enabled) { authenticateKaram(this) { ok -> if (ok) { saveAppLock(this, false); unlocked = true; window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE) }; onResult(ok) }; return }
        authenticateKaram(this) { success ->
            if (success) { saveAppLock(this, true); unlocked = true; window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE) }
            onResult(success)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (appLockEnabled(this)) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        ReminderScheduler.createChannel(applicationContext)
        scheduleLocalBackup(applicationContext)
        val database = KaramDatabase.get(applicationContext)
        val preferences = KaramPreferencesStore(applicationContext)
        setContent {
            val prefs by preferences.flow.collectAsState(initial = KaramPreferences())
            KaramTheme(prefs) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalCalendarType provides prefs.calendarType) {
                    if (!appLockEnabled(this@MainActivity) || unlocked) KaramRoot(database, preferences, prefs)
                    else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("کارام قفل است", style = MaterialTheme.typography.headlineSmall)
                            Button(onClick = { authenticateKaram(this@MainActivity) { unlocked = it } }) { Text("باز کردن با اثر انگشت یا قفل گوشی") }
                        }
                    }
                }
            }
        }
    }
}

private enum class Screen(val title: String) {
    TODAY("خانه"), TASKS("کارها"), TIMELINE("تقویم"), GOALS("اهداف"), NOTES("یادداشت‌ها"),
    INBOX("صندوق ورودی"), MATRIX("ماتریس آیزنهاور"), LISTS("لیست‌ها"), WEEKLY("مرور هفتگی"),
    INSIGHTS("گزارش عملکرد"), HISTORY("تاریخچه"), SETTINGS("تنظیمات"), BACKUP("پشتیبان‌گیری"),
    ARCHIVE("بایگانی یادداشت‌ها"), TRASH("سطل زباله یادداشت‌ها")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KaramRoot(db: KaramDatabase, prefsStore: KaramPreferencesStore, prefs: KaramPreferences) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (prefs.themeMode) { "LIGHT" -> false; "DARK" -> true; else -> systemDark }
    SideEffect {
        context.findActivity()?.window?.let { window ->
            val bgHex = if (effectiveDark) prefs.backgroundDark else prefs.backgroundLight
            val fallback = if (effectiveDark) android.graphics.Color.rgb(21, 24, 29) else android.graphics.Color.rgb(245, 246, 248)
            val bg = runCatching { android.graphics.Color.parseColor(bgHex) }.getOrDefault(fallback)
            window.statusBarColor = bg
            window.navigationBarColor = bg
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !effectiveDark
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars = !effectiveDark
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    val lists by db.taskListDao().observeAll().collectAsState(initial = emptyList())
    val goals by db.goalDao().observeAll().collectAsState(initial = emptyList())
    val projects by db.projectDao().observeAll().collectAsState(initial = emptyList())
    val notes by db.noteDao().observeActive().collectAsState(initial = emptyList())
    val weekly by db.weeklyFocusDao().observeAll().collectAsState(initial = emptyList())
    val history by db.historyDao().observeAll().collectAsState(initial = emptyList())
    var screen by rememberSaveable { mutableStateOf(Screen.TODAY.name) }
    var calendarFromHome by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var taskEditorOpen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var noteEditorOpen by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var goalEditorOpen by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var projectEditorOpen by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var listEditorOpen by remember { mutableStateOf(false) }
    var editingList by remember { mutableStateOf<TaskListEntity?>(null) }
    var delegateTask by remember { mutableStateOf<TaskEntity?>(null) }
    var postponeTask by remember { mutableStateOf<TaskEntity?>(null) }
    var confirmStatus by remember { mutableStateOf<Pair<TaskEntity, String>?>(null) }

    LaunchedEffect(Unit) {
        val intent = context.findActivity()?.intent
        val kind = intent?.getStringExtra("widget_kind")
        val id = intent?.getLongExtra("widget_item", -1L) ?: -1L
        if (kind == "TIMELINE") screen = Screen.TIMELINE.name
        if (kind == "TASKS" || kind == "NOTES") {
            screen = kind
            if (kind == "TASKS") {
                editingTask = if (id > 0) db.taskDao().getById(id) else null
                taskEditorOpen = editingTask != null || intent?.getBooleanExtra("widget_add", false) == true
            } else {
                editingNote = if (id > 0) db.noteDao().getById(id) else null
                noteEditorOpen = editingNote != null || intent?.getBooleanExtra("widget_add", false) == true
            }
        }
    }
    DisposableEffect(db) {
        val observer = object : androidx.room.InvalidationTracker.Observer("tasks", "notes", "note_checklist_items") {
            override fun onInvalidated(tables: Set<String>) { refreshKaramWidgets(context.applicationContext) }
        }
        db.invalidationTracker.addObserver(observer)
        onDispose { db.invalidationTracker.removeObserver(observer) }
    }
    val currentScreen = runCatching { Screen.valueOf(screen) }.getOrDefault(Screen.TODAY)

    LaunchedEffect(tasks) {
        while (true) {
        val now = System.currentTimeMillis()
        tasks.filter { it.status == "POSTPONED" && it.plannedAt != null && it.plannedAt <= now }.forEach { task ->
            db.taskDao().upsert(task.copy(status = "PLANNED", updatedAt = now))
            db.historyDao().insert(TaskHistoryEntity(taskId = task.id, eventType = "STATUS_CHANGED", oldValue = "POSTPONED", newValue = "PLANNED"))
        }
        delay(60_000)
        }
    }
    LaunchedEffect(Unit) {
        db.reminderDao().getPending(System.currentTimeMillis()).forEach { reminder ->
            val task = db.taskDao().getById(reminder.taskId)
            if (task != null) ReminderScheduler.schedule(context, reminder.id, reminder.taskId, reminder.remindAt, task.title)
        }
    }

    fun openTask(task: TaskEntity? = null) { editingTask = task; taskEditorOpen = true }
    fun openNote(note: NoteEntity? = null) { editingNote = note; noteEditorOpen = true }
    fun setScreen(value: Screen) { calendarFromHome = false; screen = value.name }
    fun changeStatus(task: TaskEntity, status: String) {
        scope.launch {
            val now = System.currentTimeMillis()
            val pendingReminders = if (status in setOf("COMPLETED", "DISCARDED", "EXPIRED")) {
                db.reminderDao().getForTask(task.id).filter { it.status == "PENDING" }
            } else emptyList()
            pendingReminders.forEach { ReminderScheduler.cancel(context, it.id) }
            
            val updated = task.copy(status = status, updatedAt = now, completedAt = if (status == "COMPLETED") now else null)
            val nextId = db.withTransaction {
                val previous = db.taskDao().getById(task.id) ?: return@withTransaction null
                if (previous.deletedAt != null) return@withTransaction null
                db.taskDao().upsert(updated)
                val next = if (status == "COMPLETED" && previous.status != "COMPLETED") createNextOccurrence(db, task, now) else null
                if (pendingReminders.isNotEmpty()) db.reminderDao().dismissPendingForTask(task.id)
                next
            }
            scheduleOccurrence(context, db, nextId)
            db.historyDao().insert(TaskHistoryEntity(taskId = task.id, eventType = if (status in setOf("COMPLETED", "DISCARDED", "EXPIRED")) status else "STATUS_CHANGED", oldValue = task.status, newValue = status))
            if (status in setOf("COMPLETED", "DISCARDED")) {
                val result = snackbarHostState.showSnackbar(if(status == "COMPLETED") "کار انجام‌شده ثبت شد." else "کار کنار گذاشته شد.", actionLabel = "بازگردانی", withDismissAction = true)
                if (result == SnackbarResult.ActionPerformed) {
                    val undoTime = System.currentTimeMillis()
                    val restoredTask = updated.copy(status = task.status, completedAt = task.completedAt, updatedAt = undoTime)
                    db.withTransaction {
                        db.taskDao().upsert(restoredTask)
                        nextId?.let { db.taskDao().softDelete(it, undoTime); db.reminderDao().dismissPendingForTask(it) }
                    }
                    db.historyDao().insert(TaskHistoryEntity(taskId = task.id, eventType = "STATUS_CHANGED", oldValue = status, newValue = task.status, createdAt = undoTime))
                    nextId?.let { id -> db.reminderDao().getForTask(id).forEach { ReminderScheduler.cancel(context, it.id) } }
                    pendingReminders.forEach { reminder ->
                        db.reminderDao().upsert(reminder.copy(status = "PENDING", sentAt = null))
                        ReminderScheduler.schedule(context, reminder.id, reminder.taskId, reminder.remindAt, restoredTask.title)
                    }
                }
            }
        }
    }

    BackHandler(currentScreen != Screen.TODAY) { setScreen(if (currentScreen == Screen.BACKUP) Screen.SETTINGS else Screen.TODAY) }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KaramMark(Modifier.size(30.dp)); Text("کارام", fontWeight = FontWeight.Bold)
                    if (currentScreen != Screen.TODAY) Text("· ${currentScreen.title}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } },
                actions = {
                    IconButton(onClick = { searchOpen = true }) { Icon(Icons.Outlined.Search, "جست‌وجوی سراسری") }
                    FilledTonalIconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.MoreVert, contentDescription = "منو", modifier = Modifier.size(30.dp)) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.width(280.dp)) {
                        listOf(Screen.INBOX, Screen.MATRIX, Screen.LISTS, Screen.WEEKLY, Screen.INSIGHTS, Screen.HISTORY, Screen.SETTINGS).forEach { item ->
                            if (item in listOf(Screen.INSIGHTS, Screen.SETTINGS)) HorizontalDivider()
                            DropdownMenuItem(text = { Text(item.title) }, leadingIcon = { Icon(when(item) { Screen.INBOX -> Icons.Outlined.Inbox; Screen.MATRIX -> Icons.Outlined.Tune; Screen.LISTS -> Icons.Outlined.ListAlt; Screen.WEEKLY -> Icons.Outlined.CalendarMonth; Screen.INSIGHTS -> Icons.Outlined.BarChart; Screen.HISTORY -> Icons.Outlined.History; else -> Icons.Outlined.Settings }, null) }, onClick = { setScreen(item); menuOpen = false })
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val main = listOf(Screen.TODAY, Screen.TASKS, Screen.NOTES, Screen.GOALS, Screen.TIMELINE)
                main.forEach { item ->
                    NavigationBarItem(
                        selected = currentScreen == item,
                        onClick = { setScreen(item) },
                        icon = { Icon(screenIcon(item), contentDescription = item.title) },
                        label = { Text(item.title, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            when (currentScreen) {
                Screen.TODAY, Screen.TASKS, Screen.INBOX, Screen.TIMELINE -> FloatingActionButton(onClick = { openTask() }) { Icon(Icons.Outlined.Add, contentDescription = "کار جدید") }
                Screen.NOTES -> FloatingActionButton(onClick = { openNote() }) { Icon(Icons.Outlined.Add, contentDescription = "یادداشت جدید") }
                Screen.GOALS -> FloatingActionButton(onClick = { editingGoal = null; goalEditorOpen = true }) { Icon(Icons.Outlined.Add, contentDescription = "هدف جدید") }
                else -> Unit
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (currentScreen) {
                Screen.TODAY -> TodayScreen(tasks, weekly, projects, prefs, ::openTask, { t -> changeStatus(t, "COMPLETED") }, { setScreen(Screen.TIMELINE); calendarFromHome = true })
                Screen.TASKS -> TasksScreen(tasks, lists, prefs, ::openTask, { t -> changeStatus(t, "COMPLETED") }, { setScreen(Screen.MATRIX) }, { setScreen(Screen.INBOX) }, { setScreen(Screen.LISTS) }, { t, action ->
                    when (action) {
                        "DELEGATE" -> delegateTask = t
                        "PIN" -> scope.launch {
                            db.taskDao().upsert(t.copy(isPinned = !t.isPinned, updatedAt = System.currentTimeMillis()))
                            db.historyDao().insert(TaskHistoryEntity(taskId = t.id, eventType = "PIN_CHANGED", oldValue = t.isPinned.toString(), newValue = (!t.isPinned).toString()))
                        }
                        "POSTPONED" -> postponeTask = t
                        "DISCARDED", "EXPIRED" -> confirmStatus = t to action
                        else -> changeStatus(t, action)
                    }
                })
                Screen.INBOX -> InboxScreen(tasks, prefs, ::openTask, { t -> changeStatus(t, "COMPLETED") })
                Screen.MATRIX -> MatrixScreen(tasks, prefs, ::openTask, { t -> changeStatus(t, "COMPLETED") })
                Screen.TIMELINE -> TimelineScreen(tasks, prefs, ::openTask, calendarFromHome)
                Screen.GOALS -> GoalsScreen(goals, projects, tasks, prefs, { editingGoal = it; goalEditorOpen = true }, { editingProject = null; projectEditorOpen = true }, { editingProject = it; projectEditorOpen = true })
                Screen.NOTES -> NotesScreen(db, notes, prefs, ::openNote, { setScreen(Screen.ARCHIVE) }, { setScreen(Screen.TRASH) })
                Screen.ARCHIVE -> NotesSpecialScreen(db, Screen.ARCHIVE, prefs, ::openNote, { setScreen(Screen.NOTES) })
                Screen.TRASH -> NotesSpecialScreen(db, Screen.TRASH, prefs, ::openNote, { setScreen(Screen.NOTES) })
                Screen.LISTS -> ListsScreen(lists, tasks, { editingList = null; listEditorOpen = true }, { editingList = it; listEditorOpen = true }, { id -> scope.launch { db.taskDao().clearList(id, System.currentTimeMillis()); db.taskListDao().delete(id) } })
                Screen.WEEKLY -> WeeklyReviewScreen(db, weekly, goals, projects, tasks)
                Screen.INSIGHTS -> InsightsScreen(tasks, weekly, history)
                Screen.HISTORY -> HistoryScreen(tasks, history, ::openTask)
                Screen.SETTINGS -> SettingsScreen(prefs, { scope.launch { prefsStore.save(it) } }, { scope.launch { prefsStore.reset() } }, { setScreen(Screen.BACKUP) }, { if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) })
                Screen.BACKUP -> BackupScreen(db, prefsStore)
            }
        }
    }

    if (searchOpen) {
        var query by remember { mutableStateOf("") }
        val foundNotes by db.noteDao().searchActive(query).collectAsState(initial=emptyList())
        AlertDialog(onDismissRequest={searchOpen=false}, title={Text("جست‌وجوی سراسری")}, text={
            Column(Modifier.heightIn(max=400.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(query,{query=it},label={Text("عبارت جست‌وجو")},singleLine=true)
                if(query.isNotBlank()) {
                    tasks.filter { it.title.contains(query,true) || it.note.orEmpty().contains(query,true) || it.tagsCsv.contains(query,true) }.take(30).forEach { t -> TextButton(onClick={searchOpen=false;openTask(t)}) { Text("کار: ${t.title}") } }
                    foundNotes.take(30).forEach { n -> TextButton(onClick={searchOpen=false;openNote(n)}) { Text("یادداشت: ${n.title ?: n.content.orEmpty().take(40)}") } }
                    goals.filter { it.title.contains(query,true) }.forEach { g -> TextButton(onClick={searchOpen=false;editingGoal=g;goalEditorOpen=true}) { Text("هدف: ${g.title}") } }
                    projects.filter { it.title.contains(query,true) }.forEach { pr -> TextButton(onClick={searchOpen=false;editingProject=pr;projectEditorOpen=true}) { Text("پروژه: ${pr.title}") } }
                }
            }
        },confirmButton={TextButton(onClick={searchOpen=false}) { Text("بستن") }})
    }
    if (taskEditorOpen) {
        TaskEditorDialog(db, editingTask, projects, lists, onDismiss = { taskEditorOpen = false; editingTask = null })
    }
    if (noteEditorOpen) {
        NoteEditorDialog(db, editingNote, prefs, onDismiss = { noteEditorOpen = false; editingNote = null })
    }
    if (goalEditorOpen) {
        GoalEditorDialog(db, editingGoal, onDismiss = { goalEditorOpen = false; editingGoal = null })
    }
    if (projectEditorOpen) {
        ProjectEditorDialog(db, goals, editingProject, onDismiss = { projectEditorOpen = false; editingProject = null })
    }
    if (listEditorOpen) {
        ListEditorDialog(db, editingList, onDismiss = { listEditorOpen = false; editingList = null })
    }
    postponeTask?.let { task ->
        var next by remember(task.id) { mutableStateOf<Long?>(null) }
        AlertDialog(onDismissRequest = { postponeTask = null }, title = { Text("تعویق کار") }, text = {
            Column { Text(task.title); DateTimeField("زمان جدید", next) { next = it }; Text("مهلت اصلی تغییر نمی‌کند.") }
        }, confirmButton = { Button(enabled = next?.let { it > System.currentTimeMillis() } == true, onClick = {
            val newTime = next ?: return@Button
            scope.launch {
                db.withTransaction {
                    db.taskDao().upsert(task.copy(status = "POSTPONED", plannedAt = newTime, updatedAt = System.currentTimeMillis(), completedAt = null))
                    db.historyDao().insert(TaskHistoryEntity(taskId = task.id, eventType = "POSTPONED", oldValue = task.plannedAt?.toString(), newValue = newTime.toString()))
                }
                postponeTask = null
            }
        }) { Text("ثبت تعویق") } }, dismissButton = { TextButton(onClick = { postponeTask = null }) { Text("انصراف") } })
    }
    confirmStatus?.let { (task, status) ->
        AlertDialog(onDismissRequest = { confirmStatus = null }, title = { Text(if (status == "EXPIRED") "پایان اعتبار" else "کنار گذاشتن") }, text = { Text("${task.title} از فهرست فعال خارج می‌شود و تاریخچه آن باقی می‌ماند.") }, confirmButton = { Button(onClick = { changeStatus(task, status); confirmStatus = null }) { Text("تأیید") } }, dismissButton = { TextButton(onClick = { confirmStatus = null }) { Text("انصراف") } })
    }
    delegateTask?.let { task ->
        DelegationDialog(task, onDismiss = { delegateTask = null }, onSave = { person, followUp, note ->
            scope.launch {
                val now = System.currentTimeMillis()
                db.taskDao().upsert(task.copy(status = "DELEGATED", delegatedTo = person, delegatedAt = now, followUpAt = followUp, note = listOfNotNull(task.note, note.takeIf { it.isNotBlank() }).joinToString("\n"), updatedAt = now))
                db.historyDao().insert(TaskHistoryEntity(taskId = task.id, eventType = "DELEGATED", oldValue = task.status, newValue = person))
                db.reminderDao().getForTask(task.id).filter { it.type == "FOLLOW_UP" && it.status == "PENDING" }.forEach {
                    ReminderScheduler.cancel(context, it.id); db.reminderDao().upsert(it.copy(status = "DISMISSED"))
                }
                if (followUp != null && followUp > now) {
                    val id = db.reminderDao().upsert(ReminderEntity(taskId = task.id, remindAt = followUp, type = "FOLLOW_UP"))
                    ReminderScheduler.schedule(context, id, task.id, followUp, task.title)
                }
            }
            delegateTask = null
        })
    }
}

private fun screenIcon(screen: Screen) = when (screen) {
    Screen.TODAY -> Icons.Outlined.Home
    Screen.TASKS -> Icons.Outlined.Checklist
    Screen.TIMELINE -> Icons.Outlined.CalendarMonth
    Screen.GOALS -> Icons.Outlined.Flag
    else -> Icons.Outlined.NoteAlt
}

@Composable
private fun KaramMark(modifier: Modifier = Modifier) {
    Box(modifier.clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(Color(0xFF142D50)), contentAlignment = Alignment.Center) {
        Text("K", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
    }
}

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Composable
private fun SectionTitle(title: String, trailing: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        trailing?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun EmptyState(title: String, description: String, onAdd: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f))) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            onAdd?.let { OutlinedButton(onClick = it) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(6.dp)); Text("افزودن") } }
        }
    }
}

@Composable
private fun TodayScreen(tasks: List<TaskEntity>, weekly: List<WeeklyFocusEntity>, projects: List<ProjectEntity>, prefs: KaramPreferences, onEdit: (TaskEntity?) -> Unit, onComplete: (TaskEntity) -> Unit, onCalendar: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(60_000); now = System.currentTimeMillis() } }
    val baseGroups = remember(tasks, now) { buildTodayGroups(tasks, now) }
    val activeWeekly = weekly.filter { it.weekStart == weekStart(now) && it.status == "ACTIVE" }
    val alreadyShown = baseGroups.filterKeys { it in setOf("عقب‌افتاده", "مهلت امروز", "مهم و فوری", "برنامه امروز") }.values.flatten().map { it.id }.toSet()
    val focusTaskIds = activeWeekly.mapNotNull { it.taskId }.toSet()
    val focusProjectIds = activeWeekly.mapNotNull { it.projectId }.toSet()
    val focusGoalIds = activeWeekly.mapNotNull { it.goalId }.toSet()
    val projectGoalMap = projects.associate { it.id to it.goalId }
    val strategic = tasks.filter { task ->
        val linkedToGoal = task.projectId?.let { projectGoalMap[it]?.let { goalId -> goalId in focusGoalIds } == true } == true
        task.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") && task.deletedAt == null && task.id !in alreadyShown && task.status != "DELEGATED" && !(task.status == "POSTPONED" && (task.plannedAt ?: 0L) > now) &&
            (task.id in focusTaskIds || (task.projectId != null && task.projectId in focusProjectIds) || linkedToGoal)
    }.sortedWith(compareByDescending<TaskEntity> { it.isPinned }.thenBy { it.deadlineAt ?: Long.MAX_VALUE })
        .take(prefs.strategicSlots)
    val groups = LinkedHashMap<String, List<TaskEntity>>()
    val strategicIds = strategic.map { it.id }.toSet()
    val earlyKeys = listOf("عقب‌افتاده", "مهلت امروز", "مهم و فوری", "برنامه امروز")
    earlyKeys.forEach { key -> baseGroups[key]?.let { groups[key] = it } }
    if (strategic.isNotEmpty()) groups["تمرکز راهبردی"] = strategic
    baseGroups.filterKeys { it !in earlyKeys }.forEach { (key, value) ->
        val rest = value.filter { it.id !in strategicIds }; if (rest.isNotEmpty()) groups[key] = rest
    }
    ScreenColumn {
        TextButton(onClick = onCalendar) { Icon(Icons.Outlined.CalendarMonth, null); Spacer(Modifier.width(8.dp)); Text(todayTitle(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        val todayTasks = tasks.filter { t -> listOfNotNull(t.plannedAt,t.deadlineAt,t.completedAt).any { it in startOfDay(now)..endOfDay(now) } && t.status !in setOf("DISCARDED","EXPIRED") }
        val doneToday = todayTasks.count { it.status == "COMPLETED" }
        val progress = if (todayTasks.isEmpty()) 0f else doneToday.toFloat()/todayTasks.size
        Text("پیشرفت امروز: ${ (progress*100).toInt() }٪", color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricMini("فعال", tasks.count { it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }.toString(), Modifier.weight(1f))
            MetricMini("عقب‌افتاده", tasks.count { isOverdue(it) }.toString(), Modifier.weight(1f))
            MetricMini("انجام‌شده", tasks.count { it.status == "COMPLETED" }.toString(), Modifier.weight(1f))
        }
        val visibleGroups = groups.filterKeys { it == "تمرکز راهبردی" || it !in prefs.hiddenTodayGroups.split("|") }
        if (visibleGroups.isEmpty()) EmptyState("امروز کار مشخصی نداری", "می‌توانی یک کار جدید ثبت کنی یا به کارهای مهمت سر بزنی.", { onEdit(null) })
        visibleGroups.forEach { (title, items) ->
            SectionTitle(title, items.size.toString())
            items.forEach { task -> TaskCard(task, prefs, onClick = { onEdit(task) }, onComplete = { onComplete(task) }) }
        }
        if (activeWeekly.isNotEmpty()) {
            SectionTitle("تعهد راهبردی هفته")
            activeWeekly.forEach { focus ->
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(focus.commitmentText, fontWeight = FontWeight.SemiBold)
                    Text(focus.targetMinutes?.let { "$it دقیقه هدف هفتگی" } ?: "بدون هدف زمانی", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } }
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f))) {
        Column(Modifier.fillMaxWidth().padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TasksScreen(
    tasks: List<TaskEntity>, lists: List<TaskListEntity>, prefs: KaramPreferences,
    onEdit: (TaskEntity?) -> Unit, onComplete: (TaskEntity) -> Unit,
    onMatrix: () -> Unit, onInbox: () -> Unit, onLists: () -> Unit,
    onAction: (TaskEntity, String) -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("ACTIVE") }
    var sort by rememberSaveable { mutableStateOf("RECENT") }
    var listFilter by remember { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = tasks.filter { task ->
        val matches = task.title.contains(query, true) || (task.note ?: "").contains(query, true) || task.tagsCsv.contains(query,true)
        val status = when (filter) {
            "INBOX" -> task.status == "INBOX"
            "DONE" -> task.status == "COMPLETED"
            "ALL" -> true
            "OVERDUE" -> isOverdue(task)
            "DELEGATED" -> task.status == "DELEGATED"
            "TODAY", "TOMORROW", "FUTURE" -> {
                val today = startOfDay(System.currentTimeMillis())
                val tomorrow = Calendar.getInstance().apply { timeInMillis=today; add(Calendar.DATE,1) }.timeInMillis
                task.status !in setOf("COMPLETED","DISCARDED","EXPIRED") && listOfNotNull(task.plannedAt,task.deadlineAt).any { when(filter) { "TODAY" -> it in today..endOfDay(today); "TOMORROW" -> it in tomorrow..endOfDay(tomorrow); else -> it >= tomorrow } }
            }
            else -> task.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED")
        }
        matches && status && (listFilter == null || task.listId == listFilter) && !(task.status == "COMPLETED" && prefs.completedStyle == "HIDDEN" && filter != "DONE")
    }.let { result -> when (sort) { "DEADLINE" -> result.sortedBy { it.deadlineAt ?: Long.MAX_VALUE }; "TITLE" -> result.sortedBy { it.title }; else -> result } }
    ScreenColumn {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("جست‌وجوی کارها") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ACTIVE" to "فعال", "TODAY" to "امروز", "TOMORROW" to "فردا", "FUTURE" to "آینده", "INBOX" to "ورودی", "DONE" to "انجام‌شده", "OVERDUE" to "عقب‌افتاده", "DELEGATED" to "واگذار شده", "ALL" to "همه").forEach { (key, label) ->
                FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onInbox) { Icon(Icons.Outlined.Inbox, null); Spacer(Modifier.width(5.dp)); Text("صندوق ورودی") }
            OutlinedButton(onClick = onMatrix) { Icon(Icons.Outlined.Tune, null); Spacer(Modifier.width(5.dp)); Text("ماتریس") }
            OutlinedButton(onClick = onLists) { Icon(Icons.Outlined.ListAlt, null); Spacer(Modifier.width(5.dp)); Text("لیست‌ها") }
        }
        ChoiceChips(sort, listOf("RECENT" to "اخیر", "DEADLINE" to "مهلت", "TITLE" to "عنوان")) { sort = it }
        if (lists.isNotEmpty()) SimpleDropdown(lists.firstOrNull { it.id == listFilter }?.name ?: "همه لیست‌ها", lists.map { it.id to it.name }) { listFilter = it }
        if (filtered.isEmpty()) EmptyState("کاری پیدا نشد", "جست‌وجو یا فیلتر را تغییر بده.", { onEdit(null) })
        filtered.forEach { task ->
            TaskCard(task, prefs, onClick = { onEdit(task) }, onComplete = { onComplete(task) }, onAction = { action -> onAction(task, action) })
        }
    }
}

@Composable
private fun InboxScreen(tasks: List<TaskEntity>, prefs: KaramPreferences, onEdit: (TaskEntity?) -> Unit, onComplete: (TaskEntity) -> Unit) {
    val inbox = tasks.filter { it.status == "INBOX" }
    ScreenColumn {
        SectionTitle("صندوق ورودی", inbox.size.toString())
        Text("اینجا کارهایی قرار می‌گیرند که سریع ثبت کرده‌ای اما هنوز دسته‌بندی نشده‌اند.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (inbox.isEmpty()) EmptyState("صندوق ورودی خالی است", "هر چیزی که به ذهنت رسید سریع ثبت کن؛ بعداً برایش تصمیم بگیر.", { onEdit(null) })
        inbox.forEach { TaskCard(it, prefs, onClick = { onEdit(it) }, onComplete = { onComplete(it) }) }
    }
}

@Composable
private fun MatrixScreen(tasks: List<TaskEntity>, prefs: KaramPreferences, onEdit: (TaskEntity?) -> Unit, onComplete: (TaskEntity) -> Unit) {
    val active = tasks.filter { it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }
    val colors = LocalKaramColors.current
    val groups = listOf(
        Triple("Q1 · مهم و فوری", Quadrant.Q1, colors.q1),
        Triple("Q2 · مهم و غیرفوری", Quadrant.Q2, colors.q2),
        Triple("Q3 · غیرمهم و فوری", Quadrant.Q3, colors.q3),
        Triple("Q4 · غیرمهم و غیرفوری", Quadrant.Q4, colors.q4)
    )
    ScreenColumn {
        Text("ماتریس آیزنهاور", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("ربع هر کار از اهمیت و فوریت محاسبه می‌شود؛ خودت ربع را انتخاب نمی‌کنی.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        groups.forEach { (title, q, color) ->
            val itemsInGroup = active.filter { quadrant(it.importance, it.urgency) == q }
            var expanded by remember(q) { mutableStateOf(true) }
            Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, color.copy(alpha = .55f))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                        Spacer(Modifier.width(8.dp))
                        Text(title, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f)); Text("${itemsInGroup.size} ${if (expanded) "▴" else "▾"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (itemsInGroup.isEmpty()) Text("هنوز کاری در این بخش نیست.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    if (expanded) itemsInGroup.forEach { TaskCard(it, prefs, onClick = { onEdit(it) }, onComplete = { onComplete(it) }) }
                }
            }
        }
        val unclassified = active.filter { quadrant(it.importance, it.urgency) == null }
        if (unclassified.isNotEmpty()) {
            SectionTitle("هنوز اولویت‌بندی نشده", unclassified.size.toString())
            unclassified.forEach { TaskCard(it, prefs, onClick = { onEdit(it) }, onComplete = { onComplete(it) }) }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity, prefs: KaramPreferences,
    onClick: () -> Unit, onComplete: () -> Unit,
    onAction: ((String) -> Unit)? = null
) {
    val colors = LocalKaramColors.current
    val q = quadrant(task.importance, task.urgency)
    val qColor = when (q) { Quadrant.Q1 -> colors.q1; Quadrant.Q2 -> colors.q2; Quadrant.Q3 -> colors.q3; Quadrant.Q4 -> colors.q4; null -> MaterialTheme.colorScheme.outline }
    var menu by remember { mutableStateOf(false) }
    val completed = task.status == "COMPLETED"
    val compact = prefs.density == "COMPACT"
    Card(Modifier.fillMaxWidth().pointerInput(task.id, completed, onAction) {
        var distance = 0f
        detectHorizontalDragGestures(onDragStart={distance=0f},onDragEnd={ if(distance > 90.dp.toPx() && !completed) onComplete() else if(distance < -90.dp.toPx()) onAction?.invoke("POSTPONED") }) { change, amount -> change.consume(); distance += amount }
    }.clickable(onClick = onClick), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(when (prefs.density) { "COMPACT" -> 8.dp; "COMFORTABLE" -> 18.dp; else -> 12.dp }), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(4.dp).height(if (compact) 42.dp else 54.dp).clip(CircleShape).background(qColor))
            Checkbox(checked = completed, onCheckedChange = { if (it) onComplete() })
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (completed && prefs.completedStyle in setOf("STRIKE", "BOTH")) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (completed && prefs.completedStyle in setOf("FADED", "BOTH")) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                val calendarType = LocalCalendarType.current
                val meta = buildList {
                    q?.let { add("${it.name} · ${quadrantLabel(it)}") }
                    if (task.impact == "STRATEGIC") add("راهبردی")
                    task.plannedAt?.let { add("برنامه ${calendarLabel(it, "yyyy/MM/dd · HH:mm", calendarType)}") }
                    task.deadlineAt?.let { add("مهلت ${calendarLabel(it, "yyyy/MM/dd · HH:mm", calendarType)}") }
                    task.expiresAt?.let { add("اعتبار تا ${calendarLabel(it, "yyyy/MM/dd · HH:mm", calendarType)}") }
                    task.estimatedMinutes?.let { add("${it} دقیقه") }
                    if (task.status == "DELEGATED") add("واگذار شده${task.delegatedTo?.let { " به $it" } ?: ""}")
                    if (isOverdue(task)) add("عقب‌افتاده")
                    if (task.expiresAt?.let { it <= System.currentTimeMillis() } == true && task.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED")) add("اعتبار گذشته؛ تعیین تکلیف")
                }
                val steps = task.subtasks.lines().filter { it.isNotBlank() }
                if(steps.isNotEmpty()) { val progress=steps.count { it.startsWith("[x] ") }.toFloat()/steps.size; LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth()); Text("${(progress*100).toInt()}٪ زیرکارها",style=MaterialTheme.typography.labelSmall) }
                if(task.tagsCsv.isNotBlank()) Text(task.tagsCsv,style=MaterialTheme.typography.labelSmall)
                if (meta.isNotEmpty()) Text(meta.joinToString("  •  "), style = MaterialTheme.typography.bodySmall, color = if (isOverdue(task)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (task.isPinned) Icon(Icons.Outlined.PushPin, contentDescription = "سنجاق‌شده", tint = MaterialTheme.colorScheme.primary)
            if (onAction != null) {
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, contentDescription = "عملیات") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        listOf("EDIT" to "ویرایش", "IN_PROGRESS" to "شروع کار", "COMPLETED" to "انجام شد", "DELEGATE" to "واگذاری", "POSTPONED" to "تعویق", "DISCARDED" to "کنار گذاشتن", "EXPIRED" to "پایان اعتبار", "PLANNED" to "بازگشایی", "PIN" to if (task.isPinned) "برداشتن سنجاق" else "سنجاق").forEach { (key, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { menu = false; if (key == "EDIT") onClick() else onAction(key) })
                        }
                    }
                }
            }
        }
    }
}

private fun quadrantLabel(q: Quadrant) = when (q) {
    Quadrant.Q1 -> "مهم و فوری"; Quadrant.Q2 -> "مهم و غیرفوری"; Quadrant.Q3 -> "غیرمهم و فوری"; Quadrant.Q4 -> "غیرمهم و غیرفوری"
}

@Composable
private fun TimelineScreen(tasks: List<TaskEntity>, prefs: KaramPreferences, onEdit: (TaskEntity?) -> Unit, fromHome: Boolean = false) {
    var mode by rememberSaveable { mutableStateOf(if (fromHome) "DAY" else prefs.defaultTimeline) }
    var selected by rememberSaveable { mutableLongStateOf(startOfDay(System.currentTimeMillis())) }
    val calendar = android.icu.util.Calendar.getInstance(android.icu.util.ULocale(if (prefs.calendarType == "PERSIAN") "fa_IR@calendar=persian" else "fa_IR@calendar=gregorian"))
    calendar.timeInMillis = selected
    fun shift(amount: Int) {
        calendar.timeInMillis = selected
        calendar.add(if (mode == "MONTH") android.icu.util.Calendar.MONTH else android.icu.util.Calendar.DATE, if (mode == "WEEK") amount * 7 else amount)
        selected = startOfDay(calendar.timeInMillis)
    }
    fun dayLabel(time: Long, pattern: String): String = android.icu.text.SimpleDateFormat(pattern, android.icu.util.ULocale(if (prefs.calendarType == "PERSIAN") "fa_IR@calendar=persian" else "fa_IR@calendar=gregorian")).format(Date(time))
    fun addDay(time: Long, amount: Int): Long = Calendar.getInstance().apply { timeInMillis = time; add(Calendar.DATE, amount) }.timeInMillis
    val firstWeekDay = if (prefs.weekStartsSaturday) Calendar.SATURDAY else Calendar.MONDAY
    fun firstOfWeek(time: Long): Long = Calendar.getInstance().apply { timeInMillis = startOfDay(time); while (get(Calendar.DAY_OF_WEEK) != firstWeekDay) add(Calendar.DATE, -1) }.timeInMillis
    val monthFirst = startOfDay(calendar.apply { set(android.icu.util.Calendar.DAY_OF_MONTH, 1) }.timeInMillis)
    val daysInMonth = calendar.getActualMaximum(android.icu.util.Calendar.DAY_OF_MONTH)
    val offset = (Calendar.getInstance().apply { timeInMillis = monthFirst }.get(Calendar.DAY_OF_WEEK) - firstWeekDay + 7) % 7
    val active = tasks.filter { it.deletedAt == null && it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }
    fun entries(day: Long): List<TaskEntity> = active.filter { task -> listOfNotNull(task.plannedAt, task.deadlineAt, task.followUpAt).any { it in startOfDay(day)..endOfDay(day) } }.sortedBy { task -> listOfNotNull(task.plannedAt, task.deadlineAt, task.followUpAt).filter { it in startOfDay(day)..endOfDay(day) }.minOrNull() }
    val days = if (mode == "WEEK") List(7) { addDay(firstOfWeek(selected), it) } else listOf(selected)
    ScreenColumn {
        Text("تعطیلات ثابت شمسی و مناسبت‌های قمری تخمینی؛ برای تعطیلی قطعی به تقویم رسمی مراجعه کنید.", style = MaterialTheme.typography.bodySmall)
        Text("تقویم و زمان‌بندی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        ChoiceChips(mode, listOf("DAY" to "روز", "WEEK" to "هفته", "MONTH" to "ماه")) { mode = it }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { shift(-1) }) { Text("قبلی") }
            Text(dayLabel(selected, if (mode == "MONTH") "MMMM yyyy" else "d MMMM yyyy"), fontWeight = FontWeight.Bold)
            TextButton(onClick = { shift(1) }) { Text("بعدی") }
        }
        TextButton(onClick = { selected = startOfDay(System.currentTimeMillis()) }) { Text("امروز") }
        if (mode == "MONTH") {
            val weekLabels = if (prefs.weekStartsSaturday) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("د", "س", "چ", "پ", "ج", "ش", "ی")
            Row(Modifier.fillMaxWidth()) { weekLabels.forEach { label -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(label) } } }
            (0 until ((offset + daysInMonth + 6) / 7)).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    (0..6).forEach { col ->
                        val day = row * 7 + col - offset + 1
                        if (day in 1..daysInMonth) {
                            val time = addDay(monthFirst, day - 1)
                            val chosen = startOfDay(selected) == startOfDay(time)
                            Surface(modifier = Modifier.weight(1f).height(52.dp).clickable { selected = time }, shape = RoundedCornerShape(8.dp), color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Text(dayLabel(time, "d"), color = if (iranHoliday(time) != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface); val dayTasks = entries(time)
                                    if (dayTasks.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        dayTasks.map { quadrant(it.importance, it.urgency) }.distinct().take(4).forEach { q ->
                                            val colors = LocalKaramColors.current
                                            Box(Modifier.size(5.dp).clip(CircleShape).background(when(q) { Quadrant.Q1 -> colors.q1; Quadrant.Q2 -> colors.q2; Quadrant.Q3 -> colors.q3; Quadrant.Q4 -> colors.q4; null -> MaterialTheme.colorScheme.primary }))
                                        }
                                    }
                                }
                            }
                        } else Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        days.forEach { day ->
            HorizontalDivider()
            SectionTitle(dayLabel(day, "EEEE d MMMM"), entries(day).size.toString())
            iranHoliday(day)?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (entries(day).isEmpty()) Text("کاری برای این روز ثبت نشده است.", style = MaterialTheme.typography.bodySmall)
            entries(day).forEach { task ->
                Card(Modifier.fillMaxWidth().clickable { onEdit(task) }) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(task.title, fontWeight = FontWeight.SemiBold)
                        task.plannedAt?.let { Text("زمان انجام: ${dayLabel(it, "d MMMM · HH:mm")}", color = MaterialTheme.colorScheme.primary) }
                        task.deadlineAt?.let { Text("مهلت: ${dayLabel(it, "d MMMM · HH:mm")}", color = MaterialTheme.colorScheme.error) }
                        task.followUpAt?.let { Text("پیگیری: ${dayLabel(it, "d MMMM · HH:mm")}") }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalsScreen(
    goals: List<GoalEntity>, projects: List<ProjectEntity>, tasks: List<TaskEntity>, prefs: KaramPreferences,
    onEditGoal: (GoalEntity) -> Unit, onAddProject: () -> Unit, onEditProject: (ProjectEntity) -> Unit
) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("اهداف و پروژه‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onAddProject) { Icon(Icons.Outlined.Folder, null); Text("پروژه") }
        }
        if (goals.isEmpty() && projects.isEmpty()) EmptyState("هنوز هدفی ثبت نشده", "ساخت هدف اختیاری است؛ می‌توانی پروژه مستقل هم داشته باشی.")
        goals.forEach { goal ->
            val goalProjects = projects.filter { it.goalId == goal.id }
            val goalTasks = tasks.filter { t -> goalProjects.any { it.id == t.projectId } }
            val done = goalTasks.count { it.status == "COMPLETED" }
            Card(Modifier.fillMaxWidth().clickable { onEditGoal(goal) }) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Flag, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(8.dp)); Text(goal.title, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); Text(goalStatusLabel(goal.status), style = MaterialTheme.typography.labelSmall) }
                    if (goal.description.isNotBlank()) Text(goal.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${goalProjects.size} پروژه · ${done} از ${goalTasks.size} کار انجام‌شده", style = MaterialTheme.typography.bodySmall)
                    goalProjects.forEach { project ->
                        val lastActivity = tasks.filter { it.projectId == project.id }.maxOfOrNull { it.updatedAt } ?: project.updatedAt
                        val stale = prefs.stagnationDays > 0 && project.status == "ACTIVE" && System.currentTimeMillis() - lastActivity >= prefs.stagnationDays * 86_400_000L
                        Row(Modifier.fillMaxWidth().clickable { onEditProject(project) }, verticalAlignment = Alignment.CenterVertically) {
                            Text("• ${project.title}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            if (stale) Text("نیازمند توجه", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        val standalone = projects.filter { it.goalId == null }
        if (standalone.isNotEmpty()) {
            SectionTitle("پروژه‌های مستقل")
            standalone.forEach { project ->
                val lastActivity = tasks.filter { it.projectId == project.id }.maxOfOrNull { it.updatedAt } ?: project.updatedAt
                val stale = prefs.stagnationDays > 0 && project.status == "ACTIVE" && System.currentTimeMillis() - lastActivity >= prefs.stagnationDays * 86_400_000L
                Card(Modifier.fillMaxWidth().clickable { onEditProject(project) }) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text(project.title, Modifier.weight(1f), fontWeight = FontWeight.Medium); if (stale) Text("نیازمند توجه", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall) } }
            }
        }
    }
}

@Composable
private fun NotesScreen(db: KaramDatabase, notes: List<NoteEntity>, prefs: KaramPreferences, onEdit: (NoteEntity?) -> Unit, onArchive: () -> Unit, onTrash: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var gridMode by rememberSaveable { mutableStateOf(true) }
    val filtered by db.noteDao().searchActive(query).collectAsState(initial = notes)
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("یادداشت‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { gridMode = !gridMode }) { Text(if (gridMode) "نمای فهرستی" else "نمای شبکه‌ای") }
            IconButton(onClick = onArchive) { Icon(Icons.Outlined.Archive, contentDescription = "بایگانی") }
            IconButton(onClick = onTrash) { Icon(Icons.Outlined.Delete, contentDescription = "سطل زباله") }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("جست‌وجوی یادداشت‌ها") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true)
        if (filtered.isEmpty()) {
            EmptyState("یادداشتی ثبت نشده", "ایده‌ها، اطلاعات و چک‌لیست‌ها را مستقل از کار‌ها نگه دار.", { onEdit(null) })
        } else if (gridMode) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 155.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { note -> NoteCard(db, note, prefs, onClick = { onEdit(note) }) }
            }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(filtered, key = { it.id }) { note -> NoteCard(db, note, prefs, onClick = { onEdit(note) }) }
            }
        }
    }
}

@Composable
private fun NoteCard(db: KaramDatabase, note: NoteEntity, prefs: KaramPreferences, onClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    val checklist by db.noteDao().observeChecklist(note.id).collectAsState(initial = emptyList())
    val noteColor = remember(note.colorHex, prefs) { safeColor(note.colorHex, Color(0xFFF7E6AF)) }
    val noteInk = if (noteColor.luminance() > .179f) Color.Black else Color.White
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = noteColor), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(note.title?.ifBlank { "یادداشت بدون عنوان" } ?: "یادداشت بدون عنوان", Modifier.weight(1f), color = noteInk, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize * prefs.noteScale))
                if (note.isPinned) Icon(Icons.Outlined.PushPin, null, tint = noteInk)
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Outlined.MoreVert, null, tint = noteInk) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (!note.isArchived && note.deletedAt == null) {
                            DropdownMenuItem(text = { Text("انتقال به بالا") }, onClick = { menuOpen = false; scope.launch { moveNote(db, note, -1) } })
                            DropdownMenuItem(text = { Text("انتقال به پایین") }, onClick = { menuOpen = false; scope.launch { moveNote(db, note, 1) } })
                        }
                        DropdownMenuItem(text = { Text(if (note.isPinned) "برداشتن سنجاق" else "سنجاق") }, onClick = {
                            menuOpen = false
                            scope.launch { db.noteDao().upsert(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis())) }
                        })
                        DropdownMenuItem(text = { Text(if (note.isArchived) "خروج از بایگانی" else "بایگانی") }, onClick = {
                            menuOpen = false
                            scope.launch { db.noteDao().setArchived(note.id, !note.isArchived, System.currentTimeMillis()) }
                        })
                        DropdownMenuItem(text = { Text("انتقال به سطل زباله") }, onClick = {
                            menuOpen = false
                            scope.launch { db.noteDao().moveToTrash(note.id, System.currentTimeMillis()) }
                        })
                    }
                }
            }
            if (note.type == "CHECKLIST") {
                checklist.sortedBy { it.isChecked }.take(5).forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(modifier = Modifier.size(32.dp), colors = CheckboxDefaults.colors(checkedColor = noteInk, uncheckedColor = noteInk, checkmarkColor = noteColor), checked = item.isChecked, onCheckedChange = { checked -> scope.launch {
                            val now = System.currentTimeMillis()
                            db.noteDao().upsertChecklist(item.copy(isChecked = checked, updatedAt = now))
                            db.noteDao().upsert(note.copy(updatedAt = now))
                        } })
                        Text(item.text, color = noteInk, textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None, style = MaterialTheme.typography.bodyMedium.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize * prefs.noteScale))
                    }
                }
                if (checklist.size > 5) Text("و ${checklist.size - 5} مورد دیگر", color = noteInk, style = MaterialTheme.typography.bodySmall)
            } else if (!note.content.isNullOrBlank()) {
                Text(note.content.take(240), color = noteInk, maxLines = 6, style = MaterialTheme.typography.bodyMedium.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize * prefs.noteScale))
            }
            if (note.tagsCsv.isNotBlank()) Text(note.tagsCsv.split(",").joinToString("  ·  ") { "#${it.trim()}" }, color = noteInk, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun NotesSpecialScreen(db: KaramDatabase, which: Screen, prefs: KaramPreferences, onEdit: (NoteEntity?) -> Unit, onBack: () -> Unit) {
    val notesFlow = if (which == Screen.ARCHIVE) db.noteDao().observeArchived() else db.noteDao().observeTrash()
    val notes by notesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(which.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f)); TextButton(onClick = onBack) { Text("بازگشت") }
        }
        if (notes.isEmpty()) EmptyState("این بخش خالی است", "یادداشت‌های بایگانی‌شده یا حذف‌شده اینجا نمایش داده می‌شوند.")
        notes.forEach { note ->
            NoteCard(db, note, prefs, onClick = { onEdit(note) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { scope.launch { db.noteDao().restore(note.id, System.currentTimeMillis()) } }) { Icon(Icons.Outlined.Restore, null); Text("بازیابی") }
                if (which == Screen.ARCHIVE) OutlinedButton(onClick = { scope.launch { db.noteDao().setArchived(note.id, false, System.currentTimeMillis()) } }) { Text("خروج از بایگانی") }
                else OutlinedButton(onClick = { scope.launch { db.noteDao().clearChecklist(note.id); db.noteDao().deletePermanently(note.id) } }) { Icon(Icons.Outlined.Delete, null); Text("حذف دائمی") }
            }
        }
    }
}

@Composable
private fun ListsScreen(lists: List<TaskListEntity>, tasks: List<TaskEntity>, onAdd: () -> Unit, onEdit: (TaskListEntity) -> Unit, onDelete: (Long) -> Unit) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("لیست‌های کار", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); Button(onClick = onAdd) { Icon(Icons.Outlined.Add, null); Text("لیست جدید") } }
        if (lists.isEmpty()) EmptyState("لیستی وجود ندارد", "لیست‌ها برای گروه‌بندی کارها هستند و مستقل از پروژه‌اند.", onAdd)
        lists.forEach { list ->
            Card(Modifier.fillMaxWidth().clickable { onEdit(list) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(safeColor(list.colorHex, MaterialTheme.colorScheme.primary)))
                    Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(list.name, fontWeight = FontWeight.SemiBold); Text("${tasks.count { it.listId == list.id }} کار", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    IconButton(onClick = { onDelete(list.id) }) { Icon(Icons.Outlined.Delete, null) }
                }
            }
        }
    }
}

@Composable
private fun WeeklyReviewScreen(db: KaramDatabase, weekly: List<WeeklyFocusEntity>, goals: List<GoalEntity>, projects: List<ProjectEntity>, tasks: List<TaskEntity>) {
    val scope = rememberCoroutineScope()
    var commitment by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf("120") }
    var selectedGoalId by remember { mutableStateOf<Long?>(null) }
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var selectedTaskId by remember { mutableStateOf<Long?>(null) }
    val start = weekStart(System.currentTimeMillis())
    val thisWeek = weekly.filter { it.weekStart == start }
    val deadlines = tasks.filter { it.deadlineAt != null && it.deadlineAt in start..(start + 7 * 86_400_000L) && it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }
    ScreenColumn {
        Text("مرور هفتگی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SectionTitle("مهلت‌های این هفته", deadlines.size.toString())
        deadlines.take(8).forEach { Text("• ${it.title} — ${formatDate(it.deadlineAt!!)}") }
        SectionTitle("تعهدهای راهبردی", thisWeek.size.toString())
        thisWeek.forEach { focus ->
            Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = focus.status == "COMPLETED", onCheckedChange = { checked -> scope.launch { db.weeklyFocusDao().setStatus(focus.id, if (checked) "COMPLETED" else "ACTIVE", if (checked) System.currentTimeMillis() else null) } })
                Column(Modifier.weight(1f)) { Text(focus.commitmentText); Text("${focus.targetMinutes ?: 0} دقیقه", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } }
        }
        SectionTitle("تعهد جدید برای این هفته")
        OutlinedTextField(commitment, { commitment = it }, Modifier.fillMaxWidth(), label = { Text("این هفته روی چه چیزی پیشرفت می‌کنی؟") })
        OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) }, Modifier.fillMaxWidth(), label = { Text("زمان هدف (دقیقه)") }, singleLine = true)
        if (goals.isNotEmpty()) { Text("هدف مرتبط (اختیاری)"); SimpleDropdown(goals.firstOrNull { it.id == selectedGoalId }?.title ?: "بدون هدف", goals.map { it.id to it.title }) { selectedGoalId = it } }
        if (projects.isNotEmpty()) { Text("پروژه مرتبط (اختیاری)"); SimpleDropdown(projects.firstOrNull { it.id == selectedProjectId }?.title ?: "بدون پروژه", projects.map { it.id to it.title }) { selectedProjectId = it } }
        if (tasks.isNotEmpty()) { Text("اقدام بعدی (اختیاری)"); SimpleDropdown(tasks.firstOrNull { it.id == selectedTaskId }?.title ?: "بدون کار", tasks.filter { it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }.map { it.id to it.title }) { selectedTaskId = it } }
        Button(onClick = {
            if (commitment.isNotBlank()) scope.launch {
                db.weeklyFocusDao().upsert(WeeklyFocusEntity(weekStart = start, goalId = selectedGoalId, projectId = selectedProjectId, taskId = selectedTaskId, commitmentText = commitment.trim(), targetMinutes = minutes.toIntOrNull()))
                commitment = ""; selectedGoalId = null; selectedProjectId = null; selectedTaskId = null
            }
        }, enabled = commitment.isNotBlank()) { Text("ثبت تعهد هفتگی") }
        Text("تعهد هفتگی زمان واقعی صرف‌شده را اندازه‌گیری نمی‌کند؛ فقط هدفی است که خودت ثبت کرده‌ای.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InsightsScreen(tasks: List<TaskEntity>, weekly: List<WeeklyFocusEntity>, history: List<TaskHistoryEntity>) {
    val completed = tasks.count { it.status == "COMPLETED" }
    val closedCount = tasks.count { it.status in setOf("COMPLETED", "DISCARDED", "EXPIRED") }
    val completionRate = if (closedCount > 0) "${completed * 100 / closedCount}٪" else "داده کافی نیست"
    val onTime = tasks.count { it.status == "COMPLETED" && it.deadlineAt != null && it.completedAt != null && it.completedAt <= it.deadlineAt }
    val completedWithDeadline = tasks.count { it.status == "COMPLETED" && it.deadlineAt != null }
    val postponed = history.count { it.eventType == "POSTPONED" || (it.eventType == "STATUS_CHANGED" && it.newValue == "POSTPONED") }
    val discarded = tasks.count { it.status == "DISCARDED" }
    val currentWeek = weekly.filter { it.weekStart == weekStart(System.currentTimeMillis()) }
    ScreenColumn {
        Text("گزارش عملکرد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("آمار واقعی ثبت‌شده در دستگاه؛ بدون امتیاز موفقیت ساختگی.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricMini("انجام‌شده", completed.toString(), Modifier.weight(1f)); MetricMini("واگذارشده", tasks.count { it.status == "DELEGATED" }.toString(), Modifier.weight(1f)); MetricMini("فعال", tasks.count { it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") }.toString(), Modifier.weight(1f))
        }
        MetricCard("نرخ تکمیل کارهای بسته‌شده", completionRate, "سهم تکمیل‌شده‌ها از کارهای تکمیل‌شده، کنارگذاشته‌شده و منقضی‌شده")
        MetricCard("نرخ انجام به‌موقع", if (completedWithDeadline > 0) "${(onTime * 100 / completedWithDeadline)}٪" else "داده کافی نیست", "از کارهای تکمیل‌شده‌ای که مهلت داشتند")
        MetricCard("تعویق ثبت‌شده", postponed.toString(), "تعداد رویدادهای تعویق در تاریخچه")
        MetricCard("کارهای کنارگذاشته‌شده", discarded.toString(), "در بازه داده‌های موجود")
        MetricCard("نرخ تعویق", if (tasks.isNotEmpty()) "${history.filter { it.eventType == "POSTPONED" }.map { it.taskId }.distinct().count { id -> tasks.any { it.id == id } } * 100 / tasks.size}٪" else "داده کافی نیست", "سهم کارهایی که حداقل یک بار به تعویق افتاده‌اند")
        MetricCard("نرخ انقضا", if (closedCount > 0) "${tasks.count { it.status == "EXPIRED" } * 100 / closedCount}٪" else "داده کافی نیست", "سهم کارهای منقضی‌شده از کارهای بسته‌شده")
        MetricCard("تغییر Q2 به Q1", history.count { it.eventType == "QUADRANT_CHANGED" && it.oldValue == "Q2" && it.newValue == "Q1" }.toString(), "تعداد تغییرات ثبت‌شده")
        MetricCard("تعهد راهبردی این هفته", "${currentWeek.count { it.status == "COMPLETED" }} از ${currentWeek.size}", "تعهدهای ثبت‌شده در مرور هفتگی")
        MetricCard("تاریخچه رویدادها", history.size.toString(), "رویدادهای تغییر وضعیت و عملیات مهم")
    }
}

@Composable
private fun MetricCard(title: String, value: String, detail: String) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } }
}

@Composable
private fun HistoryScreen(tasks: List<TaskEntity>, history: List<TaskHistoryEntity>, onEdit: (TaskEntity?) -> Unit) {
    val taskMap = tasks.associateBy { it.id }
    val ordered = history.sortedByDescending { it.createdAt }
    ScreenColumn {
        SectionTitle("تاریخچه عملیات", ordered.size.toString())
        if (ordered.isEmpty()) EmptyState("تاریخچه خالی است", "ایجاد، تکمیل، تعویق و واگذاری کارها در این بخش ثبت می‌شود.")
        ordered.forEach { event ->
            val task = taskMap[event.taskId]
            Card(Modifier.fillMaxWidth().clickable(enabled = task != null) { task?.let(onEdit) }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.History, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(task?.title ?: "کار حذف‌شده یا خارج از فهرست", fontWeight = FontWeight.Medium)
                        Text(eventLabel(event.eventType, event.oldValue, event.newValue), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatDate(event.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun eventLabel(type: String, oldValue: String?, newValue: String?): String = when (type) {
    "CREATED" -> "ایجاد شد · ${newValue ?: ""}"
    "EDITED" -> "اطلاعات کار ویرایش شد"
    "COMPLETED" -> "انجام شد"
    "STATUS_CHANGED" -> "تغییر وضعیت: ${statusLabel(oldValue ?: "")} ← ${statusLabel(newValue ?: "")}"
    "DELEGATED" -> "واگذار شد به ${newValue ?: ""}"
    "POSTPONED" -> "به تعویق افتاد"
    "PIN_CHANGED" -> if (newValue == "true") "سنجاق شد" else "سنجاق برداشته شد"
    else -> type
}

@Composable
private fun SettingsScreen(prefs: KaramPreferences, onSave: (KaramPreferences) -> Unit, onReset: () -> Unit, onBackup: () -> Unit, onRequestNotifications: () -> Unit) {
    var draft by remember(prefs) { mutableStateOf(prefs) }
    val valid = listOf(draft.accent, draft.backgroundLight, draft.cardLight, draft.textLight, draft.backgroundDark, draft.cardDark, draft.textDark, draft.secondaryText, draft.q1, draft.q2, draft.q3, draft.q4, draft.noteYellow, draft.noteGreen, draft.noteBlue, draft.noteLilac, draft.notePink).all(::validHex)
    val contrastOk = valid && contrastRatio(draft.textLight, draft.backgroundLight) >= 4.5 && contrastRatio(draft.textLight, draft.cardLight) >= 4.5 && contrastRatio(draft.secondaryText, draft.backgroundLight) >= 4.5 && contrastRatio(draft.textDark, draft.backgroundDark) >= 4.5 && contrastRatio(draft.textDark, draft.cardDark) >= 4.5
    ScreenColumn {
        Text("ظاهر و شخصی‌سازی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("تنظیمات را تغییر بده و پیش‌نمایش را ببین؛ با اعمال، در همه بخش‌ها ذخیره می‌شود.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        KaramTheme(draft) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("پیش‌نمایش کارام", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleLarge)
                    Text("برنامه امروز · مهم و غیرفوری", color = MaterialTheme.colorScheme.onBackground)
                    Button(onClick = {}) { Text("نمونه دکمه") }
                }
            }
        }
        SettingsGroup("تم برنامه") {
        ChoiceChips(draft.themeMode, listOf("SYSTEM" to "مطابق گوشی", "LIGHT" to "روشن", "DARK" to "تاریک", "CUSTOM" to "سفارشی")) { draft = draft.copy(themeMode = it) }
        }
        SettingsGroup("فونت و اندازه نوشته‌ها") {
        ChoiceChips(draft.fontFamily, listOf("VAZIR" to "وزیرمتن", "VAZIR_BOLD" to "وزیرمتن ضخیم", "SANS" to "ساده", "SERIF" to "سریف", "MONO" to "تک‌فاصله", "CONDENSED" to "باریک", "MEDIUM" to "متوسط", "LIGHT" to "نازک")) { draft = draft.copy(fontFamily = it) }
        ScaleControl("اندازه کلی قلم", draft.fontScale) { draft = draft.copy(fontScale = it) }
        ScaleControl("اندازه عنوان‌ها", draft.titleScale) { draft = draft.copy(titleScale = it) }
        ScaleControl("اندازه متن یادداشت", draft.noteScale) { draft = draft.copy(noteScale = it) }
        }
        SettingsGroup("پالت‌های آماده") {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "آبی خاکستری" to listOf("#486B91", "#C94B4B", "#D89038", "#C3A03D", "#89929C"),
                "سبز" to listOf("#477A69", "#B84A4A", "#C58A37", "#B89C42", "#8A9690"),
                "بنفش" to listOf("#75618F", "#C44F5A", "#D08B43", "#BDA24D", "#8B8796"),
                "ذغالی" to listOf("#48515D", "#C94B4B", "#D89038", "#C3A03D", "#89929C")
            ).forEach { (name, colors) -> OutlinedButton(onClick = { draft = draft.copy(accent = colors[0], q1 = colors[1], q2 = colors[2], q3 = colors[3], q4 = colors[4]) }) { Text(name) } }
        }
        }
        SettingsGroup("رنگ‌های اصلی") {
        ColorField("رنگ اصلی", draft.accent) { draft = draft.copy(accent = it) }
        ColorField("پس‌زمینه روشن", draft.backgroundLight) { draft = draft.copy(backgroundLight = it) }
        ColorField("کارت روشن", draft.cardLight) { draft = draft.copy(cardLight = it) }
        ColorField("متن روشن", draft.textLight) { draft = draft.copy(textLight = it) }
        ColorField("متن فرعی", draft.secondaryText) { draft = draft.copy(secondaryText = it) }
        ColorField("پس‌زمینه تاریک", draft.backgroundDark) { draft = draft.copy(backgroundDark = it) }
        ColorField("کارت تاریک", draft.cardDark) { draft = draft.copy(cardDark = it) }
        ColorField("متن تاریک", draft.textDark) { draft = draft.copy(textDark = it) }
        }
        SettingsGroup("رنگ‌های ماتریس") {
        ColorField("Q1 · مهم و فوری", draft.q1) { draft = draft.copy(q1 = it) }
        ColorField("Q2 · مهم و غیرفوری", draft.q2) { draft = draft.copy(q2 = it) }
        ColorField("Q3 · غیرمهم و فوری", draft.q3) { draft = draft.copy(q3 = it) }
        ColorField("Q4 · غیرمهم و غیرفوری", draft.q4) { draft = draft.copy(q4 = it) }
        }
        SettingsGroup("رنگ‌های مستقل یادداشت") {
        ColorField("زرد", draft.noteYellow) { draft = draft.copy(noteYellow = it) }
        ColorField("سبز", draft.noteGreen) { draft = draft.copy(noteGreen = it) }
        ColorField("آبی", draft.noteBlue) { draft = draft.copy(noteBlue = it) }
        ColorField("یاسی", draft.noteLilac) { draft = draft.copy(noteLilac = it) }
        ColorField("صورتی", draft.notePink) { draft = draft.copy(notePink = it) }
        }
        SettingsGroup("تراکم و نمایش کار") {
        ChoiceChips(draft.density, listOf("COMPACT" to "فشرده", "NORMAL" to "معمولی", "COMFORTABLE" to "باز")) { draft = draft.copy(density = it) }
        Text("نمایش کار انجام‌شده")
        ChoiceChips(draft.completedStyle, listOf("FADED" to "کمرنگ", "STRIKE" to "خط‌خورده", "BOTH" to "هر دو", "HIDDEN" to "مخفی")) { draft = draft.copy(completedStyle = it) }
        }
        SettingsGroup("تقویم") {
        Text("نوع تقویم")
        ChoiceChips(draft.calendarType, listOf("PERSIAN" to "شمسی", "GREGORIAN" to "میلادی")) { draft = draft.copy(calendarType = it) }
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(draft.weekStartsSaturday, { draft = draft.copy(weekStartsSaturday = it) }); Text("شروع هفته تقویم از شنبه (در غیر این صورت دوشنبه)") }
        Text("نمای پیش‌فرض تقویم")
        ChoiceChips(draft.defaultTimeline, listOf("DAY" to "روز", "WEEK" to "هفته", "MONTH" to "ماه")) { draft = draft.copy(defaultTimeline = it) }
        }
        SettingsGroup("گروه‌های صفحه امروز") {
        listOf("عقب‌افتاده", "مهلت امروز", "مهم و فوری", "برنامه امروز", "نیازمند پیگیری", "سنجاق‌شده", "کارهای دیگر").forEach { group ->
            val hidden = draft.hiddenTodayGroups.split("|").filter { it.isNotBlank() }.toSet()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(group !in hidden, { shown -> draft = draft.copy(hiddenTodayGroups = (if (shown) hidden - group else hidden + group).joinToString("|")) }); Text(group)
            }
        }
        }
        SettingsGroup("تمرکز راهبردی") {
        Text("جایگاه راهبردی روزانه: ${draft.strategicSlots}")
        Slider(draft.strategicSlots.toFloat(), { draft = draft.copy(strategicSlots = it.toInt()) }, valueRange = 0f..3f, steps = 2)
        Text("هشدار رکود پروژه: ${draft.stagnationDays} روز (۰ یعنی غیرفعال)")
        Slider(draft.stagnationDays.toFloat(), { draft = draft.copy(stagnationDays = it.toInt()) }, valueRange = 0f..30f, steps = 5)
        }
        SettingsGroup("اعلان‌ها") {
        OutlinedButton(onClick = onRequestNotifications, modifier = Modifier.fillMaxWidth()) { Text("درخواست اجازه اعلان‌های یادآوری") }
        Text("اگر اجازه اعلان داده نشود، کار و زمان یادآوری همچنان ذخیره می‌شوند؛ نمایش اعلان تضمین نمی‌شود.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val settingsContext = LocalContext.current
        OutlinedButton(onClick = {
            val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, settingsContext.packageName)
            runCatching { settingsContext.startActivity(intent) }
        }, modifier = Modifier.fillMaxWidth()) { Text("صدا و تنظیمات اعلان در گوشی") }
        if (Build.VERSION.SDK_INT >= 31) {
            OutlinedButton(onClick = {
                runCatching { settingsContext.startActivity(android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, android.net.Uri.parse("package:${settingsContext.packageName}"))) }
            }, modifier = Modifier.fillMaxWidth()) { Text("مجوز یادآوری دقیق") }
        }
        }
        SettingsGroup("ویجت‌های صفحه اصلی گوشی") {
            WidgetSettings()
        }
        SettingsGroup("امنیت") {
            val activity = LocalContext.current.findActivity() as? MainActivity
            var locked by remember { mutableStateOf(activity?.let { appLockEnabled(it) } ?: false) }
            var lockMessage by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(locked, { enabled -> activity?.setAppLock(enabled) { ok -> if (ok) locked = enabled else lockMessage = "احراز هویت انجام نشد." } })
                Text("قفل برنامه با اثر انگشت یا قفل گوشی")
            }
            Text("با فعال شدن قفل، محتوای ویجت‌ها مخفی می‌شود. فایل پشتیبان رمزگذاری نشده است.", style = MaterialTheme.typography.bodySmall)
            if (lockMessage.isNotBlank()) Text(lockMessage)
        }
        SettingsGroup("پشتیبان‌گیری") {
        OutlinedButton(onClick = onBackup, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Backup, null); Spacer(Modifier.width(8.dp)); Text("خروجی و بازیابی اطلاعات") }
        }
        if (!valid) Text("یکی از رنگ‌های ذخیره‌شده نامعتبر است.", color = MaterialTheme.colorScheme.error)
        else if (!contrastOk) Text("کنتراست یکی از ترکیب‌های متن/زمینه یا متن دکمه کافی نیست. برای خوانایی، رنگ‌ها را اصلاح کن.", color = MaterialTheme.colorScheme.error)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onSave(draft) }, enabled = contrastOk, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.CheckCircle, null); Text("اعمال تنظیمات") }
            OutlinedButton(onClick = { draft = KaramPreferences() }) { Text("بازنشانی پیش‌نمایش") }
        }
        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("بازگرداندن تنظیمات ذخیره‌شده به پیش‌فرض") }
    }
}

@Composable
private fun ScaleControl(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row { Text(label); Spacer(Modifier.weight(1f)); Text("${(value * 100).toInt()}٪", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Slider(value, onChange, valueRange = .85f..1.6f)
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Text(if (open) "−" else "+")
        }
        if (open) Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun ColorField(label: String, value: String, onChange: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().clickable { open = true }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f)); Surface(Modifier.size(36.dp), shape = RoundedCornerShape(7.dp), color = safeColor(value, Color.White), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {}
    }
    if (open) AlertDialog(onDismissRequest = { open = false }, title = { Text(label) }, text = {
        Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KaramPalette.chunked(5).forEach { colors -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                colors.forEach { c -> Surface(Modifier.weight(1f).height(40.dp).clickable { onChange(c); open = false }, shape = RoundedCornerShape(6.dp), color = safeColor(c, Color.White), border = BorderStroke(if (c == value) 3.dp else 1.dp, MaterialTheme.colorScheme.outline)) {} }
            } }
        }
    }, confirmButton = { TextButton(onClick = { open = false }) { Text("بستن") } })
}

@Composable
private fun ChoiceChips(value: String, options: List<Pair<String, String>>, onChange: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { (key, label) -> FilterChip(selected = value == key, onClick = { onChange(key) }, label = { Text(label) }) }
    }
}

@Composable
private fun BackupScreen(db: KaramDatabase, prefsStore: KaramPreferencesStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var confirmImport by remember { mutableStateOf(false) }
    var exportAutomatic by remember { mutableStateOf(false) }
    val manager = remember { BackupManager(db, prefsStore) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { if(exportAutomatic) java.io.File(context.filesDir,"karam-auto-backup.json").readText() else manager.exportJson() }
                withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error("فایل قابل نوشتن نیست") }
            }.onSuccess { message = "فایل پشتیبان ذخیره شد." }.onFailure { message = "ذخیره پشتیبان ناموفق بود: ${it.message}" }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("فایل قابل خواندن نیست") }
                val oldReminderIds = db.reminderDao().getAll().map { it.id }.toSet()
                withContext(Dispatchers.IO) { manager.importJson(json) }
                val restored = db.reminderDao().getPending(System.currentTimeMillis())
                val restoredIds = restored.map { it.id }.toSet()
                (oldReminderIds - restoredIds).forEach { ReminderScheduler.cancel(context, it) }
                restored.forEach { reminder ->
                    val task = db.taskDao().getById(reminder.taskId)
                    if (task != null) ReminderScheduler.schedule(context, reminder.id, reminder.taskId, reminder.remindAt, task.title)
                }
            }.onSuccess { message = "بازیابی اطلاعات با موفقیت انجام شد." }.onFailure { message = "بازیابی کامل نشد. ${it.message}" }
        }
    }
    ScreenColumn {
        Text("پشتیبان‌گیری و بازیابی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("پشتیبان به‌صورت فایل JSON روی محلی که خودت انتخاب می‌کنی ذخیره می‌شود؛ هیچ داده‌ای به سرور ارسال نمی‌شود. فایل JSON در نسخه فعلی رمزگذاری نشده است؛ آن را در محل امن نگه دار.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { exportAutomatic=false; exportLauncher.launch("karam-backup-${System.currentTimeMillis()}.json") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Backup, null); Spacer(Modifier.width(8.dp)); Text("ساخت فایل پشتیبان") }
        OutlinedButton(onClick = { exportAutomatic=true; exportLauncher.launch("karam-auto-backup.json") }, modifier=Modifier.fillMaxWidth(), enabled=java.io.File(context.filesDir,"karam-auto-backup.json").exists()) { Text("خروجی آخرین پشتیبان خودکار") }
        OutlinedButton(onClick = { confirmImport = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Restore, null); Spacer(Modifier.width(8.dp)); Text("بازیابی از فایل پشتیبان") }
        if (confirmImport) AlertDialog(onDismissRequest = { confirmImport = false }, title = { Text("جایگزینی اطلاعات فعلی؟") }, text = { Text("ابتدا از اطلاعات فعلی پشتیبان بگیر. بازیابی، اطلاعات فعلی را جایگزین می‌کند.") }, confirmButton = { TextButton(onClick = { confirmImport = false; importLauncher.launch(arrayOf("application/json", "text/json", "*/*")) }) { Text("انتخاب فایل") } }, dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("انصراف") } })
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
        Text("هشدار: بازیابی، داده‌های فعلی را با داده‌های فایل جایگزین می‌کند. قبل از بازیابی، یک پشتیبان تازه از اطلاعات فعلی بگیر.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorDialog(db: KaramDatabase, initial: TaskEntity?, projects: List<ProjectEntity>, lists: List<TaskListEntity>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var note by remember(initial?.id) { mutableStateOf(initial?.note ?: "") }
    var tags by remember(initial?.id) { mutableStateOf(initial?.tagsCsv ?: "") }
    var recurrence by remember(initial?.id) { mutableStateOf(initial?.recurrence ?: "NONE") }
    var steps by remember(initial?.id) { mutableStateOf(initial?.subtasks ?: "") }
    var importance by remember(initial?.id) { mutableStateOf(initial?.importance ?: "UNSET") }
    var urgency by remember(initial?.id) { mutableStateOf(initial?.urgency ?: "UNSET") }
    var impact by remember(initial?.id) { mutableStateOf(initial?.impact ?: "NORMAL") }
    var horizon by remember(initial?.id) { mutableStateOf(initial?.horizon ?: "WEEK") }
    var planned by remember(initial?.id) { mutableStateOf(initial?.plannedAt) }
    var deadline by remember(initial?.id) { mutableStateOf(initial?.deadlineAt) }
    var expires by remember(initial?.id) { mutableStateOf(initial?.expiresAt) }
    var reminder by remember(initial?.id) { mutableStateOf<Long?>(null) }
    var duration by remember(initial?.id) { mutableStateOf(initial?.estimatedMinutes?.toString() ?: "") }
    var projectId by remember(initial?.id) { mutableStateOf(initial?.projectId) }
    var listId by remember(initial?.id) { mutableStateOf(initial?.listId) }
    var pinned by remember(initial?.id) { mutableStateOf(initial?.isPinned ?: false) }
    var advanced by rememberSaveable { mutableStateOf(initial != null) }
    var error by remember { mutableStateOf("") }
    LaunchedEffect(initial?.id) {
        if (initial != null) reminder = db.reminderDao().getForTask(initial.id).firstOrNull { it.status == "PENDING" && it.type == "CUSTOM" && it.remindAt > System.currentTimeMillis() }?.remindAt
    }
    val q = quadrant(importance, urgency)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "کار جدید" else "ویرایش کار") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it; error = "" }, Modifier.fillMaxWidth(), label = { Text("عنوان کار") }, singleLine = true, isError = error.isNotBlank())
                if (initial == null) parseQuickDate(title, System.currentTimeMillis())?.let { Text("تاریخ پیشنهادی ثبت سریع: ${formatDate(it)}", color = MaterialTheme.colorScheme.primary) }
                if (!advanced) Text("ثبت سریع عنوان و تاریخ تشخیص‌داده‌شده را ذخیره می‌کند؛ بدون تاریخ به صندوق ورودی می‌رود.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { advanced = !advanced }) { Text(if (advanced) "بستن جزئیات" else "تکمیل اطلاعات کار") }
                if (advanced) {
                    SectionTitle("اولویت")
                    Text("اهمیت")
                    ChoiceChips(importance, listOf("UNSET" to "نامشخص", "IMPORTANT" to "مهم", "NOT_IMPORTANT" to "غیرمهم")) { importance = it }
                    Text("فوریت")
                    ChoiceChips(urgency, listOf("UNSET" to "نامشخص", "URGENT" to "فوری", "NOT_URGENT" to "غیرفوری")) { urgency = it }
                    q?.let { Text("نتیجه: ${it.name} · ${quadrantLabel(it)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }
                    SectionTitle("زمان‌بندی")
                    DateTimeField("زمان انجام", planned) { planned = it }
                    DateTimeField("مهلت انجام", deadline) { deadline = it }
                    DateTimeField("پایان اعتبار", expires) { expires = it }
                    DateTimeField("یادآوری", reminder) { reminder = it }
                    Text("تکرار پس از انجام کار")
                    ChoiceChips(recurrence, listOf("NONE" to "بدون تکرار", "DAILY" to "روزانه", "WEEKLY" to "هفتگی", "MONTHLY" to "ماه شمسی", "YEARLY" to "سال شمسی")) { recurrence = it }
                    if (recurrence != "NONE") Text("پس از تکمیل، نوبت بعدی ساخته می‌شود؛ یادآوری معتبر نیز با همان فاصله زمانی منتقل می‌شود.", style = MaterialTheme.typography.bodySmall)
                    SectionTitle("تمرکز")
                    Text("اثرگذاری")
                    ChoiceChips(impact, listOf("NORMAL" to "معمولی", "HIGH" to "زیاد", "STRATEGIC" to "راهبردی")) { impact = it }
                    Text("افق زمانی")
                    ChoiceChips(horizon, listOf("TODAY" to "امروز", "WEEK" to "هفته", "MONTH" to "ماه", "QUARTER" to "فصل", "YEAR" to "سال", "LONG_TERM" to "بلندمدت")) { horizon = it }
                    Text("مدت تقریبی")
                    ChoiceChips(duration, listOf("15" to "۱۵ دقیقه", "30" to "۳۰ دقیقه", "45" to "۴۵ دقیقه", "60" to "۱ ساعت", "120" to "۲ ساعت")) { duration = it }
                    if (projects.isNotEmpty()) {
                        Text("پروژه")
                        SimpleDropdown(projects.firstOrNull { it.id == projectId }?.title ?: "بدون پروژه", projects.map { it.id to it.title }) { projectId = it }
                    }
                    if (lists.isNotEmpty()) {
                        Text("لیست")
                        SimpleDropdown(lists.firstOrNull { it.id == listId }?.name ?: "بدون لیست", lists.map { it.id to it.name }) { listId = it }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) { Switch(pinned, { pinned = it }); Spacer(Modifier.width(8.dp)); Text("سنجاق کردن کار") }
                    OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("توضیحات داخلی کار") }, minLines = 2)
                    OutlinedTextField(tags,{tags=it},Modifier.fillMaxWidth(),label={Text("برچسب‌ها (با ویرگول جدا کنید)")})
                    Text("زیرکارها؛ هر مرحله در یک خط")
                    OutlinedTextField(steps,{steps=it},Modifier.fillMaxWidth(),minLines=2)
                    steps.lines().filter { it.isNotBlank() }.forEachIndexed { index, line ->
                        Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(line.startsWith("[x] "), { checked ->
                            var n=-1; steps=steps.lines().joinToString("\n") { old -> if(old.isBlank()) old else { n++; if(n==index) (if(checked) "[x] " else "[ ] ")+old.removePrefix("[x] ").removePrefix("[ ] ") else old } }
                        }); Text(line.removePrefix("[x] ").removePrefix("[ ] ")) }
                    }
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (initial == null) TextButton(onClick = {
                    if (title.isBlank()) { error = "عنوان کار را وارد کن."; return@TextButton }
                    scope.launch {
                        val now = System.currentTimeMillis()
                        val date = parseQuickDate(title, now)
                        val status = if(date != null) "PLANNED" else "INBOX"
                        val id = db.taskDao().upsert(TaskEntity(title = title.trim(), status = status, plannedAt = date, createdAt = now, updatedAt = now))
                        db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "CREATED", newValue = status))
                        onDismiss()
                    }
                }) { Text("ثبت سریع") }
                Button(onClick = {
                    if (title.isBlank()) { error = "عنوان کار را وارد کن."; return@Button }
                    if (expires != null && deadline != null && expires!! < deadline!!) { error = "انقضا نباید قبل از مهلت باشد."; return@Button }
                    if (duration.isNotBlank() && (duration.toIntOrNull() ?: 0) <= 0) { error = "مدت تقریبی باید عدد مثبت باشد."; return@Button }
                    if (reminder != null && reminder!! <= System.currentTimeMillis()) { error = "زمان یادآوری باید در آینده باشد."; return@Button }
                    scope.launch {
                        val now = System.currentTimeMillis()
                        val entity = TaskEntity(
                            id = initial?.id ?: 0L, projectId = projectId, listId = listId,
                            title = title.trim(), note = note.ifBlank { null }, tagsCsv = tags, recurrence = recurrence, recurrenceAnchor = initial?.recurrenceAnchor?.takeIf { initial?.recurrence == recurrence && initial?.plannedAt == planned && initial?.deadlineAt == deadline }, previousOccurrenceId = initial?.previousOccurrenceId, subtasks = steps, importance = importance, urgency = urgency,
                            impact = impact, horizon = horizon, status = initial?.status?.takeUnless { it == "INBOX" } ?: "PLANNED",
                            plannedAt = planned ?: if(initial == null) parseQuickDate(title, now) else null, deadlineAt = deadline, expiresAt = expires,
                            estimatedMinutes = duration.toIntOrNull(), isPinned = pinned,
                            delegatedTo = initial?.delegatedTo, delegatedAt = initial?.delegatedAt, followUpAt = initial?.followUpAt,
                            createdAt = initial?.createdAt ?: now, updatedAt = now, completedAt = initial?.completedAt, deletedAt = initial?.deletedAt
                        )
                        val result = db.taskDao().upsert(entity)
                        val id = if (entity.id != 0L) entity.id else result
                        if (initial == null) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "CREATED", newValue = entity.status))
                        else if (initial.status != entity.status) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "STATUS_CHANGED", oldValue = initial.status, newValue = entity.status))
                        if (initial != null) {
                            if (initial.title != entity.title || initial.note != entity.note || initial.expiresAt != entity.expiresAt || initial.projectId != entity.projectId || initial.listId != entity.listId || initial.impact != entity.impact || initial.horizon != entity.horizon || initial.estimatedMinutes != entity.estimatedMinutes) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "EDITED"))
                            val before = quadrant(initial.importance, initial.urgency)
                            val after = quadrant(entity.importance, entity.urgency)
                            if (before != after) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "QUADRANT_CHANGED", oldValue = before?.name, newValue = after?.name))
                            if (initial.deadlineAt != entity.deadlineAt) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "DEADLINE_CHANGED", oldValue = initial.deadlineAt?.toString(), newValue = entity.deadlineAt?.toString()))
                            if (initial.plannedAt != entity.plannedAt) db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "PLANNED_TIME_CHANGED", oldValue = initial.plannedAt?.toString(), newValue = entity.plannedAt?.toString()))
                        }
                        val old = db.reminderDao().getForTask(id).filter { it.type == "CUSTOM" && it.status == "PENDING" }
                        old.forEach { ReminderScheduler.cancel(context, it.id); db.reminderDao().upsert(it.copy(status = "DISMISSED")) }
                        if (reminder != null && entity.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED")) {
                            val reminderId = db.reminderDao().upsert(ReminderEntity(taskId = id, remindAt = reminder!!, type = "CUSTOM"))
                            ReminderScheduler.schedule(context, reminderId, id, reminder!!, entity.title)
                        }
                        onDismiss()
                    }
                }) { Text("ذخیره") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun SimpleDropdown(current: String, options: List<Pair<Long, String>>, onSelect: (Long?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(current) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("بدون انتخاب") }, onClick = { onSelect(null); expanded = false })
            options.forEach { (id, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { onSelect(id); expanded = false }) }
        }
    }
}

@Composable
private fun DateTimeField(label: String, value: Long?, onChange: (Long?) -> Unit) {
    val context = LocalContext.current
    val type = LocalCalendarType.current
    var picking by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = { picking = true }) { Text(value?.let { calendarLabel(it, "yyyy/MM/dd · HH:mm", type) } ?: "انتخاب تاریخ و ساعت") }
        if (value != null) IconButton(onClick = { onChange(null) }) { Icon(Icons.Outlined.Close, contentDescription = "پاک کردن") }
    }
    if (picking) CalendarPicker(value ?: System.currentTimeMillis(), type, { picking = false }) { date ->
        picking = false
        val selected = Calendar.getInstance().apply { timeInMillis = date }
        TimePickerDialog(context, { _, hour, minute ->
            selected.set(Calendar.HOUR_OF_DAY, hour); selected.set(Calendar.MINUTE, minute)
            selected.set(Calendar.SECOND, 0); selected.set(Calendar.MILLISECOND, 0)
            onChange(selected.timeInMillis)
        }, selected.get(Calendar.HOUR_OF_DAY), selected.get(Calendar.MINUTE), true).show()
    }
}

@Composable
private fun DelegationDialog(task: TaskEntity, onDismiss: () -> Unit, onSave: (String, Long?, String) -> Unit) {
    var person by remember { mutableStateOf(task.delegatedTo ?: "") }
    var followUp by remember { mutableStateOf(task.followUpAt) }
    var note by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("واگذاری کار") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(person, { person = it }, Modifier.fillMaxWidth(), label = { Text("واگذار شده به") })
            DateTimeField("زمان پیگیری", followUp) { followUp = it }
            OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("یادداشت واگذاری") })
        }
    }, confirmButton = { Button(onClick = { if (person.isNotBlank()) onSave(person.trim(), followUp, note) }, enabled = person.isNotBlank()) { Text("ثبت واگذاری") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}

@Composable
private fun GoalEditorDialog(db: KaramDatabase, initial: GoalEntity?, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var horizon by remember(initial?.id) { mutableStateOf(initial?.horizon ?: "YEAR") }
    var status by remember(initial?.id) { mutableStateOf(initial?.status ?: "ACTIVE") }
    var target by remember(initial?.id) { mutableStateOf(initial?.targetDate) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "هدف جدید" else "ویرایش هدف") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان هدف") })
            OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("توضیحات") }, minLines = 2)
            Text("افق زمانی")
            ChoiceChips(horizon, listOf("MONTH" to "ماه", "QUARTER" to "فصل", "YEAR" to "سال", "LONG_TERM" to "بلندمدت")) { horizon = it }
            Text("وضعیت هدف")
            ChoiceChips(status, listOf("ACTIVE" to "فعال", "PAUSED" to "متوقف", "COMPLETED" to "تمام‌شده", "ARCHIVED" to "بایگانی")) { status = it }
            DateTimeField("تاریخ هدف", target) { target = it }
        }
    }, confirmButton = { Button(onClick = {
        if (title.isNotBlank()) scope.launch {
            val now = System.currentTimeMillis()
            db.goalDao().upsert(GoalEntity(id = initial?.id ?: 0, title = title.trim(), description = description, horizon = horizon, status = status, targetDate = target, createdAt = initial?.createdAt ?: now, updatedAt = now))
            onDismiss()
        }
    }, enabled = title.isNotBlank()) { Text("ذخیره هدف") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}

@Composable
private fun ProjectEditorDialog(db: KaramDatabase, goals: List<GoalEntity>, initial: ProjectEntity?, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var goalId by remember(initial?.id) { mutableStateOf(initial?.goalId) }
    var status by remember(initial?.id) { mutableStateOf(initial?.status ?: "ACTIVE") }
    var target by remember(initial?.id) { mutableStateOf(initial?.targetDate) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "پروژه جدید" else "ویرایش پروژه") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان پروژه") })
            OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("توضیحات") })
            if (goals.isNotEmpty()) { Text("هدف مرتبط (اختیاری)"); SimpleDropdown(goals.firstOrNull { it.id == goalId }?.title ?: "بدون هدف", goals.map { it.id to it.title }) { goalId = it } }
            DateTimeField("تاریخ هدف پروژه", target) { target = it }
            Text("وضعیت")
            ChoiceChips(status, listOf("ACTIVE" to "فعال", "PAUSED" to "متوقف", "COMPLETED" to "تمام‌شده", "ARCHIVED" to "بایگانی")) { status = it }
        }
    }, confirmButton = { Button(onClick = {
        if (title.isNotBlank()) scope.launch {
            val now = System.currentTimeMillis()
            db.projectDao().upsert(ProjectEntity(id = initial?.id ?: 0L, goalId = goalId, title = title.trim(), description = description, status = status, targetDate = target, createdAt = initial?.createdAt ?: now, updatedAt = now))
            onDismiss()
        }
    }, enabled = title.isNotBlank()) { Text("ذخیره پروژه") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}

@Composable
private fun ListEditorDialog(db: KaramDatabase, initial: TaskListEntity?, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var colorHex by remember(initial?.id) { mutableStateOf(initial?.colorHex ?: "#486B91") }
    val colors = listOf("#486B91", "#477A69", "#75618F", "#C94B4B", "#D89038", "#89929C")
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "لیست جدید" else "ویرایش لیست") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("نام لیست") })
            Text("رنگ لیست")
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                colors.forEach { c -> Box(Modifier.size(28.dp).clip(CircleShape).background(safeColor(c, MaterialTheme.colorScheme.primary)).clickable { colorHex = c }, contentAlignment = Alignment.Center) { if (colorHex == c) Text("✓", color = Color.White) } }
            }
        }
    }, confirmButton = { Button(onClick = { if (name.isNotBlank()) scope.launch {
        db.taskListDao().upsert(TaskListEntity(id = initial?.id ?: 0L, name = name.trim(), colorHex = colorHex, sortOrder = initial?.sortOrder ?: 0, createdAt = initial?.createdAt ?: System.currentTimeMillis()))
        onDismiss()
    } }, enabled = name.isNotBlank()) { Text("ذخیره") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}

@Composable
private fun NoteEditorDialog(db: KaramDatabase, initial: NoteEntity?, prefs: KaramPreferences, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var noteId by remember(initial?.id) { mutableLongStateOf(initial?.id ?: 0L) }
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var content by remember(initial?.id) { mutableStateOf(initial?.content ?: "") }
    var type by remember(initial?.id) { mutableStateOf(initial?.type ?: "TEXT") }
    var colorHex by remember(initial?.id) { mutableStateOf(initial?.colorHex ?: prefs.noteYellow) }
    var pinned by remember(initial?.id) { mutableStateOf(initial?.isPinned ?: false) }
    var tags by remember(initial?.id) { mutableStateOf(initial?.tagsCsv ?: "") }
    var saved by remember { mutableStateOf(false) }
    var checklistLoaded by remember(initial?.id) { mutableStateOf(initial?.type != "CHECKLIST") }
    var createdAt by remember(initial?.id) { mutableLongStateOf(initial?.createdAt ?: System.currentTimeMillis()) }
    LaunchedEffect(initial?.id) {
        if (initial?.type == "CHECKLIST") {
            content = db.noteDao().getChecklist(initial.id).joinToString("\n") { (if (it.isChecked) "[x] " else "[ ] ") + it.text }
        }
        checklistLoaded = true
    }
    suspend fun persist() {
        val plainLines = content.lines().map { it.trim().removePrefix("[x]").removePrefix("[ ]").trim() }.filter { it.isNotBlank() }
        val hasContent = title.isNotBlank() || if (type == "TEXT") content.isNotBlank() else plainLines.isNotEmpty()
        if (!hasContent) return
        val now = System.currentTimeMillis()
        val entity = NoteEntity(
            id = noteId, title = title.trim().ifBlank { null }, content = if (type == "TEXT") content else null,
            type = type, colorHex = colorHex, isPinned = pinned, isArchived = initial?.isArchived ?: false,
            manualOrder = initial?.manualOrder ?: 0L, tagsCsv = tags, linkedTaskId = initial?.linkedTaskId, linkedProjectId = initial?.linkedProjectId,
            createdAt = createdAt, updatedAt = now, deletedAt = initial?.deletedAt
        )
        db.withTransaction {
        val result = db.noteDao().upsert(entity)
        if (noteId == 0L) noteId = result
        db.noteDao().clearChecklist(noteId)
        if (type == "CHECKLIST") {
            val items = content.lines().mapIndexedNotNull { index, line ->
                val clean = line.trim()
                val checked = clean.startsWith("[x]", true)
                val text = clean.removePrefix("[x]").removePrefix("[ ]").trim()
                if (text.isBlank()) null else NoteChecklistItemEntity(noteId = noteId, text = text, isChecked = checked, sortOrder = index)
            }
            if (items.isNotEmpty()) db.noteDao().upsertChecklistAll(items)
        }
        }
        saved = true
    }
    LaunchedEffect(title, content, type, colorHex, pinned, tags) {
        val hasContent = title.isNotBlank() || content.isNotBlank()
        if (hasContent && (type != "CHECKLIST" || checklistLoaded)) {
            delay(650)
            runCatching { persist() }
        }
    }
    val noteColors = (listOf(prefs.noteYellow, prefs.noteGreen, prefs.noteBlue, prefs.noteLilac, prefs.notePink) + KaramPalette).distinct()
    AlertDialog(onDismissRequest = { scope.launch { runCatching { persist() }; onDismiss() } }, title = { Text(if (initial == null) "یادداشت جدید" else "ویرایش یادداشت") }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            ChoiceChips(type, listOf("TEXT" to "متنی", "CHECKLIST" to "چک‌لیست")) { type = it }
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان (اختیاری)") }, singleLine = true)
            OutlinedTextField(content, { content = it; saved = false }, Modifier.fillMaxWidth(), label = { Text(if (type == "TEXT") "متن یادداشت" else "هر مورد را در یک خط بنویس؛ برای مورد انجام‌شده [x] بگذار") }, minLines = 5)
            OutlinedTextField(tags, { tags = it }, Modifier.fillMaxWidth(), label = { Text("برچسب‌ها (با ویرگول جدا کن)") }, singleLine = true)
            Row(verticalAlignment = Alignment.CenterVertically) { Switch(pinned, { pinned = it }); Spacer(Modifier.width(8.dp)); Text("سنجاق کردن") }
            Text("رنگ یادداشت", fontWeight = FontWeight.SemiBold)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                noteColors.forEach { c ->
                    Box(Modifier.size(30.dp).clip(CircleShape).background(safeColor(c, Color.White)).clickable { colorHex = c }, contentAlignment = Alignment.Center) {
                        if (colorHex == c) Text("✓", color = Color(0xFF26313B), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(if (saved) "ذخیره شد" else "ذخیره خودکار پس از مکث کوتاه انجام می‌شود.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (initial != null) TextButton(onClick = {
                scope.launch {
                    persist()
                    val taskTitle = title.trim().ifBlank { content.lines().firstOrNull { it.isNotBlank() }?.removePrefix("[ ]")?.removePrefix("[x]")?.trim() ?: "کار جدید از یادداشت" }
                    val taskNote = if (type == "TEXT") content else content.lines().filter { it.isNotBlank() }.joinToString("\n")
                    val now = System.currentTimeMillis()
                    val taskId = db.taskDao().upsert(TaskEntity(title = taskTitle, note = taskNote.ifBlank { null }, status = "INBOX", createdAt = now, updatedAt = now))
                    db.historyDao().insert(TaskHistoryEntity(taskId = taskId, eventType = "CREATED", newValue = "INBOX"))
                    if (noteId > 0) db.noteDao().upsert((db.noteDao().getById(noteId) ?: NoteEntity()).copy(linkedTaskId = taskId, updatedAt = now))
                    onDismiss()
                }
            }) { Text("ساخت کار از یادداشت") }
            Button(onClick = { scope.launch { persist(); onDismiss() } }) { Text("ذخیره و بستن") }
        }
    }, dismissButton = { TextButton(onClick = { scope.launch { runCatching { persist() }; onDismiss() } }) { Text("بستن") } })
}

private val LocalCalendarType = staticCompositionLocalOf { "PERSIAN" }
@Composable private fun todayTitle(): String = "امروز · " + calendarLabel(System.currentTimeMillis(), "EEEE d MMMM", LocalCalendarType.current)
@Composable private fun formatDate(time: Long): String = calendarLabel(time, "yyyy/MM/dd · HH:mm", LocalCalendarType.current)
private fun goalStatusLabel(status: String): String = when (status) {
    "ACTIVE" -> "فعال"; "PAUSED" -> "متوقف"; "COMPLETED" -> "تمام‌شده"; "ARCHIVED" -> "بایگانی"; else -> status
}
private fun statusLabel(status: String): String = when (status) {
    "INBOX" -> "صندوق ورودی"; "PLANNED" -> "برنامه‌ریزی‌شده"; "IN_PROGRESS" -> "در حال انجام";
    "DELEGATED" -> "واگذارشده"; "COMPLETED" -> "انجام‌شده"; "POSTPONED" -> "به تعویق افتاده";
    "DISCARDED" -> "کنار گذاشته‌شده"; "EXPIRED" -> "منقضی‌شده"; else -> status
}
private fun weekStart(time: Long): Long {
    val c = Calendar.getInstance().apply { timeInMillis = time; firstDayOfWeek = Calendar.SATURDAY; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
    while (c.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY) c.add(Calendar.DAY_OF_MONTH, -1)
    return c.timeInMillis
}
private fun validHex(value: String): Boolean = Regex("^#[0-9A-Fa-f]{6}$").matches(value)
private fun safeColor(value: String, fallback: Color): Color = try { Color(android.graphics.Color.parseColor(value)) } catch (_: Exception) { fallback }
private fun luminance(hex: String): Double {
    val c = android.graphics.Color.parseColor(hex)
    fun channel(v: Int): Double { val x = v / 255.0; return if (x <= .04045) x / 12.92 else Math.pow((x + .055) / 1.055, 2.4) }
    return .2126 * channel(android.graphics.Color.red(c)) + .7152 * channel(android.graphics.Color.green(c)) + .0722 * channel(android.graphics.Color.blue(c))
}
private fun contrastRatio(foreground: String, background: String): Double = runCatching {
    val a = luminance(foreground); val b = luminance(background); (maxOf(a, b) + .05) / (minOf(a, b) + .05)
}.getOrDefault(0.0)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
