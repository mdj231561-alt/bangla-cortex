package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CandlestickChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TradeRecordEntity
import com.example.data.local.WalletProfileEntity
import com.example.data.local.WalletTransactionEntity
import com.example.domain.formatBdt
import com.example.domain.formatPrice
import com.example.domain.formatUsd
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BearishRedContainer
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    profile: WalletProfileEntity?,
    trades: List<TradeRecordEntity>,
    transactions: List<WalletTransactionEntity>,
    modifier: Modifier = Modifier
) {
    var showTradesTab by remember { mutableStateOf(true) }

    val wins = profile?.winsCount ?: 0
    val losses = profile?.lossesCount ?: 0
    val totalSettled = wins + losses + (profile?.drawsCount ?: 0)
    val winRate = if (wins + losses > 0) (wins * 100) / (wins + losses) else 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatCard(
                    title = "মোট রাউন্ড",
                    value = "$totalSettled",
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "জয়ের হার",
                    value = "$winRate%",
                    accent = BullishGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "মোট বোনাস",
                    value = ((profile?.totalMonthlyBonusUsd ?: 0.0) + (profile?.totalReferralCommissionUsd ?: 0.0)).formatUsd(),
                    accent = GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Segmented Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HistorySegmentChip(
                    label = "ট্রেড ফলাফল (${trades.size})",
                    selected = showTradesTab,
                    onClick = { showTradesTab = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("history_trades_tab")
                )
                HistorySegmentChip(
                    label = "ওয়ালেট ও বোনাস (${transactions.size})",
                    selected = !showTradesTab,
                    onClick = { showTradesTab = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("history_wallet_tab")
                )
            }

            if (showTradesTab) {
                if (trades.isEmpty()) {
                    EmptyHistoryState(
                        title = "এখনো কোনো ট্রেড সম্পন্ন হয়নি",
                        subtitle = "ট্রেড ট্যাবে গিয়ে ক্যান্ডেলস্টিক উপরে বা নিচে অনুমান করে প্রথম রাউন্ড খেলুন!"
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(trades, key = { it.id }) { trade ->
                            TradeRecordRow(trade)
                        }
                    }
                }
            } else {
                if (transactions.isEmpty()) {
                    EmptyHistoryState(
                        title = "কোনো লেনদেন নেই",
                        subtitle = "বিকাশ/নগদ ডেমো ডিপোজিট, উইথড্র বা মাসিক বোনাসের তথ্য এখানে দেখা যাবে।"
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(transactions, key = { it.id }) { tx ->
                            WalletTransactionRow(tx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurface)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = accent
        )
    }
}

@Composable
private fun HistorySegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NavySurfaceElevated else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) GoldPrimary else TextMuted
            )
        }
    }
}

@Composable
private fun TradeRecordRow(trade: TradeRecordEntity) {
    val isWin = trade.result == "WIN"
    val isDraw = trade.result == "DRAW"
    val accent = when {
        isWin -> BullishGreen
        isDraw -> GoldPrimary
        else -> BearishRed
    }
    val badgeBg = when {
        isWin -> BullishGreenContainer
        isDraw -> GoldContainer
        else -> BearishRedContainer
    }
    val dirLabel = if (trade.direction == "UP") "উপরে" else "নিচে"
    val resultLabel = when (trade.result) {
        "WIN" -> "+${trade.netProfitUsd.formatUsd()}"
        "DRAW" -> "ড্র ($0)"
        else -> "-${trade.stakeUsd.formatUsd()}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurface)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (trade.direction == "UP") Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = dirLabel,
                    tint = accent
                )
            }
            Column {
                Text(
                    text = "${trade.assetNameBn} • $dirLabel",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "বিনিয়োগ ${trade.stakeUsd.formatUsd()} • ${trade.entryPrice.formatPrice(2)} -> ${trade.exitPrice.formatPrice(2)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = formatTimestamp(trade.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Surface(
            color = badgeBg,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = resultLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun WalletTransactionRow(tx: WalletTransactionEntity) {
    val isDebit = tx.type == "WITHDRAW"
    val accent = when (tx.method) {
        "BKASH" -> BkashPink
        "NAGAD" -> NagadOrange
        "BONUS", "REFERRAL" -> GoldPrimary
        else -> BullishGreen
    }
    val icon = when (tx.type) {
        "MONTHLY_BONUS", "REFERRAL_COMMISSION", "REFERRAL_WELCOME" -> Icons.Rounded.CardGiftcard
        else -> Icons.Rounded.AccountBalanceWallet
    }
    val sign = if (isDebit) "-" else "+"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurface)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavySurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tx.type,
                    tint = accent
                )
            }
            Column {
                Text(
                    text = tx.noteBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "TRX: ${tx.referenceCode} • ${tx.bdtEquivalent.formatBdt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = formatTimestamp(tx.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Text(
            text = "$sign${tx.amountUsd.formatUsd()}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = if (isDebit) BearishRed else BullishGreen
        )
    }
}

@Composable
private fun EmptyHistoryState(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NavySurface)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CandlestickChart,
            contentDescription = title,
            tint = GoldPrimary,
            modifier = Modifier.size(44.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

private fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}
