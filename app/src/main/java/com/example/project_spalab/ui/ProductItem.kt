package com.example.project_spalab.ui

data class ProductItem(
    val productId: Long = 0,
    val imageRes: Int,
    val imageUrl: String? = null,
    val imageData: String? = null,
    val name: String,
    val price: String,
    val oldPrice: String? = null,
    val rating: Float = 5f,
    val discountPercent: Int? = null,
    val category: String = "All"
)
