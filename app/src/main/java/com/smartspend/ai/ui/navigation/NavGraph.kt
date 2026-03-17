package com.smartspend.ai.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartspend.ai.ui.screens.analytics.AnalyticsScreen
import com.smartspend.ai.ui.screens.auth.ForgotPasswordScreen
import com.smartspend.ai.ui.screens.auth.LoginScreen
import com.smartspend.ai.ui.screens.auth.SignUpScreen
import com.smartspend.ai.ui.screens.budget.BudgetScreen
import com.smartspend.ai.ui.screens.expense.AddExpenseScreen
import com.smartspend.ai.ui.screens.home.HomeScreen
import com.smartspend.ai.ui.screens.insights.AIInsightsScreen
import com.smartspend.ai.ui.screens.onboarding.OnboardingScreen
import com.smartspend.ai.ui.screens.profile.ProfileScreen
import com.smartspend.ai.ui.screens.profile.PrivacyPolicyScreen
import com.smartspend.ai.ui.screens.transactions.TransactionsScreen
import com.smartspend.ai.viewmodel.AuthViewModel
import com.smartspend.ai.viewmodel.ExpenseViewModel

sealed class Screen(val route: String, val title: String = "", val icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home", "Home", Icons.Default.Home)
    object AddExpense : Screen("add_expense")
    object Analytics : Screen("analytics", "Analytics", Icons.Default.BarChart)
    object Budget : Screen("budget", "Budget", Icons.Default.AccountBalanceWallet)
    object Insights : Screen("insights", "Insights", Icons.Default.Lightbulb)
    object Transactions : Screen("transactions")
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object PrivacyPolicy : Screen("privacy_policy")
}

val BottomNavItems = listOf(
    Screen.Home,
    Screen.Analytics,
    Screen.Budget,
    Screen.Insights,
    Screen.Profile
)

@Composable
fun SmartSpendNavHost(navController: NavHostController = rememberNavController()) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val showBottomBar = currentDestination?.route in BottomNavItems.map { it.route } || 
                         currentDestination?.route?.startsWith(Screen.Transactions.route) == true ||
                         currentDestination?.route?.startsWith(Screen.AddExpense.route) == true

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .navigationBarsPadding()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 8.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.05f)
                                )
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BottomNavItems.forEach { screen ->
                                val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                val contentColor = if (selected) MaterialTheme.colorScheme.primary 
                                                  else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                
                                val scale by animateFloatAsState(if (selected) 1.2f else 1f, label = "icon_scale")

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = screen.icon!!, 
                                            contentDescription = null,
                                            tint = contentColor,
                                            modifier = Modifier.size(26.dp).scale(scale)
                                        )
                                        AnimatedVisibility(
                                            visible = selected,
                                            enter = fadeIn(),
                                            exit = fadeOut()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val startDest = if (authViewModel.isLoggedIn) Screen.Home.route else Screen.Onboarding.route

        NavHost(
            navController = navController, 
            startDestination = startDest,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(onFinish = { navController.navigate(Screen.Login.route) { popUpTo(0) } })
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { navController.navigate(Screen.Home.route) { popUpTo(0) } },
                    onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                    onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                )
            }
            composable(Screen.SignUp.route) {
                SignUpScreen(
                    onSignUpSuccess = { navController.navigate(Screen.Home.route) { popUpTo(0) } },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToAddExpense = { navController.navigate(Screen.AddExpense.route) },
                    onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                    onNavigateToBudget = { navController.navigate(Screen.Budget.route) },
                    onNavigateToInsights = { navController.navigate(Screen.Insights.route) },
                    onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }
            composable(
                route = "${Screen.AddExpense.route}?expenseId={expenseId}",
                arguments = listOf(
                    navArgument("expenseId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val expenseId = backStackEntry.arguments?.getString("expenseId")
                val expenseViewModel: ExpenseViewModel = hiltViewModel()
                val expenseToEdit = if (expenseId != null) {
                    expenseViewModel.expenses.collectAsState().value.find { it.id == expenseId }
                } else null
                
                AddExpenseScreen(
                    onNavigateBack = { navController.popBackStack() },
                    expenseToEdit = expenseToEdit
                )
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Budget.route) {
                BudgetScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Insights.route) {
                AIInsightsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Transactions.route) {
                TransactionsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onEditExpense = { expense ->
                        navController.navigate("${Screen.AddExpense.route}?expenseId=${expense.id}")
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSignOut = { navController.navigate(Screen.Login.route) { popUpTo(0) } },
                    onNavigateToPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) }
                )
            }
            composable(Screen.PrivacyPolicy.route) {
                PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
