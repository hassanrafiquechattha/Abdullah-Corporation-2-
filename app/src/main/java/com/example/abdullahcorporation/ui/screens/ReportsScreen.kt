package com.example.abdullahcorporation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.abdullahcorporation.ui.viewmodel.InvoiceViewModel
import com.example.abdullahcorporation.ui.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    factory: ViewModelFactory,
    onBack: () -> Unit
) {
    val viewModel: InvoiceViewModel = viewModel(factory = factory)
    val allItems by viewModel.allInvoiceItems.collectAsState()

    val totalRevenue = allItems.sumOf { it.quantity * it.saleRateAtTime }
    val totalCost = allItems.sumOf { it.quantity * it.purchaseRateAtTime }
    val totalProfit = totalRevenue - totalCost

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Insights") },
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
            // Metrics Cards
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Estimated Net Profit", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Rs. ${String.format("%.2f", totalProfit)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricSmallCard("Revenue", totalRevenue, Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
                MetricSmallCard("Total Cost", totalCost, Modifier.weight(1f), MaterialTheme.colorScheme.surfaceVariant)
            }

            Text("Sales Breakdown", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allItems) { item ->
                    val profit = (item.saleRateAtTime - item.purchaseRateAtTime) * item.quantity
                    ListItem(
                        headlineContent = { Text(item.productName) },
                        supportingContent = { Text("Qty: ${item.quantity} | Profit: Rs. ${String.format("%.2f", profit)}") },
                        trailingContent = { Text("Rs. ${String.format("%.2f", item.quantity * item.saleRateAtTime)}") }
                    )
                }
            }
        }
    }
}

@Composable
fun MetricSmallCard(title: String, value: Double, modifier: Modifier, containerColor: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text("Rs. ${String.format("%.0f", value)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
