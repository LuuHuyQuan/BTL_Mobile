package com.example.project_spalab.ui

data class CartItem(
    val productId: Long = 0,
    val imageRes: Int,
    val imageUrl: String? = null,
    val name: String,
    val price: Double,
    val oldPrice: Double? = null,
    val flavourName: String? = null,
    val weightLabel: String? = null,
    val variantId: Long = 0,
    var quantity: Int = 1
) {
    val subtotal: Double get() = price * quantity
}
