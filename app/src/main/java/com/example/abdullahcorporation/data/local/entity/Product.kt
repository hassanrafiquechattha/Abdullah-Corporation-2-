package com.example.abdullahcorporation.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val purchaseRate: Double,
    val saleRate: Double,
    val totalStock: Int,
    val inHand: Int
)
