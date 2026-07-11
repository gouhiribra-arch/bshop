package com.posapp.ui.reports

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.posapp.POSApplication
import com.posapp.databinding.ActivityReportBinding
import kotlinx.coroutines.launch
import java.util.*

class ReportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReportBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "التقارير"

        binding.btnToday.setOnClickListener { loadReport(rangeForToday()) }
        binding.btnMonth.setOnClickListener { loadReport(rangeForMonth()) }
        binding.btnYear.setOnClickListener { loadReport(rangeForYear()) }

        loadReport(rangeForToday())
    }

    private fun rangeForToday(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        val start = cal.timeInMillis
        return start to System.currentTimeMillis()
    }

    private fun rangeForMonth(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1); cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        return cal.timeInMillis to System.currentTimeMillis()
    }

    private fun rangeForYear(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_YEAR, 1); cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        return cal.timeInMillis to System.currentTimeMillis()
    }

    private fun loadReport(range: Pair<Long, Long>) {
        lifecycleScope.launch {
            val sales = app.reportRepository.getSalesSummary(range.first, range.second)
            val expenses = app.reportRepository.getTotalExpenses(range.first, range.second)
            val profit = app.reportRepository.getProfitSummary(range.first, range.second)
            binding.tvSalesTotal.text = "إجمالي المبيعات: %.2f".format(sales.totalSales)
            binding.tvTransactionCount.text = "عدد الفواتير: ${sales.transactionCount}"
            binding.tvExpensesTotal.text = "إجمالي المصروفات: %.2f  •  تكلفة البضاعة المباعة: %.2f".format(expenses, profit.cost)
            binding.tvNetProfit.text = "صافي الربح: %.2f".format(profit.profit - expenses)
        }
    }
}
