package com.orenda.app_control

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supply_logs")
data class SupplyEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val supplierName: String, // Име на доставчик/Продукт
    val imagePath: String? = null, // Път до снимката на фактурата
    val employeeName: String
)
