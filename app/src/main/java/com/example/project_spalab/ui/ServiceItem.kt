package com.example.project_spalab.ui

data class ServiceItem(
    val id: Long = 0,
    val imageRes: Int,
    val imageUrl: String? = null,
    val title: String,
    val description: String,
    val author: String,
    val category: String,
    val date: String,
    val commentCount: Int = 0
)
