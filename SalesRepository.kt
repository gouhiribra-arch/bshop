package com.posapp.repository

import com.posapp.data.dao.SaleDao
import com.posapp.data.entity.Sale
import com.posapp.data.entity.SaleItem
import java.text.SimpleDateFormat
import java.util.*

data class CartLine(val productId: Long, val quantity: Int, val unitPrice: Double) {
    val lineTotal get() = quantity * unitPrice
}

class SalesRepository(
    private val saleDao: SaleDao,
    private val inventoryRepository: InventoryRepository,
    private val customerRepository: CustomerRepository
) {
    fun getAll() = saleDao.getAll()

    private fun generateInvoiceNumber(): String {
        val fmt = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)
        return "INV-${fmt.format(Date())}"
    }

    /** Completes a sale: validates stock, creates the sale + items, deducts inventory,
     *  and updates customer balance if unpaid amount remains. Runs as one logical transaction
     *  at the repository level; wrap with db.withTransaction in production for atomicity. */
    suspend fun completeSale(
        lines: List<CartLine>,
        customerId: Long?,
        discount: Double,
        amountPaid: Double,
        availableStock: (Long) -> Int
    ): Result<Long> {
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("السلة فارغة"))

        for (line in lines) {
            if (availableStock(line.productId) < line.quantity) {
                return Result.failure(IllegalStateException("الكمية غير متوفرة في المخزون للمنتج رقم ${line.productId}"))
            }
        }

        val subtotal = lines.sumOf { it.lineTotal }
        val total = (subtotal - discount).coerceAtLeast(0.0)

        val sale = Sale(
            invoiceNumber = generateInvoiceNumber(),
            customerId = customerId,
            subtotal = subtotal,
            discount = discount,
            total = total,
            amountPaid = amountPaid
        )
        val saleId = saleDao.insertSale(sale)
        saleDao.insertSaleItems(lines.map {
            SaleItem(saleId = saleId, productId = it.productId, quantity = it.quantity, unitPrice = it.unitPrice, lineTotal = it.lineTotal)
        })

        lines.forEach { inventoryRepository.recordSaleDeduction(it.productId, it.quantity, saleId) }

        val unpaid = total - amountPaid
        if (customerId != null && unpaid > 0) {
            customerRepository.adjustBalance(customerId, unpaid)
        }

        return Result.success(saleId)
    }

    suspend fun getItemsForSale(saleId: Long) = saleDao.getItemsForSale(saleId)
}
