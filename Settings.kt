package com.posapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "متجري",
    val storePhone: String? = null,
    val storeAddress: String? = null,
    val currencySymbol: String = "ر.س",
    val pinCode: String? = null,
    val pinEnabled: Boolean = false,
    val receiptFooterNote: String? = null
)
