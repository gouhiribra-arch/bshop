package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.Expense
import com.posapp.data.entity.ExpenseCategory

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Expense>>

    @Query("SELECT * FROM expenses WHERE createdAt BETWEEN :start AND :end")
    suspend fun getBetween(start: Long, end: Long): List<Expense>

    @Insert
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expense_categories ORDER BY name ASC")
    fun getAllCategories(): LiveData<List<ExpenseCategory>>

    @Insert
    suspend fun insertCategory(category: ExpenseCategory): Long
}
