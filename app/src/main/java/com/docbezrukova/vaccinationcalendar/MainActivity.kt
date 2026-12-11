package com.docbezrukova.vaccinationcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.docbezrukova.vaccinationcalendar.ui.AppScreen
import com.docbezrukova.vaccinationcalendar.ui.AppViewModel
import com.docbezrukova.vaccinationcalendar.ui.screens.EditorScreen
import com.docbezrukova.vaccinationcalendar.ui.screens.ExportScreen
import com.docbezrukova.vaccinationcalendar.ui.screens.HistoryScreen
import com.docbezrukova.vaccinationcalendar.ui.screens.HomeScreen
import com.docbezrukova.vaccinationcalendar.ui.screens.WizardScreen
import com.docbezrukova.vaccinationcalendar.ui.theme.AppColors
import com.docbezrukova.vaccinationcalendar.ui.theme.VaccinationCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VaccinationCalendarTheme {
                val vm: AppViewModel = viewModel()
                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(vm.snackbarMessage) {
                    val msg = vm.snackbarMessage
                    if (msg != null) {
                        snackbarHostState.showSnackbar(msg)
                        vm.clearToast()
                    }
                }

                val importLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        }.getOrNull()?.let { html ->
                            vm.importHtmlContent(html)
                        } ?: vm.showToast("Не удалось прочитать файл")
                    }
                }

                Scaffold(
                    containerColor = AppColors.Bg,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = AppColors.Card,
                            contentColor = AppColors.Ink
                        ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.Ink,
                                selectedTextColor = AppColors.Ink,
                                indicatorColor = AppColors.SurfaceAlt,
                                unselectedIconColor = AppColors.InkSoft,
                                unselectedTextColor = AppColors.InkSoft
                            )
                            NavigationBarItem(
                                selected = vm.currentScreen == AppScreen.HOME,
                                onClick = { vm.navigateTo(AppScreen.HOME) },
                                icon = { Icon(Icons.Default.People, contentDescription = null) },
                                label = { Text("Пациенты") },
                                colors = navColors
                            )
                            NavigationBarItem(
                                selected = vm.currentScreen == AppScreen.WIZARD || vm.currentScreen == AppScreen.HISTORY,
                                onClick = { vm.startNewWizard() },
                                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                                label = { Text("Мастер") },
                                colors = navColors
                            )
                            NavigationBarItem(
                                selected = vm.currentScreen == AppScreen.EDITOR,
                                onClick = { vm.navigateTo(AppScreen.EDITOR) },
                                icon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                                label = { Text("Визиты") },
                                colors = navColors
                            )
                            NavigationBarItem(
                                selected = vm.currentScreen == AppScreen.EXPORT,
                                onClick = { vm.navigateTo(AppScreen.EXPORT) },
                                icon = { Icon(Icons.Default.Share, contentDescription = null) },
                                label = { Text("Экспорт") },
                                colors = navColors
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (vm.currentScreen) {
                            AppScreen.HOME -> HomeScreen(
                                vm = vm,
                                onImportHtmlClick = { importLauncher.launch(arrayOf("text/html", "*/*")) }
                            )
                            AppScreen.WIZARD -> WizardScreen(vm = vm)
                            AppScreen.HISTORY -> HistoryScreen(vm = vm)
                            AppScreen.EDITOR -> EditorScreen(vm = vm)
                            AppScreen.EXPORT -> ExportScreen(vm = vm)
                        }
                    }
                }
            }
        }
    }
}
