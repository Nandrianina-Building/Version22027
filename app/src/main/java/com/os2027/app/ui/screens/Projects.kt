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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.data.ProjectEntity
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
import com.os2027.app.ui.theme.Os

@Composable
fun ProjectsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val projects by vm.projects.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var filter by remember { mutableStateOf(-1) }
    var edit by remember { mutableStateOf<ProjectEntity?>(null) }
    val shown = projects.filter { filter < 0 || it.status == filter }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Projets", "${projects.count { it.status == 1 }} en cours · ${projects.count { it.status == 2 }} terminés", onBack)
            ChipRow(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Chip("Tous", filter < 0, { filter = -1 })
                L.PROJECT_STATUS.forEachIndexed { i, st -> Chip(st, filter == i, { filter = i }) }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    "Aucun projet ici",
                    "Regroupez vos tâches par projet pour suivre l'avancement.",
                    Modifier.padding(top = 24.dp), "Créer un projet"
                ) { edit = ProjectEntity(name = "") }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { p ->
                        val linked = tasks.filter { it.projectId == p.id }
                        val done = linked.count { it.done }
                        OsCard(onClick = { edit = p }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f))
                                Pill(L.PROJECT_STATUS[p.status.coerceIn(0, 3)], statusColor(p.status))
                            }
                            if (p.description.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(p.description, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 2)
                            }
                            if (p.techs.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(p.techs, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                            if (linked.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                ProgressBar(done / linked.size.toFloat())
                                Spacer(Modifier.height(4.dp))
                                Text("$done/${linked.size} tâches terminées", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = ProjectEntity(name = "") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { p ->
        var name by remember { mutableStateOf(p.name) }
        var description by remember { mutableStateOf(p.description) }
        var status by remember { mutableStateOf(p.status) }
        var techs by remember { mutableStateOf(p.techs) }
        var repo by remember { mutableStateOf(p.repoUrl) }
        var start by remember { mutableStateOf(p.startDay) }
        EditorSheet(
            title = if (p.id == 0L) "Nouveau projet" else "Modifier le projet",
            onDismiss = { edit = null },
            saveEnabled = name.isNotBlank(),
            onSave = {
                vm.save(p.copy(name = name.trim(), description = description.trim(), status = status, techs = techs.trim(), repoUrl = repo.trim(), startDay = start))
                edit = null
            },
            onDelete = if (p.id != 0L) ({ vm.deleteProject(p.id); edit = null }) else null
        ) {
            Field(name, { name = it }, "Nom du projet")
            Field(description, { description = it }, "Description", singleLine = false, minLines = 3)
            ChipRow { L.PROJECT_STATUS.forEachIndexed { i, st -> Chip(st, status == i, { status = i }) } }
            Field(techs, { techs = it }, "Technologies utilisées")
            Field(repo, { repo = it }, "Dépôt GitHub (lien)", keyboard = KeyboardType.Uri, capitalize = false)
            DateField("Date de début", start, { start = it })
        }
    }
}

@Composable
private fun statusColor(status: Int): Color = when (status) {
    1 -> Os.c.accent
    2 -> Os.c.good
    3 -> Os.c.inkSoft
    else -> Os.c.warn
}
