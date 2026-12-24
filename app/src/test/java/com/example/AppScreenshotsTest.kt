package com.example

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.ui.POSViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AppScreenshotsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var repository: POSRepository
    private lateinit var viewModel: POSViewModel
    private lateinit var seededProducts: List<Product>
    private lateinit var seededCustomers: List<Customer>

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        database = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = POSRepository(database.posDao())

        runBlocking {
            val products = listOf(
                Product(name = "Organic Coffee", sku = "88011111", price = 4.50, cost = 2.00, stock = 50, lowStockThreshold = 10, category = "Beverages"),
                Product(name = "Whole Wheat Bread", sku = "88011112", price = 3.20, cost = 1.20, stock = 20, lowStockThreshold = 5, category = "Bakery"),
                Product(name = "Fresh Milk (1L)", sku = "88011113", price = 2.99, cost = 1.50, stock = 4, lowStockThreshold = 5, category = "Dairy"),
                Product(name = "Chocolate Bar", sku = "88011114", price = 1.80, cost = 0.80, stock = 100, lowStockThreshold = 15, category = "Confectionery"),
                Product(name = "Bottled Water (500ml)", sku = "88011115", price = 1.00, cost = 0.20, stock = 120, lowStockThreshold = 20, category = "Beverages"),
                Product(name = "Butter Croissant", sku = "88011116", price = 3.75, cost = 1.40, stock = 18, lowStockThreshold = 6, category = "Bakery")
            )
            products.forEach { database.posDao().insertProduct(it) }
            seededProducts = database.posDao().getAllProducts().first()

            val customers = listOf(
                Customer(name = "John Doe", phone = "+1-555-0199", debt = 15.50, loyaltyPoints = 120),
                Customer(name = "Jane Smith", phone = "+1-555-0142", debt = 0.00, loyaltyPoints = 45),
                Customer(name = "Alex Wong", phone = "+1-555-0311", debt = 48.00, loyaltyPoints = 250)
            )
            customers.forEach { database.posDao().insertCustomer(it) }
            seededCustomers = database.posDao().getAllCustomers().first()

            val now = 1766592000000L // Fixed timestamp for deterministic screenshots
            val coffee = seededProducts.first { it.sku == "88011111" }
            val bread = seededProducts.first { it.sku == "88011112" }
            val milk = seededProducts.first { it.sku == "88011113" }
            val choco = seededProducts.first { it.sku == "88011114" }
            val water = seededProducts.first { it.sku == "88011115" }
            val croissant = seededProducts.first { it.sku == "88011116" }

            val salesData = listOf(
                Triple(Sale(timestamp = now - 6 * 3600_000L, totalAmount = 14.30, tax = 1.30, paymentMethod = "CASH", employeeName = "Cashier Alice", locationName = "Main Store"), listOf(coffee to 2, bread to 1), 0),
                Triple(Sale(timestamp = now - 5 * 3600_000L, totalAmount = 22.88, tax = 2.08, paymentMethod = "CARD", employeeName = "Manager", locationName = "Main Store"), listOf(croissant to 4, coffee to 1, water to 1), 0),
                Triple(Sale(timestamp = now - 4 * 3600_000L, totalAmount = 18.15, tax = 1.65, paymentMethod = "WALLET", employeeName = "Cashier Bob", locationName = "Express Booth"), listOf(coffee to 3, water to 3), 0),
                Triple(Sale(timestamp = now - 3 * 3600_000L, totalAmount = 34.65, discount = 2.00, tax = 3.15, paymentMethod = "CARD", customerName = "Alex Wong", employeeName = "Manager", locationName = "Main Store"), listOf(bread to 4, milk to 3, choco to 5), 0),
                Triple(Sale(timestamp = now - 2 * 3600_000L, totalAmount = 27.50, tax = 2.50, paymentMethod = "CASH", employeeName = "Cashier Alice", locationName = "Warehouse"), listOf(coffee to 4, choco to 4), 0),
                Triple(Sale(timestamp = now - 1 * 3600_000L, totalAmount = 41.25, tax = 3.75, paymentMethod = "CARD", customerName = "John Doe", employeeName = "Manager", locationName = "Main Store"), listOf(coffee to 5, croissant to 4), 0)
            )
            salesData.forEach { (sale, items, _) ->
                val saleId = database.posDao().insertSale(sale).toInt()
                items.forEach { (prod, qty) ->
                    database.posDao().insertSaleItem(
                        SaleItem(saleId = saleId, productId = prod.id, productName = prod.name, price = prod.price, quantity = qty)
                    )
                }
            }

            val po1 = database.posDao().insertPurchaseOrder(
                PurchaseOrder(timestamp = now - 2 * 86400_000L, supplierName = "Fresh Roast Co.", status = "PENDING", totalCost = 140.00)
            ).toInt()
            database.posDao().insertPurchaseOrderItem(PurchaseOrderItem(purchaseOrderId = po1, productName = "Organic Coffee", quantity = 40, cost = 2.00))
            database.posDao().insertPurchaseOrderItem(PurchaseOrderItem(purchaseOrderId = po1, productName = "Fresh Milk (1L)", quantity = 40, cost = 1.50))

            val po2 = database.posDao().insertPurchaseOrder(
                PurchaseOrder(timestamp = now - 7 * 86400_000L, supplierName = "Valley Bakery Supply", status = "COMPLETED", totalCost = 78.00)
            ).toInt()
            database.posDao().insertPurchaseOrderItem(PurchaseOrderItem(purchaseOrderId = po2, productName = "Whole Wheat Bread", quantity = 30, cost = 1.20))
            database.posDao().insertPurchaseOrderItem(PurchaseOrderItem(purchaseOrderId = po2, productName = "Butter Croissant", quantity = 30, cost = 1.40))
        }

        viewModel = POSViewModel(app, repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun awaitData(check: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5000L
        while (!check() && System.currentTimeMillis() < deadline) {
            Thread.sleep(50)
            composeTestRule.waitForIdle()
        }
        Thread.sleep(150)
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun AppShell(selectedTab: POSTab, content: @Composable () -> Unit) {
        MyApplicationTheme {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    NavigationBar(tonalElevation = 4.dp) {
                        POSTab.entries.forEach { tab ->
                            val isSelected = tab == selectedTab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {},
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
                ) {
                    content()
                }
            }
        }
    }

    @Test
    fun capture_register_screen() {
        composeTestRule.setContent {
            AppShell(POSTab.REGISTER) { RegisterScreen(viewModel = viewModel) }
        }
        awaitData { viewModel.products.value.isNotEmpty() }
        val coffee = viewModel.products.value.first { it.sku == "88011111" }
        val croissant = viewModel.products.value.first { it.sku == "88011116" }
        viewModel.addToCart(coffee)
        viewModel.addToCart(coffee)
        viewModel.addToCart(croissant)
        awaitData { viewModel.cartTotal.value > 0.0 }
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/register.png")
    }

    @Test
    fun capture_cart_sheet() {
        val coffee = seededProducts.first { it.sku == "88011111" }
        val croissant = seededProducts.first { it.sku == "88011116" }
        val milk = seededProducts.first { it.sku == "88011113" }
        val cartMap = linkedMapOf(coffee to 2, croissant to 1, milk to 1)
        val subtotal = cartMap.entries.sumOf { it.key.price * it.value }
        val discount = 1.50
        val tax = (subtotal - discount) * 0.10
        val total = subtotal - discount + tax

        composeTestRule.setContent {
            MyApplicationTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 36.dp, height = 4.dp)
                                        .background(
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                            CartPanel(
                                cart = cartMap,
                                subtotal = subtotal,
                                tax = tax,
                                total = total,
                                discount = discount,
                                taxRate = 10.0,
                                customers = seededCustomers,
                                selectedCustomer = seededCustomers.first(),
                                paymentMethod = "CARD",
                                errorMessage = "",
                                onClearCart = {},
                                onQtyIncrease = {},
                                onQtyDecrease = {},
                                onRemoveItem = {},
                                onOpenDiscount = {},
                                onSelectCustomer = {},
                                onOpenAddCustomer = {},
                                onSelectPaymentMethod = {},
                                onCheckout = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/cart.png")
    }

    @Test
    fun capture_inventory_screen() {
        composeTestRule.setContent {
            AppShell(POSTab.INVENTORY) { InventoryScreen(viewModel = viewModel) }
        }
        awaitData { viewModel.products.value.isNotEmpty() }
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/inventory.png")
    }

    @Test
    fun capture_customers_screen() {
        composeTestRule.setContent {
            AppShell(POSTab.CUSTOMERS) { CustomerScreen(viewModel = viewModel) }
        }
        awaitData { viewModel.customers.value.isNotEmpty() }
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/customers.png")
    }

    @Test
    fun capture_suppliers_screen() {
        composeTestRule.setContent {
            AppShell(POSTab.SUPPLIER) { SupplierScreen(viewModel = viewModel) }
        }
        awaitData { viewModel.purchaseOrders.value.isNotEmpty() }
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/suppliers.png")
    }

    @Test
    fun capture_analytics_screen() {
        composeTestRule.setContent {
            AppShell(POSTab.ANALYTICS) { AnalyticsScreen(viewModel = viewModel) }
        }
        awaitData { viewModel.sales.value.isNotEmpty() && viewModel.saleItems.value.isNotEmpty() }
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/analytics.png")
    }

    @Test
    fun capture_receipt_preview() {
        val sampleSale = Sale(
            timestamp = 1766592000000L,
            totalAmount = 15.66,
            discount = 1.50,
            tax = 1.42,
            paymentMethod = "CARD",
            customerName = "John Doe",
            employeeName = "Manager",
            locationName = "Main Store"
        )
        val sampleItems = listOf(
            SaleItem(saleId = 1, productId = 1, productName = "Organic Coffee", price = 4.50, quantity = 2),
            SaleItem(saleId = 1, productId = 6, productName = "Butter Croissant", price = 3.75, quantity = 1),
            SaleItem(saleId = 1, productId = 3, productName = "Fresh Milk (1L)", price = 2.99, quantity = 1)
        )
        composeTestRule.setContent {
            MyApplicationTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    ReceiptDialog(
                        sale = sampleSale,
                        saleItemsList = sampleItems,
                        onDismiss = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(androidx.compose.ui.test.isDialog()).captureRoboImage(filePath = "../docs/screenshots/receipt.png")
    }
}
