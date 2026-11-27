package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.NetworkConnectivityObserver
import com.example.ui.screens.CartScreen
import com.example.ui.screens.HelpWebViewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.QAStoreTheme
import com.example.ui.viewmodel.QaStoreViewModel
import kotlinx.coroutines.launch

object QaStoreRoutes {
    const val ROUTE_LOGIN = "login"
    const val ROUTE_PRE_LOGIN_SETTINGS = "pre_login_settings"
    const val ROUTE_HELP_WEBVIEW = "help_webview"
    const val ROUTE_HOME = "home"
    const val ROUTE_CART = "cart"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"

    fun productDetail(productId: Int): String = "product_detail/$productId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QAStoreTheme {
                QaStoreApp()
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QaStoreApp(
    viewModel: QaStoreViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val deviceState by viewModel.deviceState.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Observe real Android network connectivity (Airplane mode / Wi-Fi / Mobile data)
    val connectivityObserver = remember(context) {
        NetworkConnectivityObserver(context.applicationContext)
    }
    LaunchedEffect(connectivityObserver) {
        connectivityObserver.isOfflineFlow.collect { isOffline ->
            viewModel.updateDeviceOffline(isOffline)
        }
    }

    // Observe genuine background -> foreground transitions (ignoring orientation rotation)
    var wasStopped by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val activity = context as? Activity
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (activity?.isChangingConfigurations != true) {
                        wasStopped = true
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (wasStopped) {
                        wasStopped = false
                        viewModel.onAppReturnedFromBackground()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Automatically redirect to Home when fake auth succeeds
    LaunchedEffect(loginState.isAuthenticated) {
        if (loginState.isAuthenticated &&
            (currentRoute == QaStoreRoutes.ROUTE_LOGIN || currentRoute == QaStoreRoutes.ROUTE_PRE_LOGIN_SETTINGS)
        ) {
            navController.navigate(QaStoreRoutes.ROUTE_HOME) {
                popUpTo(QaStoreRoutes.ROUTE_LOGIN) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Optional Background Re-Auth Dialog
    if (deviceState.showBackgroundReauthDialog) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Rounded.LockClock,
                    contentDescription = null
                )
            },
            title = { Text("Sessão em Segundo Plano") },
            text = {
                Text("O aplicativo retornou do segundo plano. Confirme para continuar operando na QA Store.")
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmBackgroundReauth,
                    modifier = Modifier.testTag("background_reauth_confirm_button")
                ) {
                    Text("Continuar Sessão")
                }
            },
            modifier = Modifier.testTag("background_reauth_dialog")
        )
    }

    val tabs = remember {
        listOf(
            BottomNavTab(
                route = QaStoreRoutes.ROUTE_HOME,
                label = "Catálogo",
                selectedIcon = Icons.Rounded.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                testTag = "nav_tab_home"
            ),
            BottomNavTab(
                route = QaStoreRoutes.ROUTE_CART,
                label = "Carrinho",
                selectedIcon = Icons.Rounded.ShoppingCart,
                unselectedIcon = Icons.Outlined.ShoppingCart,
                testTag = "nav_tab_cart"
            ),
            BottomNavTab(
                route = QaStoreRoutes.ROUTE_SETTINGS,
                label = "Configurações",
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_tab_settings"
            )
        )
    }

    val showMainNavigation = currentRoute in listOf(
        QaStoreRoutes.ROUTE_HOME,
        QaStoreRoutes.ROUTE_CART,
        QaStoreRoutes.ROUTE_SETTINGS
    )

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
    ) {
        val useNavRail = maxWidth >= 600.dp && showMainNavigation
        val scaffoldInsets = if (currentRoute == QaStoreRoutes.ROUTE_LOGIN) {
            WindowInsets.systemBars
        } else {
            WindowInsets.safeDrawing
        }

        Scaffold(
            contentWindowInsets = scaffoldInsets,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.testTag("app_snackbar_host")
                )
            },
            bottomBar = {
                if (showMainNavigation && !useNavRail) {
                    NavigationBar(
                        modifier = Modifier.testTag("bottom_navigation_bar")
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = cartState.totalItemCount
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("side_navigation_rail")
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = cartState.totalItemCount
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = QaStoreRoutes.ROUTE_LOGIN
                    ) {
                        composable(QaStoreRoutes.ROUTE_LOGIN) {
                            LoginScreen(
                                uiState = loginState,
                                settings = settingsState,
                                isDeviceOffline = deviceState.isDeviceOffline,
                                onEmailChange = viewModel::onEmailChange,
                                onPasswordChange = viewModel::onPasswordChange,
                                onFillTestCredentials = viewModel::fillTestCredentials,
                                onLoginClick = viewModel::submitLogin,
                                onOpenSettings = {
                                    navController.navigate(QaStoreRoutes.ROUTE_PRE_LOGIN_SETTINGS)
                                },
                                onOpenTermsWebView = {
                                    navController.navigate(QaStoreRoutes.ROUTE_HELP_WEBVIEW)
                                }
                            )
                        }

                        composable(QaStoreRoutes.ROUTE_PRE_LOGIN_SETTINGS) {
                            SettingsScreen(
                                settings = settingsState,
                                deviceState = deviceState,
                                isAuthenticated = false,
                                showBackButton = true,
                                onBackClick = { navController.popBackStack() },
                                onToggleOfflineMode = viewModel::setOfflineMode,
                                onToggleNetworkDelay = viewModel::setNetworkDelay,
                                onToggleSimulateServerError = viewModel::setSimulateServerError,
                                onToggleShowTestIds = viewModel::setShowTestIds,
                                onToggleRequireReauthOnBackground = viewModel::setRequireReauthOnBackground,
                                onCameraPermissionResult = viewModel::updateCameraPermissionResult,
                                onLocationPermissionResult = viewModel::updateLocationPermissionResult,
                                onOpenWebView = {
                                    navController.navigate(QaStoreRoutes.ROUTE_HELP_WEBVIEW)
                                },
                                onSeedTestCart = {},
                                onResetEnvironment = {
                                    viewModel.resetTestEnvironment()
                                    showFeedback("Ambiente de testes resetado")
                                },
                                onLogout = {}
                            )
                        }

                        composable(QaStoreRoutes.ROUTE_HELP_WEBVIEW) {
                            HelpWebViewScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(QaStoreRoutes.ROUTE_HOME) {
                            HomeScreen(
                                uiState = homeState,
                                settings = settingsState,
                                deviceState = deviceState,
                                loggedUserEmail = loginState.authenticatedEmail,
                                cartItemCount = cartState.totalItemCount,
                                onEnsureLoaded = viewModel::ensureCatalogLoaded,
                                onRefresh = viewModel::refreshCatalog,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onSearchSubmit = viewModel::triggerSearch,
                                onClearSearch = viewModel::clearSearch,
                                onCategorySelected = viewModel::onCategorySelected,
                                onClearFilters = viewModel::clearFilters,
                                onProductClick = { product ->
                                    navController.navigate(QaStoreRoutes.productDetail(product.id))
                                },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product, 1)
                                    showFeedback("${product.name} adicionado ao carrinho")
                                },
                                onToggleFavorite = { product ->
                                    val added = viewModel.toggleFavorite(product.id)
                                    showFeedback(
                                        if (added) {
                                            "${product.name} salvo nos favoritos"
                                        } else {
                                            "${product.name} removido dos favoritos"
                                        }
                                    )
                                },
                                onPromoClick = { promo ->
                                    if (promo.title.contains("QASTORE10")) {
                                        viewModel.applyCoupon("QASTORE10")
                                        showFeedback("Cupom QASTORE10 aplicado ao carrinho!")
                                    } else {
                                        viewModel.onCategorySelected(promo.targetCategory)
                                        showFeedback("Filtro aplicado: ${promo.targetCategory.label}")
                                    }
                                },
                                onOpenCart = {
                                    navigateToTab(QaStoreRoutes.ROUTE_CART)
                                },
                                onDismissBackgroundBanner = viewModel::dismissBackgroundResumeBanner
                            )
                        }

                        composable(
                            route = QaStoreRoutes.ROUTE_PRODUCT_DETAIL,
                            arguments = listOf(
                                navArgument("productId") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val productId = entry.arguments?.getInt("productId") ?: -1
                            val product = viewModel.getProductById(productId)
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    cartItemCount = cartState.totalItemCount,
                                    settings = settingsState,
                                    onBackClick = { navController.popBackStack() },
                                    onOpenCart = {
                                        navController.navigate(QaStoreRoutes.ROUTE_CART) {
                                            popUpTo(QaStoreRoutes.ROUTE_HOME) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                        }
                                    },
                                    onAddToCart = { selectedProduct, qty ->
                                        viewModel.addToCart(selectedProduct, qty)
                                        showFeedback("$qty x ${selectedProduct.name} adicionado ao carrinho")
                                    }
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        composable(QaStoreRoutes.ROUTE_CART) {
                            CartScreen(
                                uiState = cartState,
                                settings = settingsState,
                                isDeviceOffline = deviceState.isDeviceOffline,
                                onIncrementItem = { id -> viewModel.updateCartItemQuantity(id, +1) },
                                onDecrementItem = { id -> viewModel.updateCartItemQuantity(id, -1) },
                                onRemoveItem = { id ->
                                    viewModel.removeFromCart(id)
                                    showFeedback("Item removido do carrinho")
                                },
                                onReorderItems = viewModel::reorderCartItems,
                                onApplySampleCoupon = {
                                    viewModel.applyCoupon("QASTORE10")
                                    showFeedback("Cupom QASTORE10 aplicado!")
                                },
                                onClearCart = {
                                    viewModel.clearCart()
                                    showFeedback("Carrinho limpo")
                                },
                                onCheckout = viewModel::checkout,
                                onExploreProducts = {
                                    navigateToTab(QaStoreRoutes.ROUTE_HOME)
                                },
                                onDismissConfirmation = viewModel::dismissOrderConfirmation
                            )
                        }

                        composable(QaStoreRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                settings = settingsState,
                                deviceState = deviceState,
                                isAuthenticated = loginState.isAuthenticated,
                                showBackButton = false,
                                onBackClick = {},
                                onToggleOfflineMode = viewModel::setOfflineMode,
                                onToggleNetworkDelay = viewModel::setNetworkDelay,
                                onToggleSimulateServerError = viewModel::setSimulateServerError,
                                onToggleShowTestIds = viewModel::setShowTestIds,
                                onToggleRequireReauthOnBackground = viewModel::setRequireReauthOnBackground,
                                onCameraPermissionResult = viewModel::updateCameraPermissionResult,
                                onLocationPermissionResult = viewModel::updateLocationPermissionResult,
                                onOpenWebView = {
                                    navController.navigate(QaStoreRoutes.ROUTE_HELP_WEBVIEW)
                                },
                                onSeedTestCart = {
                                    viewModel.seedTestCart()
                                    showFeedback("3 itens de teste adicionados ao carrinho")
                                },
                                onResetEnvironment = {
                                    viewModel.resetTestEnvironment()
                                    showFeedback("Ambiente de testes resetado")
                                },
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate(QaStoreRoutes.ROUTE_LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: BottomNavTab,
    selected: Boolean,
    cartCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == QaStoreRoutes.ROUTE_CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (cartCount > 99) "99+" else cartCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
