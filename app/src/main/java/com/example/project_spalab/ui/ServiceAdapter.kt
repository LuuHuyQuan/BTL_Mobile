package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R

class ServiceAdapter(
    items: List<ServiceItem>,
    private val onReadMore: ((ServiceItem) -> Unit)? = null
) : RecyclerView.Adapter<ServiceAdapter.ViewHolder>() {

    private val items = items.toMutableList()

    fun submitList(list: List<ServiceItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgService: ImageView = view.findViewById(R.id.img_service)
        val txtDate: TextView = view.findViewById(R.id.txt_service_date)
        val txtCommentCount: TextView = view.findViewById(R.id.txt_comment_count)
        val txtTitle: TextView = view.findViewById(R.id.txt_service_title)
        val txtAuthor: TextView = view.findViewById(R.id.txt_service_author)
        val txtCategory: TextView = view.findViewById(R.id.txt_service_category)
        val btnReadMore: View = view.findViewById(R.id.btn_read_more)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_service, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        ImageLoaderHelper.loadImage(holder.imgService, item.imageRes, item.imageUrl, null)
        holder.txtDate.text = item.date
        holder.txtCommentCount.text = item.commentCount.toString()
        holder.txtTitle.text = item.title
        holder.txtAuthor.text = item.author
        holder.txtCategory.text = item.category
        holder.btnReadMore.setOnClickListener { onReadMore?.invoke(item) }
    }

    override fun getItemCount() = items.size
}
