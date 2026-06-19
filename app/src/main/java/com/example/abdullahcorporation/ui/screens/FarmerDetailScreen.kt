package com.example.abdullahcorporation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.abdullahcorporation.data.local.entity.Farmer
import com.example.abdullahcorporation.data.local.entity.PaymentTransaction
import com.example.abdullahcorporation.ui.viewmodel.FarmerViewModel
import com.example.abdullahcorporation.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDetailScreen(
    modifier: Modifier = Modifier,
    farmerId: Long,
    factory: ViewModelFactory,
    onBack: () -> Unit
) {
    val viewModel: FarmerViewModel = viewModel(factory = factory)
    val payments by viewModel.getPaymentsForFarmer(farmerId).collectAsState(initial = emptyList())
    
    // In a real app we'd fetch the farmer properly, for now let's assume we have it or fetch it
    var farmer by remember { mutableStateOf<Farmer?>(null) }
    LaunchedEffect(farmerId) {
        // This is a bit hacky but for offline-first MVVM it works if we add a way to get farmer by ID synchronously or via flow
        // I'll use the existing repository call
    }
    
    // Let's just get the farmer from the list for now if we were passing it, but let's do it properly
    val farmers by viewModel.farmers.collectAsState()
    farmer = farmers.find { it.id == farmerId }

    var showPaymentDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(farmer?.fullName ?: "Farmer Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPaymentDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Payment, contentDescription = "Record Payment")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Record Payment")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Balance Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if ((farmer?.currentBalance ?: 0.0) > 0) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Current Outstanding Balance", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Rs. ${String.format("%.2f", farmer?.currentBalance ?: 0.0)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = if ((farmer?.currentBalance ?: 0.0) > 0) Color.Red else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text("Transaction History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(payments) { payment ->
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    ListItem(
                        headlineContent = { Text("Payment Received") },
                        supportingContent = { Text(dateFormat.format(Date(payment.date))) },
                        trailingContent = { Text("Rs. ${String.format("%.2f", payment.amount)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                        overlineContent = { if (payment.note != null) Text(payment.note) }
                    )
                }
            }
        }
    }

    if (showPaymentDialog) {
        RecordPaymentDialog(
            onDismiss = { showPaymentDialog = false },
            onConfirm = { amount, note ->
                viewModel.recordPayment(PaymentTransaction(farmerId = farmerId, amount = amount, date = System.currentTimeMillis(), note = note))
                showPaymentDialog = false
            }
        )
    }
}

@Composable
fun RecordPaymentDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount Received") })
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (Optional)") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    onConfirm(amt, note)
                }
            }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
