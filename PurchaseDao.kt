package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.Purchase
import com.posapp.data.entity.PurchaseItem

@Dao
interface PurchaseDao {
    @Insert
    suspend fun insertPurchase(purchase: Purchase): Long

    @Insert
    suspend fun insertPurchaseItems(items: List<PurchaseItem>)

    @Query("SELECT * FROM purchases ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Purchase>>

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getItemsForPurchase(purchaseId: Long): List<PurchaseItem>

    @Query("SELECT * FROM purchases WHERE supplierId = :supplierId ORDER BY createdAt DESC")
    fun getForSupplier(supplierId: Long): LiveData<List<Purchase>>
}
