@file:OptIn(ExperimentalMaterial3Api::class)

package com.os2027.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.os2027.app.ui.theme.LocalCurrency
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.LocalHide
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import com.os2027.app.util.Money

// ---------------------------------------------------------------- Structure

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            SquareIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Retour", onBack, Modifier.padding(end = 10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
            }
        }
        actions()
    }
}

@Composable
fun OsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    container: Color = Os.c.surface,
    border: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier.fillMaxWidth().clip(shape).background(container)
    if (border) m = m.border(BorderStroke(1.dp, Os.c.outline), shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = Os.c.inkSoft,
        modifier = modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
fun EmptyState(
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Os.c.ink, textAlign = TextAlign.Center)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(8.dp))
            AppButton(actionLabel, onAction)
        }
    }
}

// ---------------------------------------------------------------- Boutons et puces

@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Os.c.accent,
            contentColor = Os.c.onAccent,
            disabledContainerColor = Os.c.surfaceHigh,
            disabledContentColor = Os.c.inkSoft
        )
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, danger: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (danger) Os.c.bad else Os.c.ink,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    )
}

@Composable
fun AddFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = Os.c.accent,
        contentColor = Os.c.onAccent,
        shape = CircleShape
    ) { Icon(Icons.Rounded.Add, "Ajouter") }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Os.c.onAccent else Os.c.ink,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Os.c.accent else Os.c.surface)
            .border(1.dp, if (selected) Os.c.accent else Os.c.line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@Composable
fun ChipRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun CheckDot(done: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (done) Os.c.accent else Color.Transparent)
            .border(2.dp, if (done) Os.c.accent else Os.c.inkSoft.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (done) Icon(Icons.Rounded.Check, null, tint = Os.c.onAccent, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, hint: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
            if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Os.c.accent, checkedThumbColor = Os.c.onAccent)
        )
    }
}

// ---------------------------------------------------------------- Champs

@Composable
fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboard: KeyboardType = KeyboardType.Text,
    capitalize: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboard,
            capitalization = if (capitalize) KeyboardCapitalization.Sentences else KeyboardCapitalization.None
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Os.c.ink,
            unfocusedBorderColor = Os.c.line,
            focusedLabelColor = Os.c.ink,
            cursorColor = Os.c.accent,
            focusedTextColor = Os.c.ink,
            unfocusedTextColor = Os.c.ink
        )
    )
}

@Composable
private fun PickerBox(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit, trailing: @Composable () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, Os.c.line, shape)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink)
        }
        trailing()
    }
}

@Composable
fun DateField(label: String, day: Long?, onChange: (Long?) -> Unit, allowClear: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    val fmt = LocalDateFmt.current
    PickerBox(
        label = label,
        value = if (day == null) "Non définie" else D.fmt(day, fmt),
        onClick = { open = true }
    ) {
        if (day != null && allowClear) {
            IconButton(onClick = { onChange(null) }) { Icon(Icons.Rounded.Close, "Effacer", tint = Os.c.inkSoft) }
        } else {
            Icon(Icons.Rounded.Event, null, tint = Os.c.inkSoft, modifier = Modifier.padding(end = 8.dp))
        }
    }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = D.dayToMillis(day ?: D.today()))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onChange(D.millisToDay(it)) }
                    open = false
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Annuler") } }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun PickerField(label: String, options: List<Pair<Long, String>>, selected: Long?, onSelect: (Long?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second ?: "Aucun"
    Box {
        PickerBox(label = label, value = current, onClick = { open = true }) {
            Icon(Icons.Rounded.ArrowDropDown, null, tint = Os.c.inkSoft, modifier = Modifier.padding(end = 8.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Aucun") }, onClick = { onSelect(null); open = false })
            options.forEach { (id, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { onSelect(id); open = false })
            }
        }
    }
}

// ---------------------------------------------------------------- Feuille d'édition

@Composable
fun EditorSheet(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    saveLabel: String = "Enregistrer",
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var confirm by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Os.c.solid,
        contentColor = Os.c.ink
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Os.c.ink)
            content()
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppButton(saveLabel, onSave, Modifier.weight(1f), enabled = saveEnabled)
                if (onDelete != null) {
                    Spacer(Modifier.width(8.dp))
                    GhostButton("Supprimer", { confirm = true }, danger = true)
                }
            }
        }
    }
    if (confirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Supprimer définitivement ?") },
            text = { Text("Cette action ne peut pas être annulée.") },
            confirmButton = {
                TextButton(onClick = { confirm = false; onDelete() }) { Text("Supprimer", color = Os.c.bad) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Annuler") } }
        )
    }
}

// ---------------------------------------------------------------- Graphiques

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = Os.c.accent, height: Dp = 8.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Os.c.surfaceHigh)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

@Composable
fun Ring(
    progress: Float,
    diameter: Dp,
    stroke: Dp,
    track: Color,
    color: Color,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w / 2f
            val area = Size(this.size.width - w, this.size.height - w)
            drawArc(
                color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = area, style = Stroke(width = w)
            )
            drawArc(
                color = color, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                topLeft = Offset(inset, inset), size = area, style = Stroke(width = w, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

@Composable
fun BarChart(
    series: List<List<Float>>,
    colors: List<Color>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp
) {
    if (labels.isEmpty() || series.isEmpty()) return
    val max = (series.flatten().maxOrNull() ?: 0f).coerceAtLeast(1f)
    val n = labels.size
    val baseline = Os.c.line
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val groupW = this.size.width / n
            val barW = (groupW * 0.64f) / series.size
            drawRoundRect(
                color = baseline, topLeft = Offset(0f, this.size.height - 2f),
                size = Size(this.size.width, 2f), cornerRadius = CornerRadius(1f, 1f)
            )
            series.forEachIndexed { si, values ->
                values.forEachIndexed { i, v ->
                    if (v > 0f) {
                        val h = ((v / max) * (this.size.height - 4f)).coerceAtLeast(4f)
                        val x = i * groupW + groupW * 0.18f + si * barW
                        drawRoundRect(
                            color = colors[si], topLeft = Offset(x, this.size.height - 2f - h),
                            size = Size(barW - 3f, h), cornerRadius = CornerRadius(7f, 7f)
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            labels.forEach {
                Text(
                    it, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Montants

@Composable
fun moneyFormatter(): (Long) -> String {
    val currency = LocalCurrency.current
    val hide = LocalHide.current
    return { cents -> if (hide) "•••• $currency" else Money.format(cents, currency) }
}

// ---------------------------------------------------------------- Verre et ciel

/** Fond uni gris clair (ou presque noir en mode sombre). */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    Box(modifier.background(Os.c.bg)) { content() }
}

/** Grande carte blanche arrondie. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    OsCard(modifier = modifier, content = content)
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = Os.c.ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Os.c.surface)
            .border(1.dp, Os.c.outline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp)
    )
}

/** Bouton rond avec icône et libellé dessous (raccourcis). */
@Composable
fun CircleAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier.width(76.dp).clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(58.dp).clip(CircleShape).background(Os.c.surface).border(1.dp, Os.c.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, label, tint = Os.c.ink) }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Os.c.ink, textAlign = TextAlign.Center, maxLines = 2)
    }
}

// ---------------------------------------------------------------- Style « tableau de bord financier »

fun pct(current: Double, previous: Double): Double? =
    if (previous <= 0.0) null else (current - previous) / previous * 100.0

@Composable
fun SquareIconButton(icon: ImageVector, desc: String, onClick: () -> Unit, modifier: Modifier = Modifier, badge: Boolean = false) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.size(44.dp).clip(shape).background(Os.c.surface).border(1.dp, Os.c.outline, shape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = Os.c.ink, modifier = Modifier.size(22.dp))
        if (badge) {
            Box(Modifier.align(Alignment.TopEnd).padding(10.dp).size(8.dp).clip(CircleShape).background(Os.c.bad))
        }
    }
}

@Composable
fun IconChip(icon: ImageVector) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.size(38.dp).clip(shape).background(Os.c.surface).border(1.dp, Os.c.line, shape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = Os.c.ink, modifier = Modifier.size(20.dp)) }
}

@Composable
fun TrendPill(delta: Double, suffix: String, goodWhenUp: Boolean = true) {
    val up = delta >= 0
    val color = if (up == goodWhenUp) Os.c.good else Os.c.bad
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
            Icon(
                if (up) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward, null,
                tint = Color.White, modifier = Modifier.size(11.dp)
            )
        }
        Spacer(Modifier.width(5.dp))
        Text(String.format(Locale.FRANCE, "%.1f%%", abs(delta)), style = MaterialTheme.typography.labelMedium, color = color)
        Spacer(Modifier.width(8.dp))
        Text(suffix, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1)
    }
}

@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    delta: Double? = null,
    suffix: String = "",
    goodWhenUp: Boolean = true,
    note: String? = null,
    onClick: (() -> Unit)? = null
) {
    OsCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(icon)
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft, maxLines = 2, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Os.c.ink, maxLines = 1)
        Spacer(Modifier.height(8.dp))
        if (delta != null) {
            TrendPill(delta, suffix, goodWhenUp)
        } else if (note != null) {
            Text(note, style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
        }
    }
}

@Composable
fun PeriodPill(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Box {
        Row(
            Modifier.clip(shape).border(1.dp, Os.c.line, shape).clickable { open = true }
                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(options[selected], style = MaterialTheme.typography.labelLarge, color = Os.c.ink)
            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Os.c.ink, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(i); open = false })
            }
        }
    }
}

/** Barre de progression épaisse sur fond rayé, comme la limite de dépenses mensuelle. */
@Composable
fun StripedBar(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 24.dp) {
    val stripe = Os.c.line
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(Os.c.surfaceHigh)) {
        Canvas(Modifier.fillMaxSize()) {
            val h = this.size.height
            var x = -h
            while (x < this.size.width) {
                drawLine(stripe, Offset(x, h), Offset(x + h, 0f), strokeWidth = 2f)
                x += 12f
            }
        }
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}

/** Jauge en arc (score sur 100). */
@Composable
fun Gauge(progress: Float, color: Color, label: String, value: String, modifier: Modifier = Modifier) {
    val track = Os.c.surfaceHigh
    Box(modifier.fillMaxWidth().height(176.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(250.dp, 176.dp)) {
            val stroke = 34.dp.toPx()
            val d = this.size.width - stroke
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            val arc = Size(d, d)
            drawArc(track, 160f, 220f, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) {
                drawArc(color, 160f, 220f * progress.coerceIn(0f, 1f), false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Column(Modifier.padding(top = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
        }
    }
}

private fun niceMax(v: Float): Float {
    if (v <= 0f) return 4f
    val mag = 10f.pow(floor(log10(v.toDouble())).toFloat())
    val n = v / mag
    val nice = when {
        n <= 1f -> 1f
        n <= 2f -> 2f
        n <= 4f -> 4f
        n <= 8f -> 8f
        else -> 10f
    }
    return nice * mag
}

private fun axisLabel(v: Float): String = when {
    v >= 1_000_000f -> String.format(Locale.FRANCE, "%.1fM", v / 1_000_000f)
    v >= 1000f -> (v / 1000f).roundToInt().toString() + "k"
    else -> v.roundToInt().toString()
}

/** Courbes lissées avec axe, grille pointillée et infobulle sur le point sélectionné (toucher ou glisser). */
@Composable
fun SmoothLineChart(
    series: List<List<Float>>,
    colors: List<Color>,
    xLabels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tooltip: (Int) -> String,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp
) {
    val n = xLabels.size
    if (n < 2 || series.isEmpty()) return
    val maxV = niceMax(series.flatten().maxOrNull() ?: 0f)
    val sel = selected.coerceIn(0, n - 1)
    val grid = Os.c.line
    val ink = Os.c.ink
    val tipBg = Os.c.ink
    val tipFg = Os.c.solid
    fun yOf(v: Float, h: Float): Float = h - (v / maxV) * h * 0.92f - h * 0.04f

    Row(modifier.fillMaxWidth()) {
        Column(Modifier.height(height).padding(end = 8.dp), verticalArrangement = Arrangement.SpaceBetween) {
            for (i in 4 downTo 0) {
                Text(axisLabel(maxV * i / 4f), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
            }
        }
        Column(Modifier.weight(1f)) {
            BoxWithConstraints(Modifier.fillMaxWidth().height(height)) {
                val w = maxWidth
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(n) {
                            detectTapGestures { o -> onSelect((o.x / size.width * (n - 1)).roundToInt().coerceIn(0, n - 1)) }
                        }
                        .pointerInput(n) {
                            detectHorizontalDragGestures { change, _ ->
                                onSelect((change.position.x / size.width * (n - 1)).roundToInt().coerceIn(0, n - 1))
                            }
                        }
                ) {
                    val cw = this.size.width
                    val ch = this.size.height
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..4) {
                        val y = ch * i / 4f
                        drawLine(grid, Offset(0f, y), Offset(cw, y), strokeWidth = 1f, pathEffect = dash)
                    }
                    series.forEachIndexed { si, vals ->
                        val pts = vals.mapIndexed { i, v -> Offset(cw * i / (n - 1).toFloat(), yOf(v, ch)) }
                        val path = Path()
                        path.moveTo(pts[0].x, pts[0].y)
                        for (i in 1 until pts.size) {
                            val a = pts[i - 1]
                            val b = pts[i]
                            val mx = (a.x + b.x) / 2f
                            path.cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                        }
                        if (si == 0) {
                            val fill = Path()
                            fill.addPath(path)
                            fill.lineTo(cw, ch)
                            fill.lineTo(0f, ch)
                            fill.close()
                            drawPath(fill, Brush.verticalGradient(listOf(colors[si].copy(alpha = 0.16f), Color.Transparent)))
                        }
                        drawPath(path, colors[si], style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                    }
                    val sx = cw * sel / (n - 1).toFloat()
                    drawLine(ink.copy(alpha = 0.35f), Offset(sx, 0f), Offset(sx, ch), strokeWidth = 2f, pathEffect = dash)
                    series.forEachIndexed { si, vals ->
                        val y = yOf(vals[sel], ch)
                        drawCircle(Color.White, 7.dp.toPx(), Offset(sx, y))
                        drawCircle(colors[si], 5.dp.toPx(), Offset(sx, y))
                    }
                }
                val top = series.maxOf { it[sel] }
                val tipY = (height * (1f - (top / maxV) * 0.92f - 0.04f) - 52.dp).coerceAtLeast(0.dp)
                val tipX = (w * (sel / (n - 1).toFloat()) - 55.dp).coerceIn(0.dp, (w - 110.dp).coerceAtLeast(0.dp))
                Text(
                    tooltip(sel),
                    style = MaterialTheme.typography.labelSmall,
                    color = tipFg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset(x = tipX, y = tipY)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tipBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                xLabels.forEach {
                    Text(
                        it, Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft, maxLines = 1
                    )
                }
            }
        }
    }
}
