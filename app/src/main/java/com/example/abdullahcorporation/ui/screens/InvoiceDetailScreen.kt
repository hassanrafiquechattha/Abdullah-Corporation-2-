package com.example.abdullahcorporation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.abdullahcorporation.data.local.entity.Invoice
import com.example.abdullahcorporation.data.local.entity.InvoiceItem
import com.example.abdullahcorporation.ui.viewmodel.InvoiceViewModel
import com.example.abdullahcorporation.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailScreen(
    modifier: Modifier = Modifier,
    invoiceId: Long,
    factory: ViewModelFactory,
    onBack: () -> Unit,
    onEdit: (Invoice) -> Unit
) {
    val viewModel: InvoiceViewModel = viewModel(factory = factory)
    val invoices by viewModel.invoices.collectAsState()
    val invoice = invoices.find { it.id == invoiceId }
    val items by viewModel.getItemsForInvoice(invoiceId).collectAsState(initial = emptyList())

    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(invoice?.invoiceNumber ?: "Invoice Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { invoice?.let { onEdit(it) } }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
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
            if (invoice == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Invoice not found.")
                }
            } else {
                // Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                        Text("Date: ${dateFormat.format(Date(invoice.date))}", style = MaterialTheme.typography.bodyMedium)
                        Text("Status: ${invoice.status}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                        HorizontalDivider()
                        DetailRow("Grand Total:", "Rs. ${String.format(Locale.US, "%.2f", invoice.totalAmount)}", isBold = true)
                        DetailRow("Amount Paid:", "Rs. ${String.format(Locale.US, "%.2f", invoice.amountReceived)}")
                        DetailRow("Remaining:", "Rs. ${String.format(Locale.US, "%.2f", invoice.remainingBalance)}", color = if (invoice.remainingBalance > 0) Color.Red else MaterialTheme.colorScheme.primary)
                    }
                }

                Text("Items", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items) { item ->
                        ListItem(
                            headlineContent = { Text(item.productName) },
                            supportingContent = { Text("Qty: ${item.quantity} @ Rs. ${item.saleRateAtTime}") },
                            trailingContent = { Text("Rs. ${String.format(Locale.US, "%.2f", item.quantity * item.saleRateAtTime)}") }
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Invoice") },
            text = { Text("Are you sure you want to delete this invoice? This will restore stock and reverse the farmer's balance.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteInvoice(invoiceId)
                    showDeleteConfirm = false
                    onBack()
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String, isBold: Boolean = false, color: Color = Color.Unspecified) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, color = color)
    }
}
