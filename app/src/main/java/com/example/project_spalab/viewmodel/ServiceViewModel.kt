package com.example.project_spalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.Service
import kotlinx.coroutines.launch

class ServiceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as SpaLabApplication).serviceRepository

    val allServices = repository.getAllServices().asLiveData()

    fun getServicesByCategory(category: String) = repository.getServicesByCategory(category).asLiveData()

    fun getServiceById(id: Long): LiveData<Service?> {
        val result = MutableLiveData<Service?>()
        viewModelScope.launch {
            result.postValue(repository.getServiceById(id))
        }
        return result
    }

    fun insertService(service: Service) = viewModelScope.launch {
        repository.insertService(service)
    }

    fun updateService(service: Service) = viewModelScope.launch {
        repository.updateService(service)
    }

    fun deleteService(service: Service) = viewModelScope.launch {
        repository.deleteService(service)
    }
}
