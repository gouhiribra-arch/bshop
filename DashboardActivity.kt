package com.posapp.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.posapp.databinding.ActivityDashboardBinding
import com.posapp.ui.products.ProductListActivity
import com.posapp.ui.categories.CategoryListActivity
import com.posapp.ui.sales.SalesActivity
import com.posapp.ui.purchases.PurchaseActivity
import com.posapp.ui.customers.CustomerListActivity
import com.posapp.ui.suppliers.SupplierListActivity
import com.posapp.ui.expenses.ExpenseListActivity
import com.posapp.ui.reports.ReportActivity
import com.posapp.ui.settings.SettingsActivity
import com.posapp.ui.search.GlobalSearchActivity

/** Main dashboard — the hub linking to every module in the app. */
class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "الرئيسية"

        binding.btnSales.setOnClickListener { startActivity(Intent(this, SalesActivity::class.java)) }
        binding.btnProducts.setOnClickListener { startActivity(Intent(this, ProductListActivity::class.java)) }
        binding.btnCategories.setOnClickListener { startActivity(Intent(this, CategoryListActivity::class.java)) }
        binding.btnPurchases.setOnClickListener { startActivity(Intent(this, PurchaseActivity::class.java)) }
        binding.btnCustomers.setOnClickListener { startActivity(Intent(this, CustomerListActivity::class.java)) }
        binding.btnSuppliers.setOnClickListener { startActivity(Intent(this, SupplierListActivity::class.java)) }
        binding.btnExpenses.setOnClickListener { startActivity(Intent(this, ExpenseListActivity::class.java)) }
        binding.btnReports.setOnClickListener { startActivity(Intent(this, ReportActivity::class.java)) }
        binding.btnSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.btnSearch.setOnClickListener { startActivity(Intent(this, GlobalSearchActivity::class.java)) }
    }
}
