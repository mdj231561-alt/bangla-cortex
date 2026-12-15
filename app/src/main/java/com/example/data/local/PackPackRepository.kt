package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class PackPackRepository(private val dao: PackPackDao) {

    companion object {
        const val BDT_PER_USD = 120.0
        const val PAYOUT_MULTIPLIER = 1.85
    }

    val profileFlow: Flow<WalletProfileEntity?> = dao.observeProfile()
    val tradesFlow: Flow<List<TradeRecordEntity>> = dao.observeTrades()
    val transactionsFlow: Flow<List<WalletTransactionEntity>> = dao.observeTransactions()

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            val codeNum = Random.nextInt(1000, 9999)
            val initialProfile = WalletProfileEntity(
                id = 1,
                displayName = "ডেমো ট্রেডার",
                balanceUsd = 100.0,
                referralCode = "PACK$codeNum"
            )
            dao.upsertProfile(initialProfile)
            dao.insertTransaction(
                WalletTransactionEntity(
                    type = "DEMO_REFILL",
                    method = "DEMO",
                    amountUsd = 100.0,
                    bdtEquivalent = 100.0 * BDT_PER_USD,
                    referenceCode = generateTrxId("DEMO"),
                    noteBn = "স্বাগতম ডেমো ব্যালেন্স ($100 ফেক ডলার)"
                )
            )
        }
    }

    suspend fun updatePaymentSettings(
        method: String,
        phoneNumber: String,
        transferMode: String
    ): Result<Unit> {
        if (!isValidBdPhone(phoneNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন (যেমন 017XXXXXXXX)"))
        }
        val normalizedMode = if (transferMode == "CASH_OUT") "CASH_OUT" else "SEND_MONEY"
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        val updated = if (method == "BKASH") {
            profile.copy(bkashNumber = phoneNumber.trim(), bkashTransferMode = normalizedMode)
        } else {
            profile.copy(nagadNumber = phoneNumber.trim(), nagadTransferMode = normalizedMode)
        }
        dao.updateProfile(updated)
        return Result.success(Unit)
    }

    suspend fun refillDemoBalance(targetAmountUsd: Double): Result<Double> {
        val clamped = targetAmountUsd.coerceIn(10.0, 1000.0)
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        val updated = profile.copy(balanceUsd = clamped)
        dao.updateProfile(updated)
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "DEMO_REFILL",
                method = "DEMO",
                amountUsd = clamped,
                bdtEquivalent = clamped * BDT_PER_USD,
                referenceCode = generateTrxId("DEMO"),
                noteBn = "ডেমো ব্যালেন্স সেট করা হয়েছে ($${clamped.toInt()} প্র্যাকটিস ডলার)"
            )
        )
        return Result.success(clamped)
    }

    suspend fun depositDemo(
        method: String, // "BKASH" or "NAGAD"
        amountUsd: Double,
        phoneNumber: String,
        transferMode: String = "SEND_MONEY"
    ): Result<String> {
        if (amountUsd < 10.0 || amountUsd > 1000.0) {
            return Result.failure(IllegalArgumentException("একবারে ১০ থেকে ১০০০ ডলার ডিপোজিট করা যাবে"))
        }
        if (!isValidBdPhone(phoneNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন (যেমন 017XXXXXXXX)"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        val trxId = generateTrxId(if (method == "BKASH") "BKS" else "NGD")
        val methodLabel = if (method == "BKASH") "বিকাশ" else "নগদ"
        val modeLabel = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"

        dao.updateProfile(
            profile.copy(
                balanceUsd = profile.balanceUsd + amountUsd,
                totalDepositedUsd = profile.totalDepositedUsd + amountUsd
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "DEPOSIT",
                method = method,
                amountUsd = amountUsd,
                bdtEquivalent = amountUsd * BDT_PER_USD,
                phoneNumber = phoneNumber,
                transferMode = transferMode,
                referenceCode = trxId,
                noteBn = "$methodLabel ($modeLabel) ডেমো ডিপোজিট • $phoneNumber"
            )
        )
        return Result.success(trxId)
    }

    suspend fun withdrawDemo(
        method: String,
        amountUsd: Double,
        phoneNumber: String,
        transferMode: String = "CASH_OUT"
    ): Result<String> {
        if (amountUsd < 10.0 || amountUsd > 1000.0) {
            return Result.failure(IllegalArgumentException("একবারে ১০ থেকে ১০০০ ডলার উইথড্র করা যাবে"))
        }
        if (!isValidBdPhone(phoneNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন (যেমন 017XXXXXXXX)"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        if (profile.balanceUsd < amountUsd) {
            return Result.failure(IllegalStateException("পর্যাপ্ত ডেমো ব্যালেন্স নেই"))
        }
        val trxId = generateTrxId(if (method == "BKASH") "BKW" else "NGW")
        val methodLabel = if (method == "BKASH") "বিকাশ" else "নগদ"
        val modeLabel = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"

        dao.updateProfile(
            profile.copy(
                balanceUsd = (profile.balanceUsd - amountUsd).coerceAtLeast(0.0),
                totalWithdrawnUsd = profile.totalWithdrawnUsd + amountUsd
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "WITHDRAW",
                method = method,
                amountUsd = amountUsd,
                bdtEquivalent = amountUsd * BDT_PER_USD,
                phoneNumber = phoneNumber,
                transferMode = transferMode,
                referenceCode = trxId,
                noteBn = "$methodLabel ($modeLabel) ডেমো উইথড্র • $phoneNumber"
            )
        )
        return Result.success(trxId)
    }

    suspend fun settleTrade(
        assetId: String,
        assetNameBn: String,
        direction: String,
        stakeUsd: Double,
        entryPrice: Double,
        exitPrice: Double,
        durationSeconds: Int
    ): TradeRecordEntity {
        val profile = dao.getProfileOnce() ?: WalletProfileEntity()
        val isWin = when (direction) {
            "UP" -> exitPrice > entryPrice
            else -> exitPrice < entryPrice
        }
        val isDraw = exitPrice == entryPrice

        val result = when {
            isDraw -> "DRAW"
            isWin -> "WIN"
            else -> "LOSS"
        }

        val netProfit = when (result) {
            "WIN" -> stakeUsd * (PAYOUT_MULTIPLIER - 1.0)
            "DRAW" -> 0.0
            else -> -stakeUsd
        }
        val payout = when (result) {
            "WIN" -> stakeUsd * PAYOUT_MULTIPLIER
            "DRAW" -> stakeUsd
            else -> 0.0
        }

        val updatedBalance = (profile.balanceUsd + netProfit).coerceAtLeast(0.0)
        dao.updateProfile(
            profile.copy(
                balanceUsd = updatedBalance,
                winsCount = profile.winsCount + if (result == "WIN") 1 else 0,
                lossesCount = profile.lossesCount + if (result == "LOSS") 1 else 0,
                drawsCount = profile.drawsCount + if (result == "DRAW") 1 else 0
            )
        )

        val record = TradeRecordEntity(
            assetId = assetId,
            assetNameBn = assetNameBn,
            direction = direction,
            stakeUsd = stakeUsd,
            payoutUsd = payout,
            netProfitUsd = netProfit,
            entryPrice = entryPrice,
            exitPrice = exitPrice,
            durationSeconds = durationSeconds,
            result = result
        )
        dao.insertTrade(record)
        return record
    }

    suspend fun claimMonthlyBonus(monthKey: String, monthNameBn: String): Result<Double> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        if (profile.lastBonusMonth == monthKey) {
            return Result.failure(IllegalStateException("এই মাসের বোনাস ইতিমধ্যেই সংগ্রহ করা হয়েছে"))
        }
        val totalRounds = profile.winsCount + profile.lossesCount + profile.drawsCount
        val bonusUsd = when {
            totalRounds >= 20 -> 250.0
            totalRounds >= 5 -> 120.0
            else -> 50.0
        }

        dao.updateProfile(
            profile.copy(
                balanceUsd = profile.balanceUsd + bonusUsd,
                totalMonthlyBonusUsd = profile.totalMonthlyBonusUsd + bonusUsd,
                lastBonusMonth = monthKey
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "MONTHLY_BONUS",
                method = "BONUS",
                amountUsd = bonusUsd,
                bdtEquivalent = bonusUsd * BDT_PER_USD,
                referenceCode = generateTrxId("MON"),
                noteBn = "$monthNameBn মাসিক লয়্যালটি বোনাস (+$${bonusUsd.toInt()})"
            )
        )
        return Result.success(bonusUsd)
    }

    suspend fun applyReferralCode(rawCode: String): Result<Double> {
        val code = rawCode.trim().uppercase()
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("সঠিক রেফারেল কোড লিখুন"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        if (code == profile.referralCode) {
            return Result.failure(IllegalArgumentException("নিজের রেফারেল কোড ব্যবহার করা যাবে না"))
        }
        if (!profile.appliedReferralCode.isNullOrBlank()) {
            return Result.failure(IllegalStateException("আপনি ইতিমধ্যেই একটি রেফারেল কোড ব্যবহার করেছেন"))
        }

        val bonusUsd = 25.0
        dao.updateProfile(
            profile.copy(
                balanceUsd = profile.balanceUsd + bonusUsd,
                appliedReferralCode = code
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "REFERRAL_WELCOME",
                method = "REFERRAL",
                amountUsd = bonusUsd,
                bdtEquivalent = bonusUsd * BDT_PER_USD,
                referenceCode = code,
                noteBn = "রেফারেল কোড ($code) ব্যবহার করে স্বাগতম বোনাস"
            )
        )
        return Result.success(bonusUsd)
    }

    suspend fun recordReferralCommission(friendLabel: String = "নতুন বন্ধু"): Result<Double> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        val commissionUsd = 15.0
        dao.updateProfile(
            profile.copy(
                balanceUsd = profile.balanceUsd + commissionUsd,
                totalReferralCommissionUsd = profile.totalReferralCommissionUsd + commissionUsd,
                referredCount = profile.referredCount + 1
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                type = "REFERRAL_COMMISSION",
                method = "REFERRAL",
                amountUsd = commissionUsd,
                bdtEquivalent = commissionUsd * BDT_PER_USD,
                referenceCode = generateTrxId("REF"),
                noteBn = "$friendLabel রেফারেল কমিশন ১০% (+$${commissionUsd.toInt()})"
            )
        )
        return Result.success(commissionUsd)
    }

    private fun isValidBdPhone(phone: String): Boolean {
        val digits = phone.trim()
        return digits.length == 11 && digits.startsWith("01") && digits.all { it.isDigit() }
    }

    private fun generateTrxId(prefix: String): String {
        val num = Random.nextInt(100000, 999999)
        return "$prefix$num"
    }
}
