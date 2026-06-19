package com.example.abdullahcorporation.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_transactions",
    foreignKeys = [
        ForeignKey(
            entity = Farmer::class,
            parentColumns = ["id"],
            childColumns = ["farmerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PaymentTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val farmerId: Long,
    val amount: Double,
    val date: Long,
    val note: String? = null
)
