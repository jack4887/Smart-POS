# Smart POS

Smart POS is an offline-first Android point of sale app built with Kotlin, Jetpack Compose, and Room. It covers day-to-day shop tasks like ringing up orders, tracking stock, managing customer credit and loyalty points, handling supplier restock orders, and checking sales reports. Everything runs locally on the device using SQLite through Room, with starter products and customers seeded automatically on first launch.

The interface adapts to screen size: phones get a bottom navigation bar with a sticky cart bar and slide-up checkout sheet, while wider tablets switch to a side navigation rail and a split register layout.

## Screenshots

| Register | Checkout Cart | Receipt | Inventory |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/register.png" width="210" alt="Register screen" /> | <img src="docs/screenshots/cart.png" width="210" alt="Checkout cart sheet" /> | <img src="docs/screenshots/receipt.png" width="210" alt="Thermal receipt preview" /> | <img src="docs/screenshots/inventory.png" width="210" alt="Inventory screen" /> |

| Customers | Suppliers | Analytics |
| :---: | :---: | :---: |
| <img src="docs/screenshots/customers.png" width="210" alt="Customers screen" /> | <img src="docs/screenshots/suppliers.png" width="210" alt="Suppliers screen" /> | <img src="docs/screenshots/analytics.png" width="210" alt="Analytics screen" /> |

## Features

### Register and Checkout
* Browse the product catalog in a responsive grid with live cart count badges on items already added.
* Search products by name or SKU, and filter by category chips.
* Enter a barcode or SKU directly to add an item, or tap **Scan** to test the flow with a random product from the catalog.
* Open the cart sheet on phones (or use the side cart panel on tablets) to adjust quantities, remove items, or clear the cart.
* Apply flat dollar discounts and attach a customer profile to a sale.
* Accept **Cash**, **Card**, **Wallet**, or **Debt** payments (debt requires selecting a customer).
* Automatic subtotal, discount, 10% tax, and total calculation.
* Completing a sale runs inside a single Room transaction that records the sale, saves line items, deducts stock, adds loyalty points (1 point per $10 spent), and updates customer debt when paying on credit.
* Shows a thermal-style receipt dialog after checkout with options to simulate Bluetooth printing or email sending.

### Inventory
* Add, edit, and delete products with name, SKU/barcode, category, selling price, cost price, current stock, and low stock threshold.
* Displays markup percentage calculated from cost and selling price.
* Filter by category, search by name or SKU, or toggle low stock items only.
* Low stock warning banner and highlighted rows when stock drops at or below the threshold.
* Physical stocktake dialog that compares system stock against the counted amount and updates stock with the variance shown before saving.

### Customers
* Create and edit customer profiles with name, phone number, and outstanding balance.
* Track loyalty points earned automatically from purchases.
* Search by name or phone, or filter to show only customers with unpaid balances.
* Record full or partial debt payments with live remaining balance preview.

### Suppliers and Purchase Orders
* Draft purchase orders by picking products and restock quantities in steps of 10.
* View pending and completed purchase orders with supplier name, timestamp, and total cost.
* Open an order to review line items and tap **Receive** to mark it completed and add the ordered quantities straight into inventory.

### Analytics and Reports
* Switch the active store location (`Main Store`, `Warehouse`, `Express Booth`) and staff member (`Manager`, `Cashier Alice`, `Cashier Bob`).
* Filter reports by location and cashier.
* KPI cards for gross revenue, gross profit with margin percentage, total transactions, and average basket size.
* Custom Canvas line chart tracking sales amounts over time.
* Top selling products list ranked by units sold with relative progress bars.

### Responsive Layout
* Bottom `NavigationBar` on phones and compact windows; `NavigationRail` on expanded screens (`840dp` and wider).
* Full-width catalog and `ModalBottomSheet` cart on mobile; side-by-side catalog and cart on tablets (`720dp` and wider).
* Edge-to-edge display handling with safe window insets and 48dp minimum touch targets on interactive controls.
* Supports light and dark themes using Material 3.

## Requirements

* Android Studio (Meerkat or newer recommended)
* JDK 11 or newer
* Android SDK 36 (configured in `compileSdk` / `targetSdk`)
* Android device or emulator running Android 7.0 (API 24) or higher

## Installation

### Using Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/smart-pos.git
   cd smart-pos
   ```
2. Open the project folder in Android Studio.
3. Let Gradle finish syncing dependencies.
4. Select a connected Android device or emulator (API 24+).
5. Click **Run** (Shift + F10) to build and launch the app.

### Using the Command Line

Build the debug APK:
```bash
./gradlew assembleDebug
```

Install it directly on a connected device or emulator:
```bash
./gradlew installDebug
```

The compiled APK is saved to `app/build/outputs/apk/debug/app-debug.apk`.

## Running Tests and Screenshots

Run local unit and Robolectric tests:
```bash
./gradlew :app:testDebugUnitTest
```

Regenerate the app screenshots stored in `docs/screenshots/`:
```bash
./gradlew :app:recordRoborazziDebug --tests com.example.AppScreenshotsTest
```

## Tech Stack

| Layer | Library / Tool |
| :--- | :--- |
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose (BOM 2024.09.00) & Material 3 |
| Icons | Material Icons Extended |
| Local Database | Room 2.7.0 with KSP |
| State & Concurrency | ViewModel, StateFlow, Kotlin Coroutines 1.10.2 |
| Build | Gradle Kotlin DSL, AGP 9.1.1 |
| Testing & Screenshots | JUnit 4, Robolectric 4.16.1, Roborazzi 1.59.0 |

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Entry point, edge-to-edge setup, adaptive navigation
├── data/
│   ├── AppDatabase.kt            # Room database instance
│   ├── Models.kt                 # Entities: Product, Sale, SaleItem, Customer, PurchaseOrder
│   ├── POSDao.kt                 # Queries and atomic checkout transaction
│   └── POSRepository.kt          # Data layer and first-launch sample seeding
└── ui/
    ├── POSViewModel.kt           # App state, cart math, checkout, CRUD operations
    ├── screens/
    │   ├── RegisterScreen.kt     # Product catalog, barcode lookup, adaptive register host
    │   ├── RegisterCartComponents.kt # Cart panel, cart item row, receipt dialog
    │   ├── InventoryScreen.kt    # Product management and physical stocktake audit
    │   ├── CustomerScreen.kt     # Customer directory and debt collection
    │   ├── SupplierScreen.kt     # Purchase orders and stock receiving
    │   └── AnalyticsScreen.kt    # KPIs, sales line chart, top sellers
    └── theme/
        ├── Color.kt              # Slate and teal palette
        ├── Theme.kt              # Light and dark Material 3 color schemes
        └── Type.kt               # Typography scale
```

## Notes

* On first launch, the database is seeded with sample products and customers so you can test the checkout flow right away.
* The barcode **Scan** button, Bluetooth thermal printing, and email receipt sending are currently simulated in the UI. You can swap those actions for CameraX/ML Kit scanning, ESC/POS Bluetooth sockets, or an email intent/API as needed.
* If your build complains about a missing `google-services.json`, the project already configures `MissingGoogleServicesStrategy.WARN` so local builds run fine without Firebase setup.

## License

This project is open source. Feel free to fork it, adapt it for your shop, or add a license file of your choice.

## Support

If Smart POS saved you some time or helped with your shop, feel free to buy me a coffee. Every little bit helps keep the project going.

<a href="https://paypal.me/mayodxv">
  <img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-PayPal-0070BA?style=for-the-badge&logo=paypal&logoColor=white" alt="Buy Me a Coffee via PayPal" />
</a>

