package edu.wordcontext.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

private enum class Tab(val route: String, val title: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Default.Home),
    STATS("stats", "Statistics", Icons.AutoMirrored.Filled.List),
    SETTINGS("settings", "Settings", Icons.Default.Settings)
}

@Composable fun WordContext(vm: StudyViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val state by vm.state.collectAsStateWithLifecycle()
    val notice by vm.notice.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(notice) { notice?.let { snackbar.showSnackbar(it); vm.dismiss() } }
    fun tab(target: String) {
        nav.navigate(target) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = false }
            launchSingleTop = true
        }
    }
    fun practise(review: Boolean) = vm.start(review) {
        nav.navigate("practice") { launchSingleTop = true }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (route != "practice") NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(route == item.route, { tab(item.route) },
                        icon = { Icon(item.icon, null) }, label = { Text(item.title) })
                }
            }
        },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp).heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("WordContext", fontFamily = FontFamily.Serif, style = MaterialTheme.typography.titleLarge)
                    if (route == "practice") TextButton(onClick = { nav.popBackStack() }) { Text("Close lesson") }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val data = state
            if (data == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else NavHost(nav, startDestination = "home") {
                composable("home") { Home(data, { practise(false) }, { tab("stats") }) }
                composable("stats") { Statistics(data, { practise(true) }) }
                composable("settings") { Settings(data.prefs, vm::level, vm::hints, vm::erase) }
                composable("practice") {
                    val lookup by vm.lookup.collectAsStateWithLifecycle()
                    DisposableEffect(Unit) { onDispose { vm.clearLookup() } }
                    Practice(data, lookup, vm::answer, vm::advance, vm::lookup, { tab("stats") }, { tab("home") })
                }
            }
        }
    }
}
