package com.example.project_spalab.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String? = null,
    val customerAddress: String,
    val note: String? = null,
    val paymentMethod: String,
    val subtotal: Double,
    val shippingFee: Double,
    val total: Double,
    val orderDate: Long = System.currentTimeMillis(),
    val status: String = "pending" // pending, processing, completed, cancelled
)
