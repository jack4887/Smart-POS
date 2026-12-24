package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.CheckoutState
import com.example.ui.POSViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: POSViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val tax by viewModel.cartTax.collectAsState()
    val total by viewModel.cartTotal.collectAsState()
    val discount by viewModel.discount.collectAsState()
    val taxRate by viewModel.taxRate.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val checkoutState by viewModel.checkoutState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showDiscountDialog by remember { mutableStateOf(false) }
    var showCustomerAddDialog by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }

    // Barcode entry states
    var barcodeInput by remember { mutableStateOf("") }
    var lookupMessage by remember { mutableStateOf("") }
    var showScanSuccessSnack by remember { mutableStateOf(false) }
    var lastScannedProduct by remember { mutableStateOf<Product?>(null) }

    val categories = remember(products) { listOf("All") + products.map { it.category }.distinct() }
    val filteredProducts = remember(products, selectedCategory, searchQuery) {
        products.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                (it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery))
        }
    }

    val performSimulatedBarcodeScan: (String) -> Unit = { sku ->
        val trimmed = sku.trim()
        val matched = products.find { it.sku == trimmed }
        if (matched != null) {
            viewModel.addToCart(matched)
            lastScannedProduct = matched
            showScanSuccessSnack = true
            lookupMessage = ""
        } else {
            lookupMessage = "Barcode $trimmed not found"
        }
    }

    val totalItemCount = cart.values.sum()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompact = maxWidth < 720.dp

        if (isCompact) {
            // MOBILE / COMPACT LAYOUT: Full-width catalog + sticky cart bar + ModalBottomSheet
            Box(modifier = Modifier.fillMaxSize()) {
                CatalogSection(
                    isCompact = true,
                    barcodeInput = barcodeInput,
                    onBarcodeInputChange = { barcodeInput = it },
                    onBarcodeLookup = {
                        if (barcodeInput.isNotBlank()) {
                            performSimulatedBarcodeScan(barcodeInput)
                            barcodeInput = ""
                        }
                    },
                    onSimulateScan = {
                        if (products.isNotEmpty()) {
                            performSimulatedBarcodeScan(products.random().sku)
                        }
                    },
                    lookupMessage = lookupMessage,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    filteredProducts = filteredProducts,
                    cartQuantities = cart,
                    onAddProduct = { viewModel.addToCart(it) },
                    bottomPadding = 92.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )

                // Sticky bottom Cart Summary Bar
                Surface(
                    onClick = { showCartSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("open_cart_sheet_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (totalItemCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (totalItemCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 6.dp,
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (totalItemCount > 0) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = totalItemCount.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Column {
                                Text(
                                    text = if (totalItemCount == 0) "Cart is empty" else "$totalItemCount ${if (totalItemCount == 1) "item" else "items"} in cart",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (totalItemCount == 0) "Tap products to add" else "Tap to review & pay",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (totalItemCount > 0) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$${"%.2f".format(total)}",
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = "Open cart",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (showCartSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showCartSheet = false },
                    sheetState = sheetState,
                    dragHandle = { BottomSheetDefaults.DragHandle() }
                ) {
                    CartPanel(
                        cart = cart,
                        subtotal = subtotal,
                        tax = tax,
                        total = total,
                        discount = discount,
                        taxRate = taxRate,
                        customers = customers,
                        selectedCustomer = selectedCustomer,
                        paymentMethod = paymentMethod,
                        errorMessage = lookupMessage,
                        onClearCart = { viewModel.clearCart() },
                        onQtyIncrease = { viewModel.addToCart(it) },
                        onQtyDecrease = { viewModel.removeFromCart(it) },
                        onRemoveItem = { viewModel.removeProductFromCartCompletely(it) },
                        onOpenDiscount = { showDiscountDialog = true },
                        onSelectCustomer = {
                            viewModel.selectCustomer(it)
                            if (it != null && lookupMessage.contains("debt", ignoreCase = true)) {
                                lookupMessage = ""
                            }
                        },
                        onOpenAddCustomer = { showCustomerAddDialog = true },
                        onSelectPaymentMethod = { method ->
                            if (method == "DEBT" && selectedCustomer == null) {
                                lookupMessage = "Select a customer to checkout on debt!"
                            } else {
                                viewModel.setPaymentMethod(method)
                                lookupMessage = ""
                            }
                        },
                        onCheckout = {
                            showCartSheet = false
                            viewModel.completeCheckout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = this@BoxWithConstraints.maxHeight * 0.85f)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp)
                    )
                }
            }
        } else {
            // TABLET / WIDE LAYOUT: Side-by-side catalog & cart
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CatalogSection(
                    isCompact = false,
                    barcodeInput = barcodeInput,
                    onBarcodeInputChange = { barcodeInput = it },
                    onBarcodeLookup = {
                        if (barcodeInput.isNotBlank()) {
                            performSimulatedBarcodeScan(barcodeInput)
                            barcodeInput = ""
                        }
                    },
                    onSimulateScan = {
                        if (products.isNotEmpty()) {
                            performSimulatedBarcodeScan(products.random().sku)
                        }
                    },
                    lookupMessage = lookupMessage,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    filteredProducts = filteredProducts,
                    cartQuantities = cart,
                    onAddProduct = { viewModel.addToCart(it) },
                    bottomPadding = 8.dp,
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                )

                Card(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    CartPanel(
                        cart = cart,
                        subtotal = subtotal,
                        tax = tax,
                        total = total,
                        discount = discount,
                        taxRate = taxRate,
                        customers = customers,
                        selectedCustomer = selectedCustomer,
                        paymentMethod = paymentMethod,
                        errorMessage = lookupMessage,
                        onClearCart = { viewModel.clearCart() },
                        onQtyIncrease = { viewModel.addToCart(it) },
                        onQtyDecrease = { viewModel.removeFromCart(it) },
                        onRemoveItem = { viewModel.removeProductFromCartCompletely(it) },
                        onOpenDiscount = { showDiscountDialog = true },
                        onSelectCustomer = {
                            viewModel.selectCustomer(it)
                            if (it != null && lookupMessage.contains("debt", ignoreCase = true)) {
                                lookupMessage = ""
                            }
                        },
                        onOpenAddCustomer = { showCustomerAddDialog = true },
                        onSelectPaymentMethod = { method ->
                            if (method == "DEBT" && selectedCustomer == null) {
                                lookupMessage = "Select a customer to checkout on debt!"
                            } else {
                                viewModel.setPaymentMethod(method)
                                lookupMessage = ""
                            }
                        },
                        onCheckout = { viewModel.completeCheckout() },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    )
                }
            }
        }

        // FLOATING SCAN CONFIRMATION BANNER
        AnimatedVisibility(
            visible = showScanSuccessSnack && lastScannedProduct != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(if (isCompact) Alignment.TopCenter else Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = if (isCompact) 12.dp else 24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Scanned",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Added to cart",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            lastScannedProduct?.name ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { showScanSuccessSnack = false }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Dismiss",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            LaunchedEffect(lastScannedProduct) {
                delay(2500)
                showScanSuccessSnack = false
            }
        }

        // --- DIALOGS ---
        if (showDiscountDialog) {
            var inputDiscount by remember { mutableStateOf(discount.toString()) }
            AlertDialog(
                onDismissRequest = { showDiscountDialog = false },
                title = { Text("Apply Order Discount") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Enter flat amount to deduct from subtotal:",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = inputDiscount,
                            onValueChange = { inputDiscount = it },
                            label = { Text("Discount Amount ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discount_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amt = inputDiscount.toDoubleOrNull() ?: 0.0
                            viewModel.setDiscount(amt)
                            showDiscountDialog = false
                        },
                        modifier = Modifier.testTag("discount_confirm")
                    ) {
                        Text("Apply")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDiscountDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showCustomerAddDialog) {
            var name by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var initialDebt by remember { mutableStateOf("0.0") }
            AlertDialog(
                onDismissRequest = { showCustomerAddDialog = false },
                title = { Text("Add New Customer") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_cust_name")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_cust_phone")
                        )
                        OutlinedTextField(
                            value = initialDebt,
                            onValueChange = { initialDebt = it },
                            label = { Text("Initial Debt ($)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_cust_debt")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val debt = initialDebt.toDoubleOrNull() ?: 0.0
                                viewModel.saveCustomer(name = name, phone = phone, initialDebt = debt)
                                showCustomerAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("add_cust_confirm")
                    ) {
                        Text("Save Customer")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomerAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (checkoutState is CheckoutState.Success) {
            val success = checkoutState as CheckoutState.Success
            ReceiptDialog(
                sale = success.sale,
                saleItemsList = success.items,
                onDismiss = { viewModel.resetCheckoutState() }
            )
        }

        if (checkoutState is CheckoutState.Error) {
            AlertDialog(
                onDismissRequest = { viewModel.resetCheckoutState() },
                title = { Text("Transaction Error") },
                text = { Text((checkoutState as CheckoutState.Error).message) },
                confirmButton = {
                    Button(onClick = { viewModel.resetCheckoutState() }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Composable
private fun CatalogSection(
    isCompact: Boolean,
    barcodeInput: String,
    onBarcodeInputChange: (String) -> Unit,
    onBarcodeLookup: () -> Unit,
    onSimulateScan: () -> Unit,
    lookupMessage: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    filteredProducts: List<Product>,
    cartQuantities: Map<Product, Int>,
    onAddProduct: (Product) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 12.dp)
    ) {
        // Barcode Entry Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barcodeInput,
                        onValueChange = onBarcodeInputChange,
                        placeholder = {
                            Text(
                                if (isCompact) "Barcode / SKU" else "Enter Barcode / SKU",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.QrCodeScanner,
                                contentDescription = "Scan",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = onBarcodeLookup,
                                modifier = Modifier.testTag("barcode_lookup_button")
                            ) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Lookup")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("barcode_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(onSearch = { onBarcodeLookup() })
                    )

                    FilledTonalButton(
                        onClick = onSimulateScan,
                        contentPadding = PaddingValues(horizontal = if (isCompact) 12.dp else 16.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("simulate_scan_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.FlashOn,
                            contentDescription = "Simulate scan",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (isCompact) "Scan" else "Simulate Scan",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (lookupMessage.isNotEmpty()) {
                    Text(
                        lookupMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Catalog Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search catalog by name or SKU...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("catalog_search_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Category Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, maxLines = 1, softWrap = false) },
                    modifier = Modifier.testTag("category_chip_$cat")
                )
            }
        }

        // Product Grid
        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.Category,
                        contentDescription = "Empty",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        "No products match filters.",
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isCompact) 148.dp else 140.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = bottomPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredProducts, key = { it.id }) { prod ->
                    ProductGridItem(
                        product = prod,
                        quantityInCart = cartQuantities[prod] ?: 0,
                        onAdd = { onAddProduct(prod) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductGridItem(
    product: Product,
    quantityInCart: Int = 0,
    onAdd: () -> Unit
) {
    val isLowStock = product.stock <= product.lowStockThreshold
    Card(
        onClick = onAdd,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp)
            .testTag("product_grid_item_${product.sku}"),
        colors = CardDefaults.cardColors(
            containerColor = when {
                quantityInCart > 0 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                isLowStock -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.14f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (quantityInCart > 0) 1.5.dp else 1.dp,
            color = when {
                quantityInCart > 0 -> MaterialTheme.colorScheme.primary
                isLowStock -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 128.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        product.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (quantityInCart > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                "x$quantityInCart",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    "$${"%.2f".format(product.price)}",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isLowStock) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${product.stock} left",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        color = if (isLowStock) MaterialTheme.colorScheme.onError
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
