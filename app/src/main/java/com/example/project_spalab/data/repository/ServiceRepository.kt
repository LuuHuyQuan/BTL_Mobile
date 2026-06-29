package com.example.project_spalab.data.repository

import com.example.project_spalab.data.dao.ServiceDao
import com.example.project_spalab.data.entity.Service
import kotlinx.coroutines.flow.Flow

class ServiceRepository(private val serviceDao: ServiceDao) {

    fun getAllServices(): Flow<List<Service>> = serviceDao.getAllServices()

    fun getServicesByCategory(category: String): Flow<List<Service>> = serviceDao.getServicesByCategory(category)

    suspend fun getServiceById(id: Long): Service? = serviceDao.getServiceById(id)

    suspend fun insertService(service: Service): Long = serviceDao.insertService(service)

    suspend fun insertServices(services: List<Service>) = serviceDao.insertServices(services)

    suspend fun updateService(service: Service) = serviceDao.updateService(service)

    suspend fun deleteService(service: Service) = serviceDao.deleteService(service)

    suspend fun deleteAllServices() = serviceDao.deleteAllServices()
}
