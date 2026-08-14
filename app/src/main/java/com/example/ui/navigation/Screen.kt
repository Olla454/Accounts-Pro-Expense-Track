package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Statistics : Screen("statistics")
    data object History : Screen("history")
    data object Settings : Screen("settings")
    data object WalletManagement : Screen("wallet_management")
    data object CreateWallet : Screen("create_wallet")
    data object CategoryManagement : Screen("category_management")
    data object CreateCategory : Screen("create_category")
    data object SavingsGoals : Screen("savings_goals")
    data object CreateSavingsGoal : Screen("create_savings_goal")
    
    // Future routes
    data object Login : Screen("login")
    data object SignUp : Screen("sign_up")
    data object ProfileSetup : Screen("profile_setup")
    data object AddExpense : Screen("add_expense")
    data object AddBalance : Screen("add_balance")
    data object AddIncome : Screen("add_income")
    data object SendMoney : Screen("send_money")
    data object AddLost : Screen("add_lost")
    data object Savings : Screen("savings")
    data object CurrencyConversion : Screen("currency_conversion")
    data object Swap : Screen("swap")
    data object TransactionDetail : Screen("transaction_detail/{transactionId}") {
        fun createRoute(transactionId: String) = "transaction_detail/$transactionId"
    }
    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: String) = "edit_transaction/$transactionId"
    }
}

data class BottomNavItem(
    val title: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        title = "Home",
        route = Screen.Dashboard.route,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        title = "Stats",
        route = Screen.Statistics.route,
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    ),
    BottomNavItem(
        title = "History",
        route = Screen.History.route,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    ),
    BottomNavItem(
        title = "Settings",
        route = Screen.Settings.route,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
