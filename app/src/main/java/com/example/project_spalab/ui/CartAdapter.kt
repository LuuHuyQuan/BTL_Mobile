package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.project_spalab.R

class CartAdapter(
    private val items: List<CartItem>,
    private val onQuantityChanged: (Int, Int) -> Unit,
    private val onRemoveItem: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.img_cart_product)
        val txtName: TextView = view.findViewById(R.id.txt_cart_name)
        val txtPrice: TextView = view.findViewById(R.id.txt_cart_price)
        val txtQty: TextView = view.findViewById(R.id.txt_cart_qty)
        val btnMinus: TextView = view.findViewById(R.id.btn_cart_minus)
        val btnPlus: TextView = view.findViewById(R.id.btn_cart_plus)
        val btnRemove: ImageButton = view.findViewById(R.id.btn_cart_remove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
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
        holder.txtName.text = if (variantText.isNotBlank()) "${item.name}\n$variantText" else item.name
        holder.txtPrice.text = String.format("$%.2f", item.price)
        holder.txtQty.text = item.quantity.toString()

        holder.btnMinus.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION && items[pos].quantity > 1) {
                onQuantityChanged(pos, items[pos].quantity - 1)
            }
        }

        holder.btnPlus.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onQuantityChanged(pos, items[pos].quantity + 1)
            }
        }

        holder.btnRemove.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onRemoveItem(pos)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
