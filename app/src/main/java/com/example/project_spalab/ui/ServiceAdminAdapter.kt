package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Service

class ServiceAdminAdapter(
    private val onEdit: (Service) -> Unit,
    private val onDelete: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdminAdapter.VH>() {

    private val items = mutableListOf<Service>()

    fun submitList(list: List<Service>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.img_item_thumb)
        val title: TextView = view.findViewById(R.id.txt_item_title)
        val subtitle: TextView = view.findViewById(R.id.txt_item_subtitle)
        val btnEdit: ImageButton = view.findViewById(R.id.btn_item_edit)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_item_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_service_admin, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        ImageLoaderHelper.loadImage(holder.image, item.imageRes, item.imageUrl, null)
        holder.title.text = item.title
        holder.subtitle.text = "${item.category} • ${item.author}"
        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = items.size
}
