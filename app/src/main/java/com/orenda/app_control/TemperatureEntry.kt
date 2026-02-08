package com.orenda.app_control

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "temperature_logs")
data class TemperatureEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val applianceName: String,
    val temperature: Double,
    val employeeName: String,
    val remarks: String? = null,
    val imagePath: String? = null // Път до снимката, ако има такава
)
