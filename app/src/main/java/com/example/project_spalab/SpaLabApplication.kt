package com.example.project_spalab

import android.app.Application
import com.example.project_spalab.data.AppDatabase
import com.example.project_spalab.data.repository.CategoryRepository
import com.example.project_spalab.data.repository.OrderRepository
import com.example.project_spalab.data.repository.ProductRepository
import com.example.project_spalab.data.repository.ServiceRepository
import com.example.project_spalab.data.repository.UserRepository

class SpaLabApplication : Application() {
    
    val database by lazy { AppDatabase.getDatabase(this) }
    
    val productRepository by lazy { ProductRepository(database.productDao(), database.productImageDao(), database.productVariantDao()) }
    val categoryRepository by lazy { CategoryRepository(database.categoryDao()) }
    val orderRepository by lazy { OrderRepository(database.orderDao(), database.orderItemDao()) }
    val serviceRepository by lazy { ServiceRepository(database.serviceDao()) }
    val userRepository by lazy { UserRepository(database.userDao()) }
}
