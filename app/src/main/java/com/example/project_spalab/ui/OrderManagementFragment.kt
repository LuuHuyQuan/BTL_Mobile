package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Order
import com.example.project_spalab.viewmodel.OrderViewModel

class OrderManagementFragment : Fragment() {

    private lateinit var viewModel: OrderViewModel
    private lateinit var adapter: OrderAdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[OrderViewModel::class.java]

        view.findViewById<TextView>(R.id.txt_title).text = "Quản lý đơn hàng"
        view.findViewById<TextView>(R.id.txt_subtitle).text = "Theo dõi trạng thái và chi tiết đơn"
        view.findViewById<Button>(R.id.btn_add_new).text = "Làm mới"
        view.findViewById<ImageButton>(R.id.btn_back_admin).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btn_add_new).setOnClickListener {
            // refresh auto by LiveData, action chỉ để thân thiện UI
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_admin_list)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = OrderAdminAdapter(
            onViewDetail = { order -> showOrderDetail(order) },
            onChangeStatus = { order -> showStatusDialog(order) },
            onDelete = { order ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa đơn hàng")
                    .setMessage("Xóa đơn '${order.orderId}'?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteOrder(order) }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        )
        rv.adapter = adapter

        viewModel.allOrders.observe(viewLifecycleOwner) { orders ->
            adapter.submitList(orders)
        }
    }

    private fun showOrderDetail(order: Order) {
        AlertDialog.Builder(requireContext())
            .setTitle("Chi tiết đơn hàng")
            .setMessage(
                "Mã đơn: ${order.orderId}\nKhách: ${order.customerName}\nSĐT: ${order.customerPhone}\nEmail: ${order.customerEmail ?: "-"}\nĐịa chỉ: ${order.customerAddress}\nTổng: ${String.format("$%.2f", order.total)}\nTrạng thái: ${order.status}"
            )
            .setPositiveButton("Đóng", null)
            .show()
    }

    private fun showStatusDialog(order: Order) {
        val statusOptions = arrayOf("pending", "processing", "completed", "cancelled")
        val labels = mapOf(
            "pending" to "Chờ xử lý",
            "processing" to "Đang xử lý",
            "completed" to "Hoàn thành",
            "cancelled" to "Đã hủy"
        )

        val spinner = Spinner(requireContext())
        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            statusOptions.map { labels[it] ?: it }
        )

        val currentIndex = statusOptions.indexOf(order.status).coerceAtLeast(0)
        spinner.setSelection(currentIndex)

        AlertDialog.Builder(requireContext())
            .setTitle("Cập nhật trạng thái")
            .setView(spinner)
            .setPositiveButton("Lưu") { _, _ ->
                val newStatus = statusOptions[spinner.selectedItemPosition]
                viewModel.updateOrderStatus(order, newStatus)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
