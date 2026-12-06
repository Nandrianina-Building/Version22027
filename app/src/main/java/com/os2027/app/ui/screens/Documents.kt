package com.os2027.app.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.os2027.app.data.DocEntity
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
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.io.File

fun openDocument(ctx: Context, d: DocEntity) {
    val f = File(ctx.filesDir, "documents/${d.fileName}")
    if (!f.exists()) {
        Toast.makeText(ctx, "Le fichier est introuvable", Toast.LENGTH_LONG).show()
        return
    }
    try {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, d.mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        ctx.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(ctx, "Aucune application ne peut ouvrir ce fichier", Toast.LENGTH_LONG).show()
    }
}

private fun sizeText(b: Long): String = when {
    b >= 1_048_576 -> String.format(java.util.Locale.FRANCE, "%.1f Mo", b / 1_048_576.0)
    b >= 1024 -> "${b / 1024} Ko"
    else -> "$b o"
}

@Composable
fun DocumentsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val docs by vm.docs.collectAsState()
    val ctx = LocalContext.current
    val fmt = LocalDateFmt.current
    var filter by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf<Long?>(null) }
    val editing = docs.firstOrNull { it.id == editId }
    val today = D.today()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            vm.importDocument(uri) { id -> editId = id }
        }
    }
    val categories = docs.map { it.category }.distinct()
    val shown = docs.filter { filter.isEmpty() || it.category == filter }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Documents", "${docs.size} fichier${if (docs.size > 1) "s" else ""} stocké${if (docs.size > 1) "s" else ""} sur ce téléphone", onBack)
            if (categories.size > 1) {
                ChipRow(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    Chip("Tous", filter.isEmpty(), { filter = "" })
                    categories.forEach { c -> Chip(c, filter == c, { filter = c }) }
                }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    "Aucun document",
                    "Importez vos pièces importantes (PDF, photos, scans). Elles restent privées, dans l'application.",
                    Modifier.padding(top = 24.dp), "Importer un document"
                ) {
                    vm.externalLaunch = true
                    picker.launch(arrayOf("*/*"))
                }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { d ->
                        OsCard(onClick = { openDocument(ctx, d) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(d.title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, maxLines = 2)
                                    Text(
                                        listOf(d.category, sizeText(d.sizeBytes)).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                    )
                                }
                                IconButton(onClick = { editId = d.id }) {
                                    Icon(Icons.Rounded.Edit, "Modifier la fiche", tint = Os.c.inkSoft)
                                }
                            }
                            val exp = d.expiryDay
                            if (exp != null) {
                                Spacer(Modifier.height(8.dp))
                                val left = exp - today
                                when {
                                    left < 0 -> Pill("Expiré le " + D.fmt(exp, fmt), Os.c.bad)
                                    left <= 30 -> Pill("Expire dans $left j", Os.c.warn)
                                    else -> Pill("Expire le " + D.fmt(exp, fmt), Os.c.inkSoft)
                                }
                            }
                            if (d.tags.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(d.tags, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                        }
                    }
                }
            }
        }
        AddFab({
            vm.externalLaunch = true
            picker.launch(arrayOf("*/*"))
        }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    editing?.let { d ->
        var title by remember(d.id) { mutableStateOf(d.title) }
        var category by remember(d.id) { mutableStateOf(d.category) }
        var tags by remember(d.id) { mutableStateOf(d.tags) }
        var expiry by remember(d.id) { mutableStateOf(d.expiryDay) }
        var note by remember(d.id) { mutableStateOf(d.note) }
        EditorSheet(
            title = "Fiche du document",
            onDismiss = { editId = null },
            saveEnabled = title.isNotBlank(),
            onSave = {
                vm.save(d.copy(title = title.trim(), category = category, tags = tags.trim(), expiryDay = expiry, note = note.trim()))
                editId = null
            },
            onDelete = { vm.deleteDoc(d); editId = null }
        ) {
            Field(title, { title = it }, "Titre")
            ChipRow { L.DOC_CATEGORIES.forEach { c -> Chip(c, category == c, { category = c }) } }
            Field(tags, { tags = it }, "Mots-clés (séparés par des virgules)")
            DateField("Date d'expiration", expiry, { expiry = it })
            Field(note, { note = it }, "Note", singleLine = false, minLines = 2)
            Text(d.originalName, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
    }
}
