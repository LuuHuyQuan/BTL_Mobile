package com.example.project_spalab.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.SpaLabApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class CartFragment : Fragment() {

    private lateinit var rvCartItems: RecyclerView
    private lateinit var txtSubtotal: TextView
    private lateinit var txtShipping: TextView
    private lateinit var txtTotal: TextView
    private lateinit var txtCartCount: TextView
    private lateinit var btnCheckout: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var layoutCartContent: LinearLayout
    private lateinit var btnContinueShopping: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCartItems = view.findViewById(R.id.rv_cart_items)
        txtSubtotal = view.findViewById(R.id.txt_subtotal_value)
        txtShipping = view.findViewById(R.id.txt_shipping_value)
        txtTotal = view.findViewById(R.id.txt_total_value)
        txtCartCount = view.findViewById(R.id.txt_cart_count)
        btnCheckout = view.findViewById(R.id.btn_checkout)
        layoutEmpty = view.findViewById(R.id.layout_empty_cart)
        layoutCartContent = view.findViewById(R.id.layout_cart_content)
        btnContinueShopping = view.findViewById(R.id.btn_continue_shopping)

        rvCartItems.layoutManager = LinearLayoutManager(context)
        rvCartItems.isNestedScrollingEnabled = false

        btnCheckout.setOnClickListener {
            if (CartManager.items.isEmpty()) return@setOnClickListener

            val app = requireActivity().application as SpaLabApplication
            val loggedInUser = runBlocking {
                withContext(Dispatchers.IO) {
                    app.userRepository.getLoggedInUser()
                }
            }

            if (loggedInUser == null) {
                Toast.makeText(context, "Vui lòng đăng nhập trước khi đặt hàng", Toast.LENGTH_SHORT).show()
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                return@setOnClickListener
            }

            (activity as? MainActivity)?.navigateToCheckout()
        }

        btnContinueShopping.setOnClickListener {
            (activity as? MainActivity)?.navigateToShop()
        }

        refreshCart()
    }

    override fun onResume() {
        super.onResume()
        refreshCart()
    }

    private fun refreshCart() {
        val items = CartManager.items

        if (items.isEmpty()) {
            layoutEmpty.visibility = View.VISIBLE
            layoutCartContent.visibility = View.GONE
            return
        }

        layoutEmpty.visibility = View.GONE
        layoutCartContent.visibility = View.VISIBLE

        txtCartCount.text = "${CartManager.getItemCount()} sản phẩm"

        rvCartItems.adapter = CartAdapter(
            items = items,
            onQuantityChanged = { position, newQty ->
                CartManager.updateQuantity(position, newQty)
                refreshCart()
            },
            onRemoveItem = { position ->
                CartManager.removeItem(position)
                refreshCart()
            }
        )

        updateTotals()
    }

    private fun updateTotals() {
        val subtotal = CartManager.getTotal()
        val shipping = if (subtotal > 50.0) 0.0 else 5.0
        val total = subtotal + shipping

        txtSubtotal.text = String.format("$%.2f", subtotal)
        txtShipping.text = if (shipping == 0.0) "Miễn phí" else String.format("$%.2f", shipping)
        txtTotal.text = String.format("$%.2f", total)
    }
}
