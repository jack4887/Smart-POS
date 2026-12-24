package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class POSRepository(private val posDao: POSDao) {

    // Products
    val allProducts: Flow<List<Product>> = posDao.getAllProducts()

    suspend fun getProductById(id: Int): Product? = posDao.getProductById(id)
    suspend fun getProductBySku(sku: String): Product? = posDao.getProductBySku(sku)
    suspend fun insertProduct(product: Product): Long = posDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = posDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = posDao.deleteProduct(product)
    suspend fun adjustStock(productId: Int, quantity: Int) = posDao.adjustStock(productId, quantity)

    // Sales
    val allSales: Flow<List<Sale>> = posDao.getAllSales()
    fun getSalesByDateRange(start: Long, end: Long): Flow<List<Sale>> = posDao.getSalesByDateRange(start, end)
    
    // Sale Items
    fun getSaleItemsForSale(saleId: Int): Flow<List<SaleItem>> = posDao.getSaleItemsForSale(saleId)
    val allSaleItems: Flow<List<SaleItem>> = posDao.getAllSaleItems()

    // Customers
    val allCustomers: Flow<List<Customer>> = posDao.getAllCustomers()
    suspend fun getCustomerById(id: Int): Customer? = posDao.getCustomerById(id)
    suspend fun insertCustomer(customer: Customer): Long = posDao.insertCustomer(customer)
    suspend fun updateCustomer(customer: Customer) = posDao.updateCustomer(customer)
    suspend fun adjustCustomerDebt(customerId: Int, amount: Double) = posDao.adjustCustomerDebt(customerId, amount)

    // Purchase Orders
    val allPurchaseOrders: Flow<List<PurchaseOrder>> = posDao.getAllPurchaseOrders()
    suspend fun insertPurchaseOrder(order: PurchaseOrder): Long = posDao.insertPurchaseOrder(order)
    suspend fun updatePurchaseOrder(order: PurchaseOrder) = posDao.updatePurchaseOrder(order)
    fun getPurchaseOrderItems(orderId: Int): Flow<List<PurchaseOrderItem>> = posDao.getPurchaseOrderItems(orderId)
    suspend fun insertPurchaseOrderItem(item: PurchaseOrderItem) = posDao.insertPurchaseOrderItem(item)

    // Complete Sale Transaction
    suspend fun completeSale(
        sale: Sale,
        items: List<SaleItem>,
        updateStock: Boolean = true,
        customerIdToUpdate: Int? = null,
        debtToAdd: Double = 0.0,
        pointsToAdd: Int = 0
    ) {
        posDao.completeSaleTransaction(sale, items, updateStock, customerIdToUpdate, debtToAdd, pointsToAdd)
    }

    // Seed initial data if database is empty
    suspend fun seedDatabaseIfEmpty() {
        val currentProducts = allProducts.first()
        if (currentProducts.isEmpty()) {
            // Seed products
            val initialProducts = listOf(
                Product(name = "Organic Coffee", sku = "88011111", price = 4.50, cost = 2.00, stock = 50, lowStockThreshold = 10, category = "Beverages"),
                Product(name = "Whole Wheat Bread", sku = "88011112", price = 3.20, cost = 1.20, stock = 20, lowStockThreshold = 5, category = "Bakery"),
                Product(name = "Fresh Milk (1L)", sku = "88011113", price = 2.99, cost = 1.50, stock = 4, lowStockThreshold = 5, category = "Dairy"), // triggers low stock immediately
                Product(name = "Chocolate Bar", sku = "88011114", price = 1.80, cost = 0.80, stock = 100, lowStockThreshold = 15, category = "Confectionery"),
                Product(name = "Bottled Water (500ml)", sku = "88011115", price = 1.00, cost = 0.20, stock = 120, lowStockThreshold = 20, category = "Beverages")
            )
            for (p in initialProducts) {
                posDao.insertProduct(p)
            }

            // Seed customers
            val initialCustomers = listOf(
                Customer(name = "John Doe", phone = "+1-555-0199", debt = 15.50, loyaltyPoints = 120),
                Customer(name = "Jane Smith", phone = "+1-555-0142", debt = 0.00, loyaltyPoints = 45),
                Customer(name = "Alex Wong", phone = "+1-555-0311", debt = 48.00, loyaltyPoints = 250)
            )
            for (c in initialCustomers) {
                posDao.insertCustomer(c)
            }
        }
    }
}
