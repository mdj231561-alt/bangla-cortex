package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WalletProfileEntity::class,
        TradeRecordEntity::class,
        WalletTransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PackPackDatabase : RoomDatabase() {
    abstract fun packPackDao(): PackPackDao

    companion object {
        @Volatile
        private var INSTANCE: PackPackDatabase? = null

        fun getInstance(context: Context): PackPackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PackPackDatabase::class.java,
                    "pack_pack_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
