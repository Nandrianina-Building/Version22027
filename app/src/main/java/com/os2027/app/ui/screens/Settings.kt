package com.os2027.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.WIDGETS
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.EditorSheet
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ToggleRow
import com.os2027.app.ui.theme.AccentChoice
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsState()
    val ctx = LocalContext.current
    val hasPin = s.pinHash.isNotEmpty()
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) vm.toast("Sans autorisation de notification, le rappel ne s'affichera pas.")
    }
    var pinSheet by remember { mutableStateOf(0) } // 1 = définir/changer, 2 = retirer
    val bioAvailable = remember { biometricAvailable(ctx) }
    val today = D.today()

    val order = s.widgetOrder.split(",").filter { id -> WIDGETS.any { it.first == id } }.let { cur ->
        cur + WIDGETS.map { it.first }.filter { it !in cur }
    }
    val off = s.widgetOff.split(",").filter { it.isNotBlank() }.toSet()

    Column(Modifier.fillMaxSize()) {
        PageHeader("Réglages", null, onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OsCard {
                    Text("Apparence", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(10.dp))
                    ChipRow {
                        listOf("Système", "Clair", "Sombre").forEachIndexed { i, label ->
                            Chip(label, s.themeMode == i, { vm.update { it.copy(themeMode = i) } })
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Couleur principale", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AccentChoice.values().forEachIndexed { i, a ->
                            val c = if (Os.c.dark) a.dark else a.light
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (s.accent == i) 3.dp else 0.dp, Os.c.ink, CircleShape)
                                    .clickable { vm.update { it.copy(accent = i) } },
                                contentAlignment = Alignment.Center
                            ) {
                                if (s.accent == i) Icon(Icons.Rounded.Check, a.label, tint = Os.c.onAccent)
                            }
                        }
                    }
                }
            }
            item {
                OsCard {
                    Text("Format et devise", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(10.dp))
                    Text("Format de date", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                    Spacer(Modifier.height(8.dp))
                    ChipRow {
                        L.DATE_FORMATS.forEach { f ->
                            Chip(D.fmt(today, f), s.dateFormat == f, { vm.update { it.copy(dateFormat = f) } })
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Devise", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                    Spacer(Modifier.height(8.dp))
                    ChipRow {
                        L.CURRENCIES.forEach { c -> Chip(c, s.currency == c, { vm.update { it.copy(currency = c) } }) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Field(
                        s.currency,
                        { v -> vm.update { it.copy(currency = v.uppercase().filter { ch -> ch.isLetter() }.take(5)) } },
                        "Autre devise (code)", capitalize = false
                    )
                }
            }
            item {
                OsCard {
                    Text("Sécurité", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (hasPin) "Un code PIN protège l'application." else "Aucun code : l'application s'ouvre sans verrou.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                    Row {
                        GhostButton(if (hasPin) "Changer le code" else "Définir un code", { pinSheet = 1 })
                        if (hasPin) GhostButton("Retirer le code", { pinSheet = 2 }, danger = true)
                    }
                    if (hasPin) {
                        if (bioAvailable) {
                            ToggleRow(
                                "Déverrouillage biométrique", s.biometric,
                                { v -> vm.update { it.copy(biometric = v) } },
                                "Empreinte ou visage, le code reste disponible"
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Text("Verrouiller après", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                        Spacer(Modifier.height(8.dp))
                        ChipRow {
                            L.LOCK_OPTIONS.forEach { (label, sec) ->
                                Chip(label, s.lockAfterSec == sec, { vm.update { it.copy(lockAfterSec = sec) } })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    ToggleRow(
                        "Masquer les montants", s.hideAmounts,
                        { v -> vm.update { it.copy(hideAmounts = v) } },
                        "Les valeurs financières s'affichent en •••• "
                    )
                    Spacer(Modifier.height(10.dp))
                    ToggleRow(
                        "Protéger l'aperçu et les captures", s.secureWindow,
                        { v -> vm.update { it.copy(secureWindow = v) } },
                        "S'applique au prochain lancement de l'application"
                    )
                }
            }
            item {
                OsCard {
                    Text("Rappels et sauvegardes", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(8.dp))
                    ToggleRow(
                        "Rappel quotidien", s.reminders,
                        { on ->
                            if (on && Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            vm.update { it.copy(reminders = on) }
                        },
                        "Tâches, échéances, anniversaires, garanties, habitudes, sans connexion"
                    )
                    if (s.reminders) {
                        Spacer(Modifier.height(10.dp))
                        Text("Heure du rappel", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                        Spacer(Modifier.height(8.dp))
                        ChipRow {
                            L.REMINDER_HOURS.forEach { h ->
                                Chip("$h h", s.reminderHour == h, { vm.update { it.copy(reminderHour = h) } })
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Sauvegardes automatiques", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                    Spacer(Modifier.height(8.dp))
                    ChipRow {
                        L.BACKUP_OPTIONS.forEach { (label, days) ->
                            Chip(label, s.autoBackupDays == days, { vm.update { it.copy(autoBackupDays = days) } })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Les 5 dernières sont gardées dans le dossier de l'application sur le téléphone. " +
                            "Pour une vraie sécurité, copiez de temps en temps une sauvegarde manuelle ailleurs.",
                        style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                    )
                }
            }
            item {
                OsCard {
                    Text("Tableau de bord", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Choisissez les blocs visibles et leur ordre.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                    Spacer(Modifier.height(8.dp))
                    order.forEachIndexed { i, id ->
                        val label = WIDGETS.firstOrNull { it.first == id }?.second ?: id
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                label, style = MaterialTheme.typography.bodyLarge,
                                color = if (id in off) Os.c.inkSoft else Os.c.ink, modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                enabled = i > 0,
                                onClick = {
                                    val m = order.toMutableList()
                                    m.add(i - 1, m.removeAt(i))
                                    vm.update { it.copy(widgetOrder = m.joinToString(",")) }
                                }
                            ) { Icon(Icons.Rounded.ArrowUpward, "Monter", tint = Os.c.inkSoft) }
                            IconButton(
                                enabled = i < order.size - 1,
                                onClick = {
                                    val m = order.toMutableList()
                                    m.add(i + 1, m.removeAt(i))
                                    vm.update { it.copy(widgetOrder = m.joinToString(",")) }
                                }
                            ) { Icon(Icons.Rounded.ArrowDownward, "Descendre", tint = Os.c.inkSoft) }
                            Switch(
                                checked = id !in off,
                                onCheckedChange = { on ->
                                    val next = if (on) off - id else off + id
                                    vm.update { it.copy(widgetOff = next.joinToString(",")) }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = Os.c.accent, checkedThumbColor = Os.c.onAccent)
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    "2027 OS · version finale · toutes vos données restent sur ce téléphone.",
                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                )
            }
        }
    }

    if (pinSheet != 0) PinSheet(vm, hasPin, pinSheet == 2, s.pinLength) { pinSheet = 0 }
}

@Composable
private fun PinSheet(vm: AppViewModel, hasPin: Boolean, removing: Boolean, currentLen: Int, onClose: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var len by remember { mutableStateOf(if (currentLen == 6) 6 else 4) }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    EditorSheet(
        title = when {
            removing -> "Retirer le code"
            hasPin -> "Changer le code"
            else -> "Définir un code"
        },
        onDismiss = onClose,
        saveLabel = if (removing) "Retirer le code" else "Enregistrer le code",
        saveEnabled = if (removing) current.isNotEmpty() else
            (!hasPin || current.isNotEmpty()) && pin.length == len && pin == pin2,
        onSave = {
            if ((removing || hasPin) && !vm.checkPin(current)) {
                error = "Le code actuel est incorrect."
            } else if (removing) {
                vm.removePin()
                onClose()
            } else {
                vm.setPin(pin)
                onClose()
            }
        }
    ) {
        if (removing || hasPin) PinInput(current, { current = it; error = null }, "Code actuel", 8)
        if (!removing) {
            ChipRow {
                Chip("4 chiffres", len == 4, { len = 4; pin = ""; pin2 = "" })
                Chip("6 chiffres", len == 6, { len = 6; pin = ""; pin2 = "" })
            }
            PinInput(pin, { pin = it }, "Nouveau code", len)
            PinInput(pin2, { pin2 = it }, "Confirmer le nouveau code", len)
            if (pin2.length == len && pin != pin2) {
                Text("Les deux codes ne correspondent pas.", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
            }
        }
        if (error != null) Text(error ?: "", style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
    }
}
