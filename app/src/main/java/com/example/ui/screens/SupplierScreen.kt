package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Product
import com.example.data.PurchaseOrder
import com.example.data.PurchaseOrderItem
import com.example.ui.POSViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierScreen(
    viewModel: POSViewModel,
    modifier: Modifier = Modifier
) {
    val purchaseOrders by viewModel.purchaseOrders.collectAsState()
    val products by viewModel.products.collectAsState()

    var showCreatePODialog by remember { mutableStateOf(false) }
    var selectedOrderForDetail by remember { mutableStateOf<PurchaseOrder?>(null) }
    var itemsForSelectedOrder by remember { mutableStateOf<List<PurchaseOrderItem>>(emptyList()) }

    LaunchedEffect(selectedOrderForDetail) {
        val selected = selectedOrderForDetail
        if (selected != null) {
            viewModel.getPurchaseOrderItems(selected.id).collect {
                itemsForSelectedOrder = it
            }
        } else {
            itemsForSelectedOrder = emptyList()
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
                        if (isCompact) "Suppliers" else "Supplier & Restock Management",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Issue & reconcile purchase orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { showCreatePODialog = true },
                    contentPadding = PaddingValues(horizontal = if (isCompact) 12.dp else 16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("create_po_top_button")
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = "New order", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isCompact) "New PO" else "New Purchase Order", maxLines = 1, softWrap = false)
                }
            }

            Text(
                "Purchase Orders Ledger",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (purchaseOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Empty",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "No purchase orders yet.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "Create a purchase order to restock products.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(purchaseOrders, key = { it.id }) { order ->
                        PurchaseOrderRowItem(
                            order = order,
                            onViewDetail = { selectedOrderForDetail = order }
                        )
                    }
                }
            }
        }

        // --- CREATE PURCHASE ORDER DIALOG ---
        if (showCreatePODialog) {
            CreatePODialog(
                products = products,
                onDismiss = { showCreatePODialog = false },
                onOrderSubmit = { supplierName, selectedItems ->
                    viewModel.createSupplierPurchaseOrder(supplierName, selectedItems)
                    showCreatePODialog = false
                }
            )
        }

        // --- PURCHASE ORDER DETAILS & RECEIVING DIALOG ---
        val order = selectedOrderForDetail
        if (order != null) {
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(order.timestamp))

            Dialog(
                onDismissRequest = { selectedOrderForDetail = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                        .widthIn(max = 460.dp)
                        .wrapContentHeight()
                        .testTag("po_detail_dialog"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Purchase Order Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Supplier:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    order.supplierName,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ordered:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(dateStr, fontSize = 13.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Status:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Badge(
                                    containerColor = if (order.status == "PENDING") MaterialTheme.colorScheme.tertiaryContainer
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (order.status == "PENDING") MaterialTheme.colorScheme.onTertiaryContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer
                                ) {
                                    Text(
                                        order.status,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider()
                        Text("Items Ordered", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(itemsForSelectedOrder) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            "${item.productName} x${item.quantity}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "$${"%.2f".format(item.cost)} each",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "$${"%.2f".format(item.cost * item.quantity)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Cost:", fontWeight = FontWeight.Bold)
                            Text(
                                "$${"%.2f".format(order.totalCost)}",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedOrderForDetail = null },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Close", maxLines = 1)
                            }

                            if (order.status == "PENDING") {
                                Button(
                                    onClick = {
                                        viewModel.receivePurchaseOrder(order, itemsForSelectedOrder)
                                        selectedOrderForDetail = null
                                    },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_receive_stock_po"),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Icon(Icons.Default.FileDownload, contentDescription = "Receive", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Receive", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseOrderRowItem(
    order: PurchaseOrder,
    onViewDetail: () -> Unit
) {
    val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(order.timestamp))
    Card(
        onClick = onViewDetail,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("po_row_${order.id}"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.LocalShipping,
                contentDescription = "Purchase order",
                modifier = Modifier.size(24.dp),
                tint = if (order.status == "PENDING") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    order.supplierName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "$${"%.2f".format(order.totalCost)}",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Badge(
                    containerColor = if (order.status == "PENDING") MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (order.status == "PENDING") MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        order.status,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            IconButton(
                onClick = onViewDetail,
                modifier = Modifier.testTag("btn_view_po_${order.id}")
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "View details")
            }
        }
    }
}

@Composable
fun CreatePODialog(
    products: List<Product>,
    onDismiss: () -> Unit,
    onOrderSubmit: (supplierName: String, items: List<Pair<Product, Int>>) -> Unit
) {
    var supplierName by remember { mutableStateOf("") }
    val selectedItemsMap = remember { mutableStateMapOf<Product, Int>() }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Draft Purchase Order",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()

                if (errorMsg.isNotEmpty()) {
                    Text(
                        errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = supplierName,
                    onValueChange = { supplierName = it },
                    label = { Text("Supplier Name") },
                    placeholder = { Text("e.g. Apex Wholesales Ltd") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("po_supplier_name_input"),
                    singleLine = true
                )

                Text(
                    "Select Products & Restock Qty (step 10)",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(products, key = { it.id }) { prod ->
                        val currentQty = selectedItemsMap[prod] ?: 0
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                prod.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Cost: $${"%.2f".format(prod.cost)} • Stock: ${prod.stock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            if (currentQty > 0) {
                                                val next = currentQty - 10
                                                if (next <= 0) selectedItemsMap.remove(prod)
                                                else selectedItemsMap[prod] = next
                                            }
                                        },
                                        enabled = currentQty > 0
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(18.dp))
                                    }

                                    Text(
                                        text = currentQty.toString(),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.widthIn(min = 34.dp),
                                        textAlign = TextAlign.Center
                                    )

                                    FilledTonalIconButton(
                                        onClick = { selectedItemsMap[prod] = currentQty + 10 }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase quantity", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                val poTotalCost = selectedItemsMap.entries.sumOf { it.key.cost * it.value }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Draft Order Cost:", fontWeight = FontWeight.Bold)
                    Text(
                        "$${"%.2f".format(poTotalCost)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel", maxLines = 1)
                    }

                    Button(
                        onClick = {
                            if (supplierName.isBlank()) {
                                errorMsg = "Supplier name is required"
                                return@Button
                            }
                            if (selectedItemsMap.isEmpty()) {
                                errorMsg = "Please order at least one product"
                                return@Button
                            }
                            onOrderSubmit(supplierName, selectedItemsMap.toList())
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("po_submit_draft_btn")
                    ) {
                        Text("Submit Order", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
