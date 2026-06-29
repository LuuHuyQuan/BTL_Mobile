package com.example.project_spalab.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val author: String = "SpaLab",
    val imageRes: Int,
    val imageUrl: String? = null,
    val dateText: String = "",
    val commentCount: Int = 0,
    val isActive: Boolean = true
)
