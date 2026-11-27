package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.util.Locale

enum class ProductCategory(val label: String, val testTagSuffix: String) {
    TODOS("Todos", "todos"),
    ELETRONICOS("Eletrônicos", "eletronicos"),
    LIVROS("Livros", "livros"),
    ACESSORIOS("Acessórios", "acessorios")
}

data class Product(
    val id: Int,
    val sku: String,
    val name: String,
    val category: ProductCategory,
    val price: Double,
    val rating: Double,
    val reviewCount: Int,
    val shortDescription: String,
    val fullDescription: String,
    val specs: List<String>,
    @DrawableRes val imageRes: Int,
    val icon: ImageVector,
    val badgeLabel: String? = null
)

data class PromoHighlight(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tagLabel: String,
    val targetCategory: ProductCategory,
    val hasFixedTestTag: Boolean
)

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val subtotal: Double get() = product.price * quantity
}

data class TestEnvironmentSettings(
    val offlineModeEnabled: Boolean = false,
    val networkDelayEnabled: Boolean = false,
    val simulateServerErrorEnabled: Boolean = false,
    val showTestIdsEnabled: Boolean = false,
    val requireReauthOnBackground: Boolean = false
) {
    val effectiveDelayMs: Long
        get() = if (networkDelayEnabled) 4500L else 1500L
}

data class OrderConfirmation(
    val orderNumber: String,
    val totalPaid: Double,
    val itemCount: Int
)

fun formatCurrencyBrl(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    return format.format(value)
}
