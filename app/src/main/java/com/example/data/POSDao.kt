package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface POSDao {

    // --- PRODUCTS ---
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): Product?

    @Query("SELECT * FROM products WHERE sku = :sku LIMIT 1")
    suspend fun getProductBySku(sku: String): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("UPDATE products SET stock = stock + :quantity WHERE id = :productId")
    suspend fun adjustStock(productId: Int, quantity: Int)

    // --- SALES ---
    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<Sale>>

    @Query("SELECT * FROM sales WHERE timestamp >= :start AND timestamp <= :end ORDER BY timestamp DESC")
    fun getSalesByDateRange(start: Long, end: Long): Flow<List<Sale>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    // --- SALE ITEMS ---
    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    fun getSaleItemsForSale(saleId: Int): Flow<List<SaleItem>>

    @Query("SELECT * FROM sale_items")
    fun getAllSaleItems(): Flow<List<SaleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItem(saleItem: SaleItem)

    // --- CUSTOMERS ---
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Int): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Query("UPDATE customers SET debt = debt + :amount WHERE id = :customerId")
    suspend fun adjustCustomerDebt(customerId: Int, amount: Double)

    @Query("UPDATE customers SET loyaltyPoints = loyaltyPoints + :points WHERE id = :customerId")
    suspend fun adjustCustomerPoints(customerId: Int, points: Int)

    // --- PURCHASE ORDERS ---
    @Query("SELECT * FROM purchase_orders ORDER BY timestamp DESC")
    fun getAllPurchaseOrders(): Flow<List<PurchaseOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrder(order: PurchaseOrder): Long

    @Update
    suspend fun updatePurchaseOrder(order: PurchaseOrder)

    @Query("SELECT * FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    fun getPurchaseOrderItems(orderId: Int): Flow<List<PurchaseOrderItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrderItem(item: PurchaseOrderItem)

    // --- TRANSACTION METHODS ---
    @Transaction
    suspend fun completeSaleTransaction(
        sale: Sale,
        items: List<SaleItem>,
        updateStock: Boolean = true,
        customerIdToUpdate: Int? = null,
        debtToAdd: Double = 0.0,
        pointsToAdd: Int = 0
    ) {
        val saleId = insertSale(sale).toInt()
        for (item in items) {
            val itemWithId = item.copy(saleId = saleId)
            insertSaleItem(itemWithId)
            if (updateStock) {
                adjustStock(item.productId, -item.quantity)
            }
        }
        if (customerIdToUpdate != null) {
            if (debtToAdd != 0.0) {
                adjustCustomerDebt(customerIdToUpdate, debtToAdd)
            }
            if (pointsToAdd > 0) {
                adjustCustomerPoints(customerIdToUpdate, pointsToAdd)
            }
        }
    }
}
