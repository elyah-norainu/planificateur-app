package com.planificateur.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.planificateur.app.ui.screens.DashboardScreen
import com.planificateur.app.ui.screens.DeadlinesScreen
import com.planificateur.app.ui.screens.PlanningScreen
import com.planificateur.app.ui.screens.SubjectsScreen
import com.planificateur.app.ui.screens.TaskEditScreen
import com.planificateur.app.ui.screens.TasksScreen
import com.planificateur.app.ui.theme.Glass
import com.planificateur.app.ui.theme.LocalDarkTheme
import com.planificateur.app.ui.theme.Ink
import com.planificateur.app.ui.theme.Violet
import com.planificateur.app.ui.theme.accentBrush

enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Dashboard("dashboard", "Accueil", Icons.Rounded.Home),
    Planning("planning", "Planning", Icons.Rounded.CalendarMonth),
    Tasks("tasks", "Tâches", Icons.Rounded.Checklist),
    Deadlines("deadlines", "Échéances", Icons.Rounded.Event),
    Subjects("subjects", "Matières", Icons.Rounded.School)
}

private const val TASK_EDIT = "task_edit/{taskId}?date={date}"
private fun taskEditRoute(id: Long, date: String? = null) =
    if (date == null) "task_edit/$id" else "task_edit/$id?date=$date"

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (Tab.entries.any { it.route == route }) {
                    GlassNavBar(current = route) { tab ->
                        nav.navigate(tab.route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        ) { pad ->
            val openTask: (Long) -> Unit = { nav.navigate(taskEditRoute(it)) }
            NavHost(nav, startDestination = Tab.Dashboard.route, modifier = Modifier.padding(pad)) {
                composable(Tab.Dashboard.route) { DashboardScreen(openTask) }
                composable(Tab.Planning.route) {
                    PlanningScreen(
                        onOpenTask = openTask,
                        onCreateTask = { d -> nav.navigate(taskEditRoute(-1L, d.toString())) }
                    )
                }
                composable(Tab.Tasks.route) { TasksScreen(openTask) }
                composable(Tab.Deadlines.route) { DeadlinesScreen(openTask) }
                composable(Tab.Subjects.route) { SubjectsScreen() }
                composable(
                    TASK_EDIT,
                    arguments = listOf(
                        navArgument("taskId") { type = NavType.LongType },
                        navArgument("date") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { TaskEditScreen(onClose = { nav.popBackStack() }) }
            }
        }
    }
}

/** Barre de navigation flottante en verre, avec lueur sur l'onglet actif. */
@Composable
private fun GlassNavBar(current: String?, onSelect: (Tab) -> Unit) {
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(32.dp)
    val fill = if (dark) Color(0xFF1A2147).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.82f)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, shape, ambientColor = Violet.copy(alpha = 0.35f), spotColor = Violet.copy(alpha = 0.35f))
                .clip(shape)
                .background(fill)
                .border(1.dp, Glass.border, shape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Tab.entries.forEach { tab -> NavItem(tab, selected = current == tab.route) { onSelect(tab) } }
        }
    }
}

@Composable
private fun RowScope.NavItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Onglet actif : cercle parfait lumineux autour de l'icône.
        Box(
            modifier = Modifier
                .size(46.dp)
                .then(if (selected) Modifier.shadow(12.dp, CircleShape, ambientColor = Glass.glow, spotColor = Glass.glow) else Modifier)
                .clip(CircleShape)
                .then(if (selected) Modifier.background(accentBrush) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(tab.icon, contentDescription = tab.label, tint = if (selected) Ink else cs.onSurfaceVariant)
        }
        Text(
            tab.label, fontSize = 10.sp, maxLines = 1, softWrap = false,
            color = if (selected) cs.onSurface else cs.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}
