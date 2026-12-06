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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.EventEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.YearMonth

@Composable
fun CalendarScreen(vm: AppViewModel) {
    val events by vm.events.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(D.today()) }
    var edit by remember { mutableStateOf<EventEntity?>(null) }

    val eventDays = events.mapNotNull { it.day }.toSet()
    val taskDays = tasks.filter { !it.done }.mapNotNull { it.dueDay }.toSet()
    val dayEvents = events.filter { it.day == selected }.sortedBy { it.startMin ?: -1 }
    val dayTasks = tasks.filter { !it.done && it.dueDay == selected }
    val undated = events.filter { it.day == null }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Agenda") {
                IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Rounded.ChevronLeft, "Mois précédent", tint = Os.c.ink) }
                IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Rounded.ChevronRight, "Mois suivant", tint = Os.c.ink) }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        D.monthTitle(month),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Os.c.ink,
                        modifier = Modifier.clickable {
                            month = YearMonth.now()
                            selected = D.today()
                        }
                    )
                }
                item { MonthGrid(month, selected, eventDays, taskDays) { selected = it } }
                item { SectionLabel(D.longDay(selected)) }
                if (dayEvents.isEmpty() && dayTasks.isEmpty()) {
                    item {
                        Text(
                            "Rien de prévu ce jour-là.",
                            style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                        )
                    }
                }
                dayEvents.forEach { e -> item(key = "e${e.id}") { EventRow(e) { edit = e } } }
                dayTasks.forEach { t ->
                    item(key = "t${t.id}") {
                        OsCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f))
                                Pill("Échéance", Os.c.warn)
                            }
                        }
                    }
                }
                if (undated.isNotEmpty()) {
                    item { SectionLabel("À planifier, sans date") }
                    undated.forEach { e -> item(key = "u${e.id}") { EventRow(e) { edit = e } } }
                }
            }
        }
        AddFab({ edit = EventEntity(title = "", day = selected) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { e ->
        EventEditor(
            event = e,
            onSave = { vm.save(it); edit = null },
            onDelete = if (e.id != 0L) ({ vm.deleteEvent(e.id); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

@Composable
private fun EventRow(e: EventEntity, onClick: () -> Unit) {
    OsCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
                val meta = listOfNotNull(
                    if (e.startMin != null) D.minutesToText(e.startMin) else "Journée",
                    e.location.ifBlank { null }
                ).joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
            }
            if (e.planned || e.day == null) Pill(if (e.day == null) "Date inconnue" else "Prévisionnel", Os.c.warn)
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    selected: Long,
    eventDays: Set<Long>,
    taskDays: Set<Long>,
    onPick: (Long) -> Unit
) {
    val offset = month.atDay(1).dayOfWeek.value - 1
    val total = month.lengthOfMonth()
    val rows = (offset + total + 6) / 7
    val today = D.today()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                Text(
                    it, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - offset + 1
                    Box(Modifier.weight(1f).height(50.dp), contentAlignment = Alignment.Center) {
                        if (idx in 1..total) {
                            val day = month.atDay(idx).toEpochDay()
                            val sel = day == selected
                            val isToday = day == today
                            var m = Modifier.size(44.dp).clip(CircleShape).background(if (sel) Os.c.accent else Color.Transparent)
                            if (isToday && !sel) m = m.border(1.5.dp, Os.c.accent, CircleShape)
                            Column(
                                m.clickable { onPick(day) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    idx.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (sel) Os.c.onAccent else Os.c.ink
                                )
                                Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (day in eventDays) Dot(if (sel) Os.c.onAccent else Os.c.accent)
                                    if (day in taskDays) Dot(if (sel) Os.c.onAccent else Os.c.warn)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(5.dp).clip(CircleShape).background(color))
}

@Composable
private fun EventEditor(
    event: EventEntity,
    onSave: (EventEntity) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(event.title) }
    var day by remember { mutableStateOf(event.day) }
    var planned by remember { mutableStateOf(event.planned) }
    var time by remember { mutableStateOf(D.minutesToText(event.startMin)) }
    var location by remember { mutableStateOf(event.location) }
    var notes by remember { mutableStateOf(event.notes) }
    val timeOk = time.isBlank() || D.parseTime(time) != null
    EditorSheet(
        title = if (event.id == 0L) "Nouvel événement" else "Modifier l'événement",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank() && timeOk,
        onSave = {
            onSave(
                event.copy(
                    title = title.trim(), day = day, planned = planned && day != null,
                    startMin = D.parseTime(time), location = location.trim(), notes = notes.trim()
                )
            )
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, "Titre")
        DateField("Date (laissez vide si inconnue)", day, { day = it })
        if (day != null) ToggleRow("Date prévisionnelle", planned, { planned = it }, "À confirmer plus tard")
        Field(time, { time = it }, "Heure (HH:mm, facultatif)", keyboard = androidx.compose.ui.text.input.KeyboardType.Number, capitalize = false)
        if (!timeOk) Text("Format attendu : 14:30", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
        Field(location, { location = it }, "Lieu")
        Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
    }
}
