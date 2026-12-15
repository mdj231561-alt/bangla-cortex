package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ActiveTrade
import com.example.domain.CandleStick
import com.example.domain.MarketAsset
import com.example.domain.TradeDirection
import com.example.domain.formatPrice
import com.example.domain.formatUsd
import com.example.ui.TradeResultBanner
import com.example.ui.components.CandlestickChart
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BearishRedContainer
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceBright
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun TradeScreen(
    selectedAsset: MarketAsset,
    candles: List<CandleStick>,
    selectedStakeUsd: Double,
    selectedDurationSec: Int,
    activeTrade: ActiveTrade?,
    lastResultBanner: TradeResultBanner?,
    onSelectAsset: (MarketAsset) -> Unit,
    onSelectStake: (Double) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onStartTrade: (TradeDirection) -> Unit,
    onDismissResult: () -> Unit,
    onOpenDemoRefill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestPrice = candles.lastOrNull()?.close ?: selectedAsset.basePrice
    val firstPrice = candles.firstOrNull()?.open ?: selectedAsset.basePrice
    val delta = latestPrice - firstPrice
    val deltaPercent = if (firstPrice > 0) (delta / firstPrice) * 100.0 else 0.0
    val isUp = delta >= 0.0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Market Asset Selector Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(MarketAsset.entries) { asset ->
                    val isSelected = asset == selectedAsset
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) GoldContainer else NavySurfaceElevated,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) GoldPrimary else OutlineSubtle,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectAsset(asset) }
                            .minimumInteractiveComponentSize()
                            .testTag("asset_chip_${asset.id.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = asset.nameBn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) GoldPrimary else TextPrimary
                            )
                            Text(
                                text = asset.symbol,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Live Price Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${selectedAsset.nameBn} • ${selectedAsset.symbol}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = latestPrice.formatPrice(selectedAsset.decimals),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = selectedAsset.subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = if (isUp) BullishGreenContainer else BearishRedContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%s%.2f%%",
                                if (isUp) "+" else "",
                                deltaPercent
                            ),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isUp) BullishGreen else BearishRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "মুনাফা: +৮৫%",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPrimary
                    )
                }
            }

            // Candlestick Chart
            CandlestickChart(
                candles = candles,
                asset = selectedAsset,
                activeTrade = activeTrade,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
                    .testTag("live_candlestick_chart")
            )

            // Active Trade Countdown Banner
            AnimatedVisibility(
                visible = activeTrade != null,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
                exit = fadeOut()
            ) {
                activeTrade?.let { trade ->
                    val currentPrice = candles.lastOrNull()?.close ?: trade.entryPrice
                    val currentlyWinning = when (trade.direction) {
                        TradeDirection.UP -> currentPrice > trade.entryPrice
                        TradeDirection.DOWN -> currentPrice < trade.entryPrice
                    }
                    val progress = trade.remainingSeconds.toFloat() / trade.totalSeconds.toFloat()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NavySurfaceElevated)
                            .border(
                                1.dp,
                                if (currentlyWinning) BullishGreen else CyanAccent,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "সময় বাকি",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${trade.direction.labelBn} • ${trade.stakeUsd.formatUsd()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${trade.remainingSeconds} সে.",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldPrimary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (currentlyWinning) BullishGreen else GoldPrimary,
                            trackColor = ObsidianBg
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "এন্ট্রি: ${trade.entryPrice.formatPrice(trade.asset.decimals)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = if (currentlyWinning) "বর্তমানে লাভে আছেন!" else "রাউন্ড চলছে...",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (currentlyWinning) BullishGreen else GoldPrimary
                            )
                        }
                    }
                }
            }

            // Last Trade Result Banner
            AnimatedVisibility(visible = lastResultBanner != null && activeTrade == null) {
                lastResultBanner?.record?.let { rec ->
                    val isWin = rec.result == "WIN"
                    val isDraw = rec.result == "DRAW"
                    val bgColor = when {
                        isWin -> BullishGreenContainer
                        isDraw -> GoldContainer
                        else -> BearishRedContainer
                    }
                    val accentColor = when {
                        isWin -> BullishGreen
                        isDraw -> GoldPrimary
                        else -> BearishRed
                    }
                    val headline = when {
                        isWin -> "অভিনন্দন! আপনি জিতেছেন +${rec.netProfitUsd.formatUsd()}"
                        isDraw -> "ড্র হয়েছে! ${rec.stakeUsd.formatUsd()} ফেরত দেওয়া হয়েছে"
                        else -> "রাউন্ড হেরেছেন -${rec.stakeUsd.formatUsd()}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = "${rec.assetNameBn} • এন্ট্রি ${rec.entryPrice.formatPrice(2)} -> ক্লোজ ${rec.exitPrice.formatPrice(2)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = onDismissResult) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            // Duration & Stake Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Duration Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "রাউন্ড সময়",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60).forEach { sec ->
                            val selected = selectedDurationSec == sec
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) GoldContainer else NavySurfaceElevated,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        if (selected) GoldPrimary else OutlineSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = activeTrade == null) { onSelectDuration(sec) }
                                    .testTag("duration_${sec}s")
                            ) {
                                Text(
                                    text = "$sec সে.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) GoldPrimary else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Stake Selector ($10 - $1000)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ডেমো বিনিয়োগ ($10 - $1000)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Text(
                            text = "সম্ভাব্য আয়: ${(selectedStakeUsd * 1.85).formatUsd()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BullishGreen
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onSelectStake(selectedStakeUsd - 10.0) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavySurfaceElevated)
                                .testTag("stake_minus_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "কমান",
                                tint = TextPrimary
                            )
                        }
                        Text(
                            text = selectedStakeUsd.formatUsd(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = { onSelectStake(selectedStakeUsd + 10.0) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NavySurfaceElevated)
                                .testTag("stake_plus_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "বাড়ান",
                                tint = TextPrimary
                            )
                        }
                    }
                }

                // Quick Stake Presets
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf(10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0)) { preset ->
                        val active = selectedStakeUsd == preset
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) NavySurfaceBright else NavySurfaceElevated,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    if (active) GoldPrimary else OutlineSubtle,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectStake(preset) }
                        ) {
                            Text(
                                text = "$${preset.toInt()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) GoldPrimary else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // UP / DOWN Big Trade Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onStartTrade(TradeDirection.UP) },
                    enabled = activeTrade == null,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BullishGreen,
                        contentColor = Color(0xFF042213),
                        disabledContainerColor = BullishGreen.copy(alpha = 0.3f),
                        disabledContentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("trade_up_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "উপরে যাবে",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "উপরে (UP)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { onStartTrade(TradeDirection.DOWN) },
                    enabled = activeTrade == null,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BearishRed,
                        contentColor = Color.White,
                        disabledContainerColor = BearishRed.copy(alpha = 0.3f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("trade_down_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "নিচে যাবে",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "নিচে (DOWN)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Learning Refill Shortcut
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavySurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenDemoRefill)
                    .minimumInteractiveComponentSize()
                    .testTag("quick_demo_refill_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "শিখতে চান? $10 - $1000 ডেমো ডলার নিন",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "সেট করুন",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
