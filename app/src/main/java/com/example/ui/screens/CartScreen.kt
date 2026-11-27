package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RemoveShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.CartItem
import com.example.data.TestEnvironmentSettings
import com.example.data.formatCurrencyBrl
import com.example.ui.components.OfflineStatusStrip
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CartUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    uiState: CartUiState,
    settings: TestEnvironmentSettings,
    isDeviceOffline: Boolean,
    onIncrementItem: (Int) -> Unit,
    onDecrementItem: (Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onReorderItems: (Int, Int) -> Unit,
    onApplySampleCoupon: () -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit,
    onExploreProducts: () -> Unit,
    onDismissConfirmation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Drag and Drop state
    var draggingProductId by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoveredTargetProductId by remember { mutableStateOf<Int?>(null) }
    var isHoveringTrashZone by remember { mutableStateOf(false) }
    val itemBoundsMap = remember { mutableStateMapOf<Int, Rect>() }
    var trashBounds by remember { mutableStateOf<Rect?>(null) }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Limpar carrinho?")
            },
            text = {
                Text("Todos os ${uiState.totalItemCount} itens serão removidos do seu carrinho.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirmDialog = false
                        onClearCart()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_clear_cart_button")
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_clear_cart_button")
                ) {
                    Text("Cancelar")
                }
            },
            modifier = Modifier.testTag("clear_cart_confirm_dialog")
        )
    }

    if (uiState.orderConfirmation != null) {
        val order = uiState.orderConfirmation
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Pedido confirmado",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "Pedido Confirmado!",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pedido ${order.orderNumber} realizado com sucesso.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Itens: ${order.itemCount} • Total: ${formatCurrencyBrl(order.totalPaid)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissConfirmation()
                        onExploreProducts()
                    },
                    modifier = Modifier.testTag("order_confirmation_ok_button")
                ) {
                    Text("Continuar comprando")
                }
            },
            modifier = Modifier.testTag("checkout_success_dialog")
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Meu Carrinho",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${uiState.totalItemCount} itens • Arraste a alça para reordenar ou remover",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                if (uiState.items.isNotEmpty()) {
                    TextButton(
                        onClick = { showClearConfirmDialog = true },
                        enabled = !uiState.isCheckingOut,
                        modifier = Modifier.testTag("clear_cart_button")
                    ) {
                        Text("Limpar")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            OfflineStatusStrip(
                simulatedOffline = settings.offlineModeEnabled,
                deviceOffline = isDeviceOffline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            AnimatedVisibility(visible = uiState.checkoutError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("checkout_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "Erro no checkout"
                        )
                        Text(
                            text = uiState.checkoutError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .testTag("cart_empty_state"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.size(84.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.RemoveShoppingCart,
                                    contentDescription = "Carrinho vazio",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                        Text(
                            text = "Seu carrinho está vazio",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Adicione eletrônicos, livros ou acessórios no catálogo para testar o fluxo de compra.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = onExploreProducts,
                            modifier = Modifier.testTag("explore_products_button")
                        ) {
                            Text("Explorar produtos")
                        }
                    }
                }
            } else {
                // Drag-to-Trash Drop Zone (always visible when cart has items so Appium coordinates are predictable!)
                Surface(
                    color = if (isHoveringTrashZone) {
                        MaterialTheme.colorScheme.error
                    } else if (draggingProductId != null) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    contentColor = if (isHoveringTrashZone) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    border = BorderStroke(
                        width = if (isHoveringTrashZone) 2.dp else 1.dp,
                        color = if (draggingProductId != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .onGloballyPositioned { coords ->
                            trashBounds = coords.boundsInRoot()
                        }
                        .testTag("cart_trash_drop_zone")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHoveringTrashZone) {
                                "Solte para remover do carrinho!"
                            } else {
                                "Zona de Lixeira (arraste um item aqui para remover)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cart_items_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.items,
                        key = { it.product.id }
                    ) { item ->
                        val isDragging = draggingProductId == item.product.id
                        val isDropTarget = hoveredTargetProductId == item.product.id && !isDragging

                        CartItemRow(
                            item = item,
                            enabled = !uiState.isCheckingOut,
                            isDragging = isDragging,
                            isDropTarget = isDropTarget,
                            dragOffset = if (isDragging) dragOffset else Offset.Zero,
                            onPositioned = { rect -> itemBoundsMap[item.product.id] = rect },
                            onDragStart = {
                                draggingProductId = item.product.id
                                dragOffset = Offset.Zero
                                hoveredTargetProductId = null
                                isHoveringTrashZone = false
                            },
                            onDrag = { delta ->
                                dragOffset += delta
                                val myBounds = itemBoundsMap[item.product.id]
                                if (myBounds != null) {
                                    val draggedCenter = myBounds.center + dragOffset
                                    isHoveringTrashZone = trashBounds?.contains(draggedCenter) == true
                                    hoveredTargetProductId = if (!isHoveringTrashZone) {
                                        itemBoundsMap.entries.firstOrNull { (otherId, rect) ->
                                            otherId != item.product.id && rect.contains(draggedCenter)
                                        }?.key
                                    } else {
                                        null
                                    }
                                }
                            },
                            onDragEnd = {
                                val currentId = draggingProductId
                                if (currentId != null) {
                                    when {
                                        isHoveringTrashZone -> onRemoveItem(currentId)
                                        hoveredTargetProductId != null -> {
                                            onReorderItems(currentId, hoveredTargetProductId!!)
                                        }
                                    }
                                }
                                draggingProductId = null
                                dragOffset = Offset.Zero
                                hoveredTargetProductId = null
                                isHoveringTrashZone = false
                            },
                            onIncrement = { onIncrementItem(item.product.id) },
                            onDecrement = { onDecrementItem(item.product.id) },
                            onRemove = { onRemoveItem(item.product.id) }
                        )
                    }
                }

                // Order Summary Footer
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.appliedCoupon == null) {
                            TextButton(
                                onClick = onApplySampleCoupon,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("apply_coupon_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Aplicar cupom QASTORE10 (10% OFF)")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Cupom ${uiState.appliedCoupon} (-10%)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "-${formatCurrencyBrl(uiState.discountAmount)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.testTag("cart_discount_value")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Subtotal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCurrencyBrl(uiState.subtotal),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.testTag("cart_subtotal_price")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Frete (grátis acima de R$ 200)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (uiState.shippingFee == 0.0) "Grátis" else formatCurrencyBrl(uiState.shippingFee),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.shippingFee == 0.0) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = formatCurrencyBrl(uiState.total),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.testTag("cart_total_price")
                            )
                        }

                        Button(
                            onClick = onCheckout,
                            enabled = !uiState.isCheckingOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("checkout_button")
                        ) {
                            if (uiState.isCheckingOut) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .testTag("checkout_loading_indicator")
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Processando pedido...")
                            } else {
                                Text(
                                    text = "Finalizar Compra",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    enabled: Boolean,
    isDragging: Boolean,
    isDropTarget: Boolean,
    dragOffset: Offset,
    onPositioned: (Rect) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = when {
            isDropTarget -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            isDragging -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else -> null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDragging) 10.dp else 1.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                translationX = dragOffset.x
                translationY = dragOffset.y
                if (isDragging) {
                    scaleX = 1.03f
                    scaleY = 1.03f
                }
            }
            .onGloballyPositioned { coords ->
                onPositioned(coords.boundsInRoot())
            }
            .testTag("cart_item_${item.product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Drag Handle for W3C Drag & Drop
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("drag_handle_${item.product.id}")
                    .semantics {
                        contentDescription = "Arrastar ${item.product.name} para reordenar ou remover"
                    }
                    .pointerInput(item.product.id, enabled) {
                        if (enabled) {
                            detectDragGestures(
                                onDragStart = { onDragStart() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount)
                                },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() }
                            )
                        }
                    }
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Image(
                painter = painterResource(id = item.product.imageRes),
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatCurrencyBrl(item.subtotal),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        enabled = enabled,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("cart_qty_decrease_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Diminuir ${item.product.name}",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = item.quantity.toString(),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .testTag("cart_qty_value_${item.product.id}")
                    )

                    FilledTonalIconButton(
                        onClick = onIncrement,
                        enabled = enabled,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("cart_qty_increase_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Aumentar ${item.product.name}",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("cart_remove_${item.product.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remover ${item.product.name}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
