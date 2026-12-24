package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.POSViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: POSViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var filterLowStockOnly by remember { mutableStateOf(false) }

    var showProductDialog by remember { mutableStateOf(false) }
    var selectedProductForEdit by remember { mutableStateOf<Product?>(null) }
    var showStocktakeDialog by remember { mutableStateOf(false) }
    var productForStocktake by remember { mutableStateOf<Product?>(null) }

    val categories = remember(products) { listOf("All") + products.map { it.category }.distinct() }
    val lowStockCount = remember(products) { products.count { it.stock <= it.lowStockThreshold } }

    val filtered = remember(products, selectedCategory, searchQuery, filterLowStockOnly) {
        products.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                (it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery)) &&
                (!filterLowStockOnly || it.stock <= it.lowStockThreshold)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        val isCompact = maxWidth < 600.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HEADER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isCompact) "Inventory" else "Inventory & Stock Management",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Real-time stock level tracking",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        selectedProductForEdit = null
                        showProductDialog = true
                    },
                    contentPadding = PaddingValues(horizontal = if (isCompact) 12.dp else 16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_product_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add product", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isCompact) "Add" else "Add Product", maxLines = 1, softWrap = false)
                }
            }

            // FILTER CONTROLS CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompact) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search name or SKU...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inventory_search"),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryDropdownButton(
                                selectedCategory = selectedCategory,
                                categories = categories,
                                onSelectCategory = { selectedCategory = it },
                                modifier = Modifier.weight(1f)
                            )

                            FilterChip(
                                selected = filterLowStockOnly,
                                onClick = { filterLowStockOnly = !filterLowStockOnly },
                                label = {
                                    Text(
                                        if (lowStockCount > 0) "Low ($lowStockCount)" else "Low Stock",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                leadingIcon = {
                                    if (filterLowStockOnly || lowStockCount > 0) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = "Low stock",
                                            modifier = Modifier.size(16.dp),
                                            tint = if (filterLowStockOnly) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("filter_low_stock_chip")
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search by name, SKU/barcode...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("inventory_search"),
                                singleLine = true
                            )
                            CategoryDropdownButton(
                                selectedCategory = selectedCategory,
                                categories = categories,
                                onSelectCategory = { selectedCategory = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilterChip(
                                selected = filterLowStockOnly,
                                onClick = { filterLowStockOnly = !filterLowStockOnly },
                                label = { Text("Show Low Stock Items Only") },
                                leadingIcon = {
                                    if (filterLowStockOnly) {
                                        Icon(Icons.Default.Warning, contentDescription = "Warning", modifier = Modifier.size(16.dp))
                                    }
                                },
                                modifier = Modifier.testTag("filter_low_stock_chip")
                            )

                            if (lowStockCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ) {
                                    Text(
                                        "$lowStockCount items low in stock!",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // INVENTORY LIST
            if (filtered.isEmpty()) {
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
                            Icons.Default.Inventory,
                            contentDescription = "Empty",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text("No stock items found.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                        Text(
                            "Check your filters or add a new product.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { prod ->
                        InventoryRowItem(
                            product = prod,
                            isCompact = isCompact,
                            onEdit = {
                                selectedProductForEdit = prod
                                showProductDialog = true
                            },
                            onStocktake = {
                                productForStocktake = prod
                                showStocktakeDialog = true
                            }
                        )
                    }
                }
            }
        }

        // --- ADD/EDIT PRODUCT DIALOG ---
        if (showProductDialog) {
            ProductEditDialog(
                product = selectedProductForEdit,
                onDismiss = { showProductDialog = false },
                onSave = { name, sku, price, cost, stock, threshold, category ->
                    viewModel.saveProduct(
                        id = selectedProductForEdit?.id ?: 0,
                        name = name,
                        sku = sku,
                        price = price,
                        cost = cost,
                        stock = stock,
                        threshold = threshold,
                        category = category
                    )
                    showProductDialog = false
                },
                onDelete = { prod ->
                    viewModel.deleteProduct(prod)
                    showProductDialog = false
                }
            )
        }

        // --- PHYSICAL INVENTORY COUNT DIALOG (STOCKTAKE) ---
        if (showStocktakeDialog && productForStocktake != null) {
            val prod = productForStocktake!!
            var countedStockInput by remember { mutableStateOf(prod.stock.toString()) }
            var discrepancyReason by remember { mutableStateOf("Periodic Physical Audit") }

            AlertDialog(
                onDismissRequest = { showStocktakeDialog = false },
                title = { Text("Stocktake: ${prod.name}", maxLines = 2, overflow = TextOverflow.Ellipsis) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Verify the physical count. Discrepancies are logged automatically.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(modifier = Modifier.weight(1f)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("System", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${prod.stock}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Card(modifier = Modifier.weight(1f)) {
                                val currentCount = countedStockInput.toIntOrNull() ?: 0
                                val diff = currentCount - prod.stock
                                val diffColor = if (diff >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Variance", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (diff >= 0) "+$diff" else "$diff",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = diffColor
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = countedStockInput,
                            onValueChange = { countedStockInput = it },
                            label = { Text("Counted Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("counted_stock_input")
                        )

                        OutlinedTextField(
                            value = discrepancyReason,
                            onValueChange = { discrepancyReason = it },
                            label = { Text("Reason / Note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val newStock = countedStockInput.toIntOrNull()
                            if (newStock != null) {
                                viewModel.conductPhysicalInventory(prod, newStock)
                                showStocktakeDialog = false
                            }
                        },
                        modifier = Modifier.testTag("confirm_stocktake_button")
                    ) {
                        Text("Reconcile")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showStocktakeDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun CategoryDropdownButton(
    selectedCategory: String,
    categories: List<String>,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedCat by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expandedCat = true },
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("inventory_category_filter_trigger"),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                selectedCategory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select category")
        }
        DropdownMenu(expanded = expandedCat, onDismissRequest = { expandedCat = false }) {
            categories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat) },
                    onClick = {
                        onSelectCategory(cat)
                        expandedCat = false
                    }
                )
            }
        }
    }
}

@Composable
fun InventoryRowItem(
    product: Product,
    isCompact: Boolean = false,
    onEdit: () -> Unit,
    onStocktake: () -> Unit
) {
    val isLowStock = product.stock <= product.lowStockThreshold
    val markup = if (product.cost > 0.0) {
        ((product.price - product.cost) / product.cost * 100).coerceAtLeast(0.0)
    } else 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inventory_row_${product.sku}"),
        border = BorderStroke(
            1.dp,
            if (isLowStock) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            product.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            product.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "SKU: ${product.sku}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isLowStock) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primaryContainer
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "${product.stock} left",
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                color = if (isLowStock) MaterialTheme.colorScheme.onError
                                else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            if (isLowStock) "Low stock" else "Min: ${product.lowStockThreshold}",
                            color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isLowStock) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column {
                            Text("Sell", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$${"%.2f".format(product.price)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Column {
                            Text("Cost", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$${"%.2f".format(product.cost)}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Column {
                            Text("Markup", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "+${"%.0f".format(markup)}%",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalIconButton(
                            onClick = onStocktake,
                            modifier = Modifier.testTag("btn_stocktake_${product.sku}")
                        ) {
                            Icon(Icons.Default.QueryStats, contentDescription = "Stocktake", modifier = Modifier.size(18.dp))
                        }
                        FilledTonalIconButton(
                            onClick = onEdit,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("btn_edit_product_${product.sku}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text(
                        product.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(product.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Text("Barcode / SKU: ${product.sku}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text("Sell: $${"%.2f".format(product.price)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text("Cost: $${"%.2f".format(product.cost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("+${"%.0f".format(markup)}% markup", fontSize = 10.sp, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "${product.stock} units",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isLowStock) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        if (isLowStock) "Low stock alert!" else "Threshold: ${product.lowStockThreshold}",
                        color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isLowStock) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalIconButton(
                        onClick = onStocktake,
                        modifier = Modifier.testTag("btn_stocktake_${product.sku}")
                    ) {
                        Icon(Icons.Default.QueryStats, contentDescription = "Stocktake", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = onEdit,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("btn_edit_product_${product.sku}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductEditDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (name: String, sku: String, price: Double, cost: Double, stock: Int, threshold: Int, category: String) -> Unit,
    onDelete: (Product) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var sku by remember { mutableStateOf(product?.sku ?: "") }
    var priceInput by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var costInput by remember { mutableStateOf(product?.cost?.toString() ?: "") }
    var stockInput by remember { mutableStateOf(product?.stock?.toString() ?: "0") }
    var thresholdInput by remember { mutableStateOf(product?.lowStockThreshold?.toString() ?: "5") }
    var category by remember { mutableStateOf(product?.category ?: "General") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Add New Product" else "Edit Product") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg.isNotEmpty()) {
                    item {
                        Text(errorMsg, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prod_field_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it },
                        label = { Text("SKU / Barcode") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prod_field_sku")
                    )
                }
                item {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prod_field_category")
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Sell ($)", maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("prod_field_price")
                        )
                        OutlinedTextField(
                            value = costInput,
                            onValueChange = { costInput = it },
                            label = { Text("Cost ($)", maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("prod_field_cost")
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockInput,
                            onValueChange = { stockInput = it },
                            label = { Text("Stock", maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("prod_field_stock")
                        )
                        OutlinedTextField(
                            value = thresholdInput,
                            onValueChange = { thresholdInput = it },
                            label = { Text("Alert At", maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("prod_field_threshold")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || sku.isBlank() || priceInput.isBlank() || costInput.isBlank()) {
                        errorMsg = "Please fill in all core fields."
                        return@Button
                    }
                    val price = priceInput.toDoubleOrNull()
                    val cost = costInput.toDoubleOrNull()
                    val stock = stockInput.toIntOrNull() ?: 0
                    val threshold = thresholdInput.toIntOrNull() ?: 5

                    if (price == null || cost == null) {
                        errorMsg = "Prices must be valid decimal values."
                        return@Button
                    }
                    onSave(name, sku, price, cost, stock, threshold, category)
                },
                modifier = Modifier.testTag("save_product_confirm")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (product != null) {
                    TextButton(
                        onClick = { onDelete(product) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
