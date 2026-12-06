package com.os2027.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

@Composable
fun JournalScreen(vm: AppViewModel, onBack: () -> Unit) {
    val entries by vm.journal.collectAsState()
    var edit by remember { mutableStateOf<JournalEntity?>(null) }
    val today = D.today()
    val todayEntry = entries.firstOrNull { it.day == today }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Journal", "${entries.size} entrée${if (entries.size > 1) "s" else ""}", onBack)
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OsCard(container = Os.c.surfaceHigh, border = false) {
                        Text("Comment allez-vous aujourd'hui ?", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            L.MOODS.forEachIndexed { i, emoji ->
                                val selected = todayEntry?.mood == i
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Os.c.accent.copy(alpha = 0.3f) else Os.c.surface)
                                        .clickable {
                                            val base = todayEntry ?: JournalEntity(day = today)
                                            vm.save(base.copy(mood = i))
                                        },
                                    contentAlignment = Alignment.Center
                                ) { Text(emoji, style = MaterialTheme.typography.headlineSmall) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (todayEntry == null) "Touchez une humeur pour commencer l'entrée du jour."
                            else "Touchez l'entrée ci-dessous pour écrire davantage.",
                            style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                        )
                    }
                }
                if (entries.isEmpty()) {
                    item {
                        EmptyState(
                            "Votre journal est vide",
                            "Quelques lignes par jour suffisent pour garder la trace de votre année.",
                            actionLabel = "Écrire une entrée"
                        ) { edit = JournalEntity(day = today) }
                    }
                }
                items(entries, key = { it.id }) { e ->
                    OsCard(onClick = { edit = e }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(L.MOODS[e.mood.coerceIn(0, 4)], style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                D.longDay(e.day) + " " + D.date(e.day).year,
                                style = MaterialTheme.typography.titleMedium, color = Os.c.ink
                            )
                        }
                        if (e.content.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(e.content, style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 4)
                        }
                    }
                }
            }
        }
        AddFab({ edit = JournalEntity(day = today) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { e ->
        var day by remember { mutableStateOf(e.day) }
        var mood by remember { mutableStateOf(e.mood) }
        var content by remember { mutableStateOf(e.content) }
        EditorSheet(
            title = if (e.id == 0L) "Nouvelle entrée" else "Modifier l'entrée",
            onDismiss = { edit = null },
            onSave = { vm.save(e.copy(day = day, mood = mood, content = content.trim())); edit = null },
            onDelete = if (e.id != 0L) ({ vm.deleteJournal(e.id); edit = null }) else null
        ) {
            DateField("Jour", day, { if (it != null) day = it }, allowClear = false)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                L.MOODS.forEachIndexed { i, emoji ->
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (mood == i) Os.c.accent.copy(alpha = 0.3f) else Os.c.surfaceHigh)
                            .clickable { mood = i },
                        contentAlignment = Alignment.Center
                    ) { Text(emoji, style = MaterialTheme.typography.headlineSmall) }
                }
            }
            Field(content, { content = it }, "Ce qui compte aujourd'hui", singleLine = false, minLines = 6)
        }
    }
}
