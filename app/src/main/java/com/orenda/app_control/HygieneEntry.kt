package com.orenda.app_control

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hygiene_logs")
data class HygieneEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val employeeName: String,
    val status: String = "ЗДРАВ" // Служителят е в добро здраве
)
