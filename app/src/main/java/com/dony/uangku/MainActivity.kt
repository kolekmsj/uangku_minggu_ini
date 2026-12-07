package com.dony.uangku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dony.uangku.data.local.BudgetEntity
import com.dony.uangku.data.local.PengeluaranEntity
import com.dony.uangku.data.local.StreakEntity
import com.dony.uangku.data.repository.SettingsDataStore
import com.dony.uangku.data.repository.UangkuRepository
import com.dony.uangku.data.repository.UserSettings
import com.dony.uangku.domain.model.CatatResult
import com.dony.uangku.domain.model.WeeklySummary
import com.dony.uangku.ui.card.CardShareScreen
import com.dony.uangku.ui.home.HomeScreen
import com.dony.uangku.ui.input.InputScreen
import com.dony.uangku.ui.recap.RecapScreen
import com.dony.uangku.ui.setting.SettingScreen
import com.dony.uangku.ui.theme.UangkuTheme
import com.dony.uangku.util.DateHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val repo: UangkuRepository,
    private val settingsStore: SettingsDataStore
) : ViewModel() {
    val settings = repo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())
    val todayTotal = repo.observeTodayTotal().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val weekTotal = repo.observeWeekTotal().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val weekTransactions = repo.observeWeekTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val categories = repo.allKategori.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val streak = repo.streakFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakEntity(1, 0L, 0, 0))
    val activeBudget = repo.observeActiveBudget().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        BudgetEntity(mingguMulai = DateHelper.startOfWeekEpoch(), budgetHarian = 50_000L, budgetMingguan = 350_000L)
    )

    private val _lastCatatResult = MutableStateFlow<CatatResult?>(null)
    val lastCatatResult: StateFlow<CatatResult?> = _lastCatatResult

    private val _weeklySummary = MutableStateFlow<WeeklySummary?>(null)
    val weeklySummary: StateFlow<WeeklySummary?> = _weeklySummary

    fun catat(kategoriId: Long, nominal: Long, catatan: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            val result = repo.catatPengeluaran(kategoriId, nominal, catatan)
            _lastCatatResult.value = result
            refreshSummary()
            onDone()
        }
    }

    fun dismissPopup() {
        _lastCatatResult.value = null
    }

    fun hapus(entity: PengeluaranEntity) {
        viewModelScope.launch {
            repo.hapusPengeluaran(entity)
            refreshSummary()
        }
    }

    fun refreshSummary() {
        viewModelScope.launch {
            _weeklySummary.value = repo.getWeeklySummary()
        }
    }

    fun saveBudget(harian: Long, mingguan: Long) {
        viewModelScope.launch {
            repo.saveBudget(harian, mingguan)
            refreshSummary()
        }
    }

    fun toggleTheme(dark: Boolean) {
        viewModelScope.launch { settingsStore.updateTheme(dark) }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { settingsStore.updateReminder(enabled, hour, minute) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as UangkuApp

        setContent {
            val vm: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return MainViewModel(app.repository, app.settingsDataStore) as T
                    }
                }
            )

            val settings by vm.settings.collectAsState()
            val todayTotal by vm.todayTotal.collectAsState()
            val weekTotal by vm.weekTotal.collectAsState()
            val budget by vm.activeBudget.collectAsState()
            val streak by vm.streak.collectAsState()
            val transactions by vm.weekTransactions.collectAsState()
            val categories by vm.categories.collectAsState()
            val lastResult by vm.lastCatatResult.collectAsState()
            val weeklySummary by vm.weeklySummary.collectAsState()

            UangkuTheme(darkTheme = settings.darkTheme) {
                val navController = rememberNavController()
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route ?: "home"

                Scaffold(
                    bottomBar = {
                        if (currentRoute != "input") {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = { navController.navigate("home") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "recap",
                                    onClick = { navController.navigate("recap") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Recap") },
                                    label = { Text("Recap") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "card",
                                    onClick = { navController.navigate("card") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Default.Share, contentDescription = "Kartu") },
                                    label = { Text("Kartu") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "setting",
                                    onClick = { navController.navigate("setting") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Setting") },
                                    label = { Text("Setting") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                todayTotal = todayTotal,
                                weekTotal = weekTotal,
                                budget = budget,
                                streak = streak,
                                transactions = transactions,
                                lastCatatResult = lastResult,
                                onDismissPopup = vm::dismissPopup,
                                onNavigateInput = { navController.navigate("input") },
                                onNavigateCard = { navController.navigate("card") },
                                onDeleteTransaction = vm::hapus
                            )
                        }
                        composable("input") {
                            InputScreen(
                                categories = categories,
                                onBack = { navController.popBackStack() },
                                onSave = { katId, nom, cat ->
                                    vm.catat(katId, nom, cat) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                        composable("recap") {
                            RecapScreen(
                                summary = weeklySummary,
                                onRefresh = vm::refreshSummary,
                                onCreateCard = { navController.navigate("card") }
                            )
                        }
                        composable("card") {
                            CardShareScreen(
                                summary = weeklySummary,
                                onLoadSummary = vm::refreshSummary
                            )
                        }
                        composable("setting") {
                            SettingScreen(
                                settings = settings,
                                onSaveBudget = vm::saveBudget,
                                onToggleTheme = vm::toggleTheme,
                                onUpdateReminder = vm::updateReminder
                            )
                        }
                    }
                }
            }
        }
    }
}
