package com.posapp

import android.app.Application
import com.posapp.data.AppDatabase
import com.posapp.repository.*

/** Simple manual DI container — no Hilt/Dagger to keep the project easy to read and modify. */
class POSApplication : Application() {

    lateinit var db: AppDatabase
        private set

    lateinit var categoryRepository: CategoryRepository
    lateinit var productRepository: ProductRepository
    lateinit var inventoryRepository: InventoryRepository
    lateinit var customerRepository: CustomerRepository
    lateinit var supplierRepository: SupplierRepository
    lateinit var salesRepository: SalesRepository
    lateinit var purchaseRepository: PurchaseRepository
    lateinit var expenseRepository: ExpenseRepository
    lateinit var reportRepository: ReportRepository

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.getInstance(this)

        categoryRepository = CategoryRepository(db.categoryDao())
        productRepository = ProductRepository(db.productDao(), db.inventoryDao())
        inventoryRepository = InventoryRepository(db.inventoryDao())
        customerRepository = CustomerRepository(db.customerDao())
        supplierRepository = SupplierRepository(db.supplierDao())
        salesRepository = SalesRepository(db.saleDao(), inventoryRepository, customerRepository)
        purchaseRepository = PurchaseRepository(db.purchaseDao(), inventoryRepository, supplierRepository)
        expenseRepository = ExpenseRepository(db.expenseDao())
        reportRepository = ReportRepository(db.saleDao(), db.purchaseDao(), db.expenseDao(), db.productDao())
    }
}
