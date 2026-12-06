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
import com.os2027.app.data.ItemEntity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.ModuleDef
import com.os2027.app.ui.moduleOf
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
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.LocalCurrency
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.LocalHide
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import com.os2027.app.util.Money

/** Écran unique qui sert tous les modules « liste » décrits dans le registre MODULES. */
@Composable
fun ModuleScreen(vm: AppViewModel, key: String, onBack: () -> Unit) {
    val def = moduleOf(key)
    if (def == null) {
        Column(Modifier.fillMaxSize()) { PageHeader("Module introuvable", null, onBack) }
        return
    }
    val all by vm.items.collectAsState()
    val fmt = LocalDateFmt.current
    val currency = LocalCurrency.current
    val hide = LocalHide.current
    var catFilter by remember(key) { mutableStateOf("") }
    var statusFilter by remember(key) { mutableStateOf(-1) }
    var edit by remember(key) { mutableStateOf<ItemEntity?>(null) }

    val mine = all.filter { it.module == key }
    val shown = mine.filter {
        (catFilter.isEmpty() || it.category == catFilter) && (statusFilter < 0 || it.status == statusFilter)
    }

    fun amountText(c: Long): String =
        if (def.amountIsMoney) (if (hide) "•••• $currency" else Money.format(c, currency)) else Money.plain(c)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader(def.title, "${mine.size} élément${if (mine.size > 1) "s" else ""}", onBack)
            if (def.infoBanner != null) {
                Text(
                    def.infoBanner, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }
            if (def.categories.isNotEmpty()) {
                ChipRow(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Chip("Tous", catFilter.isEmpty(), { catFilter = "" })
                    def.categories.forEach { c -> Chip(c, catFilter == c, { catFilter = c }) }
                }
            }
            if (def.statuses.isNotEmpty()) {
                ChipRow(Modifier.padding(horizontal = 20.dp, vertical = 2.dp)) {
                    Chip("Tous les statuts", statusFilter < 0, { statusFilter = -1 })
                    def.statuses.forEachIndexed { i, st -> Chip(st, statusFilter == i, { statusFilter = i }) }
                }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    "Rien ici pour l'instant",
                    def.hint + ". Touchez + pour ajouter votre premier élément.",
                    Modifier.padding(top = 24.dp), "Ajouter"
                ) { edit = ItemEntity(module = key, title = "", category = def.categories.firstOrNull() ?: "") }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { i ->
                        OsCard(onClick = { edit = i }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        (if (i.flag) "★ " else "") + i.title,
                                        style = MaterialTheme.typography.titleMedium, color = Os.c.ink, maxLines = 2
                                    )
                                    if (i.subtitle.isNotBlank()) {
                                        Text(i.subtitle, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 1)
                                    }
                                }
                                if (def.statuses.isNotEmpty()) {
                                    Spacer(Modifier.width(8.dp))
                                    Pill(def.statuses[i.status.coerceIn(0, def.statuses.size - 1)], statusColor(def, i.status))
                                }
                            }
                            val meta = buildList {
                                if (i.category.isNotBlank()) add(i.category)
                                if (def.dayLabel != null) add(def.dayLabel + " : " + D.fmt(i.day, fmt))
                                if (def.endDayLabel != null && i.endDay != null) add(def.endDayLabel + " : " + D.fmt(i.endDay, fmt))
                                if (def.amountLabel != null && i.amountCents != null) add(def.amountLabel + " : " + amountText(i.amountCents))
                                if (def.extraLabel != null && i.extra.isNotBlank()) add(def.extraLabel + " : " + i.extra)
                            }
                            if (meta.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(meta.joinToString("  ·  "), style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                            if (i.notes.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(i.notes, style = MaterialTheme.typography.bodySmall, color = Os.c.ink, maxLines = 3)
                            }
                        }
                    }
                }
            }
        }
        AddFab(
            { edit = ItemEntity(module = key, title = "", category = def.categories.firstOrNull() ?: "") },
            Modifier.align(Alignment.BottomEnd).padding(20.dp)
        )
    }

    edit?.let { item ->
        ItemEditor(
            def = def, item = item,
            onSave = { vm.save(it); edit = null },
            onDelete = if (item.id != 0L) ({ vm.deleteItem(item); edit = null }) else null,
            onDismiss = { edit = null }
        )
    }
}

@Composable
private fun statusColor(def: ModuleDef, status: Int): Color {
    val last = def.statuses.size - 1
    val name = def.statuses.getOrNull(status) ?: ""
    return when {
        name in setOf("Terminé", "Validé", "Maîtrisé", "Acceptée", "Fait ou payé", "Acheté", "Effectué", "Offre reçue") -> Os.c.good
        name in setOf("Échoué", "Refusée", "Perdu", "À réparer", "Annulé") -> Os.c.bad
        name in setOf("Abandonné", "Vendu") -> Os.c.inkSoft
        status == 0 && last > 0 -> Os.c.warn
        else -> Os.c.accent
    }
}

@Composable
private fun ItemEditor(def: ModuleDef, item: ItemEntity, onSave: (ItemEntity) -> Unit, onDelete: (() -> Unit)?, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf(item.title) }
    var subtitle by remember { mutableStateOf(item.subtitle) }
    var category by remember { mutableStateOf(item.category) }
    var status by remember { mutableStateOf(item.status) }
    var day by remember { mutableStateOf(item.day) }
    var endDay by remember { mutableStateOf(item.endDay) }
    var amount by remember { mutableStateOf(item.amountCents?.let { Money.plain(it) } ?: "") }
    var link by remember { mutableStateOf(item.link) }
    var extra by remember { mutableStateOf(item.extra) }
    var notes by remember { mutableStateOf(item.notes) }
    var flag by remember { mutableStateOf(item.flag) }
    val amountCents = if (amount.isBlank()) null else Money.parse(amount)
    val amountOk = amount.isBlank() || amountCents != null

    EditorSheet(
        title = if (item.id == 0L) "Nouveau : ${def.itemName}" else "Modifier : ${def.itemName}",
        onDismiss = onDismiss,
        saveEnabled = title.isNotBlank() && amountOk,
        onSave = {
            onSave(
                item.copy(
                    title = title.trim(), subtitle = subtitle.trim(), category = category, status = status,
                    day = day, endDay = endDay, amountCents = amountCents, link = link.trim(),
                    extra = extra.trim(), notes = notes.trim(), flag = flag
                )
            )
        },
        onDelete = onDelete
    ) {
        Field(title, { title = it }, def.titleLabel)
        if (def.subtitleLabel != null) Field(subtitle, { subtitle = it }, def.subtitleLabel)
        if (def.categories.isNotEmpty()) {
            Text(def.categoryLabel, style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
            ChipRow { def.categories.forEach { c -> Chip(c, category == c, { category = c }) } }
        }
        if (def.statuses.isNotEmpty()) {
            Text(def.statusLabel, style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
            ChipRow { def.statuses.forEachIndexed { i, st -> Chip(st, status == i, { status = i }) } }
        }
        if (def.dayLabel != null) DateField(def.dayLabel, day, { day = it })
        if (def.endDayLabel != null) DateField(def.endDayLabel, endDay, { endDay = it })
        if (def.amountLabel != null) {
            Field(amount, { amount = it }, def.amountLabel, keyboard = KeyboardType.Decimal, capitalize = false)
        }
        if (def.linkLabel != null) Field(link, { link = it }, def.linkLabel, keyboard = KeyboardType.Uri, capitalize = false)
        if (def.extraLabel != null) Field(extra, { extra = it }, def.extraLabel)
        Field(notes, { notes = it }, def.notesLabel, singleLine = false, minLines = 3)
        if (def.favoriteLabel != null) ToggleRow(def.favoriteLabel, flag, { flag = it })
    }
}
