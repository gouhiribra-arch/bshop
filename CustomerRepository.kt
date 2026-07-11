package com.posapp.repository

import com.posapp.data.dao.CustomerDao
import com.posapp.data.entity.Customer

class CustomerRepository(private val customerDao: CustomerDao) {
    fun getAll() = customerDao.getAll()
    suspend fun search(query: String) = customerDao.search(query)
    suspend fun getById(id: Long) = customerDao.getById(id)

    suspend fun addCustomer(customer: Customer): Result<Long> {
        if (customer.name.isBlank()) return Result.failure(IllegalArgumentException("اسم العميل مطلوب"))
        return Result.success(customerDao.insert(customer))
    }

    suspend fun updateCustomer(customer: Customer) = customerDao.update(customer)
    suspend fun deleteCustomer(customer: Customer) = customerDao.delete(customer)
    suspend fun adjustBalance(id: Long, delta: Double) = customerDao.adjustBalance(id, delta)
}
