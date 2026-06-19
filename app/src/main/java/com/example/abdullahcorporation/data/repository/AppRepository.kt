package com.example.abdullahcorporation.data.repository

import androidx.room.Transaction
import com.example.abdullahcorporation.data.local.dao.*
import com.example.abdullahcorporation.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val productDao: ProductDao,
    private val farmerDao: FarmerDao,
    private val invoiceDao: InvoiceDao,
    private val paymentDao: PaymentDao
) {
    // Products
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)
    suspend fun getProductById(id: Long) = productDao.getProductById(id)

    // Farmers
    fun getAllFarmers(): Flow<List<Farmer>> = farmerDao.getAllFarmers()
    suspend fun insertFarmer(farmer: Farmer) = farmerDao.insertFarmer(farmer)
    suspend fun updateFarmer(farmer: Farmer) = farmerDao.updateFarmer(farmer)
    suspend fun deleteFarmer(farmer: Farmer) = farmerDao.deleteFarmer(farmer)
    suspend fun getFarmerById(id: Long) = farmerDao.getFarmerById(id)

    // Invoices
    fun getAllInvoices(): Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    
    suspend fun insertInvoice(invoice: Invoice, items: List<InvoiceItem>) {
        val invoiceId = invoiceDao.insertInvoice(invoice)
        val itemsWithId = items.map { it.copy(invoiceId = invoiceId) }
        invoiceDao.insertInvoiceItems(itemsWithId)
        
        // Update Stock
        items.forEach { item ->
            productDao.decreaseStock(item.productId, item.quantity)
        }
        
        // Update Farmer Balance
        farmerDao.updateBalance(invoice.farmerId, invoice.remainingBalance)
    }

    suspend fun deleteInvoice(invoiceId: Long) {
        val invoice = invoiceDao.getInvoiceByIdSync(invoiceId) ?: return
        val items = invoiceDao.getItemsForInvoiceSync(invoiceId)
        
        // Reverse Stock
        items.forEach { item ->
            productDao.increaseStock(item.productId, item.quantity)
        }
        
        // Reverse Farmer Balance
        farmerDao.updateBalance(invoice.farmerId, -invoice.remainingBalance)
        
        // Delete Invoice and Items
        invoiceDao.deleteItemsForInvoice(invoiceId)
        invoiceDao.deleteInvoice(invoice)
    }

    suspend fun updateInvoice(invoice: Invoice, items: List<InvoiceItem>) {
        // 1. Revert impacts of the old invoice
        val oldInvoice = invoiceDao.getInvoiceByIdSync(invoice.id) ?: return
        val oldItems = invoiceDao.getItemsForInvoiceSync(invoice.id)
        
        oldItems.forEach { item ->
            productDao.increaseStock(item.productId, item.quantity)
        }
        farmerDao.updateBalance(oldInvoice.farmerId, -oldInvoice.remainingBalance)
        
        // 2. Clear old items
        invoiceDao.deleteItemsForInvoice(invoice.id)
        
        // 3. Update invoice record
        invoiceDao.insertInvoice(invoice) // REPLACE strategy handles update
        
        // 4. Insert new items and apply impacts
        val itemsWithId = items.map { it.copy(invoiceId = invoice.id) }
        invoiceDao.insertInvoiceItems(itemsWithId)
        
        items.forEach { item ->
            productDao.decreaseStock(item.productId, item.quantity)
        }
        farmerDao.updateBalance(invoice.farmerId, invoice.remainingBalance)
    }

    fun getItemsForInvoice(invoiceId: Long): Flow<List<InvoiceItem>> = invoiceDao.getItemsForInvoice(invoiceId)
    fun getTotalOutstanding(): Flow<Double?> = invoiceDao.getTotalOutstanding()
    fun getAllInvoiceItems(): Flow<List<InvoiceItem>> = invoiceDao.getAllInvoiceItems()

    // Payments
    fun getAllPayments(): Flow<List<PaymentTransaction>> = paymentDao.getAllPayments()
    fun getPaymentsForFarmer(farmerId: Long): Flow<List<PaymentTransaction>> = paymentDao.getPaymentsForFarmer(farmerId)
    suspend fun insertPayment(payment: PaymentTransaction) {
        paymentDao.insertPayment(payment)
        // Update Farmer Balance (decrease)
        farmerDao.updateBalance(payment.farmerId, -payment.amount)
    }
}
