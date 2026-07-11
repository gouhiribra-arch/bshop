package com.posapp.repository

import com.posapp.data.dao.InventoryDao
import com.posapp.data.entity.StockMovement
import com.posapp.data.entity.StockMovementType

class InventoryRepository(private val inventoryDao: InventoryDao) {

    fun getLowStockProducts() = inventoryDao.getLowStockProducts()

    fun getMovementsForProduct(productId: Long) = inventoryDao.getMovementsForProduct(productId)

    suspend fun getQuantity(productId: Long): Int =
        inventoryDao.getByProduct(productId)?.quantity ?: 0

    suspend fun recordSaleDeduction(productId: Long, quantity: Int, saleId: Long) {
        inventoryDao.recordMovementAndAdjust(
            StockMovement(productId = productId, type = StockMovementType.SALE, quantityChange = -quantity, referenceId = saleId)
        )
    }

    suspend fun recordPurchaseAddition(productId: Long, quantity: Int, purchaseId: Long) {
        inventoryDao.recordMovementAndAdjust(
            StockMovement(productId = productId, type = StockMovementType.PURCHASE, quantityChange = quantity, referenceId = purchaseId)
        )
    }

    suspend fun recordManualAdjustment(productId: Long, delta: Int, note: String?) {
        inventoryDao.recordMovementAndAdjust(
            StockMovement(productId = productId, type = StockMovementType.ADJUSTMENT, quantityChange = delta, note = note)
        )
    }
}
