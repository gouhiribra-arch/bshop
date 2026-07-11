package com.posapp.repository

import com.posapp.data.dao.CategoryDao
import com.posapp.data.entity.Category

class CategoryRepository(private val categoryDao: CategoryDao) {
    fun getAll() = categoryDao.getAll()

    suspend fun addCategory(category: Category): Result<Long> {
        if (category.name.isBlank()) return Result.failure(IllegalArgumentException("اسم الفئة مطلوب"))
        return Result.success(categoryDao.insert(category))
    }

    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)
}
