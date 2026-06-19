package com.example.abdullahcorporation.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.abdullahcorporation.data.local.entity.Farmer
import com.example.abdullahcorporation.data.local.entity.Invoice
import com.example.abdullahcorporation.data.local.entity.InvoiceItem
import com.example.abdullahcorporation.data.local.entity.Product
import com.example.abdullahcorporation.ui.viewmodel.FarmerViewModel
import com.example.abdullahcorporation.ui.viewmodel.InventoryViewModel
import com.example.abdullahcorporation.ui.viewmodel.InvoiceViewModel
import com.example.abdullahcorporation.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.flow.first
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewInvoiceScreen(
    modifier: Modifier = Modifier,
    factory: ViewModelFactory,
    editingInvoiceId: Long? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val invoiceViewModel: InvoiceViewModel = viewModel(factory = factory)
    val inventoryViewModel: InventoryViewModel = viewModel(factory = factory)
    val farmerViewModel: FarmerViewModel = viewModel(factory = factory)

    val products by inventoryViewModel.products.collectAsState()
    val farmers by farmerViewModel.farmers.collectAsState()

    var selectedFarmer by remember { mutableStateOf<Farmer?>(null) }
    val selectedItems = remember { mutableStateListOf<InvoiceItem>() }
    var amountReceived by remember { mutableStateOf("") }
    var manualTotalAmount by remember { mutableStateOf<Double?>(null) }
    var isEditingTotal by remember { mutableStateOf(false) }

    var showAddFarmerDialog by remember { mutableStateOf(false) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    // Load editing data
    LaunchedEffect(editingInvoiceId) {
        if (editingInvoiceId != null) {
            val invoiceList = invoiceViewModel.invoices.first()
            val invoiceToEdit = invoiceList.find { it.id == editingInvoiceId }
            if (invoiceToEdit != null) {
                selectedFarmer = farmers.find { it.id == invoiceToEdit.farmerId }
                amountReceived = invoiceToEdit.amountReceived.toString()
                manualTotalAmount = invoiceToEdit.totalAmount
                
                val items = invoiceViewModel.getItemsForInvoice(editingInvoiceId).first()
                selectedItems.clear()
                selectedItems.addAll(items)
            }
        }
    }

    val calculatedTotal = selectedItems.sumOf { it.quantity * it.saleRateAtTime }
    val currentTotal = manualTotalAmount ?: calculatedTotal
    val remainingBalance = currentTotal - (amountReceived.toDoubleOrNull() ?: 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editingInvoiceId != null) "Edit Invoice" else "New Invoice (نیا انوائس)") },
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
            // Farmer Selection
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    FarmerSelector(
                        farmers = farmers,
                        selectedFarmer = selectedFarmer,
                        onSelect = { selectedFarmer = it }
                    )
                }
                IconButton(onClick = { showAddFarmerDialog = true }, colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Icon(Icons.Default.Add, contentDescription = "Add Farmer")
                }
            }

            // Product Selection
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ProductSelector(
                        products = products,
                        onAdd = { product, qty ->
                            val existing = selectedItems.find { it.productId == product.id }
                            if (existing != null) {
                                val index = selectedItems.indexOf(existing)
                                selectedItems[index] = existing.copy(quantity = existing.quantity + qty)
                            } else {
                                selectedItems.add(
                                    InvoiceItem(
                                        invoiceId = editingInvoiceId ?: 0,
                                        productId = product.id,
                                        productName = product.name,
                                        quantity = qty,
                                        saleRateAtTime = product.saleRate,
                                        purchaseRateAtTime = product.purchaseRate
                                    )
                                )
                            }
                        }
                    )
                }
                IconButton(onClick = { showAddProductDialog = true }, colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Icon(Icons.Default.Add, contentDescription = "Add Product")
                }
            }

            // Items List
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(selectedItems) { item ->
                    ListItem(
                        headlineContent = { Text("${item.productName} x ${item.quantity}") },
                        supportingContent = { Text("Rate: Rs. ${item.saleRateAtTime} | Total: Rs. ${String.format(Locale.US, "%.2f", item.quantity * item.saleRateAtTime)}") },
                        trailingContent = {
                            IconButton(onClick = { selectedItems.remove(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                            }
                        }
                    )
                }
            }

            // Billing Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Amount to be Paid:", fontWeight = FontWeight.Bold)
                        if (isEditingTotal) {
                            OutlinedTextField(
                                value = manualTotalAmount?.toString() ?: calculatedTotal.toString(),
                                onValueChange = { manualTotalAmount = it.toDoubleOrNull() },
                                modifier = Modifier.width(150.dp),
                                label = { Text("Total") }
                            )
                            IconButton(onClick = { isEditingTotal = false }) {
                                Icon(Icons.Default.Add, contentDescription = "Done")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Rs. ${String.format(Locale.US, "%.2f", currentTotal)}", style = MaterialTheme.typography.titleMedium)
                                IconButton(onClick = { isEditingTotal = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Total", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = amountReceived,
                        onValueChange = { amountReceived = it },
                        label = { Text("Amount Received (ادائیگی)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    HorizontalDivider()
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Remaining Balance:", fontWeight = FontWeight.Bold, color = if (remainingBalance > 0) Color.Red else MaterialTheme.colorScheme.primary)
                        Text("Rs. ${String.format(Locale.US, "%.2f", remainingBalance)}", color = if (remainingBalance > 0) Color.Red else MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Button(
                onClick = {
                    val farmer = selectedFarmer
                    if (farmer != null && selectedItems.isNotEmpty()) {
                        val invoice = Invoice(
                            id = editingInvoiceId ?: 0,
                            invoiceNumber = if (editingInvoiceId != null) "INV-$editingInvoiceId" else "INV-${System.currentTimeMillis()}",
                            farmerId = farmer.id,
                            date = System.currentTimeMillis(),
                            totalAmount = currentTotal,
                            amountReceived = amountReceived.toDoubleOrNull() ?: 0.0,
                            remainingBalance = remainingBalance,
                            status = "Shipped"
                        )
                        if (editingInvoiceId != null) {
                            invoiceViewModel.updateInvoice(invoice, selectedItems.toList())
                            Toast.makeText(context, "Invoice Updated Successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            invoiceViewModel.createInvoice(invoice, selectedItems.toList())
                            Toast.makeText(context, "Invoice Saved Successfully", Toast.LENGTH_SHORT).show()
                        }
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = selectedFarmer != null && selectedItems.isNotEmpty()
            ) {
                Text(if (editingInvoiceId != null) "Update Invoice" else "Save Invoice")
            }
        }
    }

    if (showAddFarmerDialog) {
        AddFarmerDialog(
            onDismiss = { showAddFarmerDialog = false },
            onConfirm = { farmer ->
                farmerViewModel.addFarmer(farmer)
                showAddFarmerDialog = false
            }
        )
    }

    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onConfirm = { product ->
                inventoryViewModel.addProduct(product)
                showAddProductDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerSelector(
    farmers: List<Farmer>,
    selectedFarmer: Farmer?,
    onSelect: (Farmer) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredFarmers = farmers.filter { it.fullName.contains(searchQuery, ignoreCase = true) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedFarmer?.fullName ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Select Customer (گاہک منتخب کریں)") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            placeholder = { Text("Choose a farmer") }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Farmer") },
                modifier = Modifier.padding(8.dp).fillMaxWidth()
            )
            filteredFarmers.forEach { farmer ->
                DropdownMenuItem(
                    text = { Text(farmer.fullName) },
                    onClick = {
                        onSelect(farmer)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductSelector(
    products: List<Product>,
    onAdd: (Product, Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    val filteredProducts = products.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Add Product (پروڈکٹ شامل کریں)") },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                placeholder = { Text("Choose a product") }
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Product") },
                    modifier = Modifier.padding(8.dp).fillMaxWidth()
                )
                filteredProducts.forEach { product ->
                    DropdownMenuItem(
                        text = { Text("${product.name} (${product.inHand} in hand)") },
                        onClick = {
                            onAdd(product, quantity.toIntOrNull() ?: 1)
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text("Qty") },
            modifier = Modifier.width(80.dp)
        )
    }
}
