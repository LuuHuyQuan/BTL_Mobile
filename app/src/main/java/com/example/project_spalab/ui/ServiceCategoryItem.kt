package com.example.project_spalab.ui

data class ServiceCategoryItem(
    val imageRes: Int,
    val name: String,
    val hasDiscount: Boolean = false,
    val discountText: String = ""
)
