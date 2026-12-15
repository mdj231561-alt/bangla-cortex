package com.example

import com.example.data.local.PackPackDao
import com.example.data.local.PackPackRepository
import com.example.data.local.TradeRecordEntity
import com.example.data.local.WalletProfileEntity
import com.example.data.local.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakePackPackDao : PackPackDao {
    private val profileState = MutableStateFlow<WalletProfileEntity?>(null)
    private val tradesState = MutableStateFlow<List<TradeRecordEntity>>(emptyList())
    private val txState = MutableStateFlow<List<WalletTransactionEntity>>(emptyList())

    override fun observeProfile(): Flow<WalletProfileEntity?> = profileState
    override suspend fun getProfileOnce(): WalletProfileEntity? = profileState.value
    override suspend fun upsertProfile(profile: WalletProfileEntity) {
        profileState.value = profile
    }
    override suspend fun updateProfile(profile: WalletProfileEntity) {
        profileState.value = profile
    }
    override fun observeTrades(): Flow<List<TradeRecordEntity>> = tradesState
    override suspend fun insertTrade(trade: TradeRecordEntity) {
        tradesState.value = listOf(trade) + tradesState.value
    }
    override fun observeTransactions(): Flow<List<WalletTransactionEntity>> = txState
    override suspend fun insertTransaction(transaction: WalletTransactionEntity) {
        txState.value = listOf(transaction) + txState.value
    }
}

class ExampleUnitTest {

    @Test
    fun repository_wallet_trade_bonus_and_referral_flows_work() = runBlocking {
        val dao = FakePackPackDao()
        val repo = PackPackRepository(dao)

        repo.ensureInitialized()
        assertEquals(100.0, dao.getProfileOnce()!!.balanceUsd, 0.01)

        // Demo refill $10 - $1000
        val refill = repo.refillDemoBalance(500.0)
        assertTrue(refill.isSuccess)
        assertEquals(500.0, dao.getProfileOnce()!!.balanceUsd, 0.01)

        // Configure bKash & Nagad numbers and modes
        val bkashSet = repo.updatePaymentSettings("BKASH", "01799887766", "CASH_OUT")
        assertTrue(bkashSet.isSuccess)
        assertEquals("01799887766", dao.getProfileOnce()!!.bkashNumber)
        assertEquals("CASH_OUT", dao.getProfileOnce()!!.bkashTransferMode)

        // Simulated bKash deposit
        val dep = repo.depositDemo("BKASH", 100.0, "01799887766", "CASH_OUT")
        assertTrue(dep.isSuccess)
        assertEquals(600.0, dao.getProfileOnce()!!.balanceUsd, 0.01)

        // Simulated Nagad withdraw
        val wd = repo.withdrawDemo("NAGAD", 50.0, "01812345678", "SEND_MONEY")
        assertTrue(wd.isSuccess)
        assertEquals(550.0, dao.getProfileOnce()!!.balanceUsd, 0.01)

        // Winning UP trade (+85% profit)
        val trade = repo.settleTrade(
            assetId = "GOLD",
            assetNameBn = "স্বর্ণ (Gold)",
            direction = "UP",
            stakeUsd = 100.0,
            entryPrice = 2648.0,
            exitPrice = 2652.0,
            durationSeconds = 15
        )
        assertEquals("WIN", trade.result)
        assertEquals(635.0, dao.getProfileOnce()!!.balanceUsd, 0.01)

        // Monthly bonus once per month
        val bonus1 = repo.claimMonthlyBonus("2026-12", "ডিসেম্বর ২০২৬")
        assertTrue(bonus1.isSuccess)
        val bonus2 = repo.claimMonthlyBonus("2026-12", "ডিসেম্বর ২০২৬")
        assertTrue(bonus2.isFailure)

        // Referral code & commission
        val refCodeRes = repo.applyReferralCode("FRIEND99")
        assertTrue(refCodeRes.isSuccess)
        val commRes = repo.recordReferralCommission("নতুন বন্ধু")
        assertTrue(commRes.isSuccess)
    }
}
