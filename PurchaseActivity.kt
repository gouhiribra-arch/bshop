package com.posapp.ui.purchases

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.posapp.POSApplication
import com.posapp.databinding.ActivitySimpleListBinding
import com.posapp.ui.common.SimpleListAdapter
import com.posapp.ui.common.SimpleRow
import java.text.SimpleDateFormat
import java.util.*

/** Lists purchase history. New purchases are recorded through PurchaseEntryActivity, which
 *  builds a cart (mirroring SalesActivity) and saves via PurchaseRepository.recordPurchase() —
 *  increasing inventory for each line item, the counterpart to how sales deduct it. */
class PurchaseActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySimpleListBinding
    private val app get() = application as POSApplication
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "المشتريات"

        val adapter = SimpleListAdapter { }
        binding.recyclerList.layoutManager = LinearLayoutManager(this)
        binding.recyclerList.adapter = adapter

        app.purchaseRepository.getAll().observe(this) { list ->
            adapter.submit(list.map { SimpleRow(it.id, "%.2f".format(it.total), dateFmt.format(Date(it.createdAt))) })
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, PurchaseEntryActivity::class.java))
        }
    }
}
