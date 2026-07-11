package com.posapp.ui.products

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.databinding.ActivityProductListBinding

class ProductListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductListBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "المنتجات"

        val adapter = ProductAdapter { product ->
            val intent = Intent(this, ProductEditActivity::class.java)
            intent.putExtra("productId", product.id)
            startActivity(intent)
        }
        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
        binding.recyclerProducts.adapter = adapter

        app.productRepository.getAll().observe(this) { products ->
            adapter.submitList(products)
        }

        binding.fabAddProduct.setOnClickListener {
            startActivity(Intent(this, ProductEditActivity::class.java))
        }
    }
}
