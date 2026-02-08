package com.orenda.app_control

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cleaning_logs")
data class CleaningEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val areaName: String, // Кухня, Склад, Санитарен възел
    val employeeName: String
)
