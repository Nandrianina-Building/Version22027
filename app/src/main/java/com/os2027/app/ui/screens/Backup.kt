package com.os2027.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.theme.Os
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun BackupScreen(vm: AppViewModel, onBack: () -> Unit) {
    val tasks by vm.tasks.collectAsState()
    val notes by vm.notes.collectAsState()
    val docs by vm.docs.collectAsState()
    val tx by vm.tx.collectAsState()
    val goals by vm.goals.collectAsState()
    val journal by vm.journal.collectAsState()
    val projects by vm.projects.collectAsState()
    val events by vm.events.collectAsState()
    var pending by remember { mutableStateOf<Uri?>(null) }

    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) vm.createBackup(uri)
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pending = uri
    }
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportCsv(uri)
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("Sauvegarde", "Vos données restent entre vos mains", onBack)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OsCard {
                    Text("Contenu actuel", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${tasks.size} tâches · ${events.size} événements · ${goals.size} objectifs · ${projects.size} projets · " +
                            "${journal.size} entrées de journal · ${notes.size} notes · ${tx.size} transactions · ${docs.size} documents",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                }
            }
            item {
                OsCard {
                    Text("Créer une sauvegarde", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Un seul fichier .zip avec toute la base de données et vos documents. " +
                            "Gardez-le sur un autre support (carte SD, ordinateur, cloud de votre choix) : " +
                            "c'est aussi le moyen de transférer vos données vers un autre téléphone.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                    Spacer(Modifier.height(14.dp))
                    AppButton("Créer la sauvegarde", {
                        vm.externalLaunch = true
                        create.launch("os2027-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".zip")
                    }, Modifier.fillMaxWidth())
                }
            }
            item {
                OsCard {
                    Text("Restaurer une sauvegarde", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "L'intégrité du fichier est vérifiée avant tout. Vos données actuelles sont remplacées ; " +
                            "une copie de sécurité de la base précédente est conservée sur le téléphone. " +
                            "L'application redémarre ensuite.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                    Spacer(Modifier.height(14.dp))
                    AppButton("Choisir un fichier…", {
                        vm.externalLaunch = true
                        restore.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                    }, Modifier.fillMaxWidth())
                }
            }
            item {
                OsCard {
                    Text("Exporter les transactions", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Fichier CSV lisible dans Excel ou Google Sheets.",
                        style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                    )
                    Spacer(Modifier.height(10.dp))
                    GhostButton("Exporter en CSV", {
                        vm.externalLaunch = true
                        csv.launch("transactions-2027os.csv")
                    })
                }
            }
        }
    }

    pending?.let { uri ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Remplacer vos données ?") },
            text = { Text("Les données actuelles seront remplacées par celles de la sauvegarde. L'application va redémarrer.") },
            confirmButton = {
                TextButton(onClick = { pending = null; vm.restoreBackup(uri) }) { Text("Restaurer", color = Os.c.bad) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Annuler") } }
        )
    }
}
