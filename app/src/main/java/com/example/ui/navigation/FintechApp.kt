package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.ui.screens.addbalance.AddBalanceScreen
import com.example.ui.screens.addexpense.AddExpenseScreen
import com.example.ui.screens.addincome.AddIncomeScreen
import com.example.ui.screens.addlost.AddLostScreen
import com.example.ui.screens.sendmoney.SendMoneyScreen
import com.example.ui.screens.swap.SwapScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.history.TransactionDetailScreen
import com.example.ui.screens.history.EditTransactionScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.wallets.WalletManagementScreen
import com.example.ui.screens.wallets.CreateWalletScreen
import com.example.ui.screens.categories.CategoryManagementScreen
import com.example.ui.screens.categories.CreateCategoryScreen
import com.example.ui.screens.savings.SavingsGoalsScreen
import com.example.ui.screens.savings.CreateSavingsGoalScreen
import com.example.ui.screens.statistics.StatisticsScreen
import com.example.ui.theme.FintechTheme

@Composable
fun FintechApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                FintechBottomNavigation(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onAddBalanceClick = { navController.navigate(Screen.AddBalance.route) },
                    onSwapClick = { navController.navigate(Screen.Swap.route) },
                    onSavingsClick = { navController.navigate(Screen.SavingsGoals.route) },
                    onAddSpendingClick = { navController.navigate(Screen.AddExpense.route) },
                    onEarnsTodayClick = { navController.navigate(Screen.AddIncome.route) },
                    onSendsTodayClick = { navController.navigate(Screen.SendMoney.route) },
                    onLostClick = { navController.navigate(Screen.AddLost.route) },
                    onHistoryClick = { navController.navigate(Screen.History.route) }
                )
            }
            composable(Screen.Statistics.route) {
                StatisticsScreen()
            }
            composable(Screen.History.route) {
                HistoryScreen(
                    onTransactionClick = { txId -> navController.navigate(Screen.TransactionDetail.createRoute(txId)) },
                    onAddTransactionClick = { navController.navigate(Screen.AddExpense.route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToWalletManagement = { navController.navigate(Screen.WalletManagement.route) },
                    onNavigateToCategoryManagement = { navController.navigate(Screen.CategoryManagement.route) },
                    onNavigateToSavingsGoals = { navController.navigate(Screen.SavingsGoals.route) }
                )
            }
            composable(Screen.WalletManagement.route) {
                WalletManagementScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) },
                    onNavigateToEditWallet = { walletId -> navController.navigate("${Screen.CreateWallet.route}?walletId=$walletId") }
                )
            }
            composable(
                route = "${Screen.CreateWallet.route}?walletId={walletId}",
                arguments = listOf(navArgument("walletId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val walletId = backStackEntry.arguments?.getString("walletId")
                CreateWalletScreen(
                    walletId = walletId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.CategoryManagement.route) {
                CategoryManagementScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateCategory = { navController.navigate(Screen.CreateCategory.route) },
                    onNavigateToEditCategory = { categoryId -> navController.navigate("${Screen.CreateCategory.route}?categoryId=$categoryId") }
                )
            }
            composable(
                route = "${Screen.CreateCategory.route}?categoryId={categoryId}",
                arguments = listOf(navArgument("categoryId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getString("categoryId")
                CreateCategoryScreen(
                    categoryId = categoryId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.SavingsGoals.route) {
                SavingsGoalsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateGoal = { navController.navigate(Screen.CreateSavingsGoal.route) },
                    onNavigateToEditGoal = { goalId -> navController.navigate("${Screen.CreateSavingsGoal.route}?goalId=$goalId") }
                )
            }
            composable(
                route = "${Screen.CreateSavingsGoal.route}?goalId={goalId}",
                arguments = listOf(navArgument("goalId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val goalId = backStackEntry.arguments?.getString("goalId")
                CreateSavingsGoalScreen(
                    goalId = goalId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.AddBalance.route) {
                AddBalanceScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.AddExpense.route) {
                AddExpenseScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.AddIncome.route) {
                AddIncomeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.SendMoney.route) {
                SendMoneyScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.AddLost.route) {
                AddLostScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
            composable(Screen.Swap.route) {
                SwapScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.TransactionDetail.route,
                arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getString("transactionId") ?: return@composable
                TransactionDetailScreen(
                    transactionId = transactionId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { txId -> navController.navigate(Screen.EditTransaction.createRoute(txId)) }
                )
            }
            composable(
                route = Screen.EditTransaction.route,
                arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getString("transactionId") ?: return@composable
                EditTransactionScreen(
                    transactionId = transactionId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateWallet = { navController.navigate(Screen.CreateWallet.route) }
                )
            }
        }
    }
}

@Composable
private fun FintechBottomNavigation(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    // Check if current route is a bottom nav route to hide/show if needed
    // For now we always show since we only have these routes
    
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        bottomNavItems.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(text = item.title)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = FintechTheme.colors.textMuted,
                    unselectedTextColor = FintechTheme.colors.textMuted,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
            )
        }
    }
}
