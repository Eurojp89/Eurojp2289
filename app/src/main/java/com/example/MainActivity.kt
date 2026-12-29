package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TapAndPlay
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TapAndPlay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TransactionStatus
import com.example.domain.VenezuelaCatalog
import com.example.ui.AppTab
import com.example.ui.CobroYaViewModel
import com.example.ui.components.OperationModePill
import com.example.ui.components.ReceiptSheet
import com.example.ui.screens.AjustesScreen
import com.example.ui.screens.CobrarScreen
import com.example.ui.screens.HistorialScreen
import com.example.ui.theme.CobroYaTheme
import com.example.util.Formatters
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CobroYaTheme {
                CobroYaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CobroYaApp(
    viewModel: CobroYaViewModel = viewModel()
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val stats by viewModel.historyStats.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(activeReceipt?.id) {
        activeReceipt?.let { tx ->
            haptics.performHapticFeedback(
                if (tx.transactionStatus == TransactionStatus.APROBADO) {
                    HapticFeedbackType.LongPress
                } else {
                    HapticFeedbackType.TextHandleMove
                }
            )
        }
    }

    BackHandler(enabled = selectedTab != AppTab.COBRAR) {
        viewModel.selectTab(AppTab.COBRAR)
    }

    val navItems = remember {
        listOf(
            NavItem(AppTab.COBRAR, R.string.nav_cobrar, Icons.Rounded.TapAndPlay, Icons.Outlined.TapAndPlay),
            NavItem(AppTab.HISTORIAL, R.string.nav_historial, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
            NavItem(AppTab.AJUSTES, R.string.nav_ajustes, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = when (selectedTab) {
                                        AppTab.COBRAR -> "C2P & Plataforma Patria"
                                        AppTab.HISTORIAL -> "Comprobantes guardados"
                                        AppTab.AJUSTES -> "Comercio y pasarela API"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        if (selectedTab != AppTab.COBRAR) {
                            OperationModePill(
                                isSimulation = !settings.isRealGatewayReady,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        AppTab.COBRAR -> CobrarScreen(
                            form = form,
                            settings = settings,
                            stats = stats,
                            onSelectMethod = viewModel::setPaymentMethod,
                            onAmountChange = viewModel::updateAmount,
                            onQuickAmountAdd = viewModel::appendQuickAmount,
                            onConceptChange = viewModel::updateConcept,
                            onSelectBank = viewModel::selectBank,
                            onDocTypeChange = viewModel::updateDocType,
                            onDocNumberChange = viewModel::updateDocNumber,
                            onPhonePrefixChange = viewModel::updatePhonePrefix,
                            onPhoneNumberChange = viewModel::updatePhoneNumber,
                            onOtpChange = viewModel::updateOtpCode,
                            onPasteOtp = {
                                val text = readClipboardText(context)
                                if (text.isNullOrBlank()) {
                                    scope.launch { snackbarHostState.showSnackbar("El portapapeles está vacío") }
                                } else {
                                    viewModel.pasteOtpFromText(text)
                                }
                            },
                            onShareBankInstruction = { instruction ->
                                sharePlainText(context, "Cómo generar clave C2P", instruction)
                            },
                            onOpenPatriaPortal = {
                                openExternalUrl(context, VenezuelaCatalog.PATRIA_PORTAL_URL) {
                                    scope.launch { snackbarHostState.showSnackbar("No se encontró navegador para abrir Patria") }
                                }
                            },
                            onSubmitC2p = viewModel::submitC2pCharge,
                            onRequestPatriaCode = viewModel::requestPatriaCode,
                            onConfirmPatriaCharge = viewModel::confirmPatriaCharge,
                            onResetPatriaChallenge = viewModel::resetPatriaChallenge,
                            onGoToSettings = { viewModel.selectTab(AppTab.AJUSTES) }
                        )

                        AppTab.HISTORIAL -> HistorialScreen(
                            transactions = filteredTransactions,
                            stats = stats,
                            selectedFilter = historyFilter,
                            query = historyQuery,
                            hasAnyTransaction = allTransactions.isNotEmpty(),
                            onSelectFilter = viewModel::setHistoryFilter,
                            onQueryChange = viewModel::setHistoryQuery,
                            onOpenReceipt = viewModel::openReceipt,
                            onGoToCobrar = { viewModel.selectTab(AppTab.COBRAR) }
                        )

                        AppTab.AJUSTES -> AjustesScreen(
                            settings = settings,
                            transactionCount = allTransactions.size,
                            onSaveMerchant = viewModel::saveMerchantProfile,
                            onSaveRate = viewModel::saveReferenceRate,
                            onSaveGateway = viewModel::saveGatewayConfig,
                            onClearHistory = viewModel::clearHistory
                        )
                    }
                }
            }
        }
    }

    activeReceipt?.let { receipt ->
        ReceiptSheet(
            transaction = receipt,
            isFromNewCharge = selectedTab == AppTab.COBRAR,
            onShare = { tx ->
                sharePlainText(
                    context = context,
                    title = "Comprobante ${tx.referenceNumber}",
                    text = Formatters.buildReceiptShareText(tx)
                )
            },
            onCopyRef = { ref ->
                copyToClipboard(context, "Referencia CobroYa", ref)
                scope.launch { snackbarHostState.showSnackbar("Referencia copiada: $ref") }
            },
            onNewCharge = viewModel::resetFormForNewCharge,
            onDelete = viewModel::deleteTransaction,
            onDismiss = viewModel::dismissReceipt
        )
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun readClipboardText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val item = cm.primaryClip?.getItemAt(0) ?: return null
    return item.coerceToText(context)?.toString()
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun sharePlainText(context: Context, title: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    runCatching {
        context.startActivity(Intent.createChooser(sendIntent, title))
    }
}

private fun openExternalUrl(context: Context, url: String, onError: () -> Unit) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }.onFailure { onError() }
}
