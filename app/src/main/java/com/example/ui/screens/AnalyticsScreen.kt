package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Sale
import com.example.ui.POSViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: POSViewModel,
    modifier: Modifier = Modifier
) {
    val sales by viewModel.sales.collectAsState()
    val saleItems by viewModel.saleItems.collectAsState()
    val products by viewModel.products.collectAsState()
    val currLoc by viewModel.currentLocation.collectAsState()
    val currEmp by viewModel.currentEmployee.collectAsState()

    var selectedLocationFilter by remember { mutableStateOf("All") }
    var selectedEmployeeFilter by remember { mutableStateOf("All") }

    val locations = listOf("All", "Main Store", "Warehouse", "Express Booth")
    val employees = listOf("All", "Manager", "Cashier Alice", "Cashier Bob")

    val filteredSales = remember(sales, selectedLocationFilter, selectedEmployeeFilter) {
        sales.filter {
            (selectedLocationFilter == "All" || it.locationName == selectedLocationFilter) &&
                (selectedEmployeeFilter == "All" || it.employeeName == selectedEmployeeFilter)
        }
    }

    val totalRevenue = remember(filteredSales) { filteredSales.sumOf { it.totalAmount } }
    val totalTransactions = filteredSales.size
    val averageSaleValue = if (totalTransactions > 0) totalRevenue / totalTransactions else 0.0

    val grossProfit = remember(filteredSales, saleItems, products) {
        var totalCost = 0.0
        filteredSales.forEach { sale ->
            val currentSaleItems = saleItems.filter { it.saleId == sale.id }
            if (currentSaleItems.isNotEmpty()) {
                currentSaleItems.forEach { item ->
                    val prod = products.find { it.id == item.productId }
                    val cost = prod?.cost ?: (item.price * 0.5)
                    totalCost += cost * item.quantity
                }
            } else {
                totalCost += sale.totalAmount * 0.5
            }
        }
        (totalRevenue - totalCost).coerceAtLeast(0.0)
    }
    val profitPercentage = if (totalRevenue > 0) (grossProfit / totalRevenue) * 100 else 0.0

    val topSellingList = remember(saleItems, filteredSales) {
        val saleIds = filteredSales.map { it.id }.toSet()
        saleItems
            .filter { it.saleId in saleIds }
            .groupBy { it.productName }
            .mapValues { entry -> entry.value.sumOf { it.quantity } }
            .toList()
            .sortedByDescending { it.second }
            .take(5)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        val isCompact = maxWidth < 680.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // HEADER & SESSION SELECTORS
            item {
                if (isCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text(
                                "Analytics & Reports",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Real-time dashboard & store metrics",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SessionControlsRow(
                            currLoc = currLoc,
                            currEmp = currEmp,
                            onSelectLocation = { viewModel.setLocation(it) },
                            onSelectEmployee = { viewModel.setEmployee(it) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                "Business Intelligence & Reports",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Real-time operational dashboard & multi-location analytics",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        SessionControlsRow(
                            currLoc = currLoc,
                            currEmp = currEmp,
                            onSelectLocation = { viewModel.setLocation(it) },
                            onSelectEmployee = { viewModel.setEmployee(it) }
                        )
                    }
                }
            }

            // REPORT FILTERS CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Report Filters",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnalyticsFilterDropdown(
                                labelPrefix = "Loc",
                                selected = selectedLocationFilter,
                                options = locations,
                                onSelect = { selectedLocationFilter = it },
                                testTag = "filter_location_trigger",
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsFilterDropdown(
                                labelPrefix = "Staff",
                                selected = selectedEmployeeFilter,
                                options = employees,
                                onSelect = { selectedEmployeeFilter = it },
                                testTag = "filter_employee_trigger",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // KPI CARDS
            item {
                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        KPICard(
                            title = "Gross Revenue",
                            value = "$${"%.2f".format(totalRevenue)}",
                            icon = Icons.Default.Payments,
                            color = MaterialTheme.colorScheme.primary,
                            subtext = "Filtered total sales",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KPICard(
                                title = "Gross Profit",
                                value = "$${"%.2f".format(grossProfit)}",
                                icon = Icons.Default.TrendingUp,
                                color = MaterialTheme.colorScheme.tertiary,
                                subtext = "${"%.1f".format(profitPercentage)}% margin",
                                modifier = Modifier.weight(1f)
                            )
                            KPICard(
                                title = "Transactions",
                                value = "$totalTransactions",
                                icon = Icons.Default.ReceiptLong,
                                color = MaterialTheme.colorScheme.secondary,
                                subtext = "$${"%.2f".format(averageSaleValue)} avg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KPICard(
                            title = "Gross Revenue",
                            value = "$${"%.2f".format(totalRevenue)}",
                            icon = Icons.Default.Payments,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        KPICard(
                            title = "Gross Profit",
                            value = "$${"%.2f".format(grossProfit)}",
                            icon = Icons.Default.TrendingUp,
                            color = MaterialTheme.colorScheme.tertiary,
                            subtext = "${"%.1f".format(profitPercentage)}% avg margin",
                            modifier = Modifier.weight(1f)
                        )
                        KPICard(
                            title = "Transactions",
                            value = "$totalTransactions sales",
                            icon = Icons.Default.ReceiptLong,
                            color = MaterialTheme.colorScheme.secondary,
                            subtext = "$${"%.2f".format(averageSaleValue)} avg basket",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // CHARTS & TOP PRODUCTS
            item {
                if (isCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SalesChartCard(
                            filteredSales = filteredSales,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                        TopProductsCard(
                            topSellingList = topSellingList,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SalesChartCard(
                            filteredSales = filteredSales,
                            modifier = Modifier
                                .weight(1.3f)
                                .fillMaxHeight()
                        )
                        TopProductsCard(
                            topSellingList = topSellingList,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionControlsRow(
    currLoc: String,
    currEmp: String,
    onSelectLocation: (String) -> Unit,
    onSelectEmployee: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        var showLocDrop by remember { mutableStateOf(false) }
        Box(modifier = Modifier.weight(1f, fill = false)) {
            OutlinedButton(
                onClick = { showLocDrop = true },
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("session_location_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Store, contentDescription = "Store", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(currLoc, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            DropdownMenu(expanded = showLocDrop, onDismissRequest = { showLocDrop = false }) {
                listOf("Main Store", "Warehouse", "Express Booth").forEach { loc ->
                    DropdownMenuItem(
                        text = { Text(loc) },
                        onClick = {
                            onSelectLocation(loc)
                            showLocDrop = false
                        }
                    )
                }
            }
        }

        var showEmpDrop by remember { mutableStateOf(false) }
        Box(modifier = Modifier.weight(1f, fill = false)) {
            OutlinedButton(
                onClick = { showEmpDrop = true },
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("session_employee_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Badge, contentDescription = "Staff", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(currEmp, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            DropdownMenu(expanded = showEmpDrop, onDismissRequest = { showEmpDrop = false }) {
                listOf("Manager", "Cashier Alice", "Cashier Bob").forEach { emp ->
                    DropdownMenuItem(
                        text = { Text(emp) },
                        onClick = {
                            onSelectEmployee(emp)
                            showEmpDrop = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsFilterDropdown(
    labelPrefix: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(testTag),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                "$labelPrefix: $selected",
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SalesChartCard(
    filteredSales: List<Sale>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sales Over Time", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                "Historical aggregate of transactions ($)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (filteredSales.isEmpty()) {
                    Text(
                        "No sales recorded yet.",
                        color = MaterialTheme.colorScheme.outline,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        val gridCount = 4
                        for (i in 0..gridCount) {
                            val y = (height / gridCount) * i
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.5f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        val sortedSales = filteredSales.sortedBy { it.timestamp }
                        val maxVal = sortedSales.maxOfOrNull { it.totalAmount }?.coerceAtLeast(10.0) ?: 10.0

                        val points = sortedSales.mapIndexed { idx, s ->
                            val x = if (sortedSales.size > 1) {
                                (width / (sortedSales.size - 1)) * idx
                            } else {
                                width / 2f
                            }
                            val y = height - ((s.totalAmount / maxVal) * height).toFloat().coerceIn(0f, height)
                            Offset(x, y)
                        }

                        if (points.isNotEmpty()) {
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (p in points.drop(1)) {
                                    lineTo(p.x, p.y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = primaryColor,
                                style = Stroke(width = 5f)
                            )

                            points.forEach { p ->
                                drawCircle(
                                    color = primaryColor,
                                    radius = 7f,
                                    center = p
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
private fun TopProductsCard(
    topSellingList: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Top Selling Products", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                "Units sold in selected filters",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            if (topSellingList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No items sold yet.",
                        color = MaterialTheme.colorScheme.outline,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                val maxQty = topSellingList.first().second.toFloat().coerceAtLeast(1f)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topSellingList.forEach { (productName, quantitySold) ->
                        val proportion = (quantitySold.toFloat() / maxQty).coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    productName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "$quantitySold sold",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { proportion },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    subtext: String = "",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("kpi_card_${title.lowercase().replace(" ", "_")}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, contentDescription = title, modifier = Modifier.size(18.dp), tint = color)
            }

            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (subtext.isNotEmpty()) {
                Text(
                    subtext,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
