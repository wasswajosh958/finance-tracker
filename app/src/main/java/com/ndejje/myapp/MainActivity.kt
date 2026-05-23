package com.ndejje.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ndejje.myapp.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf("splash") }
                var selectedResourceId by remember { mutableStateOf("") }

                when (currentScreen) {
                    "splash" -> SplashScreen(onTimeout = { currentScreen = "login" })
                    "login" -> LoginScreen(onLoginSuccess = { currentScreen = "main" })
                    "main" -> MainContent(viewModel, onNavigate = { currentScreen = it })
                    "about" -> AboutScreen(onBack = { currentScreen = "main" })
                    "admin" -> AdminUploadScreen(viewModel = viewModel, onBack = { currentScreen = "main" })
                    "updates" -> UpdatesScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "main" },
                        onSelectUpdate = { id ->
                            selectedResourceId = id
                            currentScreen = "resource_detail"
                        }
                    )
                    "resource_detail" -> ResourceDetailScreen(
                        resourceId = selectedResourceId,
                        viewModel = viewModel,
                        onBack = { currentScreen = "updates" }
                    )
                }
            }
        }
    }
}

@Composable
fun MainContent(viewModel: FinanceViewModel, onNavigate: (String) -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            var showAddDialog by remember { mutableStateOf(false) }
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
            if (showAddDialog) {
                AddTransactionDialog(
                    onDismiss = { showAddDialog = false },
                    onAdd = { title, amount, type, category ->
                        viewModel.addTransaction(title, amount, type, category)
                        showAddDialog = false
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("updates") },
                    icon = { Icon(Icons.Default.List, contentDescription = "Updates") },
                    label = { Text("Updates") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("admin") },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Admin") },
                    label = { Text("Admin") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigate("about") },
                    icon = { Icon(Icons.Default.Info, contentDescription = "About") },
                    label = { Text("About") }
                )
            }
        }
    ) { innerPadding ->
        FinTrackScreen(
            modifier = Modifier.padding(innerPadding),
            viewModel = viewModel
        )
    }
}

@Composable
fun FinTrackScreen(modifier: Modifier = Modifier, viewModel: FinanceViewModel) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "FinTrack Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        SummarySection(
            balance = viewModel.getTotalBalance(),
            income = viewModel.getTotalIncome(),
            expense = viewModel.getTotalExpense()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.transactions) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    onDelete = { viewModel.removeTransaction(transaction) },
                    onEdit = { title, amount, type, category ->
                        viewModel.updateTransaction(transaction, title, amount, type, category)
                    }
                )
            }
        }
    }
}

@Composable
fun SummarySection(balance: Double, income: Double, expense: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Total Balance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Text(
                text = "$${String.format("%.2f", balance)}",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (balance >= 0) Color(0xFF1B5E20) else Color(0xFFB71C1C)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryItem(label = "Income", value = income, color = Color(0xFF1B5E20))
                SummaryItem(label = "Expense", value = expense, color = Color(0xFFB71C1C))
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(
            text = "$${String.format("%.2f", value)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onDelete: () -> Unit,
    onEdit: (String, Double, TransactionType, String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = transaction.title, fontWeight = FontWeight.Bold)
                Text(text = transaction.category, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "${if (transaction.type == TransactionType.INCOME) "+" else "-"}$${String.format("%.2f", transaction.amount)}",
                color = if (transaction.type == TransactionType.INCOME) Color(0xFF2E7D32) else Color.Red,
                fontWeight = FontWeight.Bold
            )
            Row {
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }

    if (showEditDialog) {
        AddTransactionDialog(
            titleInitial = transaction.title,
            amountInitial = transaction.amount.toString(),
            typeInitial = transaction.type,
            categoryInitial = transaction.category,
            onDismiss = { showEditDialog = false },
            onAdd = { title, amount, type, category ->
                onEdit(title, amount, type, category)
                showEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    titleInitial: String = "",
    amountInitial: String = "",
    typeInitial: TransactionType = TransactionType.EXPENSE,
    categoryInitial: String = "",
    onDismiss: () -> Unit,
    onAdd: (String, Double, TransactionType, String) -> Unit
) {
    var title by remember { mutableStateOf(titleInitial) }
    var amount by remember { mutableStateOf(amountInitial) }
    var type by remember { mutableStateOf(typeInitial) }
    var category by remember { mutableStateOf(categoryInitial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == TransactionType.INCOME, onClick = { type = TransactionType.INCOME })
                    Text("Income")
                    Spacer(modifier = Modifier.width(8.dp))
                    RadioButton(selected = type == TransactionType.EXPENSE, onClick = { type = TransactionType.EXPENSE })
                    Text("Expense")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amountDouble = amount.toDoubleOrNull() ?: 0.0
                if (title.isNotBlank() && amountDouble > 0) {
                    onAdd(title, amountDouble, type, category)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun FinTrackPreview() {
    val viewModel = FinanceViewModel()
    MyApplicationTheme {
        FinTrackScreen(viewModel = viewModel)
    }
}
