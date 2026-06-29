package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdminAdapter(
    private val onViewDetail: (Order) -> Unit,
    private val onChangeStatus: (Order) -> Unit,
    private val onDelete: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdminAdapter.VH>() {

    private val items = mutableListOf<Order>()

    fun submitList(list: List<Order>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val txtOrderId: TextView = view.findViewById(R.id.txt_order_admin_id)
        val txtCustomer: TextView = view.findViewById(R.id.txt_order_admin_customer)
        val txtDate: TextView = view.findViewById(R.id.txt_order_admin_date)
        val txtTotal: TextView = view.findViewById(R.id.txt_order_admin_total)
        val txtStatus: TextView = view.findViewById(R.id.txt_order_admin_status)
        val btnDetail: Button = view.findViewById(R.id.btn_order_detail)
        val btnStatus: Button = view.findViewById(R.id.btn_order_status)
        val btnDelete: Button = view.findViewById(R.id.btn_order_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_admin, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val order = items[position]
        holder.txtOrderId.text = order.orderId
        holder.txtCustomer.text = order.customerName
        holder.txtDate.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(order.orderDate))
        holder.txtTotal.text = String.format("$%.2f", order.total)
        holder.txtStatus.text = when (order.status) {
            "pending" -> "Chờ xử lý"
            "processing" -> "Đang xử lý"
            "completed" -> "Hoàn thành"
            "cancelled" -> "Đã hủy"
            else -> order.status
        }
        holder.btnDetail.setOnClickListener { onViewDetail(order) }
        holder.btnStatus.setOnClickListener { onChangeStatus(order) }
        holder.btnDelete.setOnClickListener { onDelete(order) }
    }

    override fun getItemCount() = items.size
}
