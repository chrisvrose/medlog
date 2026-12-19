package me.kekvrose.medlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import me.kekvrose.medlog.data.ExportRepository
import me.kekvrose.medlog.data.MedlogDatabase
import me.kekvrose.medlog.ui.AddEditCaseScreen
import me.kekvrose.medlog.ui.CaseViewModel
import me.kekvrose.medlog.ui.LogScreen
import me.kekvrose.medlog.ui.SettingsScreen
import me.kekvrose.medlog.ui.TagsScreen
import me.kekvrose.medlog.ui.theme.MedlogTheme
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedlogTheme {
                MedlogApp()
            }
        }
    }
}

enum class TopLevelDestination(
    val label: String,
    val icon: ImageVector,
) {
    LOG("Log", Icons.Default.Home),
    TAGS("Tags", Icons.AutoMirrored.Filled.List),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun MedlogApp() {
    val caseViewModel: CaseViewModel = viewModel(factory = CaseViewModel.Factory)
    var currentTab by rememberSaveable { mutableStateOf(TopLevelDestination.LOG) }
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val exportRepository = remember(context) {
        ExportRepository(MedlogDatabase.getInstance(context).caseDao())
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { dest ->
                item(
                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                    label = { Text(dest.label) },
                    selected = currentTab == dest,
                    onClick = {
                        currentTab = dest
                        // Pop any detail screens when switching tabs
                        navController.popBackStack(navController.graph.startDestinationId, false)
                    }
                )
            }
        }
    ) {
        NavHost(navController = navController, startDestination = "log") {
            composable("log") {
                LogScreen(
                    viewModel = caseViewModel,
                    onAddCase = { navController.navigate("add_edit") },
                    onEditCase = { id -> navController.navigate("add_edit/${id}") },
                )
            }
            composable("tags") {
                TagsScreen(
                    viewModel = caseViewModel,
                    onTagClick = { tag ->
                        caseViewModel.setTagFilter(tag)
                        currentTab = TopLevelDestination.LOG
                        navController.navigate("log") {
                            popUpTo("log") { inclusive = true }
                        }
                    }
                )
            }
            composable("add_edit") {
                AddEditCaseScreen(
                    caseId = null,
                    viewModel = caseViewModel,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "add_edit/{caseId}",
                arguments = listOf(navArgument("caseId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("caseId")
                    ?.let { UUID.fromString(it) }
                AddEditCaseScreen(
                    caseId = id,
                    viewModel = caseViewModel,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "settings"
            ) {
                SettingsScreen(
                    onExportJson = { exportRepository.exportAllCasesToJson(context) }
                )
            }
        }
    }

    // Keep NavController in sync with selected tab
    androidx.compose.runtime.LaunchedEffect(currentTab) {
        val route = currentTab.name.lowercase()
        if (navController.currentDestination?.route != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
}
