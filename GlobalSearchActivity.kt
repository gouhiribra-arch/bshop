package com.posapp.ui.search

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.databinding.ActivityGlobalSearchBinding
import com.posapp.ui.common.SimpleListAdapter
import com.posapp.ui.common.SimpleRow
import kotlinx.coroutines.launch

/** Searches across products (by name/barcode), customers, and suppliers (by name/phone)
 *  in a single query — the entry point referenced from the dashboard's "بحث شامل" button. */
class GlobalSearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGlobalSearchBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGlobalSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "بحث شامل"

        val adapter = SimpleListAdapter { }
        binding.recyclerResults.layoutManager = LinearLayoutManager(this)
        binding.recyclerResults.adapter = adapter

        binding.etSearchQuery.setOnEditorActionListener { _, _, _ ->
            val query = binding.etSearchQuery.text.toString().trim()
            runSearch(query, adapter)
            true
        }
    }

    private fun runSearch(query: String, adapter: SimpleListAdapter) {
        if (query.isBlank()) { adapter.submit(emptyList()); return }
        lifecycleScope.launch {
            val results = mutableListOf<SimpleRow>()
            app.productRepository.search(query).forEach {
                results.add(SimpleRow(it.id, it.name, "منتج • الباركود: ${it.barcode}"))
            }
            app.customerRepository.search(query).forEach {
                results.add(SimpleRow(it.id, it.name, "عميل"))
            }
            app.supplierRepository.search(query).forEach {
                results.add(SimpleRow(it.id, it.name, "مورد"))
            }
            adapter.submit(results)
        }
    }
}
