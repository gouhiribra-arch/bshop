package com.posapp.repository

import com.posapp.data.dao.ExpenseDao
import com.posapp.data.entity.Expense
import com.posapp.data.entity.ExpenseCategory

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    fun getAll() = expenseDao.getAll()
    fun getAllCategories() = expenseDao.getAllCategories()

    suspend fun addExpense(expense: Expense): Result<Long> {
        if (expense.amount <= 0) return Result.failure(IllegalArgumentException("المبلغ يجب أن يكون أكبر من صفر"))
        return Result.success(expenseDao.insert(expense))
    }

    suspend fun updateExpense(expense: Expense) = expenseDao.update(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)
    suspend fun addCategory(name: String) = expenseDao.insertCategory(ExpenseCategory(name = name))
}
