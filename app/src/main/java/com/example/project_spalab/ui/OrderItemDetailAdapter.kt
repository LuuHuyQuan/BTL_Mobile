package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.OrderItem

class OrderItemDetailAdapter(
    private val items: List<OrderItem>
) : RecyclerView.Adapter<OrderItemDetailAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txt_order_detail_name)
        val txtVariant: TextView = view.findViewById(R.id.txt_order_detail_variant)
        val txtQtyPrice: TextView = view.findViewById(R.id.txt_order_detail_qty_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_detail_variant, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.txtName.text = item.productName
        val variant = listOfNotNull(item.flavourName, item.weightLabel).joinToString(" • ")
        holder.txtVariant.text = if (variant.isNotBlank()) variant else "Mặc định"
        holder.txtQtyPrice.text = "${item.quantity} x $${String.format("%.2f", item.productPrice)}"
    }

    override fun getItemCount() = items.size
}
