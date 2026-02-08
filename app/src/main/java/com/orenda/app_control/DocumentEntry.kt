package com.orenda.app_control

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val type: String, // ХАСЕП, ДДД, Здравна книжка
    val title: String, // Описание (напр. "Договор за дезинсекция")
    val imagePath: String
)
