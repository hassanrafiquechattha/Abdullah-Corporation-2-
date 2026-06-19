package com.example.abdullahcorporation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.abdullahcorporation.data.local.db.AppDatabase
import com.example.abdullahcorporation.data.repository.AppRepository
import com.example.abdullahcorporation.ui.theme.AbdullahCorpTheme
import com.example.abdullahcorporation.ui.viewmodel.ViewModelFactory
import com.example.abdullahcorporation.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(
            database.productDao(),
            database.farmerDao(),
            database.invoiceDao(),
            database.paymentDao()
        )
        val factory = ViewModelFactory(repository)

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            
            AbdullahCorpTheme(darkTheme = isDarkMode) {
                MainApp(factory, isDarkMode, onThemeToggle = { isDarkMode = !isDarkMode })
            }
        }
    }
}

@Composable
fun MainApp(factory: ViewModelFactory, isDarkMode: Boolean, onThemeToggle: () -> Unit) {
    var currentScreen by remember { mutableStateOf("dashboard") }
    var selectedFarmerId by remember { mutableStateOf<Long?>(null) }
    var selectedInvoiceId by remember { mutableStateOf<Long?>(null) }
    var editingInvoiceId by remember { mutableStateOf<Long?>(null) }

    BackHandler(enabled = currentScreen != "dashboard") {
        when (currentScreen) {
            "farmer_detail" -> currentScreen = "farmers"
            "invoice_detail" -> currentScreen = "orders"
            "new_invoice" -> {
                editingInvoiceId = null
                currentScreen = "dashboard"
            }
            else -> currentScreen = "dashboard"
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (currentScreen) {
            "dashboard" -> DashboardScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onNavigate = { currentScreen = it },
                isDarkMode = isDarkMode,
                onThemeToggle = onThemeToggle
            )
            "inventory" -> InventoryScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onBack = { currentScreen = "dashboard" }
            )
            "farmers" -> FarmerScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onBack = { currentScreen = "dashboard" },
                onFarmerClick = { 
                    selectedFarmerId = it
                    currentScreen = "farmer_detail"
                }
            )
            "farmer_detail" -> {
                selectedFarmerId?.let { id ->
                    FarmerDetailScreen(
                        modifier = Modifier.padding(innerPadding),
                        farmerId = id,
                        factory = factory,
                        onBack = { currentScreen = "farmers" }
                    )
                }
            }
            "new_invoice" -> NewInvoiceScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                editingInvoiceId = editingInvoiceId,
                onBack = { 
                    editingInvoiceId = null
                    currentScreen = "dashboard" 
                }
            )
            "orders" -> OrdersScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onBack = { currentScreen = "dashboard" },
                onInvoiceClick = {
                    selectedInvoiceId = it
                    currentScreen = "invoice_detail"
                }
            )
            "invoice_detail" -> {
                selectedInvoiceId?.let { id ->
                    InvoiceDetailScreen(
                        modifier = Modifier.padding(innerPadding),
                        invoiceId = id,
                        factory = factory,
                        onBack = { currentScreen = "orders" },
                        onEdit = { 
                            editingInvoiceId = it.id
                            currentScreen = "new_invoice"
                        }
                    )
                }
            }
            "reports" -> ReportsScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onBack = { currentScreen = "dashboard" }
            )
            "support" -> SupportScreen(
                modifier = Modifier.padding(innerPadding),
                onBack = { currentScreen = "dashboard" }
            )
            else -> DashboardScreen(
                modifier = Modifier.padding(innerPadding),
                factory = factory,
                onNavigate = { currentScreen = it },
                isDarkMode = isDarkMode,
                onThemeToggle = onThemeToggle
            )
        }
    }
}
