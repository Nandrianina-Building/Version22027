package com.os2027.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.BarChart
import com.os2027.app.ui.components.Gauge
import com.os2027.app.ui.components.IconChip
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.SmoothLineChart
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.YearMonth

private fun rating(v: Int?): String = when {
    v == null -> "Pas de données"
    v >= 80 -> "Excellent"
    v >= 60 -> "Bon"
    v >= 40 -> "Moyen"
    else -> "À renforcer"
}

@Composable
private fun ratingColor(v: Int?): Color = when {
    v == null -> Os.c.inkSoft
    v >= 60 -> Os.c.good
    v >= 40 -> Os.c.warn
    else -> Os.c.bad
}

/** Toutes les statistiques sont calculées à partir des données réelles saisies. */
@Composable
fun InsightsScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val tx by vm.tx.collectAsState()
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val money = moneyFormatter()
    val today = D.today()
    var picked by remember { mutableStateOf(-1) }

    // ----- Score de l'année : moyenne des indicateurs pour lesquels il existe des données -----
    val open = tasks.count { !it.done }
    val done30 = tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) >= today - 29 }
    val productivity: Int? = if (done30 + open == 0) null else done30 * 100 / (done30 + open)
    val habits = items.filter { it.module == "habits" }
    val byHabit = logs.groupBy { it.itemId }.mapValues { e -> e.value.map { it.day }.toSet() }
    val habitScore: Int? = if (habits.isEmpty()) null else
        habits.map { habitRate(byHabit[it.id] ?: emptySet(), it.category == "Hebdomadaire", today) }.average().toInt()
    val liveGoals = goals.filter { it.status != 2 }
    val goalScore: Int? = if (liveGoals.isEmpty()) null else liveGoals.map { it.progress }.average().toInt()
    val parts = listOfNotNull(productivity, habitScore, goalScore)
    val score: Int? = if (parts.isEmpty()) null else parts.average().toInt()

    Column(Modifier.fillMaxSize()) {
        PageHeader("Bilan", "La santé de votre année")
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Jauge ----
            item {
                OsCard {
                    Text("Santé de l'année", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Gauge(
                        progress = (score ?: 0) / 100f,
                        color = Os.c.purple,
                        label = rating(score),
                        value = if (score == null) "—" else "$score/100"
                    )
                    Row(Modifier.fillMaxWidth()) {
                        Indicator(Icons.Rounded.TaskAlt, "Productivité", productivity, Modifier.weight(1f))
                        Indicator(Icons.Rounded.Repeat, "Habitudes", habitScore, Modifier.weight(1f))
                        Indicator(Icons.Rounded.Flag, "Objectifs", goalScore, Modifier.weight(1f))
                    }
                    if (score == null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Terminez des tâches, suivez une habitude ou fixez un objectif pour calculer votre score.",
                            style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                        )
                    }
                }
            }
            // ---- Barres tâches faites / restantes ----
            item {
                val total = (done30 + open).coerceAtLeast(1)
                OsCard {
                    Text("Tâches sur 30 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Spacer(Modifier.height(14.dp))
                    BarLine("Terminées", done30.toString(), done30 / total.toFloat(), Os.c.teal)
                    Spacer(Modifier.height(14.dp))
                    BarLine("Restantes", open.toString(), open / total.toFloat(), Os.c.bad)
                }
            }
            // ---- Rythme sur 7 jours ----
            item {
                val days = (6 downTo 0).map { today - it }
                val counts = days.map { d -> tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == d }.toFloat() }
                OsCard {
                    Text("Tâches terminées sur 7 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Spacer(Modifier.height(4.dp))
                    if (tasks.isEmpty()) {
                        Text("Ajoutez des tâches pour voir votre rythme.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        Text("${counts.sum().toInt()} cette semaine", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        Spacer(Modifier.height(14.dp))
                        BarChart(listOf(counts), listOf(Os.c.purple), days.map { D.weekdayShort(it) })
                    }
                }
            }
            // ---- Revenus et dépenses (courbes) ----
            item {
                val months = (5 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
                val income = months.map { ym -> tx.filter { it.type == 1 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents } }
                val expense = months.map { ym -> tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents } }
                val idx = if (picked in months.indices) picked else months.size - 1
                OsCard {
                    Text("Revenus et dépenses", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Spacer(Modifier.height(4.dp))
                    if (tx.isEmpty()) {
                        Text("Enregistrez des transactions pour comparer vos mois.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        val net = income[idx] - expense[idx]
                        Text(
                            D.monthShortOf(months[idx]) + " : solde " + (if (net < 0) "−" else "") + money(kotlin.math.abs(net)),
                            style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                        )
                        Spacer(Modifier.height(14.dp))
                        SmoothLineChart(
                            series = listOf(expense.map { it / 100f }, income.map { it / 100f }),
                            colors = listOf(Os.c.purple, Os.c.teal),
                            xLabels = months.map { D.monthShortOf(it) },
                            selected = idx,
                            onSelect = { picked = it },
                            tooltip = { i -> money(expense[i]) + "\n" + D.monthShortOf(months[i]) }
                        )
                        Spacer(Modifier.height(10.dp))
                        Row {
                            Text("● ", color = Os.c.purple, style = MaterialTheme.typography.labelMedium)
                            Text("Dépenses   ", color = Os.c.inkSoft, style = MaterialTheme.typography.labelMedium)
                            Text("● ", color = Os.c.teal, style = MaterialTheme.typography.labelMedium)
                            Text("Revenus", color = Os.c.inkSoft, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            // ---- Objectifs & projets ----
            item {
                OsCard {
                    Text("Objectifs et projets", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Spacer(Modifier.height(10.dp))
                    if (goals.isEmpty() && projects.isEmpty()) {
                        Text("Créez un objectif ou un projet pour suivre vos avancées.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        Row(Modifier.fillMaxWidth()) {
                            Count(goals.count { it.status == 0 }, "objectifs en cours", Modifier.weight(1f))
                            Count(goals.count { it.status == 1 }, "atteints", Modifier.weight(1f))
                            Count(goals.count { it.status == 2 }, "abandonnés", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Count(projects.count { it.status == 1 }, "projets en cours", Modifier.weight(1f))
                            Count(projects.count { it.status == 2 }, "terminés", Modifier.weight(1f))
                            Count(projects.count { it.status == 3 }, "abandonnés", Modifier.weight(1f))
                        }
                    }
                }
            }
            // ---- Humeur ----
            item {
                val recent = journal.filter { it.day >= today - 29 }
                OsCard {
                    Text("Humeur sur 30 jours", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                    Spacer(Modifier.height(8.dp))
                    if (recent.isEmpty()) {
                        Text("Écrivez dans le journal pour suivre votre humeur.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        val avg = recent.map { it.mood }.average()
                        val idx = Math.round(avg).toInt().coerceIn(0, 4)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(L.MOODS[idx], style = MaterialTheme.typography.displaySmall)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(L.MOOD_NAMES[idx], style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                Text(
                                    "${recent.size} entrée${if (recent.size > 1) "s" else ""} dans le journal",
                                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Indicator(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, value: Int?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        IconChip(icon)
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft, textAlign = TextAlign.Center)
        Text(
            rating(value), style = MaterialTheme.typography.labelLarge,
            color = ratingColor(value), textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BarLine(label: String, value: String, progress: Float, color: Color) {
    Column {
        Row {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.titleSmall, color = Os.c.ink)
        }
        Spacer(Modifier.height(6.dp))
        ProgressBar(progress, color = color, height = 12.dp)
    }
}

@Composable
private fun Count(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}
