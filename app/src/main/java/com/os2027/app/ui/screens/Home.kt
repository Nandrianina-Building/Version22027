package com.os2027.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WbSunny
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
import com.os2027.app.data.EventEntity
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.data.TaskEntity
import com.os2027.app.data.computeBrief
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.HUB_MODULES
import com.os2027.app.ui.WIDGETS
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.CircleAction
import com.os2027.app.ui.components.IconChip
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PeriodPill
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.SmoothLineChart
import com.os2027.app.ui.components.SquareIconButton
import com.os2027.app.ui.components.StatCard
import com.os2027.app.ui.components.StripedBar
import com.os2027.app.ui.components.TrendPill
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.components.pct
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpen: (AppPage) -> Unit,
    onTab: (AppTab) -> Unit,
    onModule: (String) -> Unit
) {
    val s by vm.settings.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val journal by vm.journal.collectAsState()
    val items by vm.items.collectAsState()
    val docs by vm.docs.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val known = WIDGETS.map { it.first }
    val stored = s.widgetOrder.split(",").filter { it in known }
    val order = stored + known.filter { it !in stored }
    val off = s.widgetOff.split(",").toSet()
    val urgent = computeBrief(today, tasks, events, goals, items, docs, logs).any { it.urgent }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            HomeHeader(s.name, urgent, { onTab(AppTab.Profile) }, { onOpen(AppPage.Briefing) })
        }
        order.filter { it !in off }.forEach { id ->
            item(key = id) {
                when (id) {
                    "overview" -> Overview(vm, tasks, today, { onTab(AppTab.Tasks) }, { onOpen(AppPage.Finance) })
                    "year" -> YearCard()
                    "spending" -> SpendingWidget(vm) { onOpen(AppPage.Finance) }
                    "budget" -> BudgetWidget(vm) { onOpen(AppPage.Finance) }
                    "today" -> TodayWidget(vm, tasks, today) { onTab(AppTab.Tasks) }
                    "habits" -> HabitsWidget(vm) { onOpen(AppPage.Habits) }
                    "events" -> EventsWidget(events, today) { onTab(AppTab.Calendar) }
                    "goals" -> GoalsWidget(goals) { onOpen(AppPage.Goals) }
                    "journal" -> JournalWidget(journal.firstOrNull { it.day == today }) { onOpen(AppPage.Journal) }
                    "shortcuts" -> Shortcuts(onOpen, onModule)
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(name: String, urgent: Boolean, onMenu: () -> Unit, onBell: () -> Unit) {
    val hour = LocalTime.now().hour
    val hello = when {
        hour < 5 -> "Bonne nuit"
        hour < 12 -> "Bonjour"
        hour < 18 -> "Bon après-midi"
        else -> "Bonsoir"
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        SquareIconButton(Icons.Rounded.Menu, "Menu et modules", onMenu)
        Text(
            if (name.isBlank()) hello else "$hello, $name",
            style = MaterialTheme.typography.titleLarge, color = Os.c.ink,
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp), maxLines = 1
        )
        SquareIconButton(Icons.Rounded.Notifications, "Briefing du jour", onBell, badge = urgent)
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Os.c.ink).clickable(onClick = onMenu),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.trim().firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium, color = Os.c.solid
            )
        }
    }
}

@Composable
private fun Overview(vm: AppViewModel, tasks: List<TaskEntity>, today: Long, onTasks: () -> Unit, onFinance: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val open = tasks.count { !it.done }
    val overdue = tasks.count { !it.done && it.dueDay != null && it.dueDay < today }
    fun doneBetween(from: Long, to: Long) =
        tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) in from..to }
    val done7 = doneBetween(today - 6, today)
    val prev7 = doneBetween(today - 13, today - 7)
    val ym = YearMonth.now()
    fun spent(m: YearMonth) = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == m }.sumOf { it.amountCents }
    val exp = spent(ym)
    val expPrev = spent(ym.minusMonths(1))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                Icons.Rounded.TaskAlt, "Tâches à faire", open.toString(), Modifier.weight(1f),
                note = if (overdue > 0) "$overdue en retard" else "Rien en retard", onClick = onTasks
            )
            StatCard(
                Icons.Rounded.CheckCircle, "Terminées en 7 jours", done7.toString(), Modifier.weight(1f),
                delta = pct(done7.toDouble(), prev7.toDouble()), suffix = "vs semaine passée",
                note = if (done7 == 0) "Aucune pour l'instant" else null, onClick = onTasks
            )
        }
        StatCard(
            Icons.Rounded.AccountBalanceWallet, "Dépenses du mois", money(exp), Modifier,
            delta = pct(exp.toDouble(), expPrev.toDouble()), suffix = "vs mois dernier", goodWhenUp = false,
            note = if (exp == 0L) "Aucune dépense ce mois-ci" else null, onClick = onFinance
        )
    }
}

@Composable
private fun YearCard() {
    val now = LocalDate.now()
    val start = LocalDate.of(2027, 1, 1)
    val before = now.isBefore(start)
    val big: String
    val small: String
    val progress: Float
    if (before) {
        val left = ChronoUnit.DAYS.between(now, start)
        big = left.toString()
        small = if (left == 1L) "jour avant 2027" else "jours avant 2027"
        progress = (1f - left / 365f).coerceIn(0f, 1f)
    } else {
        val doy = now.dayOfYear
        val len = now.lengthOfYear()
        big = doy.toString()
        small = "jour sur $len en ${now.year}"
        progress = doy / len.toFloat()
    }
    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(Icons.Rounded.CalendarMonth)
            Spacer(Modifier.width(10.dp))
            Text("Votre année", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.weight(1f))
            Text("${(progress * 100).toInt()} %", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(big, style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
            Spacer(Modifier.width(8.dp))
            Text(small, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(12.dp))
        ProgressBar(progress, color = Os.c.ink, height = 10.dp)
    }
}

@Composable
private fun SpendingWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    var period by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf(-1) }
    val today = D.today()
    val nowYm = YearMonth.now()

    fun sum(type: Int, from: Long, to: Long) = tx.filter { it.type == type && it.day in from..to }.sumOf { it.amountCents }
    fun sumMonth(type: Int, m: YearMonth) = tx.filter { it.type == type && YearMonth.from(D.date(it.day)) == m }.sumOf { it.amountCents }

    val labels: List<String>
    val tips: List<String>
    val exp: List<Long>
    val inc: List<Long>
    val prevTotal: Long
    when (period) {
        0 -> {
            val days = (6 downTo 0).map { today - it }
            labels = days.map { D.weekdayShort(it) }
            tips = days.map { D.fmt(it, "d MMM") }
            exp = days.map { sum(0, it, it) }
            inc = days.map { sum(1, it, it) }
            prevTotal = sum(0, today - 13, today - 7)
        }
        1 -> {
            val ends = (0..5).map { today - 25 + 5L * it }
            labels = ends.map { D.dayOfMonth(it).toString() }
            tips = ends.map { "jusqu'au " + D.fmt(it, "d MMM") }
            exp = ends.map { sum(0, it - 4, it) }
            inc = ends.map { sum(1, it - 4, it) }
            prevTotal = sum(0, today - 59, today - 30)
        }
        else -> {
            val months = (11 downTo 0).map { nowYm.minusMonths(it.toLong()) }
            labels = months.map { D.monthShortOf(it).take(1).uppercase() }
            tips = months.map { D.monthShortOf(it) + " " + it.year }
            exp = months.map { sumMonth(0, it) }
            inc = months.map { sumMonth(1, it) }
            prevTotal = (12..23).sumOf { sumMonth(0, nowYm.minusMonths(it.toLong())) }
        }
    }
    val total = exp.sum()
    val delta = pct(total.toDouble(), prevTotal.toDouble())
    val idx = if (picked in labels.indices) picked else labels.size - 1

    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dépenses", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            PeriodPill(listOf("Cette semaine", "Ce mois", "Cette année"), period, { period = it; picked = -1 })
        }
        Spacer(Modifier.height(8.dp))
        Text(money(total), style = MaterialTheme.typography.headlineMedium, color = Os.c.ink, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        if (delta != null) TrendPill(delta, "vs période précédente", goodWhenUp = false)
        Spacer(Modifier.height(16.dp))
        if (tx.isEmpty()) {
            Text(
                "Enregistrez vos revenus et dépenses : la courbe apparaîtra ici.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
            Spacer(Modifier.height(12.dp))
            AppButton("Ajouter une transaction", onOpen, Modifier.fillMaxWidth())
        } else {
            SmoothLineChart(
                series = listOf(exp.map { it / 100f }, inc.map { it / 100f }),
                colors = listOf(Os.c.purple, Os.c.teal),
                xLabels = labels,
                selected = idx,
                onSelect = { picked = it },
                tooltip = { i -> money(exp[i]) + "\n" + tips[i] }
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.purple))
                Text("  Dépenses", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Spacer(Modifier.width(16.dp))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Os.c.teal))
                Text("  Revenus", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
            }
        }
    }
}

@Composable
private fun BudgetWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val s by vm.settings.collectAsState()
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val ym = YearMonth.now()
    val spent = tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents }
    val budget = s.monthlyBudgetCents
    OsCard(onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(Icons.Rounded.AccountBalanceWallet)
            Spacer(Modifier.width(10.dp))
            Text("Limite de dépenses mensuelle", style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
        }
        Spacer(Modifier.height(14.dp))
        if (budget > 0) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(money(spent), style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                Text(money(budget), style = MaterialTheme.typography.titleLarge, color = Os.c.ink, maxLines = 1)
            }
            Spacer(Modifier.height(10.dp))
            StripedBar(spent / budget.toFloat(), if (spent > budget) Os.c.bad else Os.c.purple)
            Spacer(Modifier.height(6.dp))
            Text(
                if (spent > budget) "Limite dépassée de " + money(spent - budget) else "Il reste " + money(budget - spent),
                style = MaterialTheme.typography.bodySmall, color = if (spent > budget) Os.c.bad else Os.c.inkSoft
            )
        } else {
            Text(
                "Fixez un plafond mensuel pour suivre vos dépenses. Touchez ici pour le définir.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        }
    }
}

@Composable
private fun WidgetCard(title: String, action: String?, onAction: () -> Unit, content: @Composable () -> Unit) {
    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            if (action != null) {
                Text(
                    action, style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Os.c.surfaceHigh)
                        .clickable(onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun TodayWidget(vm: AppViewModel, tasks: List<TaskEntity>, today: Long, onAll: () -> Unit) {
    val due = tasks
        .filter { !it.done && it.dueDay != null && it.dueDay <= today }
        .sortedWith(compareBy<TaskEntity>({ it.dueDay ?: 0L }, { -it.priority }))
    val fmt = LocalDateFmt.current
    WidgetCard("Aujourd'hui", "Tâches", onAll) {
        if (due.isEmpty()) {
            Text(
                "Rien d'urgent. Ajoutez une tâche avec une échéance pour la voir ici.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                due.take(5).forEach { t ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckDot(false) { vm.toggleTask(t) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 2)
                            if (t.dueDay != null && t.dueDay < today) {
                                Text("En retard · " + D.rel(t.dueDay, fmt), style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
                            }
                        }
                    }
                }
                if (due.size > 5) {
                    Text("+ ${due.size - 5} autres", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                }
            }
        }
    }
}

@Composable
private fun HabitsWidget(vm: AppViewModel, onAll: () -> Unit) {
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val habits = items.filter { it.module == "habits" }
    val done = logs.filter { it.day == today }.map { it.itemId }.toSet()
    WidgetCard("Habitudes", "Toutes", onAll) {
        if (habits.isEmpty()) {
            Text("Aucune habitude suivie pour l'instant.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                habits.take(5).forEach { h ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckDot(h.id in done) { vm.toggleHabit(h.id, today, h.id in done) }
                        Spacer(Modifier.width(12.dp))
                        Text(h.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsWidget(events: List<EventEntity>, today: Long, onAll: () -> Unit) {
    val upcoming = events.filter { it.day != null && it.day >= today && it.day <= today + 30 }.take(4)
    val undated = events.count { it.day == null }
    WidgetCard("À venir", "Agenda", onAll) {
        if (upcoming.isEmpty()) {
            Text("Aucun événement dans les 30 prochains jours.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                upcoming.forEach { e ->
                    val day = e.day ?: today
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.width(50.dp).clip(RoundedCornerShape(14.dp)).background(Os.c.surfaceHigh).padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(D.dayOfMonth(day).toString(), style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                            Text(D.monthShort(day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                            val meta = listOfNotNull(
                                e.startMin?.let { D.minutesToText(it) },
                                e.location.ifBlank { null },
                                if (e.planned) "prévisionnel" else null
                            ).joinToString(" · ")
                            if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                        }
                    }
                }
            }
        }
        if (undated > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                "$undated événement${if (undated > 1) "s" else ""} sans date à planifier",
                style = MaterialTheme.typography.bodySmall, color = Os.c.warn
            )
        }
    }
}

@Composable
private fun GoalsWidget(goals: List<GoalEntity>, onAll: () -> Unit) {
    val active = goals.filter { it.status == 0 }.take(3)
    WidgetCard("Objectifs en cours", "Tous", onAll) {
        if (active.isEmpty()) {
            Text("Aucun objectif en cours. Fixez-en un pour suivre votre progression.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                active.forEach { g ->
                    Column {
                        Row {
                            Text(g.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("${g.progress}%", style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.height(6.dp))
                        ProgressBar(g.progress / 100f, color = Os.c.purple, height = 10.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalWidget(entry: JournalEntity?, onOpen: () -> Unit) {
    WidgetCard("Journal du jour", if (entry == null) "Écrire" else "Ouvrir", onOpen) {
        if (entry == null) {
            Text("Pas encore d'entrée aujourd'hui. Notez votre humeur et ce qui compte.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Row(verticalAlignment = Alignment.Top) {
                Text(L.MOODS[entry.mood.coerceIn(0, 4)], style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(
                    entry.content.ifBlank { L.MOOD_NAMES[entry.mood.coerceIn(0, 4)] },
                    style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun Shortcuts(onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    OsCard {
        Text("Modules", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.Flag, "Objectifs") { onOpen(AppPage.Goals) }
            CircleAction(Icons.Rounded.Code, "Projets") { onOpen(AppPage.Projects) }
            CircleAction(Icons.Rounded.Repeat, "Habitudes") { onOpen(AppPage.Habits) }
            CircleAction(Icons.Rounded.MenuBook, "Journal") { onOpen(AppPage.Journal) }
            CircleAction(Icons.Rounded.StickyNote2, "Notes") { onOpen(AppPage.Notes) }
            CircleAction(Icons.Rounded.AccountBalanceWallet, "Finances") { onOpen(AppPage.Finance) }
            CircleAction(Icons.Rounded.Description, "Documents") { onOpen(AppPage.Documents) }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HUB_MODULES.forEach { m -> CircleAction(m.icon, m.title) { onModule(m.key) } }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.WbSunny, "Briefing") { onOpen(AppPage.Briefing) }
            CircleAction(Icons.Rounded.Assessment, "Bilans") { onOpen(AppPage.Review) }
            CircleAction(Icons.Rounded.Timeline, "Chronologie") { onOpen(AppPage.Timeline) }
        }
    }
}
