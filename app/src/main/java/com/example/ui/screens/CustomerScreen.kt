package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.Customer
import com.example.ui.POSViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    viewModel: POSViewModel,
    modifier: Modifier = Modifier
) {
    val customers by viewModel.customers.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var filterDebtOnly by remember { mutableStateOf(false) }

    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var selectedCustomerForEdit by remember { mutableStateOf<Customer?>(null) }
    var showDebtPaymentDialog by remember { mutableStateOf(false) }
    var customerForDebtPayment by remember { mutableStateOf<Customer?>(null) }

    val filtered = remember(customers, searchQuery, filterDebtOnly) {
        customers.filter {
            (it.name.contains(searchQuery, ignoreCase = true) || it.phone.contains(searchQuery)) &&
                (!filterDebtOnly || it.debt > 0.0)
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
                        if (isCompact) "Customers" else "Customer Directory",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Balances, credit debts & loyalty",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        selectedCustomerForEdit = null
                        showAddCustomerDialog = true
                    },
                    contentPadding = PaddingValues(horizontal = if (isCompact) 12.dp else 16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_customer_top_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add customer", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isCompact) "New" else "New Customer", maxLines = 1, softWrap = false)
                }
            }

            // FILTER CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isCompact) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search name or phone...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("customer_search_input"),
                            singleLine = true
                        )

                        FilterChip(
                            selected = filterDebtOnly,
                            onClick = { filterDebtOnly = !filterDebtOnly },
                            label = { Text("Outstanding Debts Only", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                if (filterDebtOnly) {
                                    Icon(Icons.Default.Info, contentDescription = "Filtered", modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("debt_filter_chip")
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by customer name or phone...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("customer_search_input"),
                            singleLine = true
                        )

                        FilterChip(
                            selected = filterDebtOnly,
                            onClick = { filterDebtOnly = !filterDebtOnly },
                            label = { Text("Outstanding Debts Only") },
                            leadingIcon = {
                                if (filterDebtOnly) {
                                    Icon(Icons.Default.Info, contentDescription = "Info", modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("debt_filter_chip")
                        )
                    }
                }
            }

            // DIRECTORY LISTING
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            Icons.Default.PeopleOutline,
                            contentDescription = "Empty",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "No customer profiles found.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline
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
                    items(filtered, key = { it.id }) { cust ->
                        CustomerRowItem(
                            customer = cust,
                            isCompact = isCompact,
                            onEdit = {
                                selectedCustomerForEdit = cust
                                showAddCustomerDialog = true
                            },
                            onPayDebt = {
                                customerForDebtPayment = cust
                                showDebtPaymentDialog = true
                            }
                        )
                    }
                }
            }
        }

        // --- ADD/EDIT CUSTOMER DIALOG ---
        if (showAddCustomerDialog) {
            CustomerFormDialog(
                customer = selectedCustomerForEdit,
                onDismiss = { showAddCustomerDialog = false },
                onSave = { name, phone, debt ->
                    viewModel.saveCustomer(
                        id = selectedCustomerForEdit?.id ?: 0,
                        name = name,
                        phone = phone,
                        initialDebt = debt
                    )
                    showAddCustomerDialog = false
                }
            )
        }

        // --- COLLECT DEBT PAYMENT DIALOG ---
        if (showDebtPaymentDialog && customerForDebtPayment != null) {
            val cust = customerForDebtPayment!!
            var paymentAmountInput by remember { mutableStateOf(cust.debt.toString()) }

            AlertDialog(
                onDismissRequest = { showDebtPaymentDialog = false },
                title = {
                    Text(
                        "Collect Debt: ${cust.name}",
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Payment is recorded in the ledger and reconciled automatically.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Current Debt:", fontWeight = FontWeight.Medium)
                                    Text(
                                        "$${"%.2f".format(cust.debt)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                val entered = paymentAmountInput.toDoubleOrNull() ?: 0.0
                                val remaining = (cust.debt - entered).coerceAtLeast(0.0)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Remaining:", fontWeight = FontWeight.Medium)
                                    Text(
                                        "$${"%.2f".format(remaining)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = paymentAmountInput,
                            onValueChange = { paymentAmountInput = it },
                            label = { Text("Amount Collected ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("debt_payment_amount_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val payment = paymentAmountInput.toDoubleOrNull()
                            if (payment != null && payment > 0.0) {
                                viewModel.payCustomerDebt(cust, payment)
                                showDebtPaymentDialog = false
                            }
                        },
                        modifier = Modifier.testTag("debt_payment_confirm_btn")
                    ) {
                        Text("Record Payment")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDebtPaymentDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun CustomerRowItem(
    customer: Customer,
    isCompact: Boolean = false,
    onEdit: () -> Unit,
    onPayDebt: () -> Unit
) {
    val initial = customer.name.trim().firstOrNull()?.uppercase() ?: "?"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_row_${customer.id}"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initial,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            customer.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (customer.phone.isNotBlank()) {
                            Text(
                                customer.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Balance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "$${"%.2f".format(customer.debt)}",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (customer.debt > 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Loyalty",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            "${customer.loyaltyPoints} pts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (customer.debt > 0.0) {
                            Button(
                                onClick = onPayDebt,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pay_debt_button_${customer.id}")
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = "Pay", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pay Debt", fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }

                        FilledTonalIconButton(
                            onClick = onEdit,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("edit_customer_button_${customer.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit customer", modifier = Modifier.size(18.dp))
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
                    Text(customer.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    if (customer.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = "Phone", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(customer.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Loyalty", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                        Text("${customer.loyaltyPoints} loyalty points", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                }

                Column(
                    modifier = Modifier.weight(1.2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Outstanding Balance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "$${"%.2f".format(customer.debt)}",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (customer.debt > 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (customer.debt > 0.0) {
                        Button(
                            onClick = onPayDebt,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pay_debt_button_${customer.id}")
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = "Pay", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pay", fontSize = 12.sp)
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onEdit,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("edit_customer_button_${customer.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerFormDialog(
    customer: Customer?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, initialDebt: Double) -> Unit
) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var phone by remember { mutableStateOf(customer?.phone ?: "") }
    var debtInput by remember { mutableStateOf(customer?.debt?.toString() ?: "0.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (customer == null) "Create Customer" else "Edit Customer") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("cust_field_name")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("cust_field_phone")
                )

                OutlinedTextField(
                    value = debtInput,
                    onValueChange = { debtInput = it },
                    label = { Text("Outstanding Balance ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("cust_field_debt")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val debt = debtInput.toDoubleOrNull() ?: 0.0
                        onSave(name, phone, debt)
                    }
                },
                modifier = Modifier.testTag("save_customer_confirm_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
