package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ActiveTrade
import com.example.domain.CandleStick
import com.example.domain.MarketAsset
import com.example.domain.formatPrice
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun CandlestickChart(
    candles: List<CandleStick>,
    asset: MarketAsset,
    activeTrade: ActiveTrade?,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = TextMuted
        )
    }
    val badgeTextStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ObsidianBg
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "live_candle_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val sessionHigh = candles.maxOfOrNull { it.high } ?: asset.basePrice
    val sessionLow = candles.minOfOrNull { it.low } ?: asset.basePrice
    val bullishCount = candles.count { it.isBullish }
    val bullPercent = if (candles.isNotEmpty()) (bullishCount * 100) / candles.size else 50

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavySurface, ObsidianBg)
                )
            )
            .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // High / Low / Sentiment strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "সর্বোচ্চ: ${sessionHigh.formatPrice(asset.decimals)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = BullishGreen
                )
                Text(
                    text = "সর্বনিম্ন: ${sessionLow.formatPrice(asset.decimals)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = BearishRed
                )
            }
            Surface(
                color = NavySurfaceElevated,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "বুলিশ $bullPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bullPercent >= 50) BullishGreen else BearishRed,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (candles.isEmpty()) return@Canvas

                val rightAxisWidth = 62.dp.toPx()
                val chartWidth = (size.width - rightAxisWidth).coerceAtLeast(40f)
                val priceAreaHeight = size.height * 0.84f
                val volumeAreaTop = priceAreaHeight + 4.dp.toPx()
                val volumeAreaHeight = (size.height - volumeAreaTop).coerceAtLeast(10f)

                val allHigh = candles.maxOf { it.high }
                val allLow = candles.minOf { it.low }
                val entryIncludedHigh = if (activeTrade != null && activeTrade.asset == asset) {
                    max(allHigh, activeTrade.entryPrice)
                } else {
                    allHigh
                }
                val entryIncludedLow = if (activeTrade != null && activeTrade.asset == asset) {
                    min(allLow, activeTrade.entryPrice)
                } else {
                    allLow
                }

                val rawSpan = (entryIncludedHigh - entryIncludedLow).coerceAtLeast(asset.tickVolatility * 2.0)
                val minPrice = entryIncludedLow - rawSpan * 0.14
                val maxPrice = entryIncludedHigh + rawSpan * 0.14
                val priceSpan = (maxPrice - minPrice).coerceAtLeast(0.0001)

                fun priceToY(price: Double): Float {
                    val normalized = ((price - minPrice) / priceSpan).toFloat().coerceIn(0f, 1f)
                    return priceAreaHeight - (normalized * priceAreaHeight)
                }

                // 1. Horizontal grid lines & right price labels
                val gridSteps = 4
                val dashGrid = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (i in 0..gridSteps) {
                    val ratio = i.toFloat() / gridSteps
                    val y = priceAreaHeight * ratio
                    val gridPrice = maxPrice - (priceSpan * ratio)
                    drawLine(
                        color = OutlineSubtle.copy(alpha = 0.5f),
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashGrid
                    )
                    val label = gridPrice.formatPrice(asset.decimals)
                    val measured = textMeasurer.measure(label, style = axisTextStyle)
                    val labelY = (y - measured.size.height / 2f)
                        .coerceIn(0f, (priceAreaHeight - measured.size.height).coerceAtLeast(0f))
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(chartWidth + 6.dp.toPx(), labelY)
                    )
                }

                // 2. Candle & volume geometry
                val count = candles.size
                val slotWidth = chartWidth / count.coerceAtLeast(1)
                val bodyWidth = (slotWidth * 0.58f).coerceIn(4f, 18f)
                val wickWidth = (slotWidth * 0.14f).coerceIn(1.5f, 3f)
                val maxRange = candles.maxOf { (it.high - it.low).coerceAtLeast(0.0001) }

                // 3. Volume bars along the bottom
                candles.forEachIndexed { idx, candle ->
                    val centerX = idx * slotWidth + slotWidth / 2f
                    val volNorm = ((candle.high - candle.low) / maxRange).toFloat().coerceIn(0.15f, 1f)
                    val barH = volumeAreaHeight * volNorm
                    val volColor = if (candle.isBullish) {
                        BullishGreen.copy(alpha = 0.25f)
                    } else {
                        BearishRed.copy(alpha = 0.25f)
                    }
                    drawRoundRect(
                        color = volColor,
                        topLeft = Offset(centerX - bodyWidth / 2f, size.height - barH),
                        size = Size(bodyWidth, barH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                }

                // 4. Smooth EMA-5 golden trend line
                if (candles.size >= 3) {
                    val emaPath = Path()
                    var ema = candles.first().close
                    val alpha = 2.0 / (5.0 + 1.0)
                    candles.forEachIndexed { idx, candle ->
                        ema = candle.close * alpha + ema * (1.0 - alpha)
                        val cx = idx * slotWidth + slotWidth / 2f
                        val cy = priceToY(ema)
                        if (idx == 0) emaPath.moveTo(cx, cy) else emaPath.lineTo(cx, cy)
                    }
                    drawPath(
                        path = emaPath,
                        color = GoldPrimary.copy(alpha = 0.7f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 5. Draw candlesticks
                candles.forEachIndexed { idx, candle ->
                    val centerX = idx * slotWidth + slotWidth / 2f
                    val color = if (candle.isBullish) BullishGreen else BearishRed
                    val highY = priceToY(candle.high)
                    val lowY = priceToY(candle.low)
                    val openY = priceToY(candle.open)
                    val closeY = priceToY(candle.close)

                    // Animated pulse behind latest live candle
                    if (idx == candles.lastIndex) {
                        drawCircle(
                            color = color.copy(alpha = pulseAlpha),
                            radius = slotWidth * 1.5f,
                            center = Offset(centerX, closeY)
                        )
                    }

                    // Wick
                    drawLine(
                        color = color,
                        start = Offset(centerX, highY),
                        end = Offset(centerX, lowY),
                        strokeWidth = wickWidth,
                        cap = StrokeCap.Round
                    )

                    // Body
                    val topY = min(openY, closeY)
                    val rawHeight = abs(closeY - openY)
                    val bodyHeight = max(rawHeight, 2.5.dp.toPx())
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(centerX - bodyWidth / 2f, topY),
                        size = Size(bodyWidth, bodyHeight),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                // 6. Active trade entry price line
                if (activeTrade != null && activeTrade.asset == asset) {
                    val entryY = priceToY(activeTrade.entryPrice)
                    val entryColor = CyanAccent
                    drawLine(
                        color = entryColor,
                        start = Offset(0f, entryY),
                        end = Offset(chartWidth, entryY),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    )
                    val entryLabel = "এন্ট্রি ${activeTrade.entryPrice.formatPrice(asset.decimals)}"
                    val entryMeasured = textMeasurer.measure(
                        entryLabel,
                        style = badgeTextStyle.copy(color = ObsidianBg)
                    )
                    val pillW = entryMeasured.size.width + 10.dp.toPx()
                    val pillH = entryMeasured.size.height + 4.dp.toPx()
                    val pillY = (entryY - pillH / 2f).coerceIn(0f, (priceAreaHeight - pillH).coerceAtLeast(0f))
                    drawRoundRect(
                        color = entryColor,
                        topLeft = Offset(6.dp.toPx(), pillY),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawText(
                        textLayoutResult = entryMeasured,
                        topLeft = Offset(11.dp.toPx(), pillY + 2.dp.toPx())
                    )
                }

                // 7. Live current price horizontal marker & right-axis pill
                val latest = candles.last()
                val liveY = priceToY(latest.close)
                val liveColor = if (latest.isBullish) BullishGreen else BearishRed
                drawLine(
                    color = liveColor.copy(alpha = 0.85f),
                    start = Offset(0f, liveY),
                    end = Offset(chartWidth, liveY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )
                val liveLabel = latest.close.formatPrice(asset.decimals)
                val liveMeasured = textMeasurer.measure(
                    liveLabel,
                    style = badgeTextStyle.copy(color = Color(0xFF09101A))
                )
                val badgeH = liveMeasured.size.height + 6.dp.toPx()
                val badgeY = (liveY - badgeH / 2f).coerceIn(0f, (priceAreaHeight - badgeH).coerceAtLeast(0f))
                drawRoundRect(
                    color = liveColor,
                    topLeft = Offset(chartWidth + 2.dp.toPx(), badgeY),
                    size = Size((rightAxisWidth - 2.dp.toPx()).coerceAtLeast(40f), badgeH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawText(
                    textLayoutResult = liveMeasured,
                    topLeft = Offset(chartWidth + 6.dp.toPx(), badgeY + 3.dp.toPx())
                )
            }
        }
    }
}
