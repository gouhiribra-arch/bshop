package com.posapp.ui.products

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.posapp.POSApplication
import com.posapp.data.entity.Product
import com.posapp.databinding.ActivityProductEditBinding
import com.posapp.ui.sales.BarcodeScanActivity
import kotlinx.coroutines.launch

/** Handles both create and edit — if productId extra is present, loads and updates that product. */
class ProductEditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductEditBinding
    private val app get() = application as POSApplication
    private var editingProduct: Product? = null

    private val scanLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val barcode = result.data?.getStringExtra("barcode")
            if (!barcode.isNullOrBlank()) binding.etBarcode.setText(barcode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "منتج"

        val productId = intent.getLongExtra("productId", -1L)
        if (productId != -1L) {
            lifecycleScope.launch {
                editingProduct = app.db.productDao().getById(productId)
                editingProduct?.let { p ->
                    binding.etName.setText(p.name)
                    binding.etBarcode.setText(p.barcode)
                    binding.etCostPrice.setText(p.costPrice.toString())
                    binding.etSellingPrice.setText(p.sellingPrice.toString())
                    binding.etLowStockThreshold.setText(p.lowStockThreshold.toString())
                }
            }
        }

        binding.btnScanBarcode.setOnClickListener {
            scanLauncher.launch(Intent(this, BarcodeScanActivity::class.java))
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        val name = binding.etName.text.toString().trim()
        val barcode = binding.etBarcode.text.toString().trim()
        val cost = binding.etCostPrice.text.toString().toDoubleOrNull() ?: 0.0
        val price = binding.etSellingPrice.text.toString().toDoubleOrNull() ?: 0.0
        val threshold = binding.etLowStockThreshold.text.toString().toIntOrNull() ?: 5

        lifecycleScope.launch {
            val result = if (editingProduct != null) {
                app.productRepository.updateProduct(
                    editingProduct!!.copy(name = name, barcode = barcode, costPrice = cost, sellingPrice = price, lowStockThreshold = threshold)
                )
            } else {
                app.productRepository.addProduct(
                    Product(name = name, barcode = barcode, costPrice = cost, sellingPrice = price, lowStockThreshold = threshold)
                )
            }
            result.onSuccess { finish() }
                .onFailure { e ->
                    binding.tvError.text = e.message
                    binding.tvError.visibility = android.view.View.VISIBLE
                }
        }
    }
}
