package com.example.project_spalab.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderHistoryAdapter(
    private val orders: List<Order>,
    private val onClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtOrderId: TextView = view.findViewById(R.id.txt_order_id)
        val txtOrderDate: TextView = view.findViewById(R.id.txt_order_date)
        val txtOrderTotal: TextView = view.findViewById(R.id.txt_order_total)
        val txtOrderStatus: TextView = view.findViewById(R.id.txt_order_status)
        val txtCustomerName: TextView = view.findViewById(R.id.txt_customer_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.txtOrderId.text = "Đơn hàng: ${order.orderId}"
        holder.txtOrderDate.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(Date(order.orderDate))
        holder.txtOrderTotal.text = String.format("$%.2f", order.total)
        holder.txtOrderStatus.text = when (order.status) {
            "pending" -> "Chờ xử lý"
            "processing" -> "Đang xử lý"
            "completed" -> "Hoàn thành"
            "cancelled" -> "Đã hủy"
            else -> order.status
        }
        holder.txtCustomerName.text = order.customerName
        holder.itemView.setOnClickListener { onClick(order) }
    }

    override fun getItemCount() = orders.size
}
