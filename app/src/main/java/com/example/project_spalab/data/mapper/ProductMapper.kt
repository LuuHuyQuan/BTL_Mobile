package com.example.project_spalab.data.mapper

import com.example.project_spalab.data.entity.Product
import com.example.project_spalab.ui.ProductItem

object ProductMapper {
    
    fun toProductItem(product: Product, categoryName: String = "All"): ProductItem {
        return ProductItem(
            productId = product.id,
            imageRes = product.imageRes,
            imageUrl = product.imageUrl,
            imageData = product.imageData,
            name = product.name,
            price = String.format("$%.2f", product.price),
            oldPrice = product.oldPrice?.let { String.format("$%.2f", it) },
            rating = product.rating,
            discountPercent = product.discountPercent,
            category = categoryName
        )
    }
    
    fun toProduct(productItem: ProductItem, categoryId: Long): Product {
        return Product(
            name = productItem.name,
            price = productItem.price.replace("$", "").toDouble(),
            oldPrice = productItem.oldPrice?.replace("$", "")?.toDouble(),
            imageRes = productItem.imageRes,
            imageUrl = productItem.imageUrl,
            imageData = productItem.imageData,
            rating = productItem.rating,
            discountPercent = productItem.discountPercent,
            categoryId = categoryId
        )
    }
}
