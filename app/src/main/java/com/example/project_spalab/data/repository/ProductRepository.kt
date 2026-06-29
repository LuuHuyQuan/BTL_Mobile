package com.example.project_spalab.data.repository

import com.example.project_spalab.data.dao.ProductDao
import com.example.project_spalab.data.dao.ProductImageDao
import com.example.project_spalab.data.dao.ProductVariantDao
import com.example.project_spalab.data.entity.Product
import com.example.project_spalab.data.model.ProductDetailData
import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val productImageDao: ProductImageDao,
    private val productVariantDao: ProductVariantDao
) {
    
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    
    fun getProductsByCategory(categoryId: Long): Flow<List<Product>> = 
        productDao.getProductsByCategory(categoryId)
    
    suspend fun getProductById(id: Long): Product? = productDao.getProductById(id)

    suspend fun getProductDetailData(id: Long): ProductDetailData? {
        val product = productDao.getProductById(id) ?: return null
        val images = productImageDao.getImagesByProduct(id)
        val variants = productVariantDao.getVariantsByProduct(id)
        return ProductDetailData(product, images, variants)
    }
    
    suspend fun insertProduct(product: Product): Long = productDao.insertProduct(product)
    
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)
}
