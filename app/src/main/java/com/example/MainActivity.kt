package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CandlestickChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PackPackDatabase
import com.example.data.local.PackPackRepository
import com.example.ui.PackPackViewModel
import com.example.ui.components.DemoRefillDialog
import com.example.ui.components.LearningGuideDialog
import com.example.ui.components.PackPackTopBar
import com.example.ui.screens.BonusReferScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.TradeScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PackPackTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

private enum class PackPackDestination(
    val route: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TRADE(
        route = "trade",
        labelBn = "ট্রেড",
        selectedIcon = Icons.Rounded.CandlestickChart,
        unselectedIcon = Icons.Outlined.CandlestickChart
    ),
    WALLET(
        route = "wallet",
        labelBn = "ওয়ালেট",
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    BONUS(
        route = "bonus",
        labelBn = "বোনাস",
        selectedIcon = Icons.Rounded.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard
    ),
    HISTORY(
        route = "history",
        labelBn = "ইতিহাস",
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PackPackTheme {
                PackPackApp()
            }
        }
    }
}

@Composable
fun PackPackApp() {
    val context = LocalContext.current
    val repository = remember {
        val db = PackPackDatabase.getInstance(context)
        PackPackRepository(db.packPackDao())
    }
    val viewModel: PackPackViewModel = viewModel(
        factory = PackPackViewModel.provideFactory(repository)
    )

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val trades by viewModel.trades.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val candlesByAsset by viewModel.candlesByAsset.collectAsStateWithLifecycle()
    val selectedAsset by viewModel.selectedAsset.collectAsStateWithLifecycle()
    val selectedStakeUsd by viewModel.selectedStakeUsd.collectAsStateWithLifecycle()
    val selectedDurationSec by viewModel.selectedDurationSec.collectAsStateWithLifecycle()
    val activeTrade by viewModel.activeTrade.collectAsStateWithLifecycle()
    val lastResultBanner by viewModel.lastResultBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDemoRefillDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: PackPackDestination.TRADE.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = NavySurface,
                tonalElevation = 4.dp
            ) {
                PackPackDestination.entries.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.labelBn
                            )
                        },
                        label = {
                            Text(
                                text = dest.labelBn,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldPrimary,
                            selectedTextColor = GoldPrimary,
                            indicatorColor = GoldContainer,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        ),
                        modifier = Modifier.testTag("nav_${dest.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PackPackTopBar(
                balanceUsd = profile?.balanceUsd ?: 100.0,
                onDemoRefillClick = { showDemoRefillDialog = true },
                onGuideClick = { showGuideDialog = true }
            )

            NavHost(
                navController = navController,
                startDestination = PackPackDestination.TRADE.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(PackPackDestination.TRADE.route) {
                    TradeScreen(
                        selectedAsset = selectedAsset,
                        candles = candlesByAsset[selectedAsset].orEmpty(),
                        selectedStakeUsd = selectedStakeUsd,
                        selectedDurationSec = selectedDurationSec,
                        activeTrade = activeTrade,
                        lastResultBanner = lastResultBanner,
                        onSelectAsset = viewModel::selectAsset,
                        onSelectStake = viewModel::selectStake,
                        onSelectDuration = viewModel::selectDuration,
                        onStartTrade = viewModel::startTrade,
                        onDismissResult = viewModel::dismissResultBanner,
                        onOpenDemoRefill = { showDemoRefillDialog = true }
                    )
                }
                composable(PackPackDestination.WALLET.route) {
                    WalletScreen(
                        profile = profile,
                        onOpenDemoRefill = { showDemoRefillDialog = true },
                        onUpdatePaymentSettings = viewModel::updatePaymentSettings,
                        onDepositDemo = viewModel::depositDemo,
                        onWithdrawDemo = viewModel::withdrawDemo,
                        onShowMessage = { msg ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
                composable(PackPackDestination.BONUS.route) {
                    BonusReferScreen(
                        profile = profile,
                        onClaimMonthlyBonus = viewModel::claimMonthlyBonus,
                        onApplyReferralCode = viewModel::applyReferralCode,
                        onSimulateReferralPartner = viewModel::simulateReferralPartner,
                        onShowMessage = { msg ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
                composable(PackPackDestination.HISTORY.route) {
                    HistoryScreen(
                        profile = profile,
                        trades = trades,
                        transactions = transactions
                    )
                }
            }
        }
    }

    if (showDemoRefillDialog) {
        DemoRefillDialog(
            currentBalanceUsd = profile?.balanceUsd ?: 100.0,
            onConfirmAmount = viewModel::refillDemoBalance,
            onDismiss = { showDemoRefillDialog = false }
        )
    }

    if (showGuideDialog) {
        LearningGuideDialog(
            onDismiss = { showGuideDialog = false }
        )
    }
}
