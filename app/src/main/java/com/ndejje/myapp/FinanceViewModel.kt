package com.ndejje.myapp

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FinanceViewModel : ViewModel() {
    private val _transactions = mutableStateListOf<Transaction>()
    val transactions: List<Transaction> get() = _transactions

    private val _updates = mutableStateListOf<UpdateItem>()
    val updates: List<UpdateItem> get() = _updates

    init {
        // Sample data
        addTransaction("Salary", 5000.0, TransactionType.INCOME, "Work")
        addTransaction("Groceries", 150.0, TransactionType.EXPENSE, "Food")
        addTransaction("Rent", 1200.0, TransactionType.EXPENSE, "Housing")
        addTransaction("Internet", 60.0, TransactionType.EXPENSE, "Utilities")

        // Initial updates
        addUpdate(
            "Welcome to FinTrack v1.0",
            "We are thrilled to launch FinTrack! Start managing your finances, tracking income/expenses, and planning budgets with ease. Stay tuned for new updates.",
            "System"
        )
        addUpdate(
            "5 Tips to Save Money",
            "Saving money is about developing good habits. 1. Budget strictly. 2. Track every penny. 3. Cut down on dining out. 4. Automate your savings. 5. Review subscriptions monthly.",
            "Education"
        )
        addUpdate(
            "Market Update: Tech Stocks Rise",
            "Tech shares surged today on news of strong corporate earnings and decreasing inflation indices. Analysts suggest a cautious but positive outlook for retail investors.",
            "Market"
        )
    }

    fun addTransaction(title: String, amount: Double, type: TransactionType, category: String) {
        val transaction = Transaction(
            title = title,
            amount = amount,
            type = type,
            category = category
        )
        _transactions.add(0, transaction) // Add to the top of the list
    }

    fun removeTransaction(transaction: Transaction) {
        _transactions.remove(transaction)
    }

    fun updateTransaction(oldTransaction: Transaction, newTitle: String, newAmount: Double, newType: TransactionType, newCategory: String) {
        val index = _transactions.indexOf(oldTransaction)
        if (index != -1) {
            _transactions[index] = oldTransaction.copy(
                title = newTitle,
                amount = newAmount,
                type = newType,
                category = newCategory
            )
        }
    }

    fun addUpdate(title: String, description: String, category: String) {
        val update = UpdateItem(
            title = title,
            description = description,
            category = category
        )
        _updates.add(0, update)
    }

    fun getTotalBalance(): Double {
        return _transactions.sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
    }

    fun getTotalIncome(): Double {
        return _transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }

    fun getTotalExpense(): Double {
        return _transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
}
