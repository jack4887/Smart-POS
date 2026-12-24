package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sku: String, // Barcode / SKU
    val price: Double,
    val cost: Double,
    val stock: Int,
    val lowStockThreshold: Int = 5,
    val category: String = "General"
) : Serializable

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val paymentMethod: String, // CASH, CARD, WALLET
    val customerName: String? = null,
    val employeeName: String = "Manager",
    val locationName: String = "Main Store"
) : Serializable

@Entity(tableName = "sale_items")
data class SaleItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val saleId: Int,
    val productId: Int,
    val productName: String,
    val price: Double,
    val quantity: Int
) : Serializable

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String = "",
    val debt: Double = 0.0,
    val loyaltyPoints: Int = 0
) : Serializable

@Entity(tableName = "purchase_orders")
data class PurchaseOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val supplierName: String,
    val status: String = "PENDING", // PENDING, COMPLETED
    val totalCost: Double = 0.0
) : Serializable

@Entity(tableName = "purchase_order_items")
data class PurchaseOrderItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val purchaseOrderId: Int,
    val productName: String,
    val quantity: Int,
    val cost: Double
) : Serializable
