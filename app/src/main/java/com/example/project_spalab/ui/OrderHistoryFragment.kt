package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.OrderViewModel

class OrderHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(this)[OrderViewModel::class.java]

        view.findViewById<ImageButton>(R.id.btn_back_orders).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val rvOrders = view.findViewById<RecyclerView>(R.id.rv_orders)
        rvOrders.layoutManager = LinearLayoutManager(context)

        orderViewModel.allOrders.observe(viewLifecycleOwner) { orders ->
            rvOrders.adapter = OrderHistoryAdapter(orders) { order ->
                showOrderItemsDialog(order.id, order.orderId)
            }
        }
    }

    private fun showOrderItemsDialog(orderDbId: Long, orderCode: String) {
        orderViewModel.getOrderItems(orderDbId).observe(viewLifecycleOwner) { items ->
            val dialogView = layoutInflater.inflate(R.layout.fragment_admin_list_management, null)
            dialogView.findViewById<TextView>(R.id.txt_title).text = "Chi tiết $orderCode"
            dialogView.findViewById<TextView>(R.id.txt_subtitle).text = "Biến thể sản phẩm đã mua"
            dialogView.findViewById<View>(R.id.btn_add_new).visibility = View.GONE
            dialogView.findViewById<ImageButton>(R.id.btn_back_admin).visibility = View.GONE
            val rv = dialogView.findViewById<RecyclerView>(R.id.rv_admin_list)
            rv.layoutManager = LinearLayoutManager(context)
            rv.adapter = OrderItemDetailAdapter(items)

            AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Đóng", null)
                .show()
        }
    }
}
