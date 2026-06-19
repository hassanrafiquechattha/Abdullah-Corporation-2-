package com.example.abdullahcorporation.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.abdullahcorporation.data.local.dao.*
import com.example.abdullahcorporation.data.local.entity.*

@Database(
    entities = [
        Product::class,
        Farmer::class,
        Invoice::class,
        InvoiceItem::class,
        PaymentTransaction::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun farmerDao(): FarmerDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "abdullah_corp_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
