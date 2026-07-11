package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.Sale
import com.posapp.data.entity.SaleItem

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: Sale): Long

    @Insert
    suspend fun insertSaleItems(items: List<SaleItem>)

    @Query("SELECT * FROM sales ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Sale>>

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun getById(id: Long): Sale?

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getItemsForSale(saleId: Long): List<SaleItem>

    @Query("SELECT * FROM sales WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getForCustomer(customerId: Long): LiveData<List<Sale>>

    @Query("SELECT * FROM sales WHERE createdAt BETWEEN :start AND :end ORDER BY createdAt DESC")
    suspend fun getBetween(start: Long, end: Long): List<Sale>

    @Query("SELECT COUNT(*) FROM sales WHERE createdAt BETWEEN :start AND :end")
    suspend fun countBetween(start: Long, end: Long): Int
}
