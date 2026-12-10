package com.hutoto147.karam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hutoto147.karam.KaramViewModel
import com.hutoto147.karam.data.AppSettings
import com.hutoto147.karam.data.GoalEntity
import com.hutoto147.karam.data.NoteEntity
import com.hutoto147.karam.data.ProjectEntity
import com.hutoto147.karam.data.TaskEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class Page(val title: String) {
    TODAY("امروز"), TASKS("تسک‌ها"), NOTES("یادداشت‌ها"), MATRIX("ماتریس"), MORE("بیشتر"),
    SETTINGS("تنظیمات"), GOALS("اهداف"), PROJECTS("پروژه‌ها"), INSIGHTS("گزارش عملکرد"),
    ARCHIVE("یادداشت‌های بایگانی‌شده")
}

private fun quadrant(task: TaskEntity): String = when {
    task.importance == "UNSET" || task.urgency == "UNSET" -> "دسته‌بندی نشده"
    task.importance == "IMPORTANT" && task.urgency == "URGENT" -> "Q1 · مهم و فوری"
    task.importance == "IMPORTANT" && task.urgency == "NOT_URGENT" -> "Q2 · مهم و غیرفوری"
    task.importance == "NOT_IMPORTANT" && task.urgency == "URGENT" -> "Q3 · غیرمهم و فوری"
    else -> "Q4 · غیرمهم و غیرفوری"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaramApp(vm: KaramViewModel, settings: AppSettings) {
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    var page by remember { mutableStateOf(Page.TODAY) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(page.title, fontWeight = FontWeight.Bold)
                        if (page in listOf(Page.TODAY, Page.TASKS, Page.NOTES, Page.MATRIX, Page.MORE)) {
                            Text("Karam · کارم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    when (page) {
                        Page.TODAY, Page.TASKS, Page.MATRIX -> IconButton(onClick = { editingTask = null; showTaskDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "افزودن تسک")
                        }
                        Page.NOTES -> IconButton(onClick = { editingNote = null; showNoteDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "یادداشت جدید")
                        }
                        else -> Unit
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            NavigationBar {
                val navPages = listOf(Page.TODAY, Page.TASKS, Page.NOTES, Page.MATRIX, Page.MORE)
                val icons = listOf(Icons.Default.Today, Icons.Default.Checklist, Icons.Default.Note, Icons.Default.GridView, Icons.Default.MoreHoriz)
                navPages.forEachIndexed { index, target ->
                    NavigationBarItem(
                        selected = page == target,
                        onClick = { page = target },
                        icon = { Icon(icons[index], contentDescription = target.title) },
                        label = { Text(target.title, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            when (page) {
                Page.TODAY, Page.TASKS, Page.MATRIX -> FloatingActionButton(onClick = { editingTask = null; showTaskDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "افزودن تسک")
                }
                Page.NOTES -> FloatingActionButton(onClick = { editingNote = null; showNoteDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "افزودن یادداشت")
                }
                else -> Unit
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (page) {
                Page.TODAY -> TodayPage(tasks, onAdd = { editingTask = null; showTaskDialog = true }, onToggle = vm::toggleTask, onEdit = { editingTask = it; showTaskDialog = true }, onDelete = vm::deleteTask)
                Page.TASKS -> TasksPage(tasks, onToggle = vm::toggleTask, onEdit = { editingTask = it; showTaskDialog = true }, onDelete = vm::deleteTask)
                Page.NOTES -> NotesPage(notes, onEdit = { editingNote = it; showNoteDialog = true }, onPin = vm::toggleNotePin, onArchive = vm::toggleNoteArchive, onDelete = vm::deleteNote)
                Page.MATRIX -> MatrixPage(tasks, settings, onToggle = vm::toggleTask)
                Page.MORE -> MorePage(
                    onSettings = { page = Page.SETTINGS },
                    onGoals = { page = Page.GOALS },
                    onProjects = { page = Page.PROJECTS },
                    onInsights = { page = Page.INSIGHTS },
                    onArchive = { page = Page.ARCHIVE }
                )
                Page.SETTINGS -> SettingsPage(settings, vm::saveSettings)
                Page.GOALS -> GoalsPage(goals, vm::saveGoal, vm::toggleGoal, vm::deleteGoal)
                Page.PROJECTS -> ProjectsPage(projects, vm::saveProject, vm::deleteProject)
                Page.INSIGHTS -> InsightsPage(tasks, goals, projects)
                Page.ARCHIVE -> ArchivePage(vm)
            }
        }
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            existing = editingTask,
            onDismiss = { showTaskDialog = false; editingTask = null },
            onSave = { vm.saveTask(it); showTaskDialog = false; editingTask = null }
        )
    }
    if (showNoteDialog) {
        NoteEditorDialog(
            existing = editingNote,
            onDismiss = { showNoteDialog = false; editingNote = null },
            onSave = { vm.saveNote(it); showNoteDialog = false; editingNote = null }
        )
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TodayPage(
    tasks: List<TaskEntity>,
    onAdd: () -> Unit,
    onToggle: (TaskEntity, Boolean) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    val active = tasks.filter { it.status !in listOf("COMPLETED", "DISCARDED", "EXPIRED") }
    val pinned = active.filter { it.isPinned }
    val important = active.filter { it.importance == "IMPORTANT" }
    val visible = (pinned + important + active).distinctBy { it.id }.take(30)
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        PageHeading("تمرکز امروز", "کارهای مهم را از میان شلوغی روز پیدا کن.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("فعال", active.size.toString(), Modifier.weight(1f))
            StatCard("مهم", important.size.toString(), Modifier.weight(1f))
            StatCard("انجام‌شده", tasks.count { it.status == "COMPLETED" }.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("کارهای پیشنهادی", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onAdd) { Text("ثبت سریع +") }
        }
        if (visible.isEmpty()) EmptyState("فعلاً کاری ثبت نشده", "با دکمه + اولین تسکت را اضافه کن.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visible, key = { it.id }) { task ->
                TaskCard(task, onToggle, onEdit, onDelete)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TasksPage(
    tasks: List<TaskEntity>,
    onToggle: (TaskEntity, Boolean) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    var showCompleted by remember { mutableStateOf(false) }
    val visible = tasks.filter { (it.status == "COMPLETED") == showCompleted }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        PageHeading("همه تسک‌ها", "ثبت سریع، اولویت‌بندی و پیگیری کارها.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !showCompleted, onClick = { showCompleted = false }, label = { Text("فعال") })
            FilterChip(selected = showCompleted, onClick = { showCompleted = true }, label = { Text("انجام‌شده") })
        }
        Spacer(Modifier.height(8.dp))
        if (visible.isEmpty()) EmptyState("چیزی اینجا نیست", "برای شروع یک تسک جدید بساز.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visible, key = { it.id }) { TaskCard(it, onToggle, onEdit, onDelete) }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onToggle: (TaskEntity, Boolean) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    val done = task.status == "COMPLETED"
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = done, onCheckedChange = { onToggle(task, it) })
            Column(Modifier.weight(1f).clickable { onEdit(task) }) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (task.details.isNotBlank()) Text(task.details, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(quadrant(task), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (task.isPinned) Icon(Icons.Default.PushPin, contentDescription = "سنجاق‌شده", tint = MaterialTheme.colorScheme.primary)
            IconButton(onClick = { onDelete(task) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف تسک") }
        }
    }
}

@Composable
private fun MatrixPage(tasks: List<TaskEntity>, settings: AppSettings, onToggle: (TaskEntity, Boolean) -> Unit) {
    val active = tasks.filter { it.status !in listOf("COMPLETED", "DISCARDED", "EXPIRED") }
    val groups = listOf(
        listOf("Q1", "مهم و فوری", settings.q1Hex, active.filter { it.importance == "IMPORTANT" && it.urgency == "URGENT" }),
        listOf("Q2", "مهم و غیرفوری", settings.q2Hex, active.filter { it.importance == "IMPORTANT" && it.urgency == "NOT_URGENT" }),
        listOf("Q3", "غیرمهم و فوری", settings.q3Hex, active.filter { it.importance == "NOT_IMPORTANT" && it.urgency == "URGENT" }),
        listOf("Q4", "غیرمهم و غیرفوری", settings.q4Hex, active.filter { it.importance == "NOT_IMPORTANT" && it.urgency == "NOT_URGENT" })
    )
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("ماتریس آیزنهاور", "چهار خانه بر اساس اهمیت و فوریت محاسبه می‌شوند.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(groups) { group ->
                val quadrantColor = try {
                    if ((group[2] as String).isBlank()) {
                        when (group[0]) {
                            "Q1" -> Color(0xFFD9485F)
                            "Q2" -> Color(0xFFD97732)
                            "Q3" -> Color(0xFFB68A18)
                            else -> Color(0xFF778195)
                        }
                    } else Color(android.graphics.Color.parseColor(group[2] as String))
                } catch (_: Exception) { MaterialTheme.colorScheme.primary }
                @Suppress("UNCHECKED_CAST")
                val groupTasks = group[3] as List<TaskEntity>
                Card(colors = CardDefaults.cardColors(containerColor = quadrantColor.copy(alpha = 0.13f))) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("${group[0]} · ${group[1]}", fontWeight = FontWeight.Bold, color = quadrantColor)
                        Text("${groupTasks.size} تسک", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (groupTasks.isEmpty()) Text("هنوز تسکی در این بخش نیست.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                        groupTasks.take(5).forEach { task ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = false, onCheckedChange = { onToggle(task, true) })
                                Text(task.title, modifier = Modifier.weight(1f), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesPage(
    notes: List<NoteEntity>,
    onEdit: (NoteEntity) -> Unit,
    onPin: (NoteEntity) -> Unit,
    onArchive: (NoteEntity) -> Unit,
    onDelete: (NoteEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = notes.filter { it.title.contains(query, true) || it.content.contains(query, true) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("یادداشت‌ها", "فضای مستقل یادداشت‌ها؛ جدا از تسک‌ها.")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("جست‌وجوی یادداشت") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) EmptyState("یادداشتی وجود ندارد", "برای ثبت ایده‌ها و نوشته‌ها روی + بزن.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { note ->
                val noteColor = try { Color(android.graphics.Color.parseColor(note.colorHex)) } catch (_: Exception) { MaterialTheme.colorScheme.surface }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEdit(note) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = noteColor.copy(alpha = if (MaterialTheme.colorScheme.background == Color(0xFF10131B)) 0.18f else 0.55f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(note.title.ifBlank { "بدون عنوان" }, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (note.isPinned) Icon(Icons.Default.PushPin, contentDescription = "سنجاق‌شده", tint = MaterialTheme.colorScheme.primary)
                        }
                        if (note.content.isNotBlank()) Text(note.content, maxLines = 4, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(onClick = { onPin(note) }) { Icon(Icons.Default.PushPin, contentDescription = "سنجاق") }
                            IconButton(onClick = { onArchive(note) }) { Icon(Icons.Default.Archive, contentDescription = "بایگانی") }
                            IconButton(onClick = { onDelete(note) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchivePage(vm: KaramViewModel) {
    val notes by vm.archivedNotes.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("یادداشت‌های بایگانی‌شده", "یادداشت‌های بایگانی‌شده از فهرست اصلی جدا هستند.")
        if (notes.isEmpty()) EmptyState("بایگانی خالی است", "یادداشت‌های بایگانی‌شده اینجا نمایش داده می‌شوند.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(note.title, fontWeight = FontWeight.Bold)
                            Text(note.content, maxLines = 2, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { vm.toggleNoteArchive(note) }) { Text("بازگردانی") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MorePage(
    onSettings: () -> Unit,
    onGoals: () -> Unit,
    onProjects: () -> Unit,
    onInsights: () -> Unit,
    onArchive: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("بخش‌های بیشتر", "تنظیمات و مدیریت برنامه.")
        MoreRow("اهداف", "تعریف هدف‌های مهم و بلندمدت", Icons.Default.Flag, onGoals)
        MoreRow("پروژه‌ها", "گروه‌بندی کارهای مرتبط", Icons.Default.Folder, onProjects)
        MoreRow("گزارش عملکرد", "نمای کلی از وضعیت تسک‌ها", Icons.Default.Insights, onInsights)
        MoreRow("بایگانی یادداشت‌ها", "یادداشت‌های کنارگذاشته‌شده", Icons.Default.Archive, onArchive)
        MoreRow("تنظیمات ظاهر و برنامه", "تم، رنگ، قلم و تراکم نمایش", Icons.Default.Settings, onSettings)
    }
}

@Composable
private fun MoreRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null)
        }
    }
}

@Composable
private fun GoalsPage(
    goals: List<GoalEntity>,
    onSave: (GoalEntity) -> Unit,
    onToggle: (GoalEntity) -> Unit,
    onDelete: (GoalEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PageHeading("اهداف", "هدف‌ها اختیاری‌اند و می‌توانند مستقل از پروژه باشند.")
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, contentDescription = "هدف جدید") }
        }
        if (goals.isEmpty()) EmptyState("هنوز هدفی نساخته‌ای", "هدف‌های بلندمدتت را اینجا نگه دار.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(goals, key = { it.id }) { goal ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(goal.isCompleted, onCheckedChange = { onToggle(goal) })
                        Column(Modifier.weight(1f)) {
                            Text(goal.title, fontWeight = FontWeight.Bold)
                            if (goal.description.isNotBlank()) Text(goal.description, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDelete(goal) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف هدف") }
                    }
                }
            }
        }
    }
    if (showDialog) SimpleTextDialog("هدف جدید", "عنوان هدف", onDismiss = { showDialog = false }) { title ->
        onSave(GoalEntity(title = title)); showDialog = false
    }
}

@Composable
private fun ProjectsPage(
    projects: List<ProjectEntity>,
    onSave: (ProjectEntity) -> Unit,
    onDelete: (ProjectEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PageHeading("پروژه‌ها", "پروژه‌ها می‌توانند مستقل از هدف باشند.")
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, contentDescription = "پروژه جدید") }
        }
        if (projects.isEmpty()) EmptyState("پروژه‌ای ثبت نشده", "برای دسته‌بندی کارهای مرتبط یک پروژه بساز.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(projects, key = { it.id }) { project ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(project.title, fontWeight = FontWeight.Bold)
                            if (project.description.isNotBlank()) Text(project.description, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDelete(project) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف پروژه") }
                    }
                }
            }
        }
    }
    if (showDialog) SimpleTextDialog("پروژه جدید", "عنوان پروژه", onDismiss = { showDialog = false }) { title ->
        onSave(ProjectEntity(title = title)); showDialog = false
    }
}

@Composable
private fun InsightsPage(tasks: List<TaskEntity>, goals: List<GoalEntity>, projects: List<ProjectEntity>) {
    val completed = tasks.count { it.status == "COMPLETED" }
    val active = tasks.count { it.status !in listOf("COMPLETED", "DISCARDED", "EXPIRED") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeading("گزارش عملکرد", "آمار بر اساس داده‌های ذخیره‌شده روی همین دستگاه.")
        StatCard("تسک‌های فعال", active.toString(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        StatCard("تسک‌های انجام‌شده", completed.toString(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        StatCard("اهداف", goals.size.toString(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        StatCard("پروژه‌ها", projects.size.toString(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Text("درصدهای عملکرد زمانی پس از تکمیل داده‌های زمان‌بندی و تاریخچه در نسخه‌های بعدی اضافه می‌شوند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsPage(settings: AppSettings, onSave: (AppSettings) -> Unit) {
    var draft by remember(settings) { mutableStateOf(settings) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        PageHeading("شخصی‌سازی کارم", "تغییرات را ذخیره کن؛ انتخاب‌ها روی دستگاه باقی می‌مانند.")
        Text("حالت زمینه", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("system" to "سیستم", "light" to "روشن", "dark" to "تاریک").forEach { (value, label) ->
                FilterChip(selected = draft.themeMode == value, onClick = { draft = draft.copy(themeMode = value) }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("پالت رنگی", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("indigo" to "ایندیگو", "ocean" to "اقیانوس", "forest" to "جنگل", "warm" to "گرم").forEach { (value, label) ->
                FilterChip(selected = draft.palette == value, onClick = { draft = draft.copy(palette = value) }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("اندازه قلم · ${(draft.fontScale * 100).toInt()}٪", fontWeight = FontWeight.Bold)
        Slider(value = draft.fontScale, onValueChange = { draft = draft.copy(fontScale = it) }, valueRange = 0.85f..1.35f)
        Text("تراکم نمایش", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("compact" to "فشرده", "normal" to "معمولی", "comfortable" to "باز").forEach { (value, label) ->
                FilterChip(selected = draft.density == value, onClick = { draft = draft.copy(density = value) }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("رنگ‌های سفارشی (HEX)", fontWeight = FontWeight.Bold)
        Text("برای استفاده از رنگ پیش‌فرض، فیلد را خالی بگذار. نمونه: #5967D8", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HexField("رنگ اصلی", draft.accentHex) { draft = draft.copy(accentHex = it) }
        HexField("پس‌زمینه", draft.backgroundHex) { draft = draft.copy(backgroundHex = it) }
        HexField("سطح کارت‌ها", draft.surfaceHex) { draft = draft.copy(surfaceHex = it) }
        HexField("رنگ متن", draft.textHex) { draft = draft.copy(textHex = it) }
        HexField("ماتریس Q1", draft.q1Hex) { draft = draft.copy(q1Hex = it) }
        HexField("ماتریس Q2", draft.q2Hex) { draft = draft.copy(q2Hex = it) }
        HexField("ماتریس Q3", draft.q3Hex) { draft = draft.copy(q3Hex = it) }
        HexField("ماتریس Q4", draft.q4Hex) { draft = draft.copy(q4Hex = it) }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onSave(draft) }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره تنظیمات") }
        OutlinedButton(onClick = { draft = AppSettings() }, modifier = Modifier.fillMaxWidth()) { Text("بازنشانی پیش‌فرض‌ها") }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun HexField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(9)) },
        modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
        label = { Text(label) },
        singleLine = true,
        placeholder = { Text("#RRGGBB") }
    )
}

@Composable
private fun TaskEditorDialog(existing: TaskEntity?, onDismiss: () -> Unit, onSave: (TaskEntity) -> Unit) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var details by remember(existing?.id) { mutableStateOf(existing?.details ?: "") }
    var importance by remember(existing?.id) { mutableStateOf(existing?.importance ?: "UNSET") }
    var urgency by remember(existing?.id) { mutableStateOf(existing?.urgency ?: "UNSET") }
    var impact by remember(existing?.id) { mutableStateOf(existing?.impact ?: "NORMAL") }
    var horizon by remember(existing?.id) { mutableStateOf(existing?.horizon ?: "WEEK") }
    var pinned by remember(existing?.id) { mutableStateOf(existing?.isPinned ?: false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "تسک جدید" else "ویرایش تسک") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("عنوان تسک *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(details, { details = it }, label = { Text("توضیحات") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(12.dp))
                Text("اهمیت", fontWeight = FontWeight.Bold)
                ChoiceRow(listOf("UNSET" to "تعیین‌نشده", "IMPORTANT" to "مهم", "NOT_IMPORTANT" to "غیرمهم"), importance) { importance = it }
                Text("فوریت", fontWeight = FontWeight.Bold)
                ChoiceRow(listOf("UNSET" to "تعیین‌نشده", "URGENT" to "فوری", "NOT_URGENT" to "غیرفوری"), urgency) { urgency = it }
                Text("اثرگذاری", fontWeight = FontWeight.Bold)
                ChoiceRow(listOf("NORMAL" to "عادی", "HIGH" to "زیاد", "STRATEGIC" to "راهبردی"), impact) { impact = it }
                Text("افق زمانی", fontWeight = FontWeight.Bold)
                ChoiceRow(listOf("TODAY" to "امروز", "WEEK" to "هفته", "MONTH" to "ماه", "YEAR" to "سال"), horizon) { horizon = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(pinned, { pinned = it })
                    Text("سنجاق‌کردن تسک")
                }
                Text("پس از ذخیره، تسک در Inbox ثبت می‌شود و می‌توانی بعداً جزئیاتش را کامل کنی.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) onSave(
                    TaskEntity(
                        id = existing?.id ?: 0L,
                        title = title.trim(),
                        details = details.trim(),
                        importance = importance,
                        urgency = urgency,
                        impact = impact,
                        horizon = horizon,
                        status = existing?.status ?: "INBOX",
                        isPinned = pinned,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        completedAt = existing?.completedAt
                    )
                )
            }, enabled = title.isNotBlank()) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun ChoiceRow(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Column {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { (value, label) ->
                    FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
                }
            }
        }
    }
}

@Composable
private fun NoteEditorDialog(existing: NoteEntity?, onDismiss: () -> Unit, onSave: (NoteEntity) -> Unit) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var content by remember(existing?.id) { mutableStateOf(existing?.content ?: "") }
    var pinned by remember(existing?.id) { mutableStateOf(existing?.isPinned ?: false) }
    var color by remember(existing?.id) { mutableStateOf(existing?.colorHex ?: "#FFF2CC") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "یادداشت جدید" else "ویرایش یادداشت") },
        text = {
            Column(Modifier.heightIn(max = 450.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("عنوان یادداشت") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(content, { content = it }, label = { Text("متن یادداشت") }, modifier = Modifier.fillMaxWidth(), minLines = 5)
                Spacer(Modifier.height(8.dp))
                Text("رنگ یادداشت", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("#FFF2CC", "#DCEBFF", "#DDF4E4", "#F8DDE5", "#E8E0FF").forEach { hex ->
                        val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { Color.Gray }
                        Box(
                            Modifier.size(32.dp).background(c, RoundedCornerShape(50)).clickable { color = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (color == hex) Icon(Icons.Default.Check, contentDescription = "انتخاب شده", tint = Color.DarkGray)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(pinned, { pinned = it })
                    Text("سنجاق‌کردن یادداشت")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank() || content.isNotBlank()) onSave(NoteEntity(
                    id = existing?.id ?: 0L,
                    title = title.trim(),
                    content = content.trim(),
                    colorHex = color,
                    isPinned = pinned,
                    isArchived = existing?.isArchived ?: false,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ))
            }, enabled = title.isNotBlank() || content.isNotBlank()) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun SimpleTextDialog(title: String, fieldLabel: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value, { value = it }, label = { Text(fieldLabel) }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (value.isNotBlank()) onSave(value.trim()) }, enabled = value.isNotBlank()) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Inbox, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}
