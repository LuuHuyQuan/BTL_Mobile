package com.example.project_spalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.Order
import com.example.project_spalab.data.entity.OrderItem
import com.example.project_spalab.ui.CartItem
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = (application as SpaLabApplication).orderRepository
    
    val allOrders = repository.getAllOrders().asLiveData()
    
    fun getOrderItems(orderId: Long) = repository.getOrderItems(orderId).asLiveData()
    
    fun createOrder(
        orderId: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String?,
        customerAddress: String,
        note: String?,
        paymentMethod: String,
        cartItems: List<CartItem>,
        onSuccess: (Long) -> Unit
    ) = viewModelScope.launch {
        val subtotal = cartItems.sumOf { it.price * it.quantity }
        val shippingFee = if (subtotal > 50.0) 0.0 else 5.0
        val total = subtotal + shippingFee
        
        val order = Order(
            orderId = orderId,
            customerName = customerName,
            customerPhone = customerPhone,
            customerEmail = customerEmail,
            customerAddress = customerAddress,
            note = note,
            paymentMethod = paymentMethod,
            subtotal = subtotal,
            shippingFee = shippingFee,
            total = total
        )
        
        val orderDbId = repository.insertOrder(order)
        
        val orderItems = cartItems.map { cartItem ->
            OrderItem(
                orderId = orderDbId,
                productId = cartItem.productId,
                variantId = cartItem.variantId,
                productName = cartItem.name,
                flavourName = cartItem.flavourName,
                weightLabel = cartItem.weightLabel,
                imageUrl = cartItem.imageUrl,
                productPrice = cartItem.price,
                quantity = cartItem.quantity,
                subtotal = cartItem.price * cartItem.quantity
            )
        }
        
        repository.insertOrderItems(orderItems)
        onSuccess(orderDbId)
    }
    
    fun updateOrderStatus(order: Order, newStatus: String) = viewModelScope.launch {
        repository.updateOrder(order.copy(status = newStatus))
    }

    fun deleteOrder(order: Order) = viewModelScope.launch {
        repository.deleteOrder(order)
    }
}
