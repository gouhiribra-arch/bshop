package com.posapp.ui.purchases

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.posapp.databinding.ItemCartLineBinding
import com.posapp.repository.PurchaseLine

class PurchaseCartAdapter(private val nameFor: (Long) -> String) : RecyclerView.Adapter<PurchaseCartAdapter.VH>() {
    private val lines = mutableListOf<PurchaseLine>()

    inner class VH(val binding: ItemCartLineBinding) : RecyclerView.ViewHolder(binding.root)

    fun setLines(newLines: List<PurchaseLine>) {
        lines.clear()
        lines.addAll(newLines)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCartLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val line = lines[position]
        holder.binding.tvLineName.text = nameFor(line.productId)
        holder.binding.tvLineQty.text = "x${line.quantity}"
        holder.binding.tvLineTotal.text = "%.2f".format(line.lineTotal)
    }

    override fun getItemCount() = lines.size
}
