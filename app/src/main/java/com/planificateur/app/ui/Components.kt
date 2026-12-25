@file:OptIn(ExperimentalMaterial3Api::class)

package com.planificateur.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import com.planificateur.app.ui.theme.LocalDarkTheme
import com.planificateur.app.ui.theme.LocalThemeController
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.planificateur.app.R
import com.planificateur.app.data.Priority
import com.planificateur.app.data.Status
import com.planificateur.app.data.TaskWithSubject
import com.planificateur.app.ui.theme.AccentStart
import com.planificateur.app.ui.theme.Glass
import com.planificateur.app.ui.theme.Ink
import com.planificateur.app.ui.theme.Violet
import com.planificateur.app.ui.theme.accentBrush
import com.planificateur.app.ui.theme.AccentEnd
import com.planificateur.app.ui.theme.heroBrush
import java.time.LocalDate

val FieldShape = RoundedCornerShape(20.dp)
val CardShape = RoundedCornerShape(28.dp)

// ---------------------------------------------------------------- Fond

/** Fond dégradé avec deux halos lumineux flous : base du style « verre ». */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val dark = LocalDarkTheme.current
    val base = if (dark) {
        listOf(Color(0xFF0A0E22), Color(0xFF121838), Color(0xFF0A0E22))
    } else {
        listOf(Color(0xFFF8F9FF), Color(0xFFEDF0FD), Color(0xFFFFF4EC))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(base))
            .drawBehind {
                val c1 = Offset(size.width * 0.95f, size.height * 0.05f)
                val r1 = size.width * 0.9f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Violet.copy(alpha = if (dark) 0.45f else 0.20f), Color.Transparent),
                        center = c1, radius = r1
                    ),
                    radius = r1, center = c1
                )
                val c2 = Offset(size.width * 0.05f, size.height * 0.95f)
                val r2 = size.width * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AccentEnd.copy(alpha = if (dark) 0.18f else 0.22f), Color.Transparent),
                        center = c2, radius = r2
                    ),
                    radius = r2, center = c2
                )
            }
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

// ---------------------------------------------------------------- Logo

@Composable
fun AppLogo(size: Dp = 44.dp) {
    val shape = RoundedCornerShape(size * 0.32f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(12.dp, shape, ambientColor = Violet, spotColor = Violet)
            .clip(shape)
            .background(heroBrush),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "Logo Planificateur",
            modifier = Modifier.requiredSize(size * 1.55f)
        )
    }
}

@Composable
fun SubjectBadge(name: String, size: Dp = 44.dp) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(heroBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(name.trim().take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------- Barres

@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.ExtraBold) },
        navigationIcon = {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
            }
        },
        actions = {
            actions()
            ThemeToggleButton()
            Spacer(Modifier.width(8.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = cs.onBackground,
            navigationIconContentColor = cs.onBackground,
            actionIconContentColor = cs.onBackground
        )
    )
}

@Composable
fun GlassHeader(title: String, subtitle: String? = null, showLogo: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showLogo) {
            AppLogo(48.dp)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        ThemeToggleButton()
    }
}

/** Écran d'un onglet : en-tête transparent + contenu. La barre du bas est gérée par AppNav. */
@Composable
fun TabScaffold(
    title: String,
    fab: @Composable () -> Unit = {},
    subtitle: String? = null,
    showLogo: Boolean = false,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = { GlassHeader(title, subtitle, showLogo) },
        floatingActionButton = fab,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        content = content
    )
}

/** Bouton rond clair / sombre, en haut à droite. */
@Composable
fun ThemeToggleButton() {
    val ctrl = LocalThemeController.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Glass.fill)
            .border(1.dp, Glass.border, CircleShape)
            .clickable(onClick = ctrl.toggle),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (ctrl.dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (ctrl.dark) "Passer en mode clair" else "Passer en mode sombre",
            tint = if (ctrl.dark) AccentStart else Violet
        )
    }
}

// ---------------------------------------------------------------- Boutons lumineux

@Composable
fun GlowButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .shadow(16.dp, shape, ambientColor = Glass.glow, spotColor = Glass.glow)
            .clip(shape)
            .background(accentBrush)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddFab(text: String, onClick: () -> Unit) {
    GlowButton(text = text, onClick = onClick, icon = Icons.Rounded.Add)
}

// ---------------------------------------------------------------- Cartes et éléments

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = Glass.fill,
    border: BorderStroke? = BorderStroke(1.dp, Glass.border),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = CardShape, colors = colors, elevation = elevation, border = border, content = content)
    } else {
        Card(modifier = modifier, shape = CardShape, colors = colors, elevation = elevation, border = border, content = content)
    }
}

@Composable
fun AppProgress(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    ) {
        if (progress > 0f) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(accentBrush)
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, color: Color = MaterialTheme.colorScheme.onBackground) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
}

@Composable
fun EmptyState(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(72.dp).clip(CircleShape).background(Glass.fill).border(1.dp, Glass.border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(14.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun ConfirmDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = CardShape,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Supprimer", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) { Text("Annuler") }
        }
    )
}

// ---------------------------------------------------------------- Champs et filtres

@Composable
fun glassFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Glass.fill,
    unfocusedContainerColor = Glass.fill,
    errorContainerColor = Glass.fill,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
)

@Composable
fun glassSegmentColors(): SegmentedButtonColors = SegmentedButtonDefaults.colors(
    activeContainerColor = AccentStart,
    activeContentColor = Ink,
    activeBorderColor = AccentStart,
    inactiveContainerColor = Glass.fill,
    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant
)

@Composable
fun <T> DropdownChip(label: String, active: Boolean, options: List<Pair<String, T>>, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = active,
            onClick = { open = true },
            label = { Text(label) },
            shape = RoundedCornerShape(50),
            trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = Glass.fill,
                selectedContainerColor = AccentStart,
                selectedLabelColor = Ink,
                selectedTrailingIconColor = Ink
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (text, value) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; onSelect(value) })
            }
        }
    }
}

@Composable
fun FieldButton(label: String, value: String, modifier: Modifier = Modifier, error: String? = null, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            shape = FieldShape,
            border = BorderStroke(1.dp, if (error != null) cs.error else cs.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Glass.fill, contentColor = cs.onSurface)
        ) { Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        if (error != null) Text(error, style = MaterialTheme.typography.labelSmall, color = cs.error)
    }
}

@Composable
fun DatePickerDialogCompat(initial: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial.toPickerMillis())
    val textColors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(colors = textColors, onClick = {
                state.selectedDateMillis?.let { onPick(it.fromPickerMillis()) }
                onDismiss()
            }) { Text("OK", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss, colors = textColors) { Text("Annuler") } }
    ) { DatePicker(state = state) }
}

// ---------------------------------------------------------------- Carte de tâche

@Composable
fun priorityColor(p: Priority): Color = when (p) {
    Priority.HIGH -> MaterialTheme.colorScheme.error
    Priority.MEDIUM -> MaterialTheme.colorScheme.primary
    Priority.LOW -> MaterialTheme.colorScheme.outline
}

@Composable
fun TaskCard(item: TaskWithSubject, onClick: () -> Unit, onStatus: (Status) -> Unit, onDelete: () -> Unit) {
    val t = item.task
    val cs = MaterialTheme.colorScheme
    val overdue = t.isOverdue()
    val meta = if (overdue) cs.error else cs.onSurfaceVariant
    val barColor = priorityColor(t.priority)
    var menu by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }

    AppCard(Modifier.fillMaxWidth(), onClick) {
        Row(
            Modifier.drawBehind {
                // Barre de priorité à gauche
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(16.dp.toPx(), 16.dp.toPx()),
                    size = Size(5.dp.toPx(), (size.height - 32.dp.toPx()).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
        ) {
            Column(Modifier.weight(1f).padding(start = 33.dp, top = 14.dp, bottom = 14.dp)) {
                Text(
                    t.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (t.status == Status.DONE) TextDecoration.LineThrough else null,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${item.subject.name} · " + (t.plannedDate?.let { "Planifiée : ${it.short()}" } ?: "Non planifiée"),
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Event, null, Modifier.size(16.dp), tint = meta)
                    Spacer(Modifier.width(4.dp))
                    Text(t.dueDate.short(), style = MaterialTheme.typography.labelMedium, color = meta)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Rounded.Schedule, null, Modifier.size(16.dp), tint = cs.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(t.estimatedMinutes.asDuration(), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                }
                if (overdue) {
                    Spacer(Modifier.height(6.dp))
                    Surface(color = cs.errorContainer, shape = RoundedCornerShape(50)) {
                        Text(
                            "En retard",
                            Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = cs.onErrorContainer
                        )
                    }
                }
            }
            Column(Modifier.padding(end = 8.dp, top = 8.dp), horizontalAlignment = Alignment.End) {
                Box {
                    AssistChip(
                        onClick = { menu = true },
                        label = { Text(t.status.label) },
                        shape = RoundedCornerShape(50),
                        trailingIcon = { Icon(Icons.Rounded.ExpandMore, null, Modifier.size(16.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = when (t.status) {
                                Status.DONE -> cs.primaryContainer
                                Status.IN_PROGRESS -> cs.secondaryContainer
                                Status.TODO -> cs.surfaceVariant
                            },
                            labelColor = cs.onSurface,
                            trailingIconContentColor = cs.onSurface
                        ),
                        border = null
                    )
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        Status.entries.forEach { s ->
                            DropdownMenuItem(text = { Text(s.label) }, onClick = { menu = false; onStatus(s) })
                        }
                    }
                }
                IconButton(onClick = { confirm = true }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer la tâche", tint = cs.onSurfaceVariant)
                }
            }
        }
    }

    if (confirm) ConfirmDialog(
        title = "Supprimer la tâche ?",
        text = "« ${t.title} » sera supprimée définitivement.",
        onConfirm = { confirm = false; onDelete() },
        onDismiss = { confirm = false }
    )
}
