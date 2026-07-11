package com.posapp.ui.sales

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.data.entity.Product
import com.posapp.databinding.ActivitySalesBinding
import com.posapp.repository.CartLine
import com.posapp.ui.receipt.ReceiptGenerator
import kotlinx.coroutines.launch

/** Core POS screen: scan/lookup a product by barcode, build a cart, apply a discount,
 *  and complete the sale — which deducts inventory and generates an invoice via SalesRepository. */
class SalesActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySalesBinding
    private val app get() = application as POSApplication

    private val cart = mutableListOf<CartLine>()
    private val productCache = mutableMapOf<Long, Product>()
    private lateinit var adapter: CartAdapter

    private val scanLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val barcode = result.data?.getStringExtra("barcode")
            if (!barcode.isNullOrBlank()) addByBarcode(barcode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "بيع جديد"

        adapter = CartAdapter { id -> productCache[id]?.name ?: "منتج #$id" }
        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = adapter

        binding.etBarcodeInput.setOnEditorActionListener { _, _, _ ->
            addByBarcode(binding.etBarcodeInput.text.toString().trim())
            binding.etBarcodeInput.text.clear()
            true
        }

        binding.btnScan.setOnClickListener {
            scanLauncher.launch(Intent(this, BarcodeScanActivity::class.java))
        }

        binding.etDiscount.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) recalcTotals() }

        binding.btnCheckout.setOnClickListener { checkout() }
    }

    private fun addByBarcode(barcode: String) {
        if (barcode.isBlank()) return
        lifecycleScope.launch {
            val product = app.db.productDao().getByBarcode(barcode)
            if (product == null) {
                AlertDialog.Builder(this@SalesActivity).setMessage("لم يتم العثور على منتج بهذا الباركود").setPositiveButton("حسنًا", null).show()
                return@launch
            }
            productCache[product.id] = product
            val existingIndex = cart.indexOfFirst { it.productId == product.id }
            if (existingIndex >= 0) {
                val existing = cart[existingIndex]
                cart[existingIndex] = existing.copy(quantity = existing.quantity + 1)
            } else {
                cart.add(CartLine(productId = product.id, quantity = 1, unitPrice = product.sellingPrice))
            }
            adapter.setLines(cart)
            recalcTotals()
        }
    }

    private fun recalcTotals() {
        val subtotal = cart.sumOf { it.lineTotal }
        val discount = binding.etDiscount.text.toString().toDoubleOrNull() ?: 0.0
        val total = (subtotal - discount).coerceAtLeast(0.0)
        binding.tvSubtotal.text = "الإجمالي الفرعي: %.2f".format(subtotal)
        binding.tvTotal.text = "الإجمالي: %.2f".format(total)
    }

    private fun shareReceipt(saleId: Long) {
        lifecycleScope.launch {
            val sale = app.db.saleDao().getById(saleId) ?: return@launch
            val items = app.db.saleDao().getItemsForSale(saleId)
            val settings = app.db.settingsDao().getOnce() ?: com.posapp.data.entity.AppSettings()
            val productLookup = productCache.toMap()

            val file = ReceiptGenerator.generate(this@SalesActivity, sale, items, productLookup, settings)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this@SalesActivity, "${packageName}.fileprovider", file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "مشاركة/طباعة الفاتورة"))
            finish()
        }
    }

    private fun checkout() {
        if (cart.isEmpty()) {
            AlertDialog.Builder(this).setMessage("السلة فارغة").setPositiveButton("حسنًا", null).show()
            return
        }
        val discount = binding.etDiscount.text.toString().toDoubleOrNull() ?: 0.0
        val amountPaid = binding.etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0

        lifecycleScope.launch {
            val result = app.salesRepository.completeSale(
                lines = cart,
                customerId = null,
                discount = discount,
                amountPaid = amountPaid,
                availableStock = { productId -> app.inventoryRepository.getQuantity(productId) }
            )
            result.onSuccess { saleId ->
                AlertDialog.Builder(this@SalesActivity)
                    .setMessage("تم إتمام عملية البيع بنجاح")
                    .setPositiveButton("طباعة الفاتورة") { _, _ -> shareReceipt(saleId) }
                    .setNegativeButton("إغلاق") { _, _ -> finish() }
                    .show()
            }.onFailure { e ->
                AlertDialog.Builder(this@SalesActivity).setMessage(e.message).setPositiveButton("حسنًا", null).show()
            }
        }
    }
}
