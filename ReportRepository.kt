package com.posapp.repository

import com.posapp.data.dao.SaleDao
import com.posapp.data.dao.PurchaseDao
import com.posapp.data.dao.ExpenseDao
import com.posapp.data.dao.ProductDao

data class SalesSummary(val totalSales: Double, val transactionCount: Int, val totalDiscount: Double)
data class ProfitSummary(val revenue: Double, val cost: Double, val profit: Double)

class ReportRepository(
    private val saleDao: SaleDao,
    private val purchaseDao: PurchaseDao,
    private val expenseDao: ExpenseDao,
    private val productDao: ProductDao
) {
    suspend fun getSalesSummary(start: Long, end: Long): SalesSummary {
        val sales = saleDao.getBetween(start, end)
        return SalesSummary(
            totalSales = sales.sumOf { it.total },
            transactionCount = sales.size,
            totalDiscount = sales.sumOf { it.discount }
        )
    }

    suspend fun getTotalExpenses(start: Long, end: Long): Double =
        expenseDao.getBetween(start, end).sumOf { it.amount }

    /** Uses each product's current cost price as the cost basis. This is an approximation —
     *  a fully historical cost basis would need to snapshot costPrice onto SaleItem at sale
     *  time, since cost prices can change after a sale was made. Accurate enough for typical
     *  single-store use where cost prices don't shift often; flagged here for future refinement. */
    suspend fun getProfitSummary(start: Long, end: Long): ProfitSummary {
        val sales = saleDao.getBetween(start, end)
        val costCache = mutableMapOf<Long, Double>()
        var cost = 0.0
        var revenue = 0.0
        for (sale in sales) {
            revenue += sale.total
            val items = saleDao.getItemsForSale(sale.id)
            for (item in items) {
                val unitCost = costCache.getOrPut(item.productId) {
                    productDao.getById(item.productId)?.costPrice ?: 0.0
                }
                cost += unitCost * item.quantity
            }
        }
        return ProfitSummary(revenue = revenue, cost = cost, profit = revenue - cost)
    }
}
