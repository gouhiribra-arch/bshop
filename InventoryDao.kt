package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.Inventory
import com.posapp.data.entity.StockMovement

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory WHERE productId = :productId")
    suspend fun getByProduct(productId: Long): Inventory?

    @Query("""
        SELECT p.* FROM products p
        INNER JOIN inventory i ON p.id = i.productId
        WHERE i.quantity <= p.lowStockThreshold AND p.isActive = 1
    """)
    fun getLowStockProducts(): LiveData<List<com.posapp.data.entity.Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(inventory: Inventory)

    @Query("UPDATE inventory SET quantity = quantity + :delta, lastUpdated = :now WHERE productId = :productId")
    suspend fun adjustQuantity(productId: Long, delta: Int, now: Long = System.currentTimeMillis())

    @Insert
    suspend fun insertMovement(movement: StockMovement)

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC")
    fun getMovementsForProduct(productId: Long): LiveData<List<StockMovement>>

    @Transaction
    suspend fun recordMovementAndAdjust(movement: StockMovement) {
        insertMovement(movement)
        val existing = getByProduct(movement.productId)
        if (existing == null) {
            upsert(Inventory(productId = movement.productId, quantity = movement.quantityChange))
        } else {
            adjustQuantity(movement.productId, movement.quantityChange)
        }
    }
}
