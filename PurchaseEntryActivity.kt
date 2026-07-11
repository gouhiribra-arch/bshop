package com.posapp.ui.purchases

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.data.entity.Product
import com.posapp.databinding.ActivityPurchaseEntryBinding
import com.posapp.repository.PurchaseLine
import com.posapp.ui.sales.BarcodeScanActivity
import kotlinx.coroutines.launch

/** Mirrors SalesActivity's cart workflow, but for purchases: scan/lookup a product,
 *  enter quantity received and cost price, then save — which increases inventory via
 *  PurchaseRepository.recordPurchase() instead of deducting it. */
class PurchaseEntryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPurchaseEntryBinding
    private val app get() = application as POSApplication

    private val cart = mutableListOf<PurchaseLine>()
    private val productCache = mutableMapOf<Long, Product>()
    private lateinit var adapter: PurchaseCartAdapter
    private var supplierId: Long? = null

    private val scanLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val barcode = result.data?.getStringExtra("barcode")
            if (!barcode.isNullOrBlank()) addByBarcode(barcode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "فاتورة شراء جديدة"

        supplierId = intent.getLongExtra("supplierId", -1L).takeIf { it != -1L }

        adapter = PurchaseCartAdapter { id -> productCache[id]?.name ?: "منتج #$id" }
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

        binding.btnSavePurchase.setOnClickListener { save() }
    }

    private fun addByBarcode(barcode: String) {
        if (barcode.isBlank()) return
        lifecycleScope.launch {
            val product = app.db.productDao().getByBarcode(barcode)
            if (product == null) {
                AlertDialog.Builder(this@PurchaseEntryActivity).setMessage("لم يتم العثور على منتج بهذا الباركود").setPositiveButton("حسنًا", null).show()
                return@launch
            }
            productCache[product.id] = product
            val existingIndex = cart.indexOfFirst { it.productId == product.id }
            if (existingIndex >= 0) {
                val existing = cart[existingIndex]
                cart[existingIndex] = existing.copy(quantity = existing.quantity + 1)
            } else {
                cart.add(PurchaseLine(productId = product.id, quantity = 1, unitCost = product.costPrice))
            }
            adapter.setLines(cart)
            recalcTotal()
        }
    }

    private fun recalcTotal() {
        val total = cart.sumOf { it.lineTotal }
        binding.tvTotal.text = "الإجمالي: %.2f".format(total)
    }

    private fun save() {
        if (cart.isEmpty()) {
            AlertDialog.Builder(this).setMessage("لا توجد أصناف في فاتورة الشراء").setPositiveButton("حسنًا", null).show()
            return
        }
        val amountPaid = binding.etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0

        lifecycleScope.launch {
            val result = app.purchaseRepository.recordPurchase(cart, supplierId, amountPaid)
            result.onSuccess {
                AlertDialog.Builder(this@PurchaseEntryActivity)
                    .setMessage("تم حفظ فاتورة الشراء وتحديث المخزون بنجاح")
                    .setPositiveButton("حسنًا") { _, _ -> finish() }
                    .show()
            }.onFailure { e ->
                AlertDialog.Builder(this@PurchaseEntryActivity).setMessage(e.message).setPositiveButton("حسنًا", null).show()
            }
        }
    }
}
