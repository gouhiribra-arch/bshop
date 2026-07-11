package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.Product

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    fun getAll(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): Product?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): Product?

    @Query("SELECT COUNT(*) FROM products WHERE barcode = :barcode AND id != :excludeId")
    suspend fun countByBarcodeExcluding(barcode: String, excludeId: Long): Int

    @Query("SELECT * FROM products WHERE categoryId = :categoryId")
    fun getByCategory(categoryId: Long): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR barcode LIKE '%' || :query || '%'")
    suspend fun search(query: String): List<Product>

    @Insert
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Query("UPDATE products SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: Long)
}
