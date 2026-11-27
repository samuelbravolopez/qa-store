package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.OrderConfirmation
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.data.ProductCategory
import com.example.data.PromoHighlight
import com.example.data.TestEnvironmentSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val bannerError: String? = null,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val authenticatedEmail: String? = null
)

data class HomeUiState(
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.TODOS,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val allProducts: List<Product> = ProductCatalog.items,
    val visibleProducts: List<Product> = ProductCatalog.items,
    val favoriteProductIds: Set<Int> = emptySet(),
    val promoHighlights: List<PromoHighlight> = defaultPromos,
    val connectionError: String? = null,
    val hasLoadedOnce: Boolean = false
)

private val defaultPromos = listOf(
    PromoHighlight(
        id = 1,
        title = "Setup Automação Pro",
        subtitle = "Periféricos e monitores para seu lab",
        tagLabel = "OFERTA #1",
        targetCategory = ProductCategory.ELETRONICOS,
        hasFixedTestTag = true
    ),
    PromoHighlight(
        id = 2,
        title = "Cupom: QASTORE10",
        subtitle = "10% OFF via leitor ou WebView",
        tagLabel = "SEM ID FIXO",
        targetCategory = ProductCategory.TODOS,
        hasFixedTestTag = false
    ),
    PromoHighlight(
        id = 3,
        title = "Biblioteca SDET 2026",
        subtitle = "Appium, Arquitetura Limpa e APIs",
        tagLabel = "LIVROS",
        targetCategory = ProductCategory.LIVROS,
        hasFixedTestTag = false
    ),
    PromoHighlight(
        id = 4,
        title = "Cabos ADB Blindados",
        subtitle = "Conexão estável em device farms",
        tagLabel = "ACESSÓRIOS",
        targetCategory = ProductCategory.ACESSORIOS,
        hasFixedTestTag = true
    ),
    PromoHighlight(
        id = 5,
        title = "Frete Grátis > R$ 200",
        subtitle = "Válido para todo o catálogo QA",
        tagLabel = "BENEFÍCIO",
        targetCategory = ProductCategory.TODOS,
        hasFixedTestTag = false
    ),
    PromoHighlight(
        id = 6,
        title = "Combo Fim de Lista",
        subtitle = "Role até o último card para conferir",
        tagLabel = "SWIPE FINAL",
        targetCategory = ProductCategory.ACESSORIOS,
        hasFixedTestTag = true
    )
)

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val appliedCoupon: String? = null,
    val isCheckingOut: Boolean = false,
    val checkoutError: String? = null,
    val orderConfirmation: OrderConfirmation? = null
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
    val subtotal: Double get() = items.sumOf { it.subtotal }
    val discountAmount: Double get() = if (appliedCoupon == "QASTORE10") subtotal * 0.10 else 0.0
    val shippingFee: Double
        get() = if (items.isEmpty() || (subtotal - discountAmount) >= 200.0) 0.0 else 19.90
    val total: Double get() = (subtotal - discountAmount + shippingFee).coerceAtLeast(0.0)
}

data class DeviceLifecycleUiState(
    val isDeviceOffline: Boolean = false,
    val backgroundReturnCount: Int = 0,
    val showBackgroundResumeBanner: Boolean = false,
    val showBackgroundReauthDialog: Boolean = false,
    val cameraPermissionStatus: String = "Não solicitada",
    val locationPermissionStatus: String = "Não solicitada",
    val detectedRegion: String? = null
)

class QaStoreViewModel : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _cartState = MutableStateFlow(CartUiState())
    val cartState: StateFlow<CartUiState> = _cartState.asStateFlow()

    private val _settingsState = MutableStateFlow(TestEnvironmentSettings())
    val settingsState: StateFlow<TestEnvironmentSettings> = _settingsState.asStateFlow()

    private val _deviceState = MutableStateFlow(DeviceLifecycleUiState())
    val deviceState: StateFlow<DeviceLifecycleUiState> = _deviceState.asStateFlow()

    private var catalogLoadJob: Job? = null
    private var orderCounter = 1042

    private fun isEffectivelyOffline(): Boolean {
        return _settingsState.value.offlineModeEnabled || _deviceState.value.isDeviceOffline
    }

    private fun offlineReasonMessage(actionDescription: String): String {
        return if (_deviceState.value.isDeviceOffline && !_settingsState.value.offlineModeEnabled) {
            "Erro de conexão: Dispositivo sem internet ($actionDescription)."
        } else {
            "Erro de conexão: Modo Offline ativado. Verifique sua internet."
        }
    }

    // --- DEVICE CONNECTIVITY & LIFECYCLE ---

    fun updateDeviceOffline(offline: Boolean) {
        _deviceState.update { it.copy(isDeviceOffline = offline) }
        if (!offline && !_settingsState.value.offlineModeEnabled) {
            _homeState.update { it.copy(connectionError = null) }
            _loginState.update { it.copy(bannerError = null) }
        }
    }

    fun onAppReturnedFromBackground() {
        val requireReauth = _settingsState.value.requireReauthOnBackground && _loginState.value.isAuthenticated
        _deviceState.update { state ->
            state.copy(
                backgroundReturnCount = state.backgroundReturnCount + 1,
                showBackgroundResumeBanner = _loginState.value.isAuthenticated,
                showBackgroundReauthDialog = requireReauth
            )
        }
    }

    fun dismissBackgroundResumeBanner() {
        _deviceState.update { it.copy(showBackgroundResumeBanner = false) }
    }

    fun confirmBackgroundReauth() {
        _deviceState.update { it.copy(showBackgroundReauthDialog = false) }
    }

    fun updateCameraPermissionResult(granted: Boolean) {
        _deviceState.update {
            it.copy(
                cameraPermissionStatus = if (granted) "Concedida (Pronta para scanner)" else "Negada pelo usuário"
            )
        }
    }

    fun updateLocationPermissionResult(granted: Boolean) {
        _deviceState.update {
            it.copy(
                locationPermissionStatus = if (granted) "Concedida" else "Negada pelo usuário",
                detectedRegion = if (granted) "São Paulo - SP (Frete Express disponível)" else null
            )
        }
    }

    // --- LOGIN ACTIONS ---

    fun onEmailChange(value: String) {
        _loginState.update {
            it.copy(email = value, emailError = null, bannerError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _loginState.update {
            it.copy(password = value, passwordError = null, bannerError = null)
        }
    }

    fun fillTestCredentials() {
        _loginState.update {
            it.copy(
                email = "aluno@qastore.com",
                password = "Senha@123",
                emailError = null,
                passwordError = null,
                bannerError = null
            )
        }
    }

    fun submitLogin() {
        val current = _loginState.value
        val trimmedEmail = current.email.trim()
        val emailErr = if (trimmedEmail.isEmpty()) "Por favor, informe o e-mail" else null
        val passErr = if (current.password.isEmpty()) "Por favor, informe a senha" else null

        if (emailErr != null || passErr != null) {
            _loginState.update {
                it.copy(emailError = emailErr, passwordError = passErr, bannerError = null)
            }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, bannerError = null) }

            val authDelay = if (_settingsState.value.networkDelayEnabled) 4500L else 700L
            delay(authDelay)

            when {
                isEffectivelyOffline() -> {
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            bannerError = offlineReasonMessage("login")
                        )
                    }
                }
                trimmedEmail.equals("bloqueado@qastore.com", ignoreCase = true) -> {
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            bannerError = "Usuário bloqueado temporariamente"
                        )
                    }
                }
                trimmedEmail.equals("aluno@qastore.com", ignoreCase = true) &&
                    current.password == "Senha@123" -> {
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            authenticatedEmail = "aluno@qastore.com",
                            bannerError = null
                        )
                    }
                    loadCatalog(isPullToRefresh = false)
                }
                else -> {
                    _loginState.update {
                        it.copy(
                            isLoading = false,
                            bannerError = "Credenciais inválidas"
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        catalogLoadJob?.cancel()
        _loginState.value = LoginUiState()
        _homeState.value = HomeUiState()
        _cartState.value = CartUiState()
        _deviceState.update {
            it.copy(
                showBackgroundResumeBanner = false,
                showBackgroundReauthDialog = false
            )
        }
    }

    // --- HOME / CATALOG ACTIONS ---

    fun ensureCatalogLoaded() {
        val state = _homeState.value
        if (!state.hasLoadedOnce && !state.isLoading) {
            loadCatalog(isPullToRefresh = false)
        }
    }

    fun refreshCatalog() {
        loadCatalog(isPullToRefresh = true)
    }

    private fun loadCatalog(isPullToRefresh: Boolean) {
        catalogLoadJob?.cancel()
        catalogLoadJob = viewModelScope.launch {
            _homeState.update {
                it.copy(
                    isLoading = !isPullToRefresh,
                    isRefreshing = isPullToRefresh,
                    connectionError = null
                )
            }

            delay(_settingsState.value.effectiveDelayMs)

            if (isEffectivelyOffline()) {
                _homeState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        hasLoadedOnce = true,
                        connectionError = offlineReasonMessage("catálogo")
                    )
                }
            } else {
                _homeState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        hasLoadedOnce = true,
                        connectionError = null,
                        visibleProducts = filterProducts(
                            state.allProducts,
                            state.searchQuery,
                            state.selectedCategory
                        )
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (isEffectivelyOffline() && query.isNotBlank()) {
            _homeState.update {
                it.copy(
                    searchQuery = query,
                    connectionError = "Erro de conexão: Não é possível buscar no Modo Offline."
                )
            }
            return
        }

        _homeState.update { state ->
            state.copy(
                searchQuery = query,
                connectionError = null,
                visibleProducts = filterProducts(
                    state.allProducts,
                    query,
                    state.selectedCategory
                )
            )
        }
    }

    fun triggerSearch() {
        if (isEffectivelyOffline()) {
            _homeState.update {
                it.copy(
                    connectionError = "Erro de conexão: Não é possível buscar no Modo Offline."
                )
            }
            return
        }
        loadCatalog(isPullToRefresh = false)
    }

    fun clearSearch() {
        _homeState.update { state ->
            state.copy(
                searchQuery = "",
                connectionError = if (isEffectivelyOffline()) state.connectionError else null,
                visibleProducts = filterProducts(
                    state.allProducts,
                    "",
                    state.selectedCategory
                )
            )
        }
    }

    fun onCategorySelected(category: ProductCategory) {
        _homeState.update { state ->
            state.copy(
                selectedCategory = category,
                visibleProducts = filterProducts(
                    state.allProducts,
                    state.searchQuery,
                    category
                )
            )
        }
    }

    fun clearFilters() {
        _homeState.update { state ->
            state.copy(
                searchQuery = "",
                selectedCategory = ProductCategory.TODOS,
                visibleProducts = state.allProducts
            )
        }
    }

    fun toggleFavorite(productId: Int): Boolean {
        var added = false
        _homeState.update { state ->
            val updated = if (productId in state.favoriteProductIds) {
                added = false
                state.favoriteProductIds - productId
            } else {
                added = true
                state.favoriteProductIds + productId
            }
            state.copy(favoriteProductIds = updated)
        }
        return added
    }

    private fun filterProducts(
        source: List<Product>,
        query: String,
        category: ProductCategory
    ): List<Product> {
        val normalizedQuery = query.trim().lowercase()
        return source.filter { product ->
            val matchesCategory = category == ProductCategory.TODOS || product.category == category
            val matchesQuery = normalizedQuery.isEmpty() ||
                product.name.lowercase().contains(normalizedQuery) ||
                product.shortDescription.lowercase().contains(normalizedQuery) ||
                product.category.label.lowercase().contains(normalizedQuery) ||
                product.sku.lowercase().contains(normalizedQuery)
            matchesCategory && matchesQuery
        }
    }

    fun getProductById(productId: Int): Product? {
        return ProductCatalog.items.find { it.id == productId }
    }

    // --- CART ACTIONS (INCLUDING DRAG & DROP REORDER + COUPON) ---

    fun addToCart(product: Product, quantity: Int = 1) {
        if (quantity <= 0) return
        _cartState.update { state ->
            val existingIndex = state.items.indexOfFirst { it.product.id == product.id }
            val updatedItems = if (existingIndex >= 0) {
                state.items.mapIndexed { index, item ->
                    if (index == existingIndex) {
                        item.copy(quantity = (item.quantity + quantity).coerceAtMost(99))
                    } else {
                        item
                    }
                }
            } else {
                state.items + CartItem(product = product, quantity = quantity.coerceAtMost(99))
            }
            state.copy(items = updatedItems, checkoutError = null)
        }
    }

    fun seedTestCart() {
        val sampleProducts = listOf(
            ProductCatalog.items[0],
            ProductCatalog.items[6],
            ProductCatalog.items[12]
        )
        sampleProducts.forEach { addToCart(it, 1) }
    }

    fun applyCoupon(code: String) {
        _cartState.update { it.copy(appliedCoupon = code.trim().uppercase()) }
    }

    fun reorderCartItems(fromProductId: Int, toProductId: Int) {
        if (fromProductId == toProductId) return
        _cartState.update { state ->
            val mutable = state.items.toMutableList()
            val fromIndex = mutable.indexOfFirst { it.product.id == fromProductId }
            val toIndex = mutable.indexOfFirst { it.product.id == toProductId }
            if (fromIndex >= 0 && toIndex >= 0) {
                val moved = mutable.removeAt(fromIndex)
                mutable.add(toIndex, moved)
                state.copy(items = mutable)
            } else {
                state
            }
        }
    }

    fun updateCartItemQuantity(productId: Int, delta: Int) {
        _cartState.update { state ->
            val updated = state.items.mapNotNull { item ->
                if (item.product.id == productId) {
                    val newQty = item.quantity + delta
                    if (newQty <= 0) null else item.copy(quantity = newQty.coerceAtMost(99))
                } else {
                    item
                }
            }
            state.copy(items = updated, checkoutError = null)
        }
    }

    fun removeFromCart(productId: Int) {
        _cartState.update { state ->
            state.copy(
                items = state.items.filterNot { it.product.id == productId },
                checkoutError = null
            )
        }
    }

    fun clearCart() {
        _cartState.update { it.copy(items = emptyList(), appliedCoupon = null, checkoutError = null) }
    }

    fun checkout() {
        val currentCart = _cartState.value
        if (currentCart.items.isEmpty() || currentCart.isCheckingOut) return

        viewModelScope.launch {
            _cartState.update { it.copy(isCheckingOut = true, checkoutError = null) }
            delay(_settingsState.value.effectiveDelayMs)

            val env = _settingsState.value
            when {
                isEffectivelyOffline() -> {
                    _cartState.update {
                        it.copy(
                            isCheckingOut = false,
                            checkoutError = offlineReasonMessage("checkout")
                        )
                    }
                }
                env.simulateServerErrorEnabled -> {
                    _cartState.update {
                        it.copy(
                            isCheckingOut = false,
                            checkoutError = "Erro 500: Falha simulada no gateway de pagamento."
                        )
                    }
                }
                else -> {
                    orderCounter += 1
                    val confirmation = OrderConfirmation(
                        orderNumber = "#QA-$orderCounter",
                        totalPaid = currentCart.total,
                        itemCount = currentCart.totalItemCount
                    )
                    _cartState.update {
                        it.copy(
                            items = emptyList(),
                            appliedCoupon = null,
                            isCheckingOut = false,
                            checkoutError = null,
                            orderConfirmation = confirmation
                        )
                    }
                }
            }
        }
    }

    fun dismissOrderConfirmation() {
        _cartState.update { it.copy(orderConfirmation = null) }
    }

    fun dismissCheckoutError() {
        _cartState.update { it.copy(checkoutError = null) }
    }

    // --- TEST ENVIRONMENT SETTINGS ---

    fun setOfflineMode(enabled: Boolean) {
        _settingsState.update { it.copy(offlineModeEnabled = enabled) }
        if (!enabled && !_deviceState.value.isDeviceOffline) {
            _homeState.update { it.copy(connectionError = null) }
            _loginState.update { it.copy(bannerError = null) }
        }
    }

    fun setNetworkDelay(enabled: Boolean) {
        _settingsState.update { it.copy(networkDelayEnabled = enabled) }
    }

    fun setSimulateServerError(enabled: Boolean) {
        _settingsState.update { it.copy(simulateServerErrorEnabled = enabled) }
    }

    fun setShowTestIds(enabled: Boolean) {
        _settingsState.update { it.copy(showTestIdsEnabled = enabled) }
    }

    fun setRequireReauthOnBackground(enabled: Boolean) {
        _settingsState.update { it.copy(requireReauthOnBackground = enabled) }
    }

    fun resetTestEnvironment() {
        _settingsState.value = TestEnvironmentSettings()
        _homeState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = ProductCategory.TODOS,
                favoriteProductIds = emptySet(),
                connectionError = null,
                visibleProducts = it.allProducts
            )
        }
        _cartState.value = CartUiState()
        _loginState.update {
            it.copy(emailError = null, passwordError = null, bannerError = null)
        }
        _deviceState.update {
            it.copy(
                backgroundReturnCount = 0,
                showBackgroundResumeBanner = false,
                showBackgroundReauthDialog = false
            )
        }
    }
}
