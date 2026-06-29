package com.example.project_spalab.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_variants",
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
data class ProductVariant(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val flavourName: String,
    val weightLabel: String,
    val price: Double,
    val oldPrice: Double? = null,
    val stock: Int = 0,
    val imageUrl: String? = null,
    val imageData: String? = null,
    val imageRes: Int = 0,
    val isActive: Boolean = true
)
