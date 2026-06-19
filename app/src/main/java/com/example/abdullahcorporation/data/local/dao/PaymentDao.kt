package com.example.abdullahcorporation.data.local.dao

import androidx.room.*
import com.example.abdullahcorporation.data.local.entity.PaymentTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentTransaction)

    @Query("SELECT * FROM payment_transactions WHERE farmerId = :farmerId")
    fun getPaymentsForFarmer(farmerId: Long): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM payment_transactions")
    fun getAllPayments(): Flow<List<PaymentTransaction>>
}
