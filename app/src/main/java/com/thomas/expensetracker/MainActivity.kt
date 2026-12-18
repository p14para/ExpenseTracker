package com.thomas.expensetracker


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton

private val AppBackground = Color(0xFFF4F6FA)
private val Navy = Color(0xFF172554)
private val Green = Color(0xFF15803D)
private val Red = Color(0xFFDC2626)

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class TransactionFilter {
    ALL,
    INCOME,
    EXPENSE
}

data class Transaction(
    val id: Long,
    val title: String,
    val category: String,
    val amount: Double,
    val type: TransactionType
)


fun formatMoney(amount: Double): String {
    return String.format(Locale("el", "GR"), "%.2f", amount)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DatabaseProvider.getDatabase(applicationContext)
        val transactionDao = database.transactionDao()

        setContent {
            MaterialTheme {
                ExpenseDashboard(transactionDao)
            }
        }
    }
}

@Composable
fun TransactionRow(
    title: String,
    category: String,
    amount: String,
    amountColor: Color,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = Navy
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = category,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            Text(
                text = amount,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    onDelete()
                }
            ) {
                Text("Διαγραφή")
            }
        }
    }
}

@Composable
fun ExpenseDashboard(transactionDao: TransactionDao) {


    var showMessage by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.INCOME) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(TransactionFilter.ALL) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }


    var transactions by remember {
        mutableStateOf(
            listOf(
                Transaction(1L, "Supermarket", "Φαγητό", 65.0, TransactionType.EXPENSE),
                Transaction(2L, "Μισθός", "Έσοδα", 1500.0, TransactionType.INCOME),
                Transaction(3L, "Καύσιμα", "Μεταφορές", 45.0, TransactionType.EXPENSE),
                Transaction(4L, "Καφές", "Φαγητό", 3.5, TransactionType.EXPENSE),
                Transaction(5L, "Βενζίνη", "Μεταφορές", 50.0, TransactionType.EXPENSE)
            )
        )
    }

    val filteredTransactions = transactions.filter { transaction ->
        when (selectedFilter) {
            TransactionFilter.ALL -> true
            TransactionFilter.INCOME -> transaction.type == TransactionType.INCOME
            TransactionFilter.EXPENSE -> transaction.type == TransactionType.EXPENSE
        }
    }

    val income = transactions
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }

    val expenses = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }

    val balance = income - expenses
    val formattedBalance = formatMoney(balance)
    val formattedIncome = formatMoney(income)
    val formattedExpenses = formatMoney(expenses)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp)
        ) {
            Text(
                text = "ExpenseTracker",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Τα οικονομικά σου, με μια ματιά",
                color = Color.DarkGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Navy,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                Text(
                    text = "Συνολικό υπόλοιπο",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "€$formattedBalance",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Έσοδα",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "+ €$formattedIncome",
                            color = Color(0xFF86EFAC),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = "Έξοδα",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "- €$formattedExpenses",
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Πρόσφατες συναλλαγές",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        selectedFilter = TransactionFilter.ALL
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedFilter == TransactionFilter.ALL) {
                            Navy
                        } else {
                            Color.LightGray
                        },
                        contentColor = Color.White
                    )
                ) {
                    Text("Όλες")
                }
                Button(
                    onClick = {
                        selectedFilter = TransactionFilter.INCOME
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedFilter == TransactionFilter.INCOME) {
                            Navy
                        } else {
                            Color.LightGray
                        },
                        contentColor = Color.White
                    )
                ) {
                    Text("Εσοδα")
                }
                Button(
                    onClick = {
                        selectedFilter = TransactionFilter.EXPENSE
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedFilter == TransactionFilter.EXPENSE) {
                            Navy
                        } else {
                            Color.LightGray
                        },
                        contentColor = Color.White
                    )
                ) {
                    Text("Έξοδα")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    showMessage = true
                },
            ) {
                Text("+ Προσθήκη συναλλαγής") //text
            }

            if (showMessage) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Τίτλος") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Κατηγορία") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        errorMessage = ""
                    },
                    label = { Text("Ποσό") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            type = TransactionType.INCOME
                        },
                        colors = if (type == TransactionType.INCOME) {
                            ButtonDefaults.buttonColors(
                                containerColor = Green,
                                contentColor = Color.White
                            )
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Green
                            )
                        }
                    ) {
                        Text("Εσοδο")
                    }

                    Button(
                        onClick = {
                            type = TransactionType.EXPENSE
                        },
                        colors = if (type == TransactionType.EXPENSE) {
                            ButtonDefaults.buttonColors(
                                containerColor = Red,
                                contentColor = Color.White
                            )
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Red
                            )
                        }
                    ) {
                        Text("Έξοδο")
                    }
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val numericAmount = amount.toDoubleOrNull()
                        val isFormValid = title.isNotBlank() &&
                                category.isNotBlank()
                                && numericAmount != null
                        if (title.isBlank()) {
                            errorMessage = "Το πεδίο Τίτλος είναι υποχρεωτικό."
                        } else if (category.isBlank()) {
                            errorMessage = "Το πεδίο Κατηγορία είναι υποχρεωτικό."
                        } else if (numericAmount == null) {
                            errorMessage = "Παρακαλώ εισάγετε έγκυρο ποσό."
                        } else {
                            transactions = transactions + Transaction(
                                id = System.currentTimeMillis(),
                                title = title,
                                category = category,
                                amount = numericAmount,
                                type = type
                            )
                            title = ""
                            category = ""
                            amount = ""
                            showMessage = false
                            errorMessage = ""
                        }
                    }
                ) {
                    Text("Αποθήκευση")
                }
            }

            if (filteredTransactions.isEmpty()) {
                Text(
                    text = "Δεν υπάρχουν συναλλαγές για εμφάνιση",
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                filteredTransactions.forEach { transaction ->
                    val sign = if (transaction.type == TransactionType.INCOME) "+" else "-"
                    TransactionRow(
                        title = transaction.title,
                        category = transaction.category,
                        amount = sign + " €" + formatMoney(transaction.amount),
                        amountColor = if (transaction.type == TransactionType.INCOME) Green else Red,
                        onDelete = {
                            transactionToDelete = transaction
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Επιβεβαίωση διαγραφής")
            },
            text = {
                Text("Είσαι σίγουρος ότι θέλεις να διαγράψεις αυτή τη συναλλαγή;")
            },
            confirmButton = {
                TextButton(onClick = {
                    transactionToDelete?.let { transaction ->
                        transactions = transactions.filter {
                            it.id != transaction.id
                        }
                    }
                    transactionToDelete = null
                    showDeleteDialog = false
                }) {
                    Text("Ναι")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) {
                    Text("Ακύρωση")
                }
            }
        )
    }
}

