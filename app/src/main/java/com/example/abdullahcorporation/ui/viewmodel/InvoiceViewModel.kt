package com.example.abdullahcorporation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.abdullahcorporation.data.local.entity.Invoice
import com.example.abdullahcorporation.data.local.entity.InvoiceItem
import com.example.abdullahcorporation.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvoiceViewModel(private val repository: AppRepository) : ViewModel() {
    val invoices: StateFlow<List<Invoice>> = repository.getAllInvoices()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun createInvoice(invoice: Invoice, items: List<InvoiceItem>) {
        viewModelScope.launch {
            repository.insertInvoice(invoice, items)
        }
    }

    fun deleteInvoice(invoiceId: Long) {
        viewModelScope.launch {
            repository.deleteInvoice(invoiceId)
        }
    }

    fun updateInvoice(invoice: Invoice, items: List<InvoiceItem>) {
        viewModelScope.launch {
            repository.updateInvoice(invoice, items)
        }
    }

    fun getItemsForInvoice(invoiceId: Long) = repository.getItemsForInvoice(invoiceId)
    
    val allInvoiceItems: StateFlow<List<InvoiceItem>> = repository.getAllInvoiceItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
