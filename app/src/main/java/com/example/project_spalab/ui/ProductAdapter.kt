package com.example.project_spalab.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R

class ProductAdapter(
    items: List<ProductItem>,
    private var onItemClick: ((ProductItem) -> Unit)? = null,
    private var onAddToCart: ((ProductItem) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    private val items = items.toMutableList()

    fun submitList(list: List<ProductItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun setOnItemClick(listener: (ProductItem) -> Unit) {
        onItemClick = listener
    }

    fun setOnAddToCart(listener: (ProductItem) -> Unit) {
        onAddToCart = listener
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.img_product)
        val txtName: TextView = view.findViewById(R.id.txt_product_name)
        val txtPrice: TextView = view.findViewById(R.id.txt_product_price)
        val txtOldPrice: TextView = view.findViewById(R.id.txt_product_old_price)
        val txtDiscount: TextView = view.findViewById(R.id.txt_product_discount)
        val layoutStars: LinearLayout = view.findViewById(R.id.layout_stars)
        val btnAddToCart: View = view.findViewById(R.id.btn_add_to_cart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        ImageLoaderHelper.loadImage(holder.imgProduct, item.imageRes, item.imageUrl, item.imageData)
        holder.txtName.text = item.name
        holder.txtPrice.text = item.price

        if (item.oldPrice != null) {
            holder.txtOldPrice.visibility = View.VISIBLE
            holder.txtOldPrice.text = item.oldPrice
            holder.txtOldPrice.paintFlags = holder.txtOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.txtOldPrice.visibility = View.GONE
        }

        if (item.discountPercent != null) {
            holder.txtDiscount.visibility = View.VISIBLE
            holder.txtDiscount.text = "OFF ${item.discountPercent}%"
        } else {
            holder.txtDiscount.visibility = View.GONE
        }

        holder.layoutStars.removeAllViews()
        val fullStars = item.rating.toInt()
        for (i in 0 until 5) {
            val star = ImageView(holder.itemView.context)
            star.setImageResource(
                if (i < fullStars) R.drawable.ic_star else R.drawable.ic_star_empty
            )
            val size = (14 * holder.itemView.context.resources.displayMetrics.density).toInt()
            val params = LinearLayout.LayoutParams(size, size)
            params.setMargins(1, 0, 1, 0)
            star.layoutParams = params
            holder.layoutStars.addView(star)
        }

        holder.itemView.setOnClickListener { onItemClick?.invoke(item) }
        holder.btnAddToCart.setOnClickListener { onAddToCart?.invoke(item) }
    }

    override fun getItemCount() = items.size
}
