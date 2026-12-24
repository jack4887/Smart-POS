package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface CheckoutState {
    object Idle : CheckoutState
    data class Success(val sale: Sale, val items: List<SaleItem>) : CheckoutState
    data class Error(val message: String) : CheckoutState
}

class POSViewModel(
    application: Application,
    private val repository: POSRepository
) : AndroidViewModel(application) {

    init {
        // Seed database with mock products/customers on first start
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // --- REPOSITORY DRIVEN STATES ---
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val saleItems: StateFlow<List<SaleItem>> = repository.allSaleItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseOrders: StateFlow<List<PurchaseOrder>> = repository.allPurchaseOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- ACTIVE USER/SESSION STATES ---
    private val _currentLocation = MutableStateFlow("Main Store")
    val currentLocation: StateFlow<String> = _currentLocation.asStateFlow()

    private val _currentEmployee = MutableStateFlow("Manager")
    val currentEmployee: StateFlow<String> = _currentEmployee.asStateFlow()

    // --- ACTIVE SHOPPING CART STATES ---
    private val _cart = MutableStateFlow<Map<Product, Int>>(emptyMap())
    val cart: StateFlow<Map<Product, Int>> = _cart.asStateFlow()

    private val _discount = MutableStateFlow(0.0) // Flat dollar discount
    val discount: StateFlow<Double> = _discount.asStateFlow()

    private val _taxRate = MutableStateFlow(10.0) // Tax percentage (default 10%)
    val taxRate: StateFlow<Double> = _taxRate.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _paymentMethod = MutableStateFlow("CASH") // CASH, CARD, WALLET, DEBT
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()


    // --- DERIVED CART CALCULATIONS ---
    val cartSubtotal: StateFlow<Double> = _cart.map { cartMap ->
        cartMap.entries.sumOf { it.key.price * it.value }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTax: StateFlow<Double> = combine(cartSubtotal, _discount, _taxRate) { subtotal, discount, taxRate ->
        val taxableAmount = (subtotal - discount).coerceAtLeast(0.0)
        taxableAmount * (taxRate / 100.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, _discount, cartTax) { subtotal, discount, tax ->
        (subtotal - discount + tax).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)


    // --- CART OPERATIONS ---
    fun addToCart(product: Product) {
        val currentMap = _cart.value.toMutableMap()
        val currentQty = currentMap[product] ?: 0
        currentMap[product] = currentQty + 1
        _cart.value = currentMap
    }

    fun removeFromCart(product: Product) {
        val currentMap = _cart.value.toMutableMap()
        if (currentMap.containsKey(product)) {
            val currentQty = currentMap[product] ?: 0
            if (currentQty <= 1) {
                currentMap.remove(product)
            } else {
                currentMap[product] = currentQty - 1
            }
        }
        _cart.value = currentMap
    }

    fun updateCartQuantity(product: Product, quantity: Int) {
        val currentMap = _cart.value.toMutableMap()
        if (quantity <= 0) {
            currentMap.remove(product)
        } else {
            currentMap[product] = quantity
        }
        _cart.value = currentMap
    }

    fun removeProductFromCartCompletely(product: Product) {
        val currentMap = _cart.value.toMutableMap()
        currentMap.remove(product)
        _cart.value = currentMap
    }

    fun clearCart() {
        _cart.value = emptyMap()
        _discount.value = 0.0
        _selectedCustomer.value = null
        _paymentMethod.value = "CASH"
        _checkoutState.value = CheckoutState.Idle
    }

    fun setDiscount(amount: Double) {
        _discount.value = amount.coerceAtLeast(0.0)
    }

    fun setTaxRate(percentage: Double) {
        _taxRate.value = percentage.coerceAtLeast(0.0)
    }

    fun selectCustomer(customer: Customer?) {
        _selectedCustomer.value = customer
        if (customer != null && _paymentMethod.value == "DEBT") {
            // Keep debt
        } else if (customer == null && _paymentMethod.value == "DEBT") {
            _paymentMethod.value = "CASH"
        }
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun setLocation(location: String) {
        _currentLocation.value = location
    }

    fun setEmployee(employee: String) {
        _currentEmployee.value = employee
    }


    // --- TRANSACTION CHECKOUT ---
    fun completeCheckout() {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) {
            _checkoutState.value = CheckoutState.Error("Cart is empty")
            return
        }

        viewModelScope.launch {
            try {
                val subtotal = cartSubtotal.value
                val disc = _discount.value
                val tx = cartTax.value
                val total = cartTotal.value
                val payMethod = _paymentMethod.value
                val customer = _selectedCustomer.value

                // If paying with DEBT, the user must select a customer
                if (payMethod == "DEBT" && customer == null) {
                    _checkoutState.value = CheckoutState.Error("A customer must be selected for debt/credit transactions")
                    return@launch
                }

                // Prepare Sale Entity
                val sale = Sale(
                    totalAmount = total,
                    discount = disc,
                    tax = tx,
                    paymentMethod = payMethod,
                    customerName = customer?.name,
                    employeeName = _currentEmployee.value,
                    locationName = _currentLocation.value
                )

                // Prepare Sale Items List
                val saleItemsList = currentCart.map { (product, qty) ->
                    SaleItem(
                        saleId = 0, // Assigned by Room Transaction
                        productId = product.id,
                        productName = product.name,
                        price = product.price,
                        quantity = qty
                    )
                }

                // Determine Loyalty Points (e.g. 1 point per $10 spent)
                val pointsToAdd = (total / 10.0).toInt()

                // Execute Room Transaction
                repository.completeSale(
                    sale = sale,
                    items = saleItemsList,
                    updateStock = true, // Updates stock in real-time
                    customerIdToUpdate = customer?.id,
                    debtToAdd = if (payMethod == "DEBT") total else 0.0,
                    pointsToAdd = pointsToAdd
                )

                _checkoutState.value = CheckoutState.Success(sale, saleItemsList)
                // Clear cart on success
                _cart.value = emptyMap()
                _discount.value = 0.0
                _selectedCustomer.value = null
                _paymentMethod.value = "CASH"

            } catch (e: Exception) {
                _checkoutState.value = CheckoutState.Error(e.localizedMessage ?: "Failed to complete purchase")
            }
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = CheckoutState.Idle
    }


    // --- PRODUCT MANAGEMENT ---
    fun saveProduct(
        id: Int = 0,
        name: String,
        sku: String,
        price: Double,
        cost: Double,
        stock: Int,
        threshold: Int,
        category: String
    ) {
        viewModelScope.launch {
            val product = Product(
                id = id,
                name = name,
                sku = sku,
                price = price,
                cost = cost,
                stock = stock,
                lowStockThreshold = threshold,
                category = category
            )
            if (id == 0) {
                repository.insertProduct(product)
            } else {
                repository.updateProduct(product)
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    // Physical inventory reconcilation
    fun conductPhysicalInventory(product: Product, newStock: Int) {
        viewModelScope.launch {
            val updated = product.copy(stock = newStock)
            repository.updateProduct(updated)
        }
    }


    // --- CUSTOMER MANAGEMENT ---
    fun saveCustomer(
        id: Int = 0,
        name: String,
        phone: String,
        initialDebt: Double = 0.0
    ) {
        viewModelScope.launch {
            val customer = Customer(
                id = id,
                name = name,
                phone = phone,
                debt = initialDebt
            )
            if (id == 0) {
                repository.insertCustomer(customer)
            } else {
                repository.updateCustomer(customer)
            }
        }
    }

    fun payCustomerDebt(customer: Customer, paymentAmount: Double) {
        viewModelScope.launch {
            val updatedDebt = (customer.debt - paymentAmount).coerceAtLeast(0.0)
            val updated = customer.copy(debt = updatedDebt)
            repository.updateCustomer(updated)
        }
    }


    // --- BARCODE LOOKUP ---
    suspend fun lookupProductBySku(sku: String): Product? {
        return repository.getProductBySku(sku)
    }


    // --- SUPPLIER / PURCHASE ORDER CREATION ---
    fun createSupplierPurchaseOrder(
        supplierName: String,
        items: List<Pair<Product, Int>>
    ) {
        viewModelScope.launch {
            var totalCost = 0.0
            for (item in items) {
                totalCost += item.first.cost * item.second
            }

            val orderId = repository.insertPurchaseOrder(
                PurchaseOrder(
                    supplierName = supplierName,
                    totalCost = totalCost,
                    status = "PENDING"
                )
            ).toInt()

            for (item in items) {
                repository.insertPurchaseOrderItem(
                    PurchaseOrderItem(
                        purchaseOrderId = orderId,
                        productName = item.first.name,
                        quantity = item.second,
                        cost = item.first.cost
                    )
                )
            }
        }
    }

    fun receivePurchaseOrder(order: PurchaseOrder, items: List<PurchaseOrderItem>) {
        viewModelScope.launch {
            // Update purchase order status
            repository.updatePurchaseOrder(order.copy(status = "COMPLETED"))

            // Automatically restock product quantities in inventory
            val productList = repository.allProducts.first()
            for (item in items) {
                val matchingProduct = productList.find { it.name.lowercase() == item.productName.lowercase() }
                if (matchingProduct != null) {
                    repository.adjustStock(matchingProduct.id, item.quantity)
                }
            }
        }
    }

    fun getPurchaseOrderItems(orderId: Int): Flow<List<PurchaseOrderItem>> {
        return repository.getPurchaseOrderItems(orderId)
    }
}

// Factory to create ViewModel with Application and Repository
class POSViewModelFactory(
    private val application: Application,
    private val repository: POSRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(POSViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return POSViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
