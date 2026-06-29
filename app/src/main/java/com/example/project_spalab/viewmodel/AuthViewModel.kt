package com.example.project_spalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.User
import com.example.project_spalab.data.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository

    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResult: LiveData<Result<User>> = _loginResult

    private val _registerResult = MutableLiveData<Result<User>>()
    val registerResult: LiveData<Result<User>> = _registerResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        val app = application as SpaLabApplication
        userRepository = UserRepository(app.database.userDao())
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = userRepository.login(email, password)
            _loginResult.postValue(result)
            _isLoading.postValue(false)
        }
    }

    fun register(fullName: String, email: String, password: String, phone: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = userRepository.register(fullName, email, password, phone)
            _registerResult.postValue(result)
            _isLoading.postValue(false)
        }
    }
}
