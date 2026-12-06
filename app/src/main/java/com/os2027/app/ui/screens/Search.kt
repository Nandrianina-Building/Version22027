package com.os2027.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.Hit
import com.os2027.app.ui.components.EmptyState
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.Pill
import com.os2027.app.ui.theme.Os
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (AppPage) -> Unit, onTab: (AppTab) -> Unit, onModule: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<Hit>>(emptyList()) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(q) {
        delay(250)
        hits = vm.search(q)
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("Recherche", "Tâches, notes, projets, documents, journal…", onBack)
        Column(Modifier.padding(horizontal = 20.dp)) {
            Field(q, { q = it }, "Que cherchez-vous ?", Modifier.focusRequester(focus))
        }
        if (q.isNotBlank() && hits.isEmpty()) {
            EmptyState("Aucun résultat", "Essayez un autre mot, ou une partie du mot.", Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(hits) { _, h ->
                    OsCard(onClick = {
                        if (h.module != null) onModule(h.module) else {
                            h.page?.let(onOpen)
                            h.tab?.let(onTab)
                        }
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill(h.kind, Os.c.accent)
                            Spacer(Modifier.width(10.dp))
                            Text(h.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                        }
                        if (h.detail.isNotBlank()) {
                            Text(
                                h.detail, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft,
                                maxLines = 2, modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
