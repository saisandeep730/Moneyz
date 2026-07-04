package com.example.data.model

import java.util.UUID

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val monthlyBudget: Double = 0.0,
    val currentBalance: Double = 0.0
)

data class Friend(
    val friendId: String = "",
    val userId: String = "",
    val name: String = "",
    val netBalance: Double = 0.0 // positive means they owe user, negative means user owes them
)

data class FinanceTransaction(
    val transactionId: String = "",
    val userId: String = "",
    val friendId: String? = null, // null if personal expense
    val amount: Double = 0.0,
    val type: String = "expense", // expense, lent, borrowed, friend_paid_for_me, i_paid_for_friend, settlement
    val category: String = "Other",
    val note: String = "",
    val date: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_EXPENSE = "expense"
        const val TYPE_LENT = "lent"
        const val TYPE_BORROWED = "borrowed"
        const val TYPE_FRIEND_PAID_FOR_ME = "friend_paid_for_me"
        const val TYPE_I_PAID_FOR_FRIEND = "i_paid_for_friend"
        const val TYPE_SETTLEMENT = "settlement"
    }
}
