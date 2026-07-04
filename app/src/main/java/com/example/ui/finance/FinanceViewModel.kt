package com.example.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FinanceTransaction
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    // Direct repository delegates
    val isFirebaseConnected = repository.isFirebaseConnected
    val userProfile = repository.userProfile
    val friends = repository.friends
    val transactions = repository.transactions

    // UI event state for loading and messaging
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _showMonthlyResetPrompt = MutableStateFlow(false)
    val showMonthlyResetPrompt: StateFlow<Boolean> = _showMonthlyResetPrompt.asStateFlow()

    var previousBudget: Double = 0.0

    // Derived states
    val remainingDaysInMonth: StateFlow<Int> = flow {
        emit(calculateRemainingDays())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    // Friends Owe You: Sum of positive friend net balances
    val totalFriendsOweUser: StateFlow<Double> = friends.map { friendList ->
        friendList.filter { it.netBalance > 0 }.sumOf { it.netBalance }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // You Owe Friends: Sum of negative friend net balances (expressed as absolute positive double)
    val totalUserOwesFriends: StateFlow<Double> = friends.map { friendList ->
        friendList.filter { it.netBalance < 0 }.sumOf { kotlin.math.abs(it.netBalance) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Daily Spending Limit: Remaining Balance / Remaining Days
    val dailySpendingLimit: StateFlow<Double> = combine(userProfile, remainingDaysInMonth) { profile, days ->
        val balance = profile?.currentBalance ?: 0.0
        val daysLeft = max(1, days)
        if (balance > 0) balance / daysLeft else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Analytics states
    val totalSpendingThisMonth: StateFlow<Double> = transactions.map { list ->
        list.filter { isCurrentMonth(it.date) && (it.type == FinanceTransaction.TYPE_EXPENSE || it.type == FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME) }
            .sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val spendingByCategory: StateFlow<Map<String, Double>> = transactions.map { list ->
        val map = list.filter { isCurrentMonth(it.date) && (it.type == FinanceTransaction.TYPE_EXPENSE || it.type == FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME) }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
        
        // Ensure default categories exist with at least 0.0 value or just return the map
        map
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // --- Actions ---

    fun loadData() {
        if (isFirebaseConnected.value) {
            repository.fetchFirebaseData()
        }
    }

    fun logout() {
        repository.logout()
    }

    fun setupMonthlyBudget(budget: Double, onComplete: (Boolean) -> Unit) {
        if (budget <= 0.0) {
            _message.value = "Please enter a budget greater than ₹0"
            onComplete(false)
            return
        }
        _isLoading.value = true
        repository.setupMonthlyBudget(budget) { success ->
            _isLoading.value = false
            if (success) {
                _message.value = "Monthly budget setup completed!"
                onComplete(true)
            } else {
                _message.value = "Failed to setup budget. Verify network connection."
                onComplete(false)
            }
        }
    }

    fun addFriend(name: String, onComplete: (Boolean) -> Unit) {
        if (name.isBlank()) {
            _message.value = "Friend name cannot be blank"
            onComplete(false)
            return
        }
        _isLoading.value = true
        repository.addNewFriend(name) { success ->
            _isLoading.value = false
            if (success) {
                _message.value = "Friend '$name' added successfully!"
                onComplete(true)
            } else {
                _message.value = "Failed to add friend."
                onComplete(false)
            }
        }
    }

    fun addExpense(amount: Double, category: String, note: String, onComplete: (Boolean) -> Unit) {
        if (amount <= 0.0) {
            _message.value = "Amount must be greater than ₹0"
            onComplete(false)
            return
        }
        val currentBalance = userProfile.value?.currentBalance ?: 0.0
        if (amount > currentBalance) {
            _message.value = "Overspending not allowed! (Available wallet: ₹${String.format(Locale.getDefault(), "%,.2f", currentBalance)})"
            onComplete(false)
            return
        }
        _isLoading.value = true
        repository.addExpense(amount, category, note, System.currentTimeMillis()) { success ->
            _isLoading.value = false
            if (success) {
                _message.value = "Spent ₹$amount on $category!"
                onComplete(true)
            } else {
                _message.value = "Failed to add expense."
                onComplete(false)
            }
        }
    }

    fun addFriendTransaction(
        friendId: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        onComplete: (Boolean) -> Unit
    ) {
        if (amount <= 0.0) {
            _message.value = "Amount must be greater than ₹0"
            onComplete(false)
            return
        }

        val profile = userProfile.value
        val currentBalance = profile?.currentBalance ?: 0.0
        val friendList = friends.value
        val friend = friendList.find { it.friendId == friendId }

        // Validation: Settlement can go beyond zero prevention
        if (type == FinanceTransaction.TYPE_SETTLEMENT && friend != null) {
            val outstanding = kotlin.math.abs(friend.netBalance)
            if (amount > outstanding) {
                _message.value = "Settlement amount cannot exceed outstanding balance of ₹${String.format(Locale.getDefault(), "%,.2f", outstanding)}."
                onComplete(false)
                return
            }
        }

        // Validation: Prevent overspending (outflows exceeding wallet cash)
        var willReduceBalance = false
        when (type) {
            FinanceTransaction.TYPE_LENT -> willReduceBalance = true
            FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> willReduceBalance = true
            FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> willReduceBalance = true
            FinanceTransaction.TYPE_SETTLEMENT -> {
                if (friend != null && friend.netBalance < 0) {
                    willReduceBalance = true
                }
            }
        }

        if (willReduceBalance && amount > currentBalance) {
            _message.value = "Overspending not allowed! Outflow greater than available wallet (Available: ₹${String.format(Locale.getDefault(), "%,.2f", currentBalance)})."
            onComplete(false)
            return
        }

        _isLoading.value = true
        repository.addFriendTransaction(friendId, amount, type, category, note) { success ->
            _isLoading.value = false
            if (success) {
                _message.value = "Transaction recorded successfully!"
                onComplete(true)
            } else {
                _message.value = "Failed to record transaction."
                onComplete(false)
            }
        }
    }

    fun deleteTransaction(txId: String, onComplete: (Boolean) -> Unit) {
        _isLoading.value = true
        repository.deleteTransaction(txId) { success ->
            _isLoading.value = false
            if (success) {
                _message.value = "Transaction deleted successfully!"
                onComplete(true)
            } else {
                _message.value = "Failed to delete transaction."
                onComplete(false)
            }
        }
    }

    fun checkMonthlyReset(context: android.content.Context) {
        val profile = userProfile.value ?: return
        if (profile.monthlyBudget <= 0) return // No budget setup yet

        val calendar = Calendar.getInstance()
        val currentYearMonth = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}"

        val sharedPrefs = context.getSharedPreferences("moneyz_prefs", android.content.Context.MODE_PRIVATE)
        val lastResetMonth = sharedPrefs.getString("last_reset_month", null)

        if (lastResetMonth == null) {
            sharedPrefs.edit().putString("last_reset_month", currentYearMonth).apply()
        } else if (lastResetMonth != currentYearMonth) {
            previousBudget = profile.monthlyBudget
            _showMonthlyResetPrompt.value = true
        }
    }

    fun performMonthlyReset(context: android.content.Context, newBudget: Double) {
        val calendar = Calendar.getInstance()
        val currentYearMonth = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}"

        _isLoading.value = true
        repository.setupMonthlyBudget(newBudget) { success ->
            _isLoading.value = false
            if (success) {
                val sharedPrefs = context.getSharedPreferences("moneyz_prefs", android.content.Context.MODE_PRIVATE)
                sharedPrefs.edit().putString("last_reset_month", currentYearMonth).apply()
                _showMonthlyResetPrompt.value = false
                _message.value = "New month reset completed with budget ₹$newBudget! 🚀"
            } else {
                _message.value = "Failed to perform monthly reset."
            }
        }
    }

    fun dismissMonthlyResetPrompt() {
        _showMonthlyResetPrompt.value = false
    }

    fun clearMessage() {
        _message.value = null
    }

    // --- Date Helpers ---
    private fun calculateRemainingDays(): Int {
        val calendar = Calendar.getInstance()
        val totalDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        return max(1, (totalDays - currentDay) + 1)
    }

    private fun isCurrentMonth(timestamp: Long): Boolean {
        val currentCal = Calendar.getInstance()
        val txCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return currentCal.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                currentCal.get(Calendar.MONTH) == txCal.get(Calendar.MONTH)
    }
}
