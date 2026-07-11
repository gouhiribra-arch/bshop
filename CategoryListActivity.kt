package com.posapp.ui.categories

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.data.entity.Category
import com.posapp.databinding.ActivitySimpleListBinding
import com.posapp.ui.common.SimpleListAdapter
import com.posapp.ui.common.SimpleRow
import kotlinx.coroutines.launch

class CategoryListActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySimpleListBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "الفئات"

        val adapter = SimpleListAdapter { row -> showEditDialog(row.id, row.line1) }
        binding.recyclerList.layoutManager = LinearLayoutManager(this)
        binding.recyclerList.adapter = adapter

        app.categoryRepository.getAll().observe(this) { list ->
            adapter.submit(list.map { SimpleRow(it.id, it.name, it.description ?: "") })
        }

        binding.fabAdd.setOnClickListener { showEditDialog(null, "") }
    }

    private fun showEditDialog(id: Long?, currentName: String) {
        val input = EditText(this).apply { setText(currentName); hint = "اسم الفئة" }
        AlertDialog.Builder(this)
            .setTitle(if (id == null) "فئة جديدة" else "تعديل الفئة")
            .setView(input)
            .setPositiveButton("حفظ") { _, _ ->
                val name = input.text.toString().trim()
                lifecycleScope.launch {
                    if (id == null) {
                        app.categoryRepository.addCategory(Category(name = name))
                    } else {
                        app.categoryRepository.updateCategory(Category(id = id, name = name))
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
