package com.os2027.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.L
import com.os2027.app.data.ProjectEntity
import com.os2027.app.data.TaskEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.PickerField
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

@Composable
fun TaskRow(task: TaskEntity, tag: String?, onToggle: () -> Unit, onClick: () -> Unit) {
    val today = D.today()
    val fmt = LocalDateFmt.current
    val overdue = !task.done && task.dueDay != null && task.dueDay < today
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckDot(task.done, onToggle)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (task.done) Os.c.inkSoft else Os.c.ink,
                textDecoration = if (task.done) TextDecoration.LineThrough else null
            )
            val meta = listOfNotNull(task.dueDay?.let { D.rel(it, fmt) }, tag).joinToString("  ·  ")
            if (meta.isNotEmpty()) {
                Text(meta, style = MaterialTheme.typography.bodySmall, color = if (overdue) Os.c.bad else Os.c.inkSoft)
            }
        }
        if (task.priority == 2 && !task.done) Pill("Haute", Os.c.bad)
    }
}

@Composable
fun TasksScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    var filter by rememberSaveable { mutableStateOf(0) }
    var edit by remember { mutableStateOf<TaskEntity?>(null) }
    var quick by remember { mutableStateOf("") }
    val today = D.today()

    val projectName = projects.associate { it.id to it.name }
    val goalName = goals.associate { it.id to it.title }
    fun tagOf(t: TaskEntity): String? =
        (t.projectId?.let { projectName[it] }) ?: (t.goalId?.let { goalName[it] })

    val openCount = tasks.count { !it.done }
    val doneToday = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == today }
    val visible = tasks.filter {
        when (filter) {
            0 -> !it.done
            1 -> it.done
            else -> true
        }
    }
    val sections: List<Pair<String, List<TaskEntity>>> = if (filter == 0) {
        listOf(
            "En retard" to visible.filter { it.dueDay != null && it.dueDay < today },
            "Aujourd'hui" to visible.filter { it.dueDay == today },
            "À venir" to visible.filter { it.dueDay != null && it.dueDay > today },
            "Sans échéance" to visible.filter { it.dueDay == null }
        ).filter { it.second.isNotEmpty() }
    } else if (filter == 1) {
        listOf("Terminées" to visible.sortedByDescending { it.doneAt ?: 0L })
    } else {
        listOf("Toutes les tâches" to visible)
    }

    fun addQuick() {
        if (quick.isNotBlank()) {
            vm.addQuickTask(quick)
            quick = ""
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Tâches", "$openCount à faire · $doneToday terminée${if (doneToday > 1) "s" else ""} aujourd'hui")
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quick,
                    onValueChange = { quick = it },
                    placeholder = { Text("Ajouter une tâche rapidement") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addQuick() }),
                    trailingIcon = {
                        IconButton(onClick = { addQuick() }) { Icon(Icons.Rounded.Add, "Ajouter", tint = Os.c.accent) }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Os.c.accent,
                        unfocusedBorderColor = Os.c.outline,
                        cursorColor = Os.c.accent,
                        focusedTextColor = Os.c.ink,
                        unfocusedTextColor = Os.c.ink
                    )
                )
                ChipRow {
                    Chip("À faire", filter == 0, { filter = 0 })
                    Chip("Terminées", filter == 1, { filter = 1 })
                    Chip("Toutes", filter == 2, { filter = 2 })
                }
            }
            if (visible.isEmpty()) {
                EmptyState(
                    title = if (filter == 1) "Rien de terminé pour l'instant" else "Tout est à jour",
                    hint = if (filter == 1) "Cochez une tâche pour la retrouver ici." else "Ajoutez une tâche ci-dessus, ou touchez + pour la détailler.",
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEach { (title, list) ->
                        item(key = "h_$title") { SectionLabel(title) }
                        items(list, key = { it.id }) { t ->
                            TaskRow(t, tagOf(t), { vm.toggleTask(t) }, { edit = t })
                        }
                    }
                }
            }
        }
        AddFab({ edit = TaskEntity(title = "") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { t ->
        TaskEditor(
            task = t, goals = goals, projects = projects,
            onSave = { vm.save(it); edit = null },
            onDelete = if (t.id != 0L) ({ vm.deleteTask(t.id); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

@Composable
private fun TaskEditor(
    task: TaskEntity,
    goals: List<GoalEntity>,
    projects: List<ProjectEntity>,
    onSave: (TaskEntity) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var notes by remember { mutableStateOf(task.notes) }
    var priority by remember { mutableStateOf(task.priority) }
    var due by remember { mutableStateOf(task.dueDay) }
    var goalId by remember { mutableStateOf(task.goalId) }
    var projectId by remember { mutableStateOf(task.projectId) }
    EditorSheet(
        title = if (task.id == 0L) "Nouvelle tâche" else "Modifier la tâche",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank(),
        onSave = {
            onSave(task.copy(title = title.trim(), notes = notes.trim(), priority = priority, dueDay = due, goalId = goalId, projectId = projectId))
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, "Titre")
        Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
        ChipRow { L.PRIORITIES.forEachIndexed { i, p -> Chip("Priorité " + p.lowercase(), priority == i, { priority = i }) } }
        DateField("Échéance", due, { due = it })
        PickerField("Objectif lié", goals.map { it.id to it.title }, goalId) { goalId = it }
        PickerField("Projet lié", projects.map { it.id to it.name }, projectId) { projectId = it }
    }
}
