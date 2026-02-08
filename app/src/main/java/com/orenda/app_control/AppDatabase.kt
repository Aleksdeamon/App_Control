package com.orenda.app_control

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TemperatureEntry::class, CleaningEntry::class, SupplyEntry::class, HygieneEntry::class, DocumentEntry::class], version = 10)
abstract class AppDatabase : RoomDatabase() {
    abstract fun logDao(): LogDao
}
