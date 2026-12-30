package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AutoStyleDatabase
import com.example.data.repository.LedgerRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.ui.components.EditTransactionDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AutoStyleTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.LedgerViewModel
import com.example.ui.viewmodel.StudioViewModel
import com.example.util.ReportExporter

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    LEDGER("ledger", R.string.nav_ledger, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    STUDIO("studio", R.string.nav_studio, Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = AutoStyleDatabase.getInstance(applicationContext)
        val ledgerRepository = LedgerRepository(db.ledgerDao())
        val aiRepository = PlaceholderAiRepository()

        setContent {
            AutoStyleTheme {
                AutoStyleApp(
                    ledgerRepository = ledgerRepository,
                    aiRepository = aiRepository
                )
            }
        }
    }
}

@Composable
private fun AutoStyleApp(
    ledgerRepository: LedgerRepository,
    aiRepository: PlaceholderAiRepository
) {
    val context = LocalContext.current
    val ledgerVm: LedgerViewModel = viewModel(factory = LedgerViewModel.provideFactory(ledgerRepository))
    val studioVm: StudioViewModel = viewModel(factory = StudioViewModel.provideFactory(aiRepository))

    val ledger by ledgerVm.computedLedger.collectAsStateWithLifecycle()
    val filteredEntries by ledgerVm.filteredEntries.collectAsStateWithLifecycle()
    val activeTab by ledgerVm.activeTab.collectAsStateWithLifecycle()
    val activeFilter by ledgerVm.activeFilter.collectAsStateWithLifecycle()
    val editingEntry by ledgerVm.editingEntry.collectAsStateWithLifecycle()
    val pendingDelete by ledgerVm.pendingDeleteEntry.collectAsStateWithLifecycle()
    val showClearConfirm by ledgerVm.showClearConfirm.collectAsStateWithLifecycle()

    val selectedImageUri by studioVm.selectedImageUri.collectAsStateWithLifecycle()
    val pointX by studioVm.pointX.collectAsStateWithLifecycle()
    val pointY by studioVm.pointY.collectAsStateWithLifecycle()
    val radiusFraction by studioVm.radiusFraction.collectAsStateWithLifecycle()
    val instruction by studioVm.instruction.collectAsStateWithLifecycle()
    val isListening by studioVm.isListening.collectAsStateWithLifecycle()
    val voiceStatus by studioVm.voiceStatusMessage.collectAsStateWithLifecycle()
    val studioEditState by studioVm.editState.collectAsStateWithLifecycle()

    var destinationName by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD.name) }
    val currentDestination = AppDestination.valueOf(destinationName)

    BackHandler(enabled = currentDestination != AppDestination.DASHBOARD) {
        destinationName = AppDestination.DASHBOARD.name
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        ledgerVm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(ledgerVm.buildExportJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                ledgerVm.notifyMessage("تم تصدير ملف JSON بنجاح")
            }.onFailure {
                ledgerVm.notifyMessage("فشل حفظ ملف JSON")
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: ""
            }.onSuccess { content ->
                if (content.isNotBlank()) ledgerVm.importJsonString(content)
                else ledgerVm.notifyMessage("الملف المحدد فارغ")
            }.onFailure {
                ledgerVm.notifyMessage("تعذّر قراءة ملف JSON")
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceCard,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = dest == currentDestination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { destinationName = dest.name },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonPrimary,
                                    selectedTextColor = CrimsonPrimary,
                                    indicatorColor = CrimsonSoft,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceCard,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = dest == currentDestination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { destinationName = dest.name },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrimsonPrimary,
                                    selectedTextColor = CrimsonPrimary,
                                    indicatorColor = CrimsonSoft,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                when (currentDestination) {
                    AppDestination.DASHBOARD -> DashboardScreen(
                        ledger = ledger,
                        activeTab = activeTab,
                        onSelectTab = ledgerVm::selectTab,
                        onAddMatch = ledgerVm::addMatch,
                        onAddPurchase = ledgerVm::addPurchase,
                        onAddConvert = ledgerVm::addConvert,
                        onAddExpense = ledgerVm::addExpense,
                        onAddRepay = ledgerVm::addRepay,
                        onPrint = { ReportExporter.printHtmlReport(context, ledger) },
                        onShare = { ReportExporter.shareSummary(context, ledger) },
                        onExportJson = { exportJsonLauncher.launch("autostyle-capital-guard-backup.json") },
                        onImportJson = { importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        onClearAll = ledgerVm::requestClearAll,
                        modifier = Modifier.weight(1f)
                    )

                    AppDestination.LEDGER -> LedgerScreen(
                        entries = filteredEntries,
                        activeFilter = activeFilter,
                        onSelectFilter = ledgerVm::selectFilter,
                        onEditEntry = ledgerVm::openEdit,
                        onDeleteEntry = ledgerVm::requestDelete,
                        modifier = Modifier.weight(1f)
                    )

                    AppDestination.STUDIO -> StudioScreen(
                        selectedImageUri = selectedImageUri,
                        pointX = pointX,
                        pointY = pointY,
                        radiusFraction = radiusFraction,
                        instruction = instruction,
                        isListening = isListening,
                        voiceStatusMessage = voiceStatus,
                        editState = studioEditState,
                        onImageSelected = studioVm::setImageUri,
                        onPointChanged = studioVm::updatePoint,
                        onRadiusChanged = studioVm::updateRadius,
                        onInstructionChanged = studioVm::updateInstruction,
                        onListeningChanged = studioVm::setListening,
                        onVoiceStatus = studioVm::setVoiceStatus,
                        onSubmitEdit = studioVm::submitEdit,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    editingEntry?.let { entry ->
        EditTransactionDialog(
            entry = entry,
            onDismiss = ledgerVm::dismissEdit,
            onSave = ledgerVm::saveEdit
        )
    }

    pendingDelete?.let {
        AlertDialog(
            onDismissRequest = ledgerVm::dismissDelete,
            containerColor = SurfaceCard,
            shape = RoundedCornerShape(20.dp),
            title = { Text(stringResource(R.string.confirm_delete_title), color = TextPrimary) },
            text = { Text(stringResource(R.string.confirm_delete_body), color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = ledgerVm::confirmDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = ledgerVm::dismissDelete) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = ledgerVm::dismissClearAll,
            containerColor = SurfaceCard,
            shape = RoundedCornerShape(20.dp),
            title = { Text(stringResource(R.string.confirm_clear_title), color = TextPrimary) },
            text = { Text(stringResource(R.string.confirm_clear_body), color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = ledgerVm::confirmClearAll,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_clear_button")
                ) {
                    Text(stringResource(R.string.action_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = ledgerVm::dismissClearAll) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            }
        )
    }
}
