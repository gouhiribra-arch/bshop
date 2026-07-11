package com.posapp.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.posapp.databinding.ItemSimpleTwoLineBinding

data class SimpleRow(val id: Long, val line1: String, val line2: String)

/** Generic two-line list adapter reused across Categories, Customers, Suppliers, and Expenses
 *  screens — these share the same "name + secondary detail" list shape. */
class SimpleListAdapter(private val onClick: (SimpleRow) -> Unit) : RecyclerView.Adapter<SimpleListAdapter.VH>() {
    private val rows = mutableListOf<SimpleRow>()

    inner class VH(val binding: ItemSimpleTwoLineBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(newRows: List<SimpleRow>) {
        rows.clear()
        rows.addAll(newRows)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSimpleTwoLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = rows[position]
        holder.binding.tvLine1.text = row.line1
        holder.binding.tvLine2.text = row.line2
        holder.itemView.setOnClickListener { onClick(row) }
    }

    override fun getItemCount() = rows.size
}
