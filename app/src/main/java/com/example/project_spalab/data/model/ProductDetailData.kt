package com.example.project_spalab.data.model

import com.example.project_spalab.data.entity.Product
import com.example.project_spalab.data.entity.ProductImage
import com.example.project_spalab.data.entity.ProductVariant

data class ProductDetailData(
    val product: Product,
    val images: List<ProductImage>,
    val variants: List<ProductVariant>
)
