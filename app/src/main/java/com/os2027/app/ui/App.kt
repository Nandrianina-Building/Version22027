package com.os2027.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import com.os2027.app.ui.components.GlassBackground
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.os2027.app.ui.screens.*
import com.os2027.app.ui.theme.AccentChoice
import com.os2027.app.ui.theme.LocalCurrency
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.LocalHide
import com.os2027.app.ui.theme.Os
import com.os2027.app.ui.theme.OsTheme
import kotlinx.coroutines.delay

@Composable
fun AppRoot(vm: AppViewModel, activity: FragmentActivity) {
    val s by vm.settings.collectAsState()
    val locked by vm.locked.collectAsState()
    val ctx = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (s.themeMode) {
        1 -> false
        2 -> true
        else -> systemDark
    }
    val accents = AccentChoice.values()
    val accent = accents[s.accent.coerceIn(0, accents.size - 1)]

    LaunchedEffect(Unit) {
        vm.messages.collect { Toast.makeText(ctx, it, Toast.LENGTH_LONG).show() }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            vm.checkInactivity()
        }
    }

    OsTheme(dark, accent) {
        val view = LocalView.current
        SideEffect {
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
        CompositionLocalProvider(
            LocalDateFmt provides s.dateFormat,
            LocalCurrency provides s.currency,
            LocalHide provides s.hideAmounts
        ) {
            GlassBackground(Modifier.fillMaxSize()) {
                if (!s.onboarded) OnboardingScreen(vm) else MainShell(vm)
                if (locked && s.onboarded) LockScreen(vm, activity)
            }
        }
    }
}

@Composable
private fun MainShell(vm: AppViewModel) {
    var tab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var page by rememberSaveable { mutableStateOf<AppPage?>(null) }

    BackHandler(enabled = page != null) { page = null }
    BackHandler(enabled = page == null && tab != AppTab.Home) { tab = AppTab.Home }

    var moduleKey by rememberSaveable { mutableStateOf("") }
    val back: () -> Unit = { page = null }
    val open: (AppPage) -> Unit = { page = it }
    val goTab: (AppTab) -> Unit = { page = null; tab = it }
    val openModule: (String) -> Unit = { moduleKey = it; page = AppPage.Module }
    val current = page

    if (current != null) {
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            when (current) {
                AppPage.Notes -> NotesScreen(vm, back)
                AppPage.Journal -> JournalScreen(vm, back)
                AppPage.Goals -> GoalsScreen(vm, back)
                AppPage.Projects -> ProjectsScreen(vm, back)
                AppPage.Finance -> FinanceScreen(vm, back)
                AppPage.Documents -> DocumentsScreen(vm, back)
                AppPage.Search -> SearchScreen(vm, back, open, goTab, openModule)
                AppPage.Module -> ModuleScreen(vm, moduleKey, back)
                AppPage.Habits -> HabitsScreen(vm, back)
                AppPage.Briefing -> BriefingScreen(vm, back)
                AppPage.Review -> ReviewScreen(vm, back, open, openModule)
                AppPage.Timeline -> TimelineScreen(vm, back)
                AppPage.Backup -> BackupScreen(vm, back)
                AppPage.Settings -> SettingsScreen(vm, back)
            }
        }
    } else {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { FloatingNav(tab) { tab = it } }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                when (tab) {
                    AppTab.Home -> HomeScreen(vm, open, goTab, openModule)
                    AppTab.Tasks -> TasksScreen(vm)
                    AppTab.Calendar -> CalendarScreen(vm)
                    AppTab.Insights -> InsightsScreen(vm)
                    AppTab.Profile -> ProfileScreen(vm, open, openModule)
                }
            }
        }
    }
}

@Composable
private fun FloatingNav(tab: AppTab, onTab: (AppTab) -> Unit) {
    val items: List<Triple<AppTab, ImageVector, String>> = listOf(
        Triple(AppTab.Home, Icons.Rounded.Home, "Accueil"),
        Triple(AppTab.Tasks, Icons.Rounded.TaskAlt, "Tâches"),
        Triple(AppTab.Calendar, Icons.Rounded.CalendarMonth, "Agenda"),
        Triple(AppTab.Insights, Icons.Rounded.Insights, "Bilan"),
        Triple(AppTab.Profile, Icons.Rounded.Person, "Profil")
    )
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (t, icon, label) ->
            if (tab == t) {
                Row(
                    Modifier.shadow(6.dp, RoundedCornerShape(50)).clip(RoundedCornerShape(50)).background(Os.c.solid),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(Os.c.ink).clickable { onTab(t) },
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, label, tint = Os.c.solid) }
                    Text(
                        label, style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
                        modifier = Modifier.padding(start = 8.dp, end = 12.dp), maxLines = 1
                    )
                }
            } else {
                Box(
                    Modifier.size(46.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(Os.c.solid).clickable { onTab(t) },
                    contentAlignment = Alignment.Center
                ) { Icon(icon, label, tint = Os.c.inkSoft) }
            }
        }
    }
}
