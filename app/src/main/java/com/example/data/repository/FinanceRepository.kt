package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.FinanceTransaction
import com.example.data.model.Friend
import com.example.data.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class FinanceRepository(private val context: Context) {

    private val tag = "FinanceRepository"

    // Fallback UI State when Firebase is not connected/initialized
    private val _isFirebaseConnected = MutableStateFlow(false)
    val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    // Live state updates for UI
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _friends = MutableStateFlow<List<Friend>>(emptyList())
    val friends: StateFlow<List<Friend>> = _friends.asStateFlow()

    private val _transactions = MutableStateFlow<List<FinanceTransaction>>(emptyList())
    val transactions: StateFlow<List<FinanceTransaction>> = _transactions.asStateFlow()

    // Firebase instances
    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    // Offline data cache
    private var localProfile: UserProfile? = null
    private val localFriends = mutableListOf<Friend>()
    private val localTransactions = mutableListOf<FinanceTransaction>()

    init {
        checkFirebaseConnection()
        loadInitialData()
    }

    private fun checkFirebaseConnection() {
        try {
            // Check if Firebase is initialized. Or run init.
            val app = runCatching { FirebaseApp.getInstance() }.getOrNull()
                ?: runCatching { FirebaseApp.initializeApp(context) }.getOrNull()

            if (app != null) {
                firebaseAuth = FirebaseAuth.getInstance()
                firestore = FirebaseFirestore.getInstance()
                _isFirebaseConnected.value = true
                Log.d(tag, "Firebase successfully connected!")
            } else {
                Log.w(tag, "FirebaseApp could not be retrieved or initialized. Running in Local Mode.")
                _isFirebaseConnected.value = false
            }
        } catch (e: Exception) {
            Log.e(tag, "Firebase connection error, executing local fallback", e)
            _isFirebaseConnected.value = false
        }
    }

    private fun loadInitialData() {
        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            fetchFirebaseData()
        } else {
            // Setup a dummy local user so they can interact on first open in the emulator
            // if not logged in.
            setupDummyLocalData()
        }
    }

    private fun setupDummyLocalData() {
        localProfile = UserProfile(
            uid = "local_demo_user",
            name = "Demo Gen Z",
            email = "demo@moneyz.com",
            monthlyBudget = 10000.0,
            currentBalance = 6750.0
        )
        localFriends.clear()
        localFriends.addAll(
            listOf(
                Friend("friend_1", "local_demo_user", "Rahul", 250.0), // Rahul owes us
                Friend("friend_2", "local_demo_user", "Ajay", -100.0)  // We owe Ajay
            )
        )
        localTransactions.clear()
        localTransactions.addAll(
            listOf(
                FinanceTransaction(
                    transactionId = "tx_1",
                    userId = "local_demo_user",
                    amount = 1500.0,
                    type = FinanceTransaction.TYPE_EXPENSE,
                    category = "Shopping",
                    note = "New sneakers",
                    date = System.currentTimeMillis() - 86400000 * 3
                ),
                FinanceTransaction(
                    transactionId = "tx_2",
                    userId = "local_demo_user",
                    amount = 250.0,
                    type = FinanceTransaction.TYPE_EXPENSE,
                    category = "Food & Drinks",
                    note = "Boba and Momos",
                    date = System.currentTimeMillis() - 86400000
                ),
                FinanceTransaction(
                    transactionId = "tx_3",
                    userId = "local_demo_user",
                    friendId = "friend_1",
                    amount = 250.0,
                    type = FinanceTransaction.TYPE_LENT,
                    category = "Other",
                    note = "Gave Rahul for movie ticket",
                    date = System.currentTimeMillis() - 86400000
                ),
                FinanceTransaction(
                    transactionId = "tx_4",
                    userId = "local_demo_user",
                    friendId = "friend_2",
                    amount = 100.0,
                    type = FinanceTransaction.TYPE_BORROWED,
                    category = "Other",
                    note = "Borrowed from Ajay for tea",
                    date = System.currentTimeMillis() - 3600000 * 2
                )
            )
        )
        updateLocalStates()
    }

    private fun updateLocalStates() {
        _userProfile.value = localProfile
        _friends.value = ArrayList(localFriends)
        _transactions.value = ArrayList(localTransactions)
    }

    // --- Firebase Syncing Fetchers ---
    fun fetchFirebaseData() {
        val currentUid = firebaseAuth?.currentUser?.uid ?: return
        val db = firestore ?: return

        // 1. Fetch User Profile
        db.collection("users").document(currentUid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val profile = doc.toObject(UserProfile::class.java)
                    _userProfile.value = profile
                    localProfile = profile
                } else {
                    // Profile doesn't exist, need setup
                    val newProfile = UserProfile(
                        uid = currentUid,
                        name = firebaseAuth?.currentUser?.displayName ?: "User",
                        email = firebaseAuth?.currentUser?.email ?: "",
                        monthlyBudget = 0.0,
                        currentBalance = 0.0
                    )
                    _userProfile.value = newProfile
                    localProfile = newProfile
                }
            }
            .addOnFailureListener {
                Log.e(tag, "Failed to load user profile", it)
            }

        // 2. Fetch Friends
        db.collection("friends")
            .whereEqualTo("userId", currentUid)
            .get()
            .addOnSuccessListener { result ->
                val list = result.mapNotNull { it.toObject(Friend::class.java) }
                _friends.value = list
                localFriends.clear()
                localFriends.addAll(list)
            }
            .addOnFailureListener {
                Log.e(tag, "Failed to load friends", it)
            }

        // 3. Fetch Transactions
        db.collection("transactions")
            .whereEqualTo("userId", currentUid)
            .get()
            .addOnSuccessListener { result ->
                val list = result.mapNotNull { it.toObject(FinanceTransaction::class.java) }
                val sorted = list.sortedByDescending { it.date }
                _transactions.value = sorted
                localTransactions.clear()
                localTransactions.addAll(sorted)
            }
            .addOnFailureListener {
                Log.e(tag, "Failed to load transactions", it)
            }
    }

    // --- Authentication Actions ---
    fun signUp(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        checkFirebaseConnection()
        val auth = firebaseAuth
        if (auth != null && _isFirebaseConnected.value) {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { authResult ->
                    val user = authResult.user
                    val profile = UserProfile(
                        uid = user?.uid ?: "",
                        name = name,
                        email = email,
                        monthlyBudget = 0.0,
                        currentBalance = 0.0
                    )
                    // Create Firestore Profile Document
                    firestore?.collection("users")?.document(profile.uid)?.set(profile)
                        ?.addOnSuccessListener {
                            _userProfile.value = profile
                            localProfile = profile
                            onResult(true, null)
                        }
                        ?.addOnFailureListener { e ->
                            onResult(true, "Signed up, but failed to create profile template: ${e.localizedMessage}")
                        }
                }
                .addOnFailureListener {
                    onResult(false, it.localizedMessage)
                }
        } else {
            // Local mockup sign-up
            localProfile = UserProfile(
                uid = UUID.randomUUID().toString(),
                name = name,
                email = email,
                monthlyBudget = 0.0,
                currentBalance = 0.0
            )
            localFriends.clear()
            localTransactions.clear()
            updateLocalStates()
            onResult(true, null)
        }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        checkFirebaseConnection()
        val auth = firebaseAuth
        if (auth != null && _isFirebaseConnected.value) {
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    fetchFirebaseData()
                    onResult(true, null)
                }
                .addOnFailureListener {
                    onResult(false, it.localizedMessage)
                }
        } else {
            // Local mockup login
            if (email.lowercase() == "demo@moneyz.com" && password == "password") {
                setupDummyLocalData()
                onResult(true, null)
            } else if (email.isNotEmpty() && password.length >= 6) {
                localProfile = UserProfile(
                    uid = "local_new_user",
                    name = email.substringBefore("@"),
                    email = email,
                    monthlyBudget = 0.0,
                    currentBalance = 0.0
                )
                localFriends.clear()
                localTransactions.clear()
                updateLocalStates()
                onResult(true, null)
            } else {
                onResult(false, "Invalid login credentials (enter demo@moneyz.com / password, or any email & password >=6 chars)")
            }
        }
    }

    fun loginWithGoogle(idToken: String?, displayName: String?, email: String?, onResult: (Boolean, String?) -> Unit) {
        checkFirebaseConnection()
        val auth = firebaseAuth
        if (auth != null && _isFirebaseConnected.value && idToken != null) {
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                    val user = authResult.user
                    val currentUid = user?.uid ?: ""
                    val db = firestore
                    if (db != null) {
                        db.collection("users").document(currentUid).get()
                            .addOnSuccessListener { doc ->
                                if (!doc.exists()) {
                                    val profile = UserProfile(
                                        uid = currentUid,
                                        name = user?.displayName ?: displayName ?: "Google User",
                                        email = user?.email ?: email ?: "",
                                        monthlyBudget = 0.0,
                                        currentBalance = 0.0
                                    )
                                    db.collection("users").document(currentUid).set(profile)
                                        .addOnSuccessListener {
                                            _userProfile.value = profile
                                            localProfile = profile
                                            onResult(true, null)
                                        }
                                        .addOnFailureListener { e ->
                                            onResult(true, "Signed in via Google, but failed to create profile Template: ${e.localizedMessage}")
                                        }
                                } else {
                                    fetchFirebaseData()
                                    onResult(true, null)
                                }
                            }
                            .addOnFailureListener {
                                fetchFirebaseData()
                                onResult(true, null)
                            }
                    } else {
                        onResult(true, null)
                    }
                }
                .addOnFailureListener {
                    onResult(false, it.localizedMessage)
                }
        } else {
            // Local mockup Google Login
            localProfile = UserProfile(
                uid = "google_local_demo_user",
                name = displayName ?: "Google Demo GenZ",
                email = email ?: "google.demo@moneyz.com",
                monthlyBudget = 10000.0,
                currentBalance = 7800.0
            )
            localFriends.clear()
            localFriends.addAll(
                listOf(
                    Friend("friend_google_1", "google_local_demo_user", "Karan", 400.0),
                    Friend("friend_google_2", "google_local_demo_user", "Shruti", -150.0)
                )
            )
            localTransactions.clear()
            localTransactions.addAll(
                listOf(
                    FinanceTransaction(
                        transactionId = "tx_g1",
                        userId = "google_local_demo_user",
                        amount = 400.0,
                        type = FinanceTransaction.TYPE_LENT,
                        category = "Shopping",
                        note = "Lent to Karan for concert",
                        date = System.currentTimeMillis() - 86400000
                    )
                )
            )
            updateLocalStates()
            onResult(true, null)
        }
    }

    fun logout() {
        firebaseAuth?.signOut()
        clearAllState()
    }

    private fun clearAllState() {
        localProfile = null
        localFriends.clear()
        localTransactions.clear()
        _userProfile.value = null
        _friends.value = emptyList()
        _transactions.value = emptyList()
    }

    fun forgotPassword(email: String, onResult: (Boolean, String?) -> Unit) {
        val auth = firebaseAuth
        if (auth != null && _isFirebaseConnected.value) {
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    onResult(true, null)
                }
                .addOnFailureListener {
                    onResult(false, it.localizedMessage)
                }
        } else {
            onResult(true, "Sent demo password reset email link to $email (Local Preview Mode)")
        }
    }

    // --- Onboarding / First Time Setup ---
    fun setupMonthlyBudget(budget: Double, onResult: (Boolean) -> Unit) {
        val currentProfile = _userProfile.value ?: return
        val updated = currentProfile.copy(monthlyBudget = budget, currentBalance = budget)

        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            firestore?.collection("users")?.document(updated.uid)?.set(updated)
                ?.addOnSuccessListener {
                    _userProfile.value = updated
                    localProfile = updated
                    onResult(true)
                }
                ?.addOnFailureListener {
                    onResult(false)
                }
        } else {
            localProfile = updated
            updateLocalStates()
            onResult(true)
        }
    }

    // --- Business Logic API ---

    fun addNewFriend(name: String, onResult: (Boolean) -> Unit) {
        val currentUser = _userProfile.value ?: return
        val friendId = UUID.randomUUID().toString()
        val newFriend = Friend(
            friendId = friendId,
            userId = currentUser.uid,
            name = name,
            netBalance = 0.0
        )

        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            firestore?.collection("friends")?.document(friendId)?.set(newFriend)
                ?.addOnSuccessListener {
                    val updatedList = _friends.value + newFriend
                    _friends.value = updatedList
                    localFriends.add(newFriend)
                    onResult(true)
                }
                ?.addOnFailureListener {
                    onResult(false)
                }
        } else {
            localFriends.add(newFriend)
            updateLocalStates()
            onResult(true)
        }
    }

    fun addExpense(amount: Double, category: String, note: String, date: Long, onResult: (Boolean) -> Unit) {
        val profile = _userProfile.value ?: return
        val updatedBalance = profile.currentBalance - amount
        val updatedProfile = profile.copy(currentBalance = updatedBalance)

        val txId = UUID.randomUUID().toString()
        val newTx = FinanceTransaction(
            transactionId = txId,
            userId = profile.uid,
            friendId = null,
            amount = amount,
            type = FinanceTransaction.TYPE_EXPENSE,
            category = category,
            note = note,
            date = date
        )

        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            val db = firestore ?: return
            val batch = db.batch()

            val pRef = db.collection("users").document(profile.uid)
            val txRef = db.collection("transactions").document(txId)

            batch.set(pRef, updatedProfile)
            batch.set(txRef, newTx)

            batch.commit()
                .addOnSuccessListener {
                    _userProfile.value = updatedProfile
                    _transactions.value = listOf(newTx) + _transactions.value
                    localProfile = updatedProfile
                    localTransactions.add(0, newTx)
                    onResult(true)
                }
                .addOnFailureListener {
                    onResult(false)
                }
        } else {
            localProfile = updatedProfile
            localTransactions.add(0, newTx)
            updateLocalStates()
            onResult(true)
        }
    }

    fun addFriendTransaction(
        friendId: String,
        amount: Double,
        type: String,   // lent, borrowed, friend_paid_for_me, i_paid_for_friend, settlement
        category: String,
        note: String,
        onResult: (Boolean) -> Unit
    ) {
        val profile = _userProfile.value ?: return
        val friend = _friends.value.find { it.friendId == friendId } ?: return

        var updatedCurrentBalance = profile.currentBalance
        var updatedFriendNetBalance = friend.netBalance
        var finalCategory = category

        // Friend Transaction Types logic:
        when (type) {
            FinanceTransaction.TYPE_LENT -> {
                // I gave Rahul ₹250. Rahul owes me 250.
                // Reduces my cash, increases Rahul's net Balance (+250 is green, Rahul owes me)
                updatedCurrentBalance -= amount
                updatedFriendNetBalance += amount
            }
            FinanceTransaction.TYPE_BORROWED -> {
                // Rahul gave me ₹500. I owe Rahul 500.
                // Increases my cash, decreases Rahul's net Balance (-500 user owes friend)
                updatedCurrentBalance += amount
                updatedFriendNetBalance -= amount
            }
            FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> {
                // Rahul bought food for me worth 200.
                // Creates a personal expense of ₹200 (reduces remaining balance).
                // I owe Rahul 200 (reduces friend netBalance by 200).
                updatedCurrentBalance -= amount
                updatedFriendNetBalance -= amount
                if (finalCategory.isEmpty() || finalCategory == "Other") {
                    finalCategory = "Food & Drinks" // match example
                }
            }
            FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> {
                // I bought food for Rahul worth ₹300.
                // Reducers my cash balance (money physically left).
                // Rahul owes me 300 (friend netBalance increases +300).
                // "Do not count as my personal spending" (so no general expense category logged for user analytics)
                updatedCurrentBalance -= amount
                updatedFriendNetBalance += amount
            }
            FinanceTransaction.TYPE_SETTLEMENT -> {
                // Settle outstanding balance
                // If friend.netBalance is positive, they owe us. If they repay, their debt goes down, and our cash goes up.
                // If friend.netBalance is negative, we owe them. If we repay them, we lose cash, and our debt goes down.
                if (friend.netBalance > 0) {
                    // Rahul owes me ₹250. Rahul repays ₹100.
                    // Rahul's remaining debt reduces to ₹150. My cash increases by ₹100.
                    updatedCurrentBalance += amount
                    updatedFriendNetBalance -= amount
                } else if (friend.netBalance < 0) {
                    // I owe Rahul ₹500. I pay Rahul ₹100.
                    // My cash decreases by ₹100. My debt reduces (increases net balance towards zero) to -₹400.
                    updatedCurrentBalance -= amount
                    updatedFriendNetBalance += amount
                }
            }
        }

        val updatedProfile = profile.copy(currentBalance = updatedCurrentBalance)
        val updatedFriend = friend.copy(netBalance = updatedFriendNetBalance)

        val txId = UUID.randomUUID().toString()
        val newTx = FinanceTransaction(
            transactionId = txId,
            userId = profile.uid,
            friendId = friendId,
            amount = amount,
            type = type,
            category = finalCategory,
            note = note,
            date = System.currentTimeMillis()
        )

        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            val db = firestore ?: return
            val batch = db.batch()

            val pRef = db.collection("users").document(profile.uid)
            val fRef = db.collection("friends").document(friendId)
            val txRef = db.collection("transactions").document(txId)

            batch.set(pRef, updatedProfile)
            batch.set(fRef, updatedFriend)
            batch.set(txRef, newTx)

            batch.commit()
                .addOnSuccessListener {
                    _userProfile.value = updatedProfile
                    _friends.value = _friends.value.map { if (it.friendId == friendId) updatedFriend else it }
                    _transactions.value = listOf(newTx) + _transactions.value

                    localProfile = updatedProfile
                    localFriends.replaceAll { if (it.friendId == friendId) updatedFriend else it }
                    localTransactions.add(0, newTx)

                    onResult(true)
                }
                .addOnFailureListener {
                    onResult(false)
                }
        } else {
            localProfile = updatedProfile
            localFriends.replaceAll { if (it.friendId == friendId) updatedFriend else it }
            localTransactions.add(0, newTx)
            updateLocalStates()
            onResult(true)
        }
    }

    // Compute friend net balance immediately before a specific transaction was created
    // by replaying all friend transactions in chronological order up to (excluding) the target.
    // This is used to correctly reverse settlement transactions.
    private fun computeFriendBalanceBeforeTransaction(txId: String, friendId: String): Double {
        val friendTxs = localTransactions
            .filter { it.friendId == friendId }
            .sortedBy { it.date }

        var balance = 0.0
        for (tx in friendTxs) {
            if (tx.transactionId == txId) break
            balance = applyFriendTxEffect(balance, tx)
        }
        return balance
    }

    private fun applyFriendTxEffect(balance: Double, tx: FinanceTransaction): Double {
        return when (tx.type) {
            FinanceTransaction.TYPE_LENT -> balance + tx.amount
            FinanceTransaction.TYPE_BORROWED -> balance - tx.amount
            FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> balance - tx.amount
            FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> balance + tx.amount
            FinanceTransaction.TYPE_SETTLEMENT -> {
                // A settlement reduces absolute balance toward zero
                if (balance >= 0) balance - tx.amount else balance + tx.amount
            }
            else -> balance
        }
    }

    fun deleteTransaction(txId: String, onResult: (Boolean) -> Unit) {
        val profile = _userProfile.value ?: return
        val tx = _transactions.value.find { it.transactionId == txId } ?: return

        var updatedCurrentBalance = profile.currentBalance
        var friendIdToUpdate: String? = tx.friendId
        var updatedFriendNetBalance = 0.0
        var hasFriendToUpdate = false

        val friend = if (friendIdToUpdate != null) _friends.value.find { it.friendId == friendIdToUpdate } else null
        if (friend != null) {
            hasFriendToUpdate = true
            updatedFriendNetBalance = friend.netBalance
        }

        // Reverse transaction mathematical impact
        when (tx.type) {
            FinanceTransaction.TYPE_EXPENSE -> {
                updatedCurrentBalance += tx.amount
            }
            FinanceTransaction.TYPE_LENT -> {
                updatedCurrentBalance += tx.amount
                updatedFriendNetBalance -= tx.amount
            }
            FinanceTransaction.TYPE_BORROWED -> {
                updatedCurrentBalance -= tx.amount
                updatedFriendNetBalance += tx.amount
            }
            FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> {
                updatedCurrentBalance += tx.amount
                updatedFriendNetBalance += tx.amount
            }
            FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> {
                updatedCurrentBalance += tx.amount
                updatedFriendNetBalance -= tx.amount
            }
            FinanceTransaction.TYPE_SETTLEMENT -> {
                if (friend != null) {
                    // Use the friend balance BEFORE this settlement was applied
                    // to correctly determine the reversal direction.
                    // Using the current friend.netBalance is wrong because
                    // subsequent transactions may have changed the sign.
                    val balanceBeforeSettlement = computeFriendBalanceBeforeTransaction(
                        txId, friendIdToUpdate!!
                    )
                    if (balanceBeforeSettlement >= 0) {
                        // Settlement reduced a positive balance (friend repaid user).
                        // Reversal: restore the debt —cash, +friend balance.
                        updatedCurrentBalance -= tx.amount
                        updatedFriendNetBalance += tx.amount
                    } else {
                        // Settlement reduced a negative balance (user repaid friend).
                        // Reversal: restore the debt +cash, -friend balance.
                        updatedCurrentBalance += tx.amount
                        updatedFriendNetBalance -= tx.amount
                    }
                }
            }
        }

        val updatedProfile = profile.copy(currentBalance = updatedCurrentBalance)
        val updatedFriend = friend?.copy(netBalance = updatedFriendNetBalance)

        if (_isFirebaseConnected.value && firebaseAuth?.currentUser != null) {
            val db = firestore ?: return
            val batch = db.batch()

            val pRef = db.collection("users").document(profile.uid)
            batch.set(pRef, updatedProfile)

            if (updatedFriend != null && friendIdToUpdate != null) {
                val fRef = db.collection("friends").document(friendIdToUpdate)
                batch.set(fRef, updatedFriend)
            }

            val txRef = db.collection("transactions").document(txId)
            batch.delete(txRef)

            batch.commit()
                .addOnSuccessListener {
                    _userProfile.value = updatedProfile
                    _transactions.value = _transactions.value.filter { it.transactionId != txId }
                    if (updatedFriend != null && friendIdToUpdate != null) {
                        _friends.value = _friends.value.map { if (it.friendId == friendIdToUpdate) updatedFriend else it }
                    }

                    localProfile = updatedProfile
                    localTransactions.removeAll { it.transactionId == txId }
                    if (updatedFriend != null && friendIdToUpdate != null) {
                        localFriends.replaceAll { if (it.friendId == friendIdToUpdate) updatedFriend else it }
                    }
                    onResult(true)
                }
                .addOnFailureListener {
                    onResult(false)
                }
        } else {
            localProfile = updatedProfile
            localTransactions.removeAll { it.transactionId == txId }
            if (updatedFriend != null && friendIdToUpdate != null) {
                localFriends.replaceAll { if (it.friendId == friendIdToUpdate) updatedFriend else it }
            }
            updateLocalStates()
            onResult(true)
        }
    }
}
