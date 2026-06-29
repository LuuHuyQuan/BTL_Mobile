package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R

class ServiceCategoryAdapter(
    private val items: List<ServiceCategoryItem>,
    private val onItemClick: ((ServiceCategoryItem) -> Unit)? = null
) : RecyclerView.Adapter<ServiceCategoryAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCategory: ImageView = view.findViewById(R.id.img_category)
        val txtName: TextView = view.findViewById(R.id.txt_category_name)
        val txtDiscount: TextView = view.findViewById(R.id.txt_discount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.imgCategory.setImageResource(item.imageRes)
        holder.txtName.text = item.name

        if (item.hasDiscount) {
            holder.txtDiscount.visibility = View.VISIBLE
            holder.txtDiscount.text = item.discountText
        } else {
            holder.txtDiscount.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(item)
        }
    }

    override fun getItemCount() = items.size
}
