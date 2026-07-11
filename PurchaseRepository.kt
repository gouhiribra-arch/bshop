package com.posapp.repository

import com.posapp.data.dao.PurchaseDao
import com.posapp.data.entity.Purchase
import com.posapp.data.entity.PurchaseItem

data class PurchaseLine(val productId: Long, val quantity: Int, val unitCost: Double) {
    val lineTotal get() = quantity * unitCost
}

class PurchaseRepository(
    private val purchaseDao: PurchaseDao,
    private val inventoryRepository: InventoryRepository,
    private val supplierRepository: SupplierRepository
) {
    fun getAll() = purchaseDao.getAll()

    suspend fun recordPurchase(lines: List<PurchaseLine>, supplierId: Long?, amountPaid: Double): Result<Long> {
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("لا توجد أصناف في فاتورة الشراء"))
        val total = lines.sumOf { it.lineTotal }

        val purchase = Purchase(supplierId = supplierId, total = total, amountPaid = amountPaid)
        val purchaseId = purchaseDao.insertPurchase(purchase)
        purchaseDao.insertPurchaseItems(lines.map {
            PurchaseItem(purchaseId = purchaseId, productId = it.productId, quantity = it.quantity, unitCost = it.unitCost, lineTotal = it.lineTotal)
        })

        lines.forEach { inventoryRepository.recordPurchaseAddition(it.productId, it.quantity, purchaseId) }

        val unpaid = total - amountPaid
        if (supplierId != null && unpaid > 0) {
            supplierRepository.adjustBalance(supplierId, unpaid)
        }

        return Result.success(purchaseId)
    }
}
