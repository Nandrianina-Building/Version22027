package com.os2027.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.LocalDate

@Composable
fun GoalsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val goals by vm.goals.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var horizon by remember { mutableStateOf(-1) }
    var edit by remember { mutableStateOf<GoalEntity?>(null) }
    val fmt = LocalDateFmt.current
    val shown = goals.filter { horizon < 0 || it.horizon == horizon }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Objectifs", "${goals.count { it.status == 0 }} en cours · ${goals.count { it.status == 1 }} atteints", onBack)
            ChipRow(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Chip("Tous", horizon < 0, { horizon = -1 })
                L.HORIZONS.forEachIndexed { i, h -> Chip(h, horizon == i, { horizon = i }) }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    "Aucun objectif ici",
                    "Un bon objectif est précis, daté et mesurable. Commencez par un seul.",
                    Modifier.padding(top = 24.dp), "Créer un objectif"
                ) { edit = newGoal() }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { g ->
                        val linked = tasks.filter { it.goalId == g.id }
                        OsCard(onClick = { edit = g }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(g.title, style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f))
                                when (g.status) {
                                    1 -> Pill("Atteint", Os.c.good)
                                    2 -> Pill("Abandonné", Os.c.inkSoft)
                                    else -> Text("${g.progress}%", style = MaterialTheme.typography.titleMedium, color = Os.c.accent)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            ProgressBar(g.progress / 100f, color = if (g.status == 1) Os.c.good else Os.c.accent)
                            Spacer(Modifier.height(10.dp))
                            val meta = listOfNotNull(
                                L.HORIZONS[g.horizon.coerceIn(0, 4)] + " " + g.year,
                                g.targetDay?.let { "échéance " + D.fmt(it, fmt) },
                                if (linked.isNotEmpty()) "${linked.count { it.done }}/${linked.size} tâches liées" else null
                            ).joinToString("  ·  ")
                            Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                        }
                    }
                }
            }
        }
        AddFab({ edit = newGoal() }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { g ->
        GoalEditor(
            goal = g,
            onSave = { vm.save(it); edit = null },
            onDelete = if (g.id != 0L) ({ vm.deleteGoal(g.id); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

private fun newGoal() = GoalEntity(title = "", year = maxOf(2027, LocalDate.now().year))

@Composable
private fun GoalEditor(goal: GoalEntity, onSave: (GoalEntity) -> Unit, onDelete: (() -> Unit)?, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf(goal.title) }
    var description by remember { mutableStateOf(goal.description) }
    var horizon by remember { mutableStateOf(goal.horizon) }
    var year by remember { mutableStateOf(goal.year.toString()) }
    var priority by remember { mutableStateOf(goal.priority) }
    var target by remember { mutableStateOf(goal.targetDay) }
    var indicator by remember { mutableStateOf(goal.indicator) }
    var obstacles by remember { mutableStateOf(goal.obstacles) }
    var progress by remember { mutableStateOf(goal.progress) }
    var status by remember { mutableStateOf(goal.status) }
    EditorSheet(
        title = if (goal.id == 0L) "Nouvel objectif" else "Modifier l'objectif",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank() && year.toIntOrNull() != null,
        onSave = {
            onSave(
                goal.copy(
                    title = title.trim(), description = description.trim(), horizon = horizon,
                    year = year.toIntOrNull() ?: goal.year, priority = priority, targetDay = target,
                    indicator = indicator.trim(), obstacles = obstacles.trim(), progress = progress, status = status
                )
            )
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, "Objectif")
        Field(description, { description = it }, "Description", singleLine = false, minLines = 2)
        ChipRow { L.HORIZONS.forEachIndexed { i, h -> Chip(h, horizon == i, { horizon = i }) } }
        Field(year, { year = it.filter { c -> c.isDigit() }.take(4) }, "Année", keyboard = KeyboardType.Number, capitalize = false)
        ChipRow { L.PRIORITIES.forEachIndexed { i, p -> Chip("Priorité " + p.lowercase(), priority == i, { priority = i }) } }
        DateField("Date cible", target, { target = it })
        Field(indicator, { indicator = it }, "Indicateur de réussite")
        Field(obstacles, { obstacles = it }, "Obstacles", singleLine = false, minLines = 2)
        Column {
            Row {
                Text("Progression", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft, modifier = Modifier.weight(1f))
                Text("$progress %", style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
            }
            Slider(
                value = progress.toFloat(),
                onValueChange = { progress = it.toInt() },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = Os.c.accent, activeTrackColor = Os.c.accent, inactiveTrackColor = Os.c.surfaceHigh
                )
            )
        }
        ChipRow {
            L.GOAL_STATUS.forEachIndexed { i, st ->
                Chip(st, status == i, { status = i; if (i == 1) progress = 100 })
            }
        }
    }
}
