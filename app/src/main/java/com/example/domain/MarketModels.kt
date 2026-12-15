package com.example.domain

import java.util.Calendar
import java.util.Locale

enum class MarketAsset(
    val id: String,
    val nameBn: String,
    val subtitleBn: String,
    val symbol: String,
    val basePrice: Double,
    val tickVolatility: Double,
    val decimals: Int
) {
    GOLD(
        id = "GOLD",
        nameBn = "স্বর্ণ (Gold)",
        subtitleBn = "আন্তর্জাতিক বুলিয়ন সিমুলেশন",
        symbol = "XAU/USD",
        basePrice = 2648.50,
        tickVolatility = 1.65,
        decimals = 2
    ),
    STOCK_INDEX(
        id = "STOCK_INDEX",
        nameBn = "শেয়ার সূচক",
        subtitleBn = "ডেমো স্টক মার্কেট সূচক",
        symbol = "DSE-X",
        basePrice = 5420.00,
        tickVolatility = 3.20,
        decimals = 2
    ),
    CRUDE_OIL(
        id = "CRUDE_OIL",
        nameBn = "ক্রুড অয়েল",
        subtitleBn = "জ্বালানি পণ্য বাজার",
        symbol = "WTI/USD",
        basePrice = 71.85,
        tickVolatility = 0.22,
        decimals = 2
    ),
    SILVER(
        id = "SILVER",
        nameBn = "রুপা (Silver)",
        subtitleBn = "ধাতু কমোডিটি",
        symbol = "XAG/USD",
        basePrice = 31.42,
        tickVolatility = 0.12,
        decimals = 2
    ),
    COPPER(
        id = "COPPER",
        nameBn = "কপার পণ্য",
        subtitleBn = "শিল্প পণ্য বাজার",
        symbol = "HG/USD",
        basePrice = 4.285,
        tickVolatility = 0.018,
        decimals = 3
    )
}

enum class TradeDirection(val code: String, val labelBn: String) {
    UP("UP", "উপরে (UP)"),
    DOWN("DOWN", "নিচে (DOWN)")
}

enum class PaymentMethod(val code: String, val nameBn: String) {
    BKASH("BKASH", "বিকাশ (bKash)"),
    NAGAD("NAGAD", "নগদ (Nagad)")
}

data class CandleStick(
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val timestamp: Long
) {
    val isBullish: Boolean get() = close >= open
}

data class ActiveTrade(
    val asset: MarketAsset,
    val direction: TradeDirection,
    val stakeUsd: Double,
    val entryPrice: Double,
    val totalSeconds: Int,
    val remainingSeconds: Int
)

fun Double.formatUsd(): String = String.format(Locale.US, "$%.2f", this)

fun Double.formatBdt(): String = String.format(Locale.US, "৳%,.0f", this)

fun Double.formatPrice(decimals: Int): String = String.format(Locale.US, "%.${decimals}f", this)

fun currentMonthKeyAndNameBn(): Pair<String, String> {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val monthZeroBased = cal.get(Calendar.MONTH)
    val key = String.format(Locale.US, "%04d-%02d", year, monthZeroBased + 1)
    val monthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    val name = "${monthsBn[monthZeroBased]} $year"
    return key to name
}
