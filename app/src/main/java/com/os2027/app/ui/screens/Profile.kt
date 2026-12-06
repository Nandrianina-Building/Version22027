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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StickyNote2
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.HUB_MODULES
import com.os2027.app.ui.components.DateField
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.SectionLabel
import com.os2027.app.ui.components.SquareIconButton
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

@Composable
fun ProfileScreen(vm: AppViewModel, onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    val s by vm.settings.collectAsState()
    var editing by remember { mutableStateOf(false) }
    val fmt = LocalDateFmt.current

    Column(Modifier.fillMaxSize()) {
        PageHeader("Profil") {
            if (s.pinHash.isNotEmpty()) SquareIconButton(Icons.Rounded.Lock, "Verrouiller", { vm.lock() })
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OsCard(onClick = { editing = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(64.dp).clip(CircleShape).background(Os.c.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                (s.name.trim().firstOrNull()?.uppercase() ?: "?"),
                                style = MaterialTheme.typography.headlineMedium, color = Os.c.onAccent
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.name.ifBlank { "Votre nom" },
                                style = MaterialTheme.typography.headlineSmall, color = Os.c.ink
                            )
                            val line = listOfNotNull(
                                s.city.ifBlank { null },
                                s.birth?.let { D.fmt(it, fmt) }
                            ).joinToString(" · ")
                            if (line.isNotEmpty()) Text(line, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                        }
                        Icon(Icons.Rounded.Edit, "Modifier le profil", tint = Os.c.inkSoft)
                    }
                    val details = listOf(
                        "Langues" to s.languages, "Centres d'intérêt" to s.interests,
                        "Compétences" to s.skills, "Présentation" to s.bio
                    ).filter { it.second.isNotBlank() }
                    if (details.isNotEmpty()) Spacer(Modifier.height(14.dp))
                    details.forEach { (k, v) ->
                        Text(k, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                        Text(v, style = MaterialTheme.typography.bodyMedium, color = Os.c.ink)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            item { SectionLabel("Organisation") }
            item { ModuleRow(Icons.Rounded.Flag, "Objectifs", "Annuels, mensuels, à long terme") { onOpen(AppPage.Goals) } }
            item { ModuleRow(Icons.Rounded.Code, "Projets", "Avancement et tâches liées") { onOpen(AppPage.Projects) } }
            item { ModuleRow(Icons.Rounded.Repeat, "Habitudes", "Séries et régularité") { onOpen(AppPage.Habits) } }
            item { SectionLabel("Écrire et mémoriser") }
            item { ModuleRow(Icons.Rounded.MenuBook, "Journal", "Humeur et notes quotidiennes") { onOpen(AppPage.Journal) } }
            item { ModuleRow(Icons.Rounded.StickyNote2, "Notes", "Idées, listes, références") { onOpen(AppPage.Notes) } }
            item { SectionLabel("Argent et papiers") }
            item { ModuleRow(Icons.Rounded.AccountBalanceWallet, "Finances", "Revenus, dépenses, catégories") { onOpen(AppPage.Finance) } }
            item { ModuleRow(Icons.Rounded.Description, "Documents", "Fichiers classés, expirations") { onOpen(AppPage.Documents) } }
            item { SectionLabel("Vie personnelle et parcours") }
            HUB_MODULES.forEach { m ->
                item(key = "mod_" + m.key) { ModuleRow(m.icon, m.title, m.hint) { onModule(m.key) } }
            }
            item { SectionLabel("Analyse") }
            item { ModuleRow(Icons.Rounded.WbSunny, "Briefing du jour", "Ce qui compte aujourd'hui") { onOpen(AppPage.Briefing) } }
            item { ModuleRow(Icons.Rounded.Assessment, "Bilans", "Semaine, mois, année") { onOpen(AppPage.Review) } }
            item { ModuleRow(Icons.Rounded.Timeline, "Chronologie", "Tous vos moments au même endroit") { onOpen(AppPage.Timeline) } }
            item { SectionLabel("Outils") }
            item { ModuleRow(Icons.Rounded.Search, "Recherche globale", "Tout retrouver en un geste") { onOpen(AppPage.Search) } }
            item { ModuleRow(Icons.Rounded.Backup, "Sauvegarde et restauration", "Exporter ou récupérer vos données") { onOpen(AppPage.Backup) } }
            item { ModuleRow(Icons.Rounded.Settings, "Réglages", "Thème, sécurité, tableau de bord") { onOpen(AppPage.Settings) } }
        }
    }

    if (editing) {
        var name by remember { mutableStateOf(s.name) }
        var birth by remember { mutableStateOf(s.birth) }
        var phone by remember { mutableStateOf(s.phone) }
        var email by remember { mutableStateOf(s.email) }
        var city by remember { mutableStateOf(s.city) }
        var langs by remember { mutableStateOf(s.languages) }
        var interests by remember { mutableStateOf(s.interests) }
        var skills by remember { mutableStateOf(s.skills) }
        var bio by remember { mutableStateOf(s.bio) }
        EditorSheet(
            title = "Mon profil",
            onDismiss = { editing = false },
            saveEnabled = name.isNotBlank(),
            onSave = {
                vm.update {
                    it.copy(
                        name = name.trim(), birth = birth, phone = phone.trim(), email = email.trim(),
                        city = city.trim(), languages = langs.trim(), interests = interests.trim(),
                        skills = skills.trim(), bio = bio.trim()
                    )
                }
                editing = false
            }
        ) {
            Field(name, { name = it }, "Prénom et nom")
            DateField("Date de naissance", birth, { birth = it })
            Field(phone, { phone = it }, "Téléphone", keyboard = KeyboardType.Phone, capitalize = false)
            Field(email, { email = it }, "E-mail", keyboard = KeyboardType.Email, capitalize = false)
            Field(city, { city = it }, "Ville ou adresse")
            Field(langs, { langs = it }, "Langues parlées")
            Field(interests, { interests = it }, "Centres d'intérêt")
            Field(skills, { skills = it }, "Compétences")
            Field(bio, { bio = it }, "Présentation", singleLine = false, minLines = 3)
        }
    }
}

@Composable
private fun ModuleRow(icon: ImageVector, title: String, hint: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Os.c.surfaceHigh),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Os.c.ink) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Os.c.inkSoft)
    }
}
