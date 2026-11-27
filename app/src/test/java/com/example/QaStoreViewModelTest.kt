package com.example

import com.example.data.ProductCatalog
import com.example.data.ProductCategory
import com.example.ui.viewmodel.QaStoreViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QaStoreViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun emptyFields_showSpecificValidationErrors() = runTest {
        val vm = QaStoreViewModel()
        vm.submitLogin()

        val state = vm.loginState.value
        assertEquals("Por favor, informe o e-mail", state.emailError)
        assertEquals("Por favor, informe a senha", state.passwordError)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun validCredentials_authenticateAndLoadCatalog() = runTest {
        val vm = QaStoreViewModel()
        vm.fillTestCredentials()
        vm.submitLogin()
        advanceUntilIdle()

        assertTrue(vm.loginState.value.isAuthenticated)
        assertNull(vm.loginState.value.bannerError)
        assertEquals(18, vm.homeState.value.visibleProducts.size)
        assertEquals(6, vm.homeState.value.promoHighlights.size)
    }

    @Test
    fun blockedUser_displaysBlockedMessage() = runTest {
        val vm = QaStoreViewModel()
        vm.onEmailChange("bloqueado@qastore.com")
        vm.onPasswordChange("qualquer123")
        vm.submitLogin()
        advanceUntilIdle()

        assertFalse(vm.loginState.value.isAuthenticated)
        assertEquals("Usuário bloqueado temporariamente", vm.loginState.value.bannerError)
    }

    @Test
    fun invalidCredentials_displaysInvalidMessage() = runTest {
        val vm = QaStoreViewModel()
        vm.onEmailChange("outro@qastore.com")
        vm.onPasswordChange("errada")
        vm.submitLogin()
        advanceUntilIdle()

        assertFalse(vm.loginState.value.isAuthenticated)
        assertEquals("Credenciais inválidas", vm.loginState.value.bannerError)
    }

    @Test
    fun offlineMode_andDeviceOffline_blockLoginAndSearch() = runTest {
        val vm = QaStoreViewModel()
        vm.setOfflineMode(true)
        vm.fillTestCredentials()
        vm.submitLogin()
        advanceUntilIdle()

        assertFalse(vm.loginState.value.isAuthenticated)
        assertTrue(vm.loginState.value.bannerError.orEmpty().contains("Modo Offline"))

        vm.setOfflineMode(false)
        vm.updateDeviceOffline(true)
        vm.submitLogin()
        advanceUntilIdle()
        assertFalse(vm.loginState.value.isAuthenticated)
        assertTrue(vm.loginState.value.bannerError.orEmpty().contains("Dispositivo sem internet"))

        vm.onSearchQueryChange("Appium")
        assertNotNull(vm.homeState.value.connectionError)
    }

    @Test
    fun networkDelay_increasesCatalogLoadingDuration() = runTest {
        val vm = QaStoreViewModel()
        vm.setNetworkDelay(true)
        vm.refreshCatalog()

        advanceTimeBy(1600)
        assertTrue(vm.homeState.value.isRefreshing)

        advanceTimeBy(3000)
        assertFalse(vm.homeState.value.isRefreshing)
    }

    @Test
    fun categoryAndSearch_filterProductsAccurately() = runTest {
        val vm = QaStoreViewModel()
        vm.onCategorySelected(ProductCategory.LIVROS)
        assertEquals(6, vm.homeState.value.visibleProducts.size)

        vm.onSearchQueryChange("Appium")
        assertEquals(1, vm.homeState.value.visibleProducts.size)
        assertEquals("Automação Mobile com Appium na Prática", vm.homeState.value.visibleProducts.first().name)

        vm.onSearchQueryChange("xyz_inexistente")
        assertTrue(vm.homeState.value.visibleProducts.isEmpty())
    }

    @Test
    fun cartOperations_reorder_andCoupon_updateCountsAndTotals() = runTest {
        val vm = QaStoreViewModel()
        val cable = ProductCatalog.items.first { it.id == 16 } // R$ 59.90
        val mouse = ProductCatalog.items.first { it.id == 13 } // R$ 219.90

        vm.addToCart(cable, 2)
        vm.addToCart(mouse, 1)
        assertEquals(listOf(16, 13), vm.cartState.value.items.map { it.product.id })

        // Drag & Drop Reorder
        vm.reorderCartItems(fromProductId = 13, toProductId = 16)
        assertEquals(listOf(13, 16), vm.cartState.value.items.map { it.product.id })

        vm.applyCoupon("QASTORE10")
        assertTrue(vm.cartState.value.discountAmount > 0.0)

        vm.checkout()
        advanceUntilIdle()
        assertNotNull(vm.cartState.value.orderConfirmation)
        assertTrue(vm.cartState.value.items.isEmpty())
    }

    @Test
    fun favoritesAndBackgroundReturn_updateState() = runTest {
        val vm = QaStoreViewModel()
        vm.fillTestCredentials()
        vm.submitLogin()
        advanceUntilIdle()

        assertTrue(vm.toggleFavorite(1))
        assertTrue(1 in vm.homeState.value.favoriteProductIds)
        assertFalse(vm.toggleFavorite(1))
        assertFalse(1 in vm.homeState.value.favoriteProductIds)

        vm.setRequireReauthOnBackground(true)
        vm.onAppReturnedFromBackground()
        assertEquals(1, vm.deviceState.value.backgroundReturnCount)
        assertTrue(vm.deviceState.value.showBackgroundResumeBanner)
        assertTrue(vm.deviceState.value.showBackgroundReauthDialog)

        vm.confirmBackgroundReauth()
        assertFalse(vm.deviceState.value.showBackgroundReauthDialog)
    }
}
