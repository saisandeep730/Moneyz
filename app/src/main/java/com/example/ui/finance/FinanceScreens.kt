package com.example.ui.finance

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FinanceTransaction
import com.example.data.model.Friend
import com.example.data.model.UserProfile
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Categories Mapping with beautiful visual representation
val CategoriesList = listOf(
    "Food & Drinks" to "🍔",
    "Travel" to "🚗",
    "Entertainment" to "🍿",
    "Social / Hangouts" to "🥳",
    "Hostel / Home" to "🏠",
    "Education" to "📚",
    "Shopping" to "🛍️",
    "Mobile & Internet" to "⚡",
    "Health" to "💊",
    "Betting" to "🎲",
    "Other" to "💰"
)

fun getCategoryEmoji(category: String): String {
    return CategoriesList.find { it.first == category }?.second ?: "💸"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: FinanceViewModel,
    onSetupComplete: () -> Unit
) {
    var budgetInput by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "💰 Setup Your Budget",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = NeonGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "How much spending cash do you have for this month?",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = ElectricBlue
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = budgetInput,
                onValueChange = { budgetInput = it },
                label = { Text("Monthly Budget (e.g. ₹5000)") },
                prefix = { Text("₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monthly_budget_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonGreen,
                    focusedLabelColor = NeonGreen
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val budget = budgetInput.toDoubleOrNull() ?: 0.0
                    viewModel.setupMonthlyBudget(budget) { success ->
                        if (success) {
                            onSetupComplete()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_save_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = Color.Black
                ),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Text("START SAVING", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            if (message != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(message!!, color = GenZPink, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(4000)
                    viewModel.clearMessage()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainFinanceContainer(
    viewModel: FinanceViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val isConnected by viewModel.isFirebaseConnected.collectAsState()

    var showExpenseDialog by remember { mutableStateOf(false) }
    var showFriendTxDialog by remember { mutableStateOf(false) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var preselectedFriendForTx by remember { mutableStateOf<Friend?>(null) }

    val userProfile by viewModel.userProfile.collectAsState()
    val friendsList by viewModel.friends.collectAsState()
    val message by viewModel.message.collectAsState()
    val showResetPrompt by viewModel.showMonthlyResetPrompt.collectAsState()

    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            viewModel.checkMonthlyReset(context)
        }
    }

    if (message != null) {
        LaunchedEffect(message) {
            // Clears any feedback notices nicely
            kotlinx.coroutines.delay(4000)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DarkSlateSec,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Friends Ledger") },
                    label = { Text("Friends", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = ElectricBlue,
                        indicatorColor = ElectricBlue,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Analytics View") },
                    label = { Text("Analytics", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GenZPink,
                        indicatorColor = GenZPink,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                var expandedFab by remember { mutableStateOf(false) }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (expandedFab) {
                        // Option 1: Add Expense
                        ExtendedFloatingActionButton(
                            onClick = {
                                expandedFab = false
                                showExpenseDialog = true
                            },
                            icon = { Icon(Icons.Default.ShoppingBag, contentDescription = null) },
                            text = { Text("Log Personal Expense") },
                            containerColor = GenZPink,
                            contentColor = Color.White,
                            modifier = Modifier.testTag("fab_add_expense_option")
                        )

                        // Option 2: Add Friend Transaction
                        ExtendedFloatingActionButton(
                            onClick = {
                                expandedFab = false
                                if (friendsList.isEmpty()) {
                                    showAddFriendDialog = true
                                } else {
                                    showFriendTxDialog = true
                                }
                            },
                            icon = { Icon(Icons.Default.CompareArrows, contentDescription = null) },
                            text = {
                                Text(if (friendsList.isEmpty()) "Add a Friend First" else "Log Friend Tx")
                            },
                            containerColor = ElectricBlue,
                            contentColor = Color.Black,
                            modifier = Modifier.testTag("fab_add_friend_option")
                        )
                    }

                    FloatingActionButton(
                        onClick = { expandedFab = !expandedFab },
                        containerColor = NeonGreen,
                        contentColor = Color.Black,
                        shape = CircleShape,
                        modifier = Modifier.testTag("main_action_fab")
                    ) {
                        Icon(
                            imageVector = if (expandedFab) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = "Expand Transactions Menu",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CosmicBlack)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar showing profile details, connection state, and Logout button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSlateSec)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .windowInsetsPadding(WindowInsets.statusBars),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(NeonGreen, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (userProfile?.name?.take(1) ?: "M").uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = userProfile?.name ?: "Guest Miner",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            if (isConnected) NeonGreen else ElectricBlue,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isConnected) "Live Firestore Connected" else "offline draft mode",
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = RedOwes)
                    }
                }

                if (message != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message!!,
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }

                // Selected screen tab
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        0 -> HomeScreen(viewModel)
                        1 -> FriendsScreen(
                            viewModel = viewModel,
                            onAddNewFriendClick = { showAddFriendDialog = true },
                            onLogFriendTxClick = { friend ->
                                preselectedFriendForTx = friend
                                showFriendTxDialog = true
                            }
                        )
                        2 -> AnalyticsScreen(viewModel)
                    }
                }
            }
        }
    }

    // Modal dialogs overlays
    if (showResetPrompt) {
        MonthlyResetDialog(
            viewModel = viewModel,
            previousBudget = viewModel.previousBudget,
            onDismiss = { viewModel.dismissMonthlyResetPrompt() }
        )
    }

    if (showExpenseDialog) {
        AddExpenseDialog(
            viewModel = viewModel,
            onDismiss = { showExpenseDialog = false }
        )
    }

    if (showFriendTxDialog) {
        AddFriendTxDialog(
            viewModel = viewModel,
            initialFriend = preselectedFriendForTx,
            onDismiss = {
                showFriendTxDialog = false
                preselectedFriendForTx = null
            }
        )
    }

    if (showAddFriendDialog) {
        AddFriendDialog(
            viewModel = viewModel,
            onDismiss = { showAddFriendDialog = false }
        )
    }
}

@Composable
fun HomeScreen(viewModel: FinanceViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val dailyLimit by viewModel.dailySpendingLimit.collectAsState()
    val friendsOweUser by viewModel.totalFriendsOweUser.collectAsState()
    val userOwesFriends by viewModel.totalUserOwesFriends.collectAsState()
    val transList by viewModel.transactions.collectAsState()
    val daysLeft by viewModel.remainingDaysInMonth.collectAsState()
    var showEditBudgetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome segment
        item {
            Text(
                "Yoo, Welcome back! 👋",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                "You have $daysLeft days left in this month.",
                color = TextGray,
                fontSize = 13.sp
            )
        }

        // Budget Prominent Indicators Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "MONTHLY BUDGET",
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        IconButton(
                            onClick = { showEditBudgetDialog = true },
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("edit_budget_button")
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Budget",
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        "₹${String.format(Locale.getDefault(), "%,.2f", profile?.monthlyBudget ?: 0.0)}",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Remaining Wallet", color = TextGray, fontSize = 12.sp)
                            Text(
                                "₹${String.format(Locale.getDefault(), "%,.2f", profile?.currentBalance ?: 0.0)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if ((profile?.currentBalance ?: 0.0) >= 0) NeonGreen else RedOwes
                            )
                        }

                        // Circular indicator of how much is remaining
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                            val budget = profile?.monthlyBudget ?: 1.0
                            val current = profile?.currentBalance ?: 0.0
                            val pct = if (budget > 0) (current / budget).toFloat().coerceIn(0f, 1f) else 0f

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = CardSlateTer,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx())
                                )
                                drawArc(
                                    color = if (pct > 0.4f) NeonGreen else if (pct > 0.15f) ElectricBlue else GenZPink,
                                    startAngle = -90f,
                                    sweepAngle = pct * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${(pct * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Prominent Daily Spending Limit Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlateTer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(ElectricBlue.copy(alpha = 0.15f), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎯", fontSize = 26.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "DAILY SPENDING LIMIT",
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            "₹${String.format(Locale.getDefault(), "%,.0f", dailyLimit)}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                        Text(
                            "Calculated spendable amount per day remaining",
                            color = TextGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Friends Ledgers Quick Peek
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("FRIENDS OWE YOU", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                        Text(
                            "₹${String.format(Locale.getDefault(), "%,.0f", friendsOweUser)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GreenOwed
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("YOU OWE FRIENDS", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                        Text(
                            "₹${String.format(Locale.getDefault(), "%,.0f", userOwesFriends)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = RedOwes
                        )
                    }
                }
            }
        }

        // Transaction Logs Title
        item {
            Text(
                "Latest Spends",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (transList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateSec.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("💸", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No transactions tracked yet.\nTap '+' to log your first expense!",
                            color = TextGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(transList.take(6)) { tx ->
                TransactionRow(tx, viewModel)
            }
        }
    }

    if (showEditBudgetDialog) {
        var budgetText by remember { mutableStateOf(profile?.monthlyBudget?.toInt()?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { showEditBudgetDialog = false },
            title = {
                Text(
                    "✏️ Edit Monthly Budget",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    Text(
                        "Set your spending budget for this month.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("Monthly Budget") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            focusedLabelColor = NeonGreen,
                            unfocusedBorderColor = TextGray,
                            unfocusedLabelColor = TextGray
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_budget_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newBudget = budgetText.toDoubleOrNull() ?: 0.0
                        if (newBudget > 0) {
                            viewModel.setupMonthlyBudget(newBudget) {
                                showEditBudgetDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_budget_confirm_button")
                ) {
                    Text("SAVE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditBudgetDialog = false }) {
                    Text("CANCEL", color = ElectricBlue)
                }
            },
            containerColor = DarkSlateSec,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun TransactionRow(tx: FinanceTransaction, viewModel: FinanceViewModel) {
    val df = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text("Delete Transaction? 🗑️", fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Text(
                    "Are you sure you want to delete this recorded transaction of ₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}? This will reverse its effect on your remaining wallet and friends ledgers.",
                    color = TextGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx.transactionId) { success ->
                            if (success) {
                                showDeleteConfirmDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedOwes, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("delete_tx_confirm_${tx.transactionId}")
                ) {
                    Text("DELETE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("CANCEL", color = ElectricBlue)
                }
            },
            containerColor = DarkSlateSec,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDeleteConfirmDialog = true }
            .testTag("tx_row_${tx.transactionId}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Icon representation
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(CardSlateTer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val emoji = if (tx.type == FinanceTransaction.TYPE_EXPENSE) {
                    getCategoryEmoji(tx.category)
                } else {
                    when (tx.type) {
                        FinanceTransaction.TYPE_LENT -> "🤝"
                        FinanceTransaction.TYPE_BORROWED -> "📥"
                        FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> "🍔"
                        FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> "📤"
                        else -> "✅" // settlement
                    }
                }
                Text(emoji, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                val title = when (tx.type) {
                    FinanceTransaction.TYPE_EXPENSE -> tx.category
                    FinanceTransaction.TYPE_LENT -> "Lent cash"
                    FinanceTransaction.TYPE_BORROWED -> "Borrowed cash"
                    FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> "Friend paid: ${tx.category}"
                    FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> "I paid for friend"
                    else -> "Settlement Cleared"
                }
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tx.note.ifBlank { df.format(Date(tx.date)) },
                    fontSize = 11.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount
            val isAddition = when (tx.type) {
                FinanceTransaction.TYPE_BORROWED -> true
                // Settle when receiving repayment
                FinanceTransaction.TYPE_SETTLEMENT -> false // settlement reduces ledger
                else -> false
            }

            Text(
                text = "${if (isAddition) "+" else "-"}₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}",
                fontWeight = FontWeight.ExtraBold,
                color = if (isAddition) GreenOwed else Color.White
            )
        }
    }
}

// --- FRIENDS TAB ---

@Composable
fun FriendsScreen(
    viewModel: FinanceViewModel,
    onAddNewFriendClick: () -> Unit,
    onLogFriendTxClick: (Friend) -> Unit
) {
    val friendsList by viewModel.friends.collectAsState()
    val transactionsList by viewModel.transactions.collectAsState()
    var selectedFriendForHistory by remember { mutableStateOf<Friend?>(null) }

    if (selectedFriendForHistory != null) {
        FriendHistoryDialog(
            friend = selectedFriendForHistory!!,
            transactions = transactionsList.filter { it.friendId == selectedFriendForHistory!!.friendId },
            onDismiss = { selectedFriendForHistory = null },
            onLogFriendTxClick = {
                val f = selectedFriendForHistory!!
                selectedFriendForHistory = null
                onLogFriendTxClick(f)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Friends Ledger ⚡",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )

            Button(
                onClick = onAddNewFriendClick,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_friend_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (friendsList.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateSec.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("👥", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No friends added yet!\nAdd your squad to keep track of splits, lent cash, and dues.",
                        color = TextGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(friendsList) { friend ->
                    FriendItemRow(friend) {
                        selectedFriendForHistory = friend
                    }
                }
            }
        }
    }
}

@Composable
fun FriendItemRow(friend: Friend, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(ElectricBlue.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(friend.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = ElectricBlue)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(friend.name, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = if (friend.netBalance > 0) "owes you cash" else if (friend.netBalance < 0) "you owe them" else "all settled up!",
                    fontSize = 12.sp,
                    color = TextGray
                )
            }

            // Green means friend owes us, Red means we owe them
            val balance = friend.netBalance
            val text = if (balance > 0) {
                "+₹${String.format(Locale.getDefault(), "%,.0f", balance)}"
            } else if (balance < 0) {
                "-₹${String.format(Locale.getDefault(), "%,.0f", kotlin.math.abs(balance))}"
            } else {
                "₹0"
            }

            Text(
                text = text,
                fontWeight = FontWeight.ExtraBold,
                color = if (balance > 0) GreenOwed else if (balance < 0) RedOwes else TextGray,
                fontSize = 16.sp,
                modifier = Modifier.testTag("friend_balance_${friend.friendId}")
            )
        }
    }
}

// --- ANALYTICS TAB ---

@Composable
fun AnalyticsScreen(viewModel: FinanceViewModel) {
    val totalSpend by viewModel.totalSpendingThisMonth.collectAsState()
    val categoryMap by viewModel.spendingByCategory.collectAsState()
    val friendsOweUser by viewModel.totalFriendsOweUser.collectAsState()
    val userOwesFriends by viewModel.totalUserOwesFriends.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Analytics Hub 📈",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                "Summary info of your cash flows this month",
                color = TextGray,
                fontSize = 13.sp
            )
        }

        // Total Spending prominence card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlateTer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "TOTAL SPENT THIS MONTH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GenZPink,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "₹${String.format(Locale.getDefault(), "%,.2f", totalSpend)}",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        "Including personal category costs and paid-for transactions",
                        fontSize = 10.sp,
                        color = TextGray
                    )
                }
            }
        }

        // Spending by Category listing with Custom progress bar visual indicators
        item {
            Text(
                "Spending By Category",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        if (categoryMap.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateSec.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No category spendings registered this month yet.",
                        color = TextGray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            val maxAmount = categoryMap.values.maxOrNull() ?: 1.0

            items(categoryMap.toList().sortedByDescending { it.second }) { (cat, amount) ->
                val pct = if (maxAmount > 0) (amount / maxAmount).toFloat() else 0f
                val emoji = getCategoryEmoji(cat)

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(emoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(cat, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(
                                "₹${String.format(Locale.getDefault(), "%,.0f", amount)}",
                                fontWeight = FontWeight.ExtraBold,
                                color = NeonGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Custom colored progress indicator for category relevance
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(CardSlateTer, shape = RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(pct)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(ElectricBlue, NeonGreen)
                                        ),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Ledger comparison totals
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateSec),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("LEDGER SUMS", fontSize = 11.sp, color = ElectricBlue, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Owed To You (Receivables)", color = TextGray, fontSize = 13.sp)
                        Text("₹${String.format(Locale.getDefault(), "%,.0f", friendsOweUser)}", color = GreenOwed, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("You Owe (Payables)", color = TextGray, fontSize = 13.sp)
                        Text("₹${String.format(Locale.getDefault(), "%,.0f", userOwesFriends)}", color = RedOwes, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- SYSTEM DIALOGS FLOATS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit
) {
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(CategoriesList[0].first) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Personal spending 💸", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount") },
                    prefix = { Text("₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )

                Text("Select Category", fontWeight = FontWeight.SemiBold, color = TextGray, fontSize = 12.sp)

                // Category row layout selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlateTer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("category_select_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${getCategoryEmoji(selectedCategory)}  $selectedCategory",
                                color = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(CardSlateTer)
                        ) {
                            CategoriesList.forEach { (cat, emoji) ->
                                DropdownMenuItem(
                                    text = { Text("$emoji  $cat", color = Color.White) },
                                    onClick = {
                                        selectedCategory = cat
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_note_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountInput.toDoubleOrNull() ?: 0.0
                    viewModel.addExpense(amount, selectedCategory, noteInput) { success ->
                        if (success) onDismiss()
                    }
                },
                modifier = Modifier.testTag("expense_confirm_button")
            ) {
                Text("SAVE", fontWeight = FontWeight.Bold, color = NeonGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("expense_dismiss_button")) {
                Text("DISMISS", color = TextGray)
            }
        },
        containerColor = DarkSlateSec,
        shape = RoundedCornerShape(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendTxDialog(
    viewModel: FinanceViewModel,
    initialFriend: Friend? = null,
    onDismiss: () -> Unit
) {
    val friendsList by viewModel.friends.collectAsState()

    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var selectedFriend by remember { mutableStateOf(initialFriend ?: friendsList.firstOrNull()) }
    var selectedType by remember { mutableStateOf(FinanceTransaction.TYPE_LENT) }
    var selectedCategory by remember { mutableStateOf(CategoriesList[0].first) }

    // Types mapping
    val types = listOf(
        FinanceTransaction.TYPE_LENT to "🤝 Lent Cash",
        FinanceTransaction.TYPE_BORROWED to "📥 Borrowed Cash",
        FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME to "🍔 Friend Paid For Me",
        FinanceTransaction.TYPE_I_PAID_FOR_FRIEND to "📤 I Paid For Friend",
        FinanceTransaction.TYPE_SETTLEMENT to "✅ Settlement Repayment"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Friend Split 🎯", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .background(DarkSlateSec),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Select Friend Selection dropdown
                Text("With Which Friend?", fontSize = 11.sp, color = TextGray)
                var friendExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { friendExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CardSlateTer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_select_dropdown_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(selectedFriend?.name ?: "No friends added", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = friendExpanded,
                        onDismissRequest = { friendExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(CardSlateTer)
                    ) {
                        friendsList.forEach { f ->
                            DropdownMenuItem(
                                text = { Text(f.name, color = Color.White) },
                                onClick = {
                                    selectedFriend = f
                                    friendExpanded = false
                                }
                            )
                        }
                    }
                }

                // Select Transaction Type dropdown
                Text("What kind of flow?", fontSize = 11.sp, color = TextGray)
                var typeExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { typeExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CardSlateTer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_type_dropdown_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(types.find { it.first == selectedType }?.second ?: "Select Transaction Type", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(CardSlateTer)
                    ) {
                        types.forEach { (key, display) ->
                            DropdownMenuItem(
                                text = { Text(display, color = Color.White) },
                                onClick = {
                                    selectedType = key
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount") },
                    prefix = { Text("₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friend_tx_amount_input")
                )

                // Category select (if type is friend paid for me)
                if (selectedType == FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME) {
                    Text("Required Category Choice", fontSize = 11.sp, color = TextGray)
                    var catExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { catExpanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlateTer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("friend_tx_cat_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("${getCategoryEmoji(selectedCategory)}  $selectedCategory", color = Color.White)
                        }
                        DropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(CardSlateTer)
                        ) {
                            CategoriesList.forEach { (cat, emoji) ->
                                DropdownMenuItem(
                                    text = { Text("$emoji  $cat", color = Color.White) },
                                    onClick = {
                                        selectedCategory = cat
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Notes (e.g. Rahul lunch share)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friend_tx_note_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountInput.toDoubleOrNull() ?: 0.0
                    val friendId = selectedFriend?.friendId
                    if (friendId != null && amount > 0) {
                        viewModel.addFriendTransaction(
                            friendId = friendId,
                            amount = amount,
                            type = selectedType,
                            category = selectedCategory,
                            note = noteInput
                        ) { success ->
                            if (success) {
                                onDismiss()
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("friend_tx_confirm_btn")
            ) {
                Text("SAVE RECORD", fontWeight = FontWeight.Bold, color = NeonGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("BACK", color = TextGray)
            }
        },
        containerColor = DarkSlateSec,
        shape = RoundedCornerShape(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var triedSubmit by remember { mutableStateOf(false) }
    val isBlankName = nameInput.trim().isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Friend to Squad 🤝", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Create friend slots locally to split receipts, log loans, and track bills.", fontSize = 12.sp, color = TextGray)
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { 
                        nameInput = it
                        if (it.trim().isNotBlank()) triedSubmit = false
                    },
                    label = { Text("Friend's Full Name") },
                    singleLine = true,
                    isError = triedSubmit && isBlankName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_friend_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        focusedLabelColor = NeonGreen,
                        errorBorderColor = RedOwes,
                        errorLabelColor = RedOwes
                    )
                )
                if (triedSubmit && isBlankName) {
                    Text(
                        text = "Friend name cannot be blank!",
                        color = RedOwes,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    triedSubmit = true
                    if (!isBlankName) {
                        viewModel.addFriend(nameInput.trim()) { success ->
                            if (success) onDismiss()
                        }
                    }
                },
                enabled = !isBlankName,
                modifier = Modifier.testTag("add_friend_save_button")
            ) {
                Text(
                    "ADD FRIEND", 
                    fontWeight = FontWeight.Bold, 
                    color = if (isBlankName) TextGray else NeonGreen
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("DISMISS", color = TextGray)
            }
        },
        containerColor = DarkSlateSec,
        shape = RoundedCornerShape(24.dp)
    )
}

// --- FRIEND TRANSACTION HISTORY DIALOG ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendHistoryDialog(
    friend: Friend,
    transactions: List<FinanceTransaction>,
    onDismiss: () -> Unit,
    onLogFriendTxClick: () -> Unit
) {
    val df = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(friend.name, fontWeight = FontWeight.Bold, color = Color.White)
                Box(
                    modifier = Modifier
                        .background(
                            color = if (friend.netBalance > 0) GreenOwed.copy(alpha = 0.15f) else if (friend.netBalance < 0) RedOwes.copy(alpha = 0.15f) else CardSlateTer,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val label = if (friend.netBalance > 0) {
                        "owes you ₹${String.format(Locale.getDefault(), "%,.0f", friend.netBalance)}"
                    } else if (friend.netBalance < 0) {
                        "you owe ₹${String.format(Locale.getDefault(), "%,.0f", kotlin.math.abs(friend.netBalance))}"
                    } else {
                        "Settled up"
                    }
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (friend.netBalance > 0) GreenOwed else if (friend.netBalance < 0) RedOwes else Color.White
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {
                Text("Transaction history with this person:", fontSize = 11.sp, color = TextGray, modifier = Modifier.padding(bottom = 8.dp))

                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No recorded transactions with ${friend.name} yet.", textAlign = TextAlign.Center, color = TextGray)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(transactions) { tx ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlateTer),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                  ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val typeDescription = when(tx.type) {
                                            FinanceTransaction.TYPE_LENT -> "Lent cash 🤝"
                                            FinanceTransaction.TYPE_BORROWED -> "Borrowed cash 📥"
                                            FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME -> "Friend Paid: ${tx.category}"
                                            FinanceTransaction.TYPE_I_PAID_FOR_FRIEND -> "I Paid for Rahul 📤"
                                            else -> "Settlement Clear ✅"
                                        }
                                        Text(typeDescription, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = tx.note.ifBlank { df.format(Date(tx.date)) }, color = TextGray, fontSize = 10.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "₹${String.format(Locale.getDefault(), "%,.0f", tx.amount)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (tx.type == FinanceTransaction.TYPE_LENT || tx.type == FinanceTransaction.TYPE_I_PAID_FOR_FRIEND) GreenOwed else if (tx.type == FinanceTransaction.TYPE_BORROWED || tx.type == FinanceTransaction.TYPE_FRIEND_PAID_FOR_ME) RedOwes else Color.White,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onLogFriendTxClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("history_log_tx_btn")
                ) {
                    Text("SPLIT BILL 🤝", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                TextButton(onClick = onDismiss, modifier = Modifier.testTag("history_dismiss_btn")) {
                    Text("CLOSE", fontWeight = FontWeight.Bold, color = TextGray)
                }
            }
        },
        containerColor = DarkSlateSec,
        shape = RoundedCornerShape(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyResetDialog(
    viewModel: FinanceViewModel,
    previousBudget: Double,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputBudget by remember { mutableStateOf(previousBudget.toInt().toString()) }
    var showCustomInput by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "🎉 New Month Started!",
                fontWeight = FontWeight.Bold,
                color = NeonGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "A new calendar month has begun. Make smart savings decisions! Carry forward your budget or set a brand new boundary.",
                    color = Color.White,
                    fontSize = 13.sp
                )

                if (!showCustomInput) {
                    Text(
                        "Carry Forward Budget: ₹${String.format(Locale.getDefault(), "%,.0f", previousBudget)}",
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue
                    )
                } else {
                    OutlinedTextField(
                        value = inputBudget,
                        onValueChange = { inputBudget = it },
                        label = { Text("Enter New Monthly Budget") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_new_budget_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            focusedLabelColor = NeonGreen
                        )
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (!showCustomInput) {
                    Button(
                        onClick = {
                            viewModel.performMonthlyReset(context, previousBudget)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().testTag("reset_reuse_budget_btn")
                    ) {
                        Text("REUSE PREVIOUS BUDGET (₹${previousBudget.toInt()})", fontWeight = FontWeight.Bold)
                    }
                    
                    TextButton(
                        onClick = { showCustomInput = true },
                        modifier = Modifier.fillMaxWidth().testTag("reset_enter_new_budget_btn")
                    ) {
                        Text("ENTER NEW BUDGET", color = ElectricBlue, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            val newBudget = inputBudget.toDoubleOrNull() ?: 0.0
                            if (newBudget > 0) {
                                viewModel.performMonthlyReset(context, newBudget)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().testTag("reset_save_new_budget_btn")
                    ) {
                        Text("SAVE & START FRESH", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("reset_dismiss_btn")
            ) {
                Text("DISMISS", color = TextGray)
            }
        },
        containerColor = DarkSlateSec,
        shape = RoundedCornerShape(24.dp)
    )
}
