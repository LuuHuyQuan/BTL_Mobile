package com.example.project_spalab.ui

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.User
import com.example.project_spalab.viewmodel.OrderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class CheckoutFragment : Fragment() {
    
    private lateinit var orderViewModel: OrderViewModel
    private var currentUser: User? = null

    private lateinit var edtName: EditText
    private lateinit var edtPhone: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtAddress: EditText
    private lateinit var edtNote: EditText
    private lateinit var radioPayment: RadioGroup
    private lateinit var txtOrderSubtotal: TextView
    private lateinit var txtOrderShipping: TextView
    private lateinit var txtOrderTotal: TextView
    private lateinit var btnPlaceOrder: TextView
    private lateinit var rvOrderItems: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_checkout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val app = requireActivity().application as SpaLabApplication
        currentUser = runBlocking {
            withContext(Dispatchers.IO) {
                app.userRepository.getLoggedInUser()
            }
        }
        if (currentUser == null) {
            Toast.makeText(context, "Vui lòng đăng nhập để đặt hàng", Toast.LENGTH_SHORT).show()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            parentFragmentManager.popBackStack()
            return
        }
        
        orderViewModel = ViewModelProvider(this)[OrderViewModel::class.java]

        view.findViewById<ImageButton>(R.id.btn_back_checkout).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        edtName = view.findViewById(R.id.edt_name)
        edtPhone = view.findViewById(R.id.edt_phone)
        edtEmail = view.findViewById(R.id.edt_email)
        edtAddress = view.findViewById(R.id.edt_address)
        edtNote = view.findViewById(R.id.edt_note)
        
        currentUser?.let {
            edtName.setText(it.fullName)
            edtEmail.setText(it.email)
            edtPhone.setText(it.phone)
        }

        radioPayment = view.findViewById(R.id.radio_payment)

        rvOrderItems = view.findViewById(R.id.rv_order_summary_items)
        txtOrderSubtotal = view.findViewById(R.id.txt_order_subtotal)
        txtOrderShipping = view.findViewById(R.id.txt_order_shipping)
        txtOrderTotal = view.findViewById(R.id.txt_order_total)
        btnPlaceOrder = view.findViewById(R.id.btn_place_order)

        setupOrderSummary()
        setupPaymentMethodHighlight(view)

        btnPlaceOrder.setOnClickListener {
            placeOrder()
        }

        view.setOnTouchListener { _: View, event: MotionEvent ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                hideKeyboard()
            }
            false
        }
    }

    private fun hideKeyboard() {
        val focusedView = activity?.currentFocus
        if (focusedView is EditText) {
            focusedView.clearFocus()
            val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(focusedView.windowToken, 0)
        }
    }

    private fun setupOrderSummary() {
        val items = CartManager.items

        rvOrderItems.layoutManager = LinearLayoutManager(context)
        rvOrderItems.isNestedScrollingEnabled = false
        rvOrderItems.adapter = OrderSummaryAdapter(items)

        val subtotal = CartManager.getTotal()
        val shipping = if (subtotal > 50.0) 0.0 else 5.0
        val total = subtotal + shipping

        txtOrderSubtotal.text = String.format("$%.2f", subtotal)
        txtOrderShipping.text = if (shipping == 0.0) "Miễn phí" else String.format("$%.2f", shipping)
        txtOrderTotal.text = String.format("$%.2f", total)
    }

    private fun setupPaymentMethodHighlight(view: View) {
        val layoutCod = view.findViewById<LinearLayout>(R.id.layout_payment_cod)
        val layoutBank = view.findViewById<LinearLayout>(R.id.layout_payment_bank)
        val layoutMomo = view.findViewById<LinearLayout>(R.id.layout_payment_momo)

        val radioCod = view.findViewById<RadioButton>(R.id.radio_cod)
        val radioBank = view.findViewById<RadioButton>(R.id.radio_bank)
        val radioMomo = view.findViewById<RadioButton>(R.id.radio_momo)

        fun selectPayment(selected: LinearLayout, r: RadioButton) {
            listOf(layoutCod, layoutBank, layoutMomo).forEach {
                it.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_payment_unselected)
            }
            listOf(radioCod, radioBank, radioMomo).forEach { it.isChecked = false }
            selected.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_payment_selected)
            r.isChecked = true
        }

        selectPayment(layoutCod, radioCod)

        layoutCod.setOnClickListener { selectPayment(layoutCod, radioCod) }
        layoutBank.setOnClickListener { selectPayment(layoutBank, radioBank) }
        layoutMomo.setOnClickListener { selectPayment(layoutMomo, radioMomo) }
    }

    private fun placeOrder() {
        val name = edtName.text.toString().trim()
        val phone = edtPhone.text.toString().trim()
        val address = edtAddress.text.toString().trim()

        if (name.isEmpty()) {
            edtName.error = "Vui lòng nhập họ tên"
            edtName.requestFocus()
            return
        }
        if (phone.isEmpty()) {
            edtPhone.error = "Vui lòng nhập số điện thoại"
            edtPhone.requestFocus()
            return
        }
        if (phone.length < 10) {
            edtPhone.error = "Số điện thoại không hợp lệ"
            edtPhone.requestFocus()
            return
        }
        if (address.isEmpty()) {
            edtAddress.error = "Vui lòng nhập địa chỉ"
            edtAddress.requestFocus()
            return
        }

        val paymentMethod = when {
            view?.findViewById<RadioButton>(R.id.radio_cod)?.isChecked == true -> "Thanh toán khi nhận hàng"
            view?.findViewById<RadioButton>(R.id.radio_bank)?.isChecked == true -> "Chuyển khoản ngân hàng"
            view?.findViewById<RadioButton>(R.id.radio_momo)?.isChecked == true -> "Ví MoMo"
            else -> "Thanh toán khi nhận hàng"
        }

        val total = CartManager.getTotal() + (if (CartManager.getTotal() > 50.0) 0.0 else 5.0)
        val orderId = "SP${System.currentTimeMillis() % 1000000}"
        val email = edtEmail.text.toString().trim().ifEmpty { currentUser?.email }
        val note = edtNote.text.toString().trim().ifEmpty { null }
        val customerName = if (name.isNotEmpty()) name else (currentUser?.fullName ?: "")

        orderViewModel.createOrder(
            orderId = orderId,
            customerName = customerName,
            customerPhone = phone,
            customerEmail = email,
            customerAddress = address,
            note = note,
            paymentMethod = paymentMethod,
            cartItems = CartManager.items
        ) { _ ->
            CartManager.clear()
            (activity as? MainActivity)?.navigateToOrderSuccess(
                orderId = orderId,
                total = total,
                paymentMethod = paymentMethod,
                customerName = customerName
            )
        }
    }
}
