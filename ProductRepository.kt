package com.posapp.repository

import com.posapp.data.dao.ProductDao
import com.posapp.data.dao.InventoryDao
import com.posapp.data.entity.Product
import com.posapp.data.entity.Inventory

class ProductRepository(private val productDao: ProductDao, private val inventoryDao: InventoryDao) {

    fun getAll() = productDao.getAll()

    suspend fun getByBarcode(barcode: String) = productDao.getByBarcode(barcode)

    suspend fun search(query: String) = productDao.search(query)

    /** Returns Result.failure with a message if barcode already exists. */
    suspend fun addProduct(product: Product): Result<Long> {
        if (product.name.isBlank()) return Result.failure(IllegalArgumentException("اسم المنتج مطلوب"))
        if (product.barcode.isBlank()) return Result.failure(IllegalArgumentException("الباركود مطلوب"))
        val existing = productDao.getByBarcode(product.barcode)
        if (existing != null) return Result.failure(IllegalArgumentException("الباركود مستخدم بالفعل"))
        if (product.sellingPrice < 0 || product.costPrice < 0) return Result.failure(IllegalArgumentException("السعر غير صالح"))

        val id = productDao.insert(product)
        inventoryDao.upsert(Inventory(productId = id, quantity = 0))
        return Result.success(id)
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        val dupCount = productDao.countByBarcodeExcluding(product.barcode, product.id)
        if (dupCount > 0) return Result.failure(IllegalArgumentException("الباركود مستخدم بالفعل"))
        productDao.update(product)
        return Result.success(Unit)
    }

    suspend fun deleteProduct(id: Long) = productDao.softDelete(id)
}
