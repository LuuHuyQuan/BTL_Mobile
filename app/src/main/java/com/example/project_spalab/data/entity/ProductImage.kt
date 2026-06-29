package com.example.project_spalab.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_images",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class ProductImage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val imageRes: Int = 0,
    val imageUrl: String? = null,
    val imageData: String? = null,
    val sortOrder: Int = 0,
    val isPrimary: Boolean = false
)
