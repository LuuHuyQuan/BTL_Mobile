package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.project_spalab.R

class OrderSummaryAdapter(
    private val items: List<CartItem>
) : RecyclerView.Adapter<OrderSummaryAdapter.OrderItemViewHolder>() {

    inner class OrderItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.img_order_product)
        val txtName: TextView = view.findViewById(R.id.txt_order_item_name)
        val txtQtyPrice: TextView = view.findViewById(R.id.txt_order_item_qty_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_summary, parent, false)
        return OrderItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderItemViewHolder, position: Int) {
        val item = items[position]
        if (!item.imageUrl.isNullOrBlank()) {
            holder.imgProduct.load(item.imageUrl) {
                crossfade(true)
                placeholder(item.imageRes)
                error(item.imageRes)
            }
        } else {
            holder.imgProduct.setImageResource(item.imageRes)
        }
        val variantText = listOfNotNull(item.flavourName, item.weightLabel).joinToString(" • ")
        holder.txtName.text = if (variantText.isNotBlank()) "${item.name} ($variantText)" else item.name
        holder.txtQtyPrice.text = "${item.quantity} x $${String.format("%.2f", item.price)}"
    }

    override fun getItemCount(): Int = items.size
}
