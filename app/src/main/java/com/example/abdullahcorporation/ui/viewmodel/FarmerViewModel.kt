package com.example.abdullahcorporation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.abdullahcorporation.data.local.entity.Farmer
import com.example.abdullahcorporation.data.local.entity.PaymentTransaction
import com.example.abdullahcorporation.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FarmerViewModel(private val repository: AppRepository) : ViewModel() {
    val farmers: StateFlow<List<Farmer>> = repository.getAllFarmers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addFarmer(farmer: Farmer) {
        viewModelScope.launch {
            repository.insertFarmer(farmer)
        }
    }

    fun recordPayment(payment: PaymentTransaction) {
        viewModelScope.launch {
            repository.insertPayment(payment)
        }
    }
    
    fun getPaymentsForFarmer(farmerId: Long) = repository.getPaymentsForFarmer(farmerId)
    
    fun getFarmerById(id: Long) = viewModelScope.launch {
        repository.getFarmerById(id)
    }
}
