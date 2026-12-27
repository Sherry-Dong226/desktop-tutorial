package com.maison.dining.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.screens.AiScreen
import com.maison.dining.ui.screens.CartScreen
import com.maison.dining.ui.screens.CheckoutScreen
import com.maison.dining.ui.screens.CouponsScreen
import com.maison.dining.ui.screens.HomeScreen
import com.maison.dining.ui.screens.KitchenScreen
import com.maison.dining.ui.screens.LoginScreen
import com.maison.dining.ui.screens.MenuScreen
import com.maison.dining.ui.screens.OrderDetailScreen
import com.maison.dining.ui.screens.OrdersScreen
import com.maison.dining.ui.screens.ProfileScreen
import com.maison.dining.ui.screens.ReservationScreen
import com.maison.dining.ui.screens.ReservationsScreen
import com.maison.dining.ui.screens.SettingsScreen
import com.maison.dining.ui.theme.MaisonBlack
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.ui.theme.MaisonSurface

object Routes {
    const val HOME = "home"
    const val MENU = "menu"
    const val AI = "ai"
    const val ORDERS = "orders"
    const val PROFILE = "profile"

    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_DETAIL = "order/{id}"
    const val RESERVATION_NEW = "reservation/new"
    const val RESERVATIONS = "reservations"
    const val KITCHEN = "kitchen"
    const val COUPONS = "coupons"
    const val SETTINGS = "settings"

    fun orderDetail(id: Long) = "order/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "首页", Icons.Filled.Home),
    Tab(Routes.MENU, "菜单", Icons.Filled.RestaurantMenu),
    Tab(Routes.AI, "AI 侍酒师", Icons.Filled.AutoAwesome),
    Tab(Routes.ORDERS, "订单", Icons.Filled.ReceiptLong),
    Tab(Routes.PROFILE, "我的", Icons.Filled.Person)
)

private val tabRoutes = tabs.map { it.route }.toSet()

private fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun MaisonApp() {
    val repository = rememberRepository()
    val ready by repository.ready.collectAsStateWithLifecycle()
    val member by repository.member.collectAsStateWithLifecycle(null)
    when {
        !ready -> LoadingScreen()
        member == null -> LoginScreen()
        else -> key(member?.id) { MainApp() }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "正在加载…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaisonMuted
        )
    }
}

@Composable
private fun MainApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabRoutes

    val go: (String) -> Unit = { route ->
        if (route in tabRoutes) navController.goTab(route) else navController.navigate(route)
    }

    Scaffold(
        containerColor = MaisonBlack,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaisonSurface, tonalElevation = 0.dp) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.goTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(tab.label, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaisonGold,
                                selectedTextColor = MaisonGold,
                                indicatorColor = MaisonGold.copy(alpha = 0.12f),
                                unselectedIconColor = MaisonMuted,
                                unselectedTextColor = MaisonMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) { HomeScreen(onNavigate = go) }
            composable(Routes.MENU) {
                MenuScreen(onOpenCart = { navController.navigate(Routes.CART) })
            }
            composable(Routes.AI) {
                AiScreen(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onGoCart = { navController.navigate(Routes.CART) }
                )
            }
            composable(Routes.ORDERS) {
                OrdersScreen(
                    onOpenOrder = { navController.navigate(Routes.orderDetail(it)) },
                    onGoMenu = { navController.goTab(Routes.MENU) }
                )
            }
            composable(Routes.PROFILE) { ProfileScreen(onNavigate = go) }

            composable(Routes.CART) {
                CartScreen(
                    onBack = { navController.popBackStack() },
                    onCheckout = { navController.navigate(Routes.CHECKOUT) }
                )
            }
            composable(Routes.CHECKOUT) {
                CheckoutScreen(
                    onBack = { navController.popBackStack() },
                    onPlaced = { orderId ->
                        navController.navigate(Routes.orderDetail(orderId)) {
                            popUpTo(Routes.CART) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Routes.ORDER_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                OrderDetailScreen(
                    orderId = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.RESERVATION_NEW) {
                ReservationScreen(
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.navigate(Routes.RESERVATIONS) {
                            popUpTo(Routes.RESERVATION_NEW) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.RESERVATIONS) {
                ReservationsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.KITCHEN) {
                KitchenScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.COUPONS) {
                CouponsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
