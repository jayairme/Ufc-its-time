package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FighterEntity::class,
        FightHistoryEntity::class,
        EventEntity::class,
        NewsArticleEntity::class,
        VideoEntity::class,
        OrgMemberEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class BeltLedgerDatabase : RoomDatabase() {
    abstract fun dao(): BeltLedgerDao

    companion object {
        @Volatile
        private var INSTANCE: BeltLedgerDatabase? = null

        fun getInstance(context: Context): BeltLedgerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BeltLedgerDatabase::class.java,
                    "belt_ledger.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
