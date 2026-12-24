package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.POSRepository
import com.example.ui.POSViewModel
import com.example.ui.POSViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

enum class POSTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    REGISTER("Register", Icons.Filled.Payments, Icons.Outlined.Payments),
    INVENTORY("Inventory", Icons.Filled.Inventory, Icons.Outlined.Inventory2),
    CUSTOMERS("Customers", Icons.Filled.People, Icons.Outlined.PeopleOutline),
    SUPPLIER("Supplier", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    ANALYTICS("Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current.applicationContext
                val database = remember { AppDatabase.getDatabase(context) }
                val repository = remember { POSRepository(database.posDao()) }

                val viewModel: POSViewModel = viewModel(
                    factory = POSViewModelFactory(
                        application = application,
                        repository = repository
                    )
                )

                var currentTab by remember { mutableStateOf(POSTab.REGISTER) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useNavRail = maxWidth >= 840.dp

                        if (useNavRail) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                NavigationRail(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .testTag("side_navigation_rail")
                                ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    POSTab.entries.forEach { tab ->
                                        val isSelected = currentTab == tab
                                        NavigationRailItem(
                                            selected = isSelected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.title
                                                )
                                            },
                                            label = {
                                                Text(
                                                    tab.title,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(1.dp)
                                )

                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    POSTabContent(currentTab = currentTab, viewModel = viewModel)
                                }
                            }
                        } else {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets.safeDrawing,
                                bottomBar = {
                                    NavigationBar(
                                        modifier = Modifier.testTag("bottom_navigation"),
                                        tonalElevation = 4.dp
                                    ) {
                                        POSTab.entries.forEach { tab ->
                                            val isSelected = currentTab == tab
                                            NavigationBarItem(
                                                selected = isSelected,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.title
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        tab.title,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        overflow = TextOverflow.Ellipsis,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                                alwaysShowLabel = true
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .consumeWindowInsets(innerPadding)
                                ) {
                                    POSTabContent(currentTab = currentTab, viewModel = viewModel)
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
private fun POSTabContent(
    currentTab: POSTab,
    viewModel: POSViewModel
) {
    when (currentTab) {
        POSTab.REGISTER -> RegisterScreen(viewModel = viewModel)
        POSTab.INVENTORY -> InventoryScreen(viewModel = viewModel)
        POSTab.CUSTOMERS -> CustomerScreen(viewModel = viewModel)
        POSTab.SUPPLIER -> SupplierScreen(viewModel = viewModel)
        POSTab.ANALYTICS -> AnalyticsScreen(viewModel = viewModel)
    }
}
