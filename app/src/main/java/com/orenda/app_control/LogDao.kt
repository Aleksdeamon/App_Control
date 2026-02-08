package com.orenda.app_control

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LogDao {
    @Insert
    suspend fun insertTemperature(entry: TemperatureEntry)

    @Query("SELECT * FROM temperature_logs ORDER BY id DESC")
    suspend fun getAllTemperatureLogs(): List<TemperatureEntry>

    @Query("DELETE FROM temperature_logs WHERE id = (SELECT MAX(id) FROM temperature_logs)")
    suspend fun deleteLastTemperature()

    @Insert
    suspend fun insertCleaning(entry: CleaningEntry)

    @Query("SELECT * FROM cleaning_logs ORDER BY id DESC")
    suspend fun getAllCleaningLogs(): List<CleaningEntry>

    @Query("DELETE FROM cleaning_logs WHERE id = (SELECT MAX(id) FROM cleaning_logs)")
    suspend fun deleteLastCleaning()

    @Insert
    suspend fun insertSupply(entry: SupplyEntry)

    @Query("SELECT * FROM supply_logs ORDER BY id DESC")
    suspend fun getAllSupplyLogs(): List<SupplyEntry>

    @Query("DELETE FROM supply_logs WHERE id = (SELECT MAX(id) FROM supply_logs)")
    suspend fun deleteLastSupply()

    @Insert
    suspend fun insertHygiene(entry: HygieneEntry)

    @Query("SELECT * FROM hygiene_logs ORDER BY id DESC")
    suspend fun getAllHygieneLogs(): List<HygieneEntry>

    @Query("DELETE FROM hygiene_logs WHERE id = (SELECT MAX(id) FROM hygiene_logs)")
    suspend fun deleteLastHygiene()

    // НОВИ МЕТОДИ ЗА ДОКУМЕНТИ
    @Insert
    suspend fun insertDocument(entry: DocumentEntry)

    @Query("SELECT * FROM documents WHERE type = :type ORDER BY date DESC")
    suspend fun getDocumentsByType(type: String): List<DocumentEntry>

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocument(id: Int)
}
