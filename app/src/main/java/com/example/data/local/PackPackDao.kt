package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PackPackDao {
    @Query("SELECT * FROM wallet_profile WHERE id = 1")
    fun observeProfile(): Flow<WalletProfileEntity?>

    @Query("SELECT * FROM wallet_profile WHERE id = 1")
    suspend fun getProfileOnce(): WalletProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: WalletProfileEntity)

    @Update
    suspend fun updateProfile(profile: WalletProfileEntity)

    @Query("SELECT * FROM trade_records ORDER BY timestamp DESC LIMIT 100")
    fun observeTrades(): Flow<List<TradeRecordEntity>>

    @Insert
    suspend fun insertTrade(trade: TradeRecordEntity)

    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC LIMIT 100")
    fun observeTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert
    suspend fun insertTransaction(transaction: WalletTransactionEntity)
}
