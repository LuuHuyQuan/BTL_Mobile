package com.example.project_spalab.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val price: Double,
    val oldPrice: Double? = null,
    val imageRes: Int,
    val imageUrl: String? = null,
    val imageData: String? = null,
    val rating: Float = 5f,
    val discountPercent: Int? = null,
    val categoryId: Long,
    val stock: Int = 0
)
