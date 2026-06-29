package com.example.project_spalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.Product
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = (application as SpaLabApplication).productRepository
    private val categoryRepository = (application as SpaLabApplication).categoryRepository
    
    val allProducts = repository.getAllProducts().asLiveData()
    
    fun getProductsByCategory(categoryId: Long) = 
        repository.getProductsByCategory(categoryId).asLiveData()
    
    suspend fun getProductDetailData(productId: Long) = repository.getProductDetailData(productId)
    
    suspend fun getCategoryName(categoryId: Long): String {
        return categoryRepository.getCategoryById(categoryId)?.name ?: "Không xác định"
    }
    
    suspend fun categoryExists(categoryId: Long): Boolean {
        return categoryRepository.categoryExists(categoryId)
    }
    
    fun insertProduct(product: Product) = viewModelScope.launch {
        repository.insertProduct(product)
    }
    
    fun updateProduct(product: Product) = viewModelScope.launch {
        repository.updateProduct(product)
    }
    
    fun deleteProduct(product: Product) = viewModelScope.launch {
        repository.deleteProduct(product)
    }
}
