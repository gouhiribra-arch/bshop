package com.posapp.ui.expenses

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.data.entity.Expense
import com.posapp.databinding.ActivitySimpleListBinding
import com.posapp.databinding.DialogNameInputBinding
import com.posapp.ui.common.SimpleListAdapter
import com.posapp.ui.common.SimpleRow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ExpenseListActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySimpleListBinding
    private val app get() = application as POSApplication
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "المصروفات"

        val adapter = SimpleListAdapter { }
        binding.recyclerList.layoutManager = LinearLayoutManager(this)
        binding.recyclerList.adapter = adapter

        app.expenseRepository.getAll().observe(this) { list ->
            adapter.submit(list.map { SimpleRow(it.id, "%.2f".format(it.amount), it.note ?: dateFmt.format(Date(it.createdAt))) })
        }

        binding.fabAdd.setOnClickListener { showAddDialog() }
    }

    private fun showAddDialog() {
        val dialogBinding = DialogNameInputBinding.inflate(LayoutInflater.from(this))
        dialogBinding.etInput.hint = "المبلغ"
        dialogBinding.etInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        AlertDialog.Builder(this)
            .setTitle("مصروف جديد")
            .setView(dialogBinding.root)
            .setPositiveButton("حفظ") { _, _ ->
                val amount = dialogBinding.etInput.text.toString().toDoubleOrNull() ?: 0.0
                lifecycleScope.launch { app.expenseRepository.addExpense(Expense(categoryId = null, amount = amount)) }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
