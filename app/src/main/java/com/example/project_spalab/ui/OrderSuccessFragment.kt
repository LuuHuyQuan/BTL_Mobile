package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderSuccessFragment : Fragment() {

    companion object {
        private const val ARG_ORDER_ID = "order_id"
        private const val ARG_TOTAL = "total"
        private const val ARG_PAYMENT = "payment"
        private const val ARG_CUSTOMER = "customer"

        fun newInstance(
            orderId: String,
            total: Double,
            paymentMethod: String,
            customerName: String
        ): OrderSuccessFragment {
            return OrderSuccessFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_ORDER_ID, orderId)
                    putDouble(ARG_TOTAL, total)
                    putString(ARG_PAYMENT, paymentMethod)
                    putString(ARG_CUSTOMER, customerName)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_success, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val orderId = args.getString(ARG_ORDER_ID, "")
        val total = args.getDouble(ARG_TOTAL, 0.0)
        val payment = args.getString(ARG_PAYMENT, "")
        val customer = args.getString(ARG_CUSTOMER, "")

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        view.findViewById<TextView>(R.id.txt_success_message).text =
            "Cảm ơn $customer!\nĐơn hàng của bạn đã được đặt thành công."

        view.findViewById<TextView>(R.id.txt_order_id_value).text = "#$orderId"
        view.findViewById<TextView>(R.id.txt_order_date_value).text = currentDate
        view.findViewById<TextView>(R.id.txt_order_payment_value).text = payment
        view.findViewById<TextView>(R.id.txt_order_total_final).text = String.format("$%.2f", total)

        view.findViewById<TextView>(R.id.btn_back_to_shop).setOnClickListener {
            (activity as? MainActivity)?.navigateToShop()
        }

        view.findViewById<TextView>(R.id.btn_view_orders).setOnClickListener {
            (activity as? MainActivity)?.navigateToOrderHistory()
        }
    }
}
