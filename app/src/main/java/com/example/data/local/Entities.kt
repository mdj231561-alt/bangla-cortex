package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_profile")
data class WalletProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "ডেমো ট্রেডার",
    val balanceUsd: Double = 100.0,
    val totalDepositedUsd: Double = 0.0,
    val totalWithdrawnUsd: Double = 0.0,
    val totalReferralCommissionUsd: Double = 0.0,
    val totalMonthlyBonusUsd: Double = 0.0,
    val referralCode: String = "PACK2026",
    val appliedReferralCode: String? = null,
    val referredCount: Int = 0,
    val lastBonusMonth: String = "",
    val winsCount: Int = 0,
    val lossesCount: Int = 0,
    val drawsCount: Int = 0,
    val bkashNumber: String = "01711000111",
    val bkashTransferMode: String = "SEND_MONEY", // "SEND_MONEY" or "CASH_OUT"
    val nagadNumber: String = "01811000222",
    val nagadTransferMode: String = "CASH_OUT", // "SEND_MONEY" or "CASH_OUT"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trade_records")
data class TradeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String,
    val assetNameBn: String,
    val direction: String, // "UP" or "DOWN"
    val stakeUsd: Double,
    val payoutUsd: Double,
    val netProfitUsd: Double,
    val entryPrice: Double,
    val exitPrice: Double,
    val durationSeconds: Int,
    val result: String, // "WIN", "LOSS", "DRAW"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "DEPOSIT", "WITHDRAW", "DEMO_REFILL", "REFERRAL_COMMISSION", "MONTHLY_BONUS", "REFERRAL_WELCOME"
    val method: String, // "BKASH", "NAGAD", "DEMO", "BONUS", "REFERRAL"
    val amountUsd: Double,
    val bdtEquivalent: Double,
    val phoneNumber: String = "",
    val transferMode: String = "", // "SEND_MONEY" or "CASH_OUT"
    val referenceCode: String,
    val noteBn: String,
    val timestamp: Long = System.currentTimeMillis()
)
