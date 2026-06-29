package com.example.project_spalab.data.repository

import com.example.project_spalab.data.dao.OrderDao
import com.example.project_spalab.data.dao.OrderItemDao
import com.example.project_spalab.data.entity.Order
import com.example.project_spalab.data.entity.OrderItem
import kotlinx.coroutines.flow.Flow

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {
    
    fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()
    
    suspend fun getOrderById(id: Long): Order? = orderDao.getOrderById(id)
    
    suspend fun getOrderByOrderId(orderId: String): Order? = orderDao.getOrderByOrderId(orderId)
    
    fun getOrderItems(orderId: Long): Flow<List<OrderItem>> = orderItemDao.getOrderItems(orderId)
    
    suspend fun insertOrder(order: Order): Long = orderDao.insertOrder(order)
    
    suspend fun insertOrderItems(orderItems: List<OrderItem>) = orderItemDao.insertOrderItems(orderItems)
    
    suspend fun updateOrder(order: Order) = orderDao.updateOrder(order)
    
    suspend fun deleteOrder(order: Order) = orderDao.deleteOrder(order)
}
