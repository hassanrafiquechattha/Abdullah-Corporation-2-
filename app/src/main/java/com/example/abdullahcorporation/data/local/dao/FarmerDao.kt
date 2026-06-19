package com.example.abdullahcorporation.data.local.dao

import androidx.room.*
import com.example.abdullahcorporation.data.local.entity.Farmer
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmerDao {
    @Query("SELECT * FROM farmers")
    fun getAllFarmers(): Flow<List<Farmer>>

    @Query("SELECT * FROM farmers WHERE id = :id")
    suspend fun getFarmerById(id: Long): Farmer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer)

    @Update
    suspend fun updateFarmer(farmer: Farmer)

    @Delete
    suspend fun deleteFarmer(farmer: Farmer)

    @Query("UPDATE farmers SET currentBalance = currentBalance + :amount WHERE id = :farmerId")
    suspend fun updateBalance(farmerId: Long, amount: Double)
}
