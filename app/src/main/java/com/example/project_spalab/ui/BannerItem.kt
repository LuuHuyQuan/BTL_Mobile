package com.example.project_spalab.ui

data class BannerItem(
    val imageRes: Int,
    val title: String,
    val text: String,
    val description: String,
    val textAlign: TextAlign = TextAlign.LEFT
)
enum class TextAlign { LEFT, RIGHT }