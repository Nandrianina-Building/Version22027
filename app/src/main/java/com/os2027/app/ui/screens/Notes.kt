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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.os2027.app.data.NoteEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AddFab
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.Os

@Composable
fun NotesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val notes by vm.notes.collectAsState()
    var edit by remember { mutableStateOf<NoteEntity?>(null) }
    var query by remember { mutableStateOf("") }
    var archived by remember { mutableStateOf(false) }
    val shown = notes.filter {
        it.archived == archived &&
            (query.isBlank() || it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true))
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Notes", "${notes.count { !it.archived }} note${if (notes.count { !it.archived } > 1) "s" else ""}", onBack)
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(query, { query = it }, "Rechercher dans les notes")
                ChipRow {
                    Chip("Actives", !archived, { archived = false })
                    Chip("Archivées", archived, { archived = true })
                }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    if (archived) "Aucune note archivée" else "Aucune note",
                    if (query.isNotBlank()) "Essayez un autre mot." else "Idées, listes, références : tout ce qui ne rentre pas ailleurs.",
                    Modifier.padding(top = 20.dp)
                )
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { n ->
                        OsCard(onClick = { edit = n }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    n.title.ifBlank { "Sans titre" },
                                    style = MaterialTheme.typography.titleLarge, color = Os.c.ink,
                                    modifier = Modifier.weight(1f), maxLines = 1
                                )
                                if (n.pinned) Icon(Icons.Rounded.PushPin, "Épinglée", tint = Os.c.accent, modifier = Modifier.size(18.dp))
                            }
                            if (n.body.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(n.body, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 3)
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = NoteEntity(title = "") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    edit?.let { n ->
        var title by remember { mutableStateOf(n.title) }
        var body by remember { mutableStateOf(n.body) }
        var pinned by remember { mutableStateOf(n.pinned) }
        var arch by remember { mutableStateOf(n.archived) }
        EditorSheet(
            title = if (n.id == 0L) "Nouvelle note" else "Modifier la note",
            onDismiss = { edit = null },
            saveEnabled = title.isNotBlank() || body.isNotBlank(),
            onSave = { vm.save(n.copy(title = title.trim(), body = body.trim(), pinned = pinned, archived = arch)); edit = null },
            onDelete = if (n.id != 0L) ({ vm.deleteNote(n.id); edit = null }) else null
        ) {
            Field(title, { title = it }, "Titre")
            Field(body, { body = it }, "Contenu", singleLine = false, minLines = 8)
            ToggleRow("Épingler en haut de la liste", pinned, { pinned = it })
            ToggleRow("Archiver", arch, { arch = it }, "Une note archivée n'apparaît plus dans la liste active")
        }
    }
}
