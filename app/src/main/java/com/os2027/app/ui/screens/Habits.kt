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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.HabitLogEntity
import com.os2027.app.data.ItemEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

/** Série en cours : jours consécutifs (habitude quotidienne) ou semaines consécutives (hebdomadaire). */
fun habitStreak(days: Set<Long>, weekly: Boolean, today: Long): Int {
    var streak = 0
    if (!weekly) {
        var d = if (today in days) today else today - 1
        while (d in days) { streak++; d-- }
    } else {
        fun weekOf(d: Long) = Math.floorDiv(d + 3, 7L)
        val weeks = days.map { weekOf(it) }.toSet()
        var w = if (weekOf(today) in weeks) weekOf(today) else weekOf(today) - 1
        while (w in weeks) { streak++; w-- }
    }
    return streak
}

fun habitRate(days: Set<Long>, weekly: Boolean, today: Long): Int {
    return if (!weekly) {
        val hit = (0 until 30).count { (today - it) in days }
        hit * 100 / 30
    } else {
        fun weekOf(d: Long) = Math.floorDiv(d + 3, 7L)
        val weeks = days.map { weekOf(it) }.toSet()
        val hit = (0 until 4).count { (weekOf(today) - it) in weeks }
        hit * 100 / 4
    }
}

@Composable
fun HabitsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val allItems by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    var edit by remember { mutableStateOf<ItemEntity?>(null) }
    val today = D.today()
    val habits = allItems.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            val doneToday = habits.count { today in (byHabit[it.id] ?: emptySet()) }
            PageHeader("Habitudes", if (habits.isEmpty()) "Rien de suivi" else "$doneToday sur ${habits.size} faites aujourd'hui", onBack)
            if (habits.isEmpty()) {
                EmptyState(
                    "Aucune habitude",
                    "Choisissez un geste simple à répéter. La régularité compte plus que l'intensité.",
                    Modifier.padding(top = 24.dp), "Créer une habitude"
                ) { edit = ItemEntity(module = "habits", title = "", category = "Quotidienne") }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(habits, key = { it.id }) { h ->
                        val days = byHabit[h.id] ?: emptySet()
                        val weekly = h.category == "Hebdomadaire"
                        OsCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CheckDot(today in days) { vm.toggleHabit(h.id, today, today in days) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f).clickable { edit = h }) {
                                    Text(h.title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                    Text(
                                        (if (weekly) "Hebdomadaire" else "Quotidienne") + " · " + habitRate(days, weekly, today) + " % de réussite",
                                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                    )
                                }
                                val streak = habitStreak(days, weekly, today)
                                if (streak > 0) Pill(streak.toString() + (if (weekly) " sem." else " j") + " d'affilée", Os.c.good)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                (6 downTo 0).map { today - it }.forEach { d ->
                                    val on = d in days
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(D.weekdayShort(d).take(1).uppercase(), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(if (on) Os.c.accent else Os.c.surfaceHigh)
                                                .border(1.dp, if (d == today) Os.c.ink else Os.c.line, CircleShape)
                                                .clickable { vm.toggleHabit(h.id, d, on) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                D.dayOfMonth(d).toString(), style = MaterialTheme.typography.labelSmall,
                                                color = if (on) Os.c.onAccent else Os.c.ink, textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = ItemEntity(module = "habits", title = "", category = "Quotidienne") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { h ->
        var title by remember { mutableStateOf(h.title) }
        var category by remember { mutableStateOf(h.category.ifEmpty { "Quotidienne" }) }
        var notes by remember { mutableStateOf(h.notes) }
        EditorSheet(
            title = if (h.id == 0L) "Nouvelle habitude" else "Modifier l'habitude",
            onDismiss = { edit = null },
            saveEnabled = title.isNotBlank(),
            onSave = { vm.save(h.copy(title = title.trim(), category = category, notes = notes.trim())); edit = null },
            onDelete = if (h.id != 0L) ({ vm.deleteItem(h); edit = null }) else null
        ) {
            Field(title, { title = it }, "Habitude (ex. lire 20 minutes)")
            ChipRow {
                Chip("Quotidienne", category == "Quotidienne", { category = "Quotidienne" })
                Chip("Hebdomadaire", category == "Hebdomadaire", { category = "Hebdomadaire" })
            }
            Field(notes, { notes = it }, "Notes", singleLine = false, minLines = 2)
        }
    }
}
