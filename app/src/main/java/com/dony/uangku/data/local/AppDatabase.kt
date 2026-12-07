package com.dony.uangku.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        KategoriEntity::class,
        PengeluaranEntity::class,
        BudgetEntity::class,
        PencapaianEntity::class,
        StreakEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun uangkuDao(): UangkuDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "uangku_minggu_ini.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
