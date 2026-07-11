package com.posapp.ui.suppliers

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.data.entity.Supplier
import com.posapp.databinding.ActivitySimpleListBinding
import com.posapp.databinding.DialogNameInputBinding
import com.posapp.ui.common.SimpleListAdapter
import com.posapp.ui.common.SimpleRow
import kotlinx.coroutines.launch

class SupplierListActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySimpleListBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "الموردين"

        val adapter = SimpleListAdapter { }
        binding.recyclerList.layoutManager = LinearLayoutManager(this)
        binding.recyclerList.adapter = adapter

        app.supplierRepository.getAll().observe(this) { list ->
            adapter.submit(list.map { SimpleRow(it.id, it.name, "الرصيد: %.2f".format(it.balance)) })
        }

        binding.fabAdd.setOnClickListener { showAddDialog() }
    }

    private fun showAddDialog() {
        val dialogBinding = DialogNameInputBinding.inflate(LayoutInflater.from(this))
        dialogBinding.etInput.hint = "اسم المورد"
        AlertDialog.Builder(this)
            .setTitle("مورد جديد")
            .setView(dialogBinding.root)
            .setPositiveButton("حفظ") { _, _ ->
                val name = dialogBinding.etInput.text.toString().trim()
                lifecycleScope.launch { app.supplierRepository.addSupplier(Supplier(name = name)) }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
