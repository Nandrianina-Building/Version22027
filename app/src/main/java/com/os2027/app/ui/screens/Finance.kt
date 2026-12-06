package com.os2027.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.data.TxEntity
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
import com.os2027.app.ui.components.PickerField
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.StripedBar
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import com.os2027.app.util.Money
import java.time.YearMonth

@Composable
fun FinanceScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val projects by vm.projects.collectAsState()
    val s by vm.settings.collectAsState()
    val money = moneyFormatter()
    val fmt = LocalDateFmt.current
    var ym by remember { mutableStateOf(YearMonth.now()) }
    var edit by remember { mutableStateOf<TxEntity?>(null) }
    var budgetOpen by remember { mutableStateOf(false) }
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportCsv(uri)
    }

    val month = tx.filter { YearMonth.from(D.date(it.day)) == ym }
    val income = month.filter { it.type == 1 }.sumOf { it.amountCents }
    val expense = month.filter { it.type == 0 }.sumOf { it.amountCents }
    val net = income - expense
    val cats = month.filter { it.type == 0 }
        .groupBy { it.category.ifBlank { "Sans catégorie" } }
        .map { it.key to it.value.sumOf { x -> x.amountCents } }
        .sortedByDescending { it.second }
        .take(5)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            PageHeader("Finances", "Devise : ${s.currency}", onBack) {
                IconButton(onClick = { vm.update { it.copy(hideAmounts = !it.hideAmounts) } }) {
                    Icon(
                        if (s.hideAmounts) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        if (s.hideAmounts) "Afficher les montants" else "Masquer les montants", tint = Os.c.ink
                    )
                }
                IconButton(onClick = {
                    vm.externalLaunch = true
                    csv.launch("transactions-2027os.csv")
                }) { Icon(Icons.Rounded.FileDownload, "Exporter en CSV", tint = Os.c.ink) }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { ym = ym.minusMonths(1) }) { Icon(Icons.Rounded.ChevronLeft, "Mois précédent", tint = Os.c.ink) }
                            Text(
                                D.monthTitle(ym), style = MaterialTheme.typography.titleLarge, color = Os.c.ink,
                                modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            IconButton(onClick = { ym = ym.plusMonths(1) }) { Icon(Icons.Rounded.ChevronRight, "Mois suivant", tint = Os.c.ink) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("Revenus", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                                Text(money(income), style = MaterialTheme.typography.titleLarge, color = Os.c.good, maxLines = 1)
                            }
                            Column(Modifier.weight(1f)) {
                                Text("Dépenses", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                                Text(money(expense), style = MaterialTheme.typography.titleLarge, color = Os.c.bad, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Solde du mois", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                        Text(
                            (if (net < 0) "−" else "") + money(kotlin.math.abs(net)),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (net < 0) Os.c.bad else Os.c.ink, maxLines = 1
                        )
                    }
                }
                item {
                    OsCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Limite mensuelle", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                            GhostButton(if (s.monthlyBudgetCents > 0) "Modifier" else "Fixer", { budgetOpen = true })
                        }
                        if (s.monthlyBudgetCents > 0) {
                            Spacer(Modifier.height(8.dp))
                            StripedBar(
                                (expense / s.monthlyBudgetCents.toFloat()),
                                if (expense > s.monthlyBudgetCents) Os.c.bad else Os.c.purple
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                money(expense) + " dépensés sur " + money(s.monthlyBudgetCents),
                                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                            )
                        } else {
                            Text(
                                "Définissez un plafond pour suivre vos dépenses du mois.",
                                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                            )
                        }
                    }
                }
                if (cats.isNotEmpty()) {
                    item {
                        OsCard {
                            Text("Dépenses par catégorie", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                            Spacer(Modifier.height(12.dp))
                            val top = cats.first().second.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                cats.forEach { (name, sum) ->
                                    Column {
                                        Row {
                                            Text(name, style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
                                            Text(money(sum), style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        ProgressBar(sum / top, color = Os.c.bad.copy(alpha = 0.85f), height = 6.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                if (month.isEmpty()) {
                    item {
                        EmptyState(
                            "Aucune transaction ce mois-ci",
                            "Notez chaque revenu et chaque dépense pour voir où va votre argent.",
                            actionLabel = "Ajouter une transaction"
                        ) { edit = TxEntity(day = D.today()) }
                    }
                } else {
                    item { SectionLabel("Transactions") }
                    items(month, key = { it.id }) { t ->
                        OsCard(onClick = { edit = t }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        t.description.ifBlank { t.category.ifBlank { if (t.type == 1) "Revenu" else "Dépense" } },
                                        style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1
                                    )
                                    Text(
                                        listOfNotNull(D.rel(t.day, fmt), t.category.ifBlank { null }).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    (if (t.type == 1) "+" else "−") + money(t.amountCents),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (t.type == 1) Os.c.good else Os.c.ink, maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
        AddFab({ edit = TxEntity(day = D.today()) }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }

    if (budgetOpen) {
        var text by remember { mutableStateOf(if (s.monthlyBudgetCents > 0) Money.plain(s.monthlyBudgetCents) else "") }
        EditorSheet(
            title = "Limite de dépenses mensuelle",
            onDismiss = { budgetOpen = false },
            saveEnabled = text.isBlank() || Money.parse(text) != null,
            onSave = {
                vm.update { it.copy(monthlyBudgetCents = Money.parse(text) ?: 0L) }
                budgetOpen = false
            }
        ) {
            Field(text, { text = it }, "Montant maximum par mois (${s.currency})", keyboard = KeyboardType.Decimal, capitalize = false)
            Text("Laissez vide pour retirer la limite.", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
    }

    edit?.let { t ->
        var type by remember { mutableStateOf(t.type) }
        var amount by remember { mutableStateOf(if (t.id == 0L) "" else Money.plain(t.amountCents)) }
        var category by remember { mutableStateOf(t.category) }
        var description by remember { mutableStateOf(t.description) }
        var day by remember { mutableStateOf(t.day) }
        var projectId by remember { mutableStateOf(t.projectId) }
        val cents = Money.parse(amount)
        EditorSheet(
            title = if (t.id == 0L) "Nouvelle transaction" else "Modifier la transaction",
            onDismiss = { edit = null },
            saveEnabled = cents != null && cents > 0,
            onSave = {
                vm.save(t.copy(type = type, amountCents = cents ?: 0L, category = category.trim(), description = description.trim(), day = day, projectId = projectId))
                edit = null
            },
            onDelete = if (t.id != 0L) ({ vm.deleteTx(t.id); edit = null }) else null
        ) {
            ChipRow {
                Chip("Dépense", type == 0, { type = 0 })
                Chip("Revenu", type == 1, { type = 1 })
            }
            Field(amount, { amount = it }, "Montant (${s.currency})", keyboard = KeyboardType.Decimal, capitalize = false)
            Field(category, { category = it }, "Catégorie")
            ChipRow { (if (type == 1) L.INCOME else L.EXPENSE).forEach { c -> Chip(c, category == c, { category = c }) } }
            Field(description, { description = it }, "Description")
            DateField("Date", day, { if (it != null) day = it }, allowClear = false)
            PickerField("Projet lié", projects.map { it.id to it.name }, projectId) { projectId = it }
        }
    }
}
