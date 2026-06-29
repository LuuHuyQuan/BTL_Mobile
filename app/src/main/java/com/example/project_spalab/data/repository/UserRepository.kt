package com.example.project_spalab.data.repository

import com.example.project_spalab.data.dao.UserDao
import com.example.project_spalab.data.entity.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    suspend fun register(fullName: String, email: String, password: String, phone: String): Result<User> {
        return try {
            ensureDefaultAccounts()
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                Result.failure(Exception("Email đã được sử dụng"))
            } else {
                userDao.clearLoggedInState()
                val user = User(
                    fullName = fullName,
                    email = email,
                    password = password,
                    phone = phone,
                    role = "user",
                    isLoggedIn = true
                )
                val id = userDao.insertUser(user)
                userDao.setLoggedInState(id.toInt(), true)
                Result.success(user.copy(id = id.toInt(), isLoggedIn = true))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            ensureDefaultAccounts()
            val user = userDao.login(email, password)
            if (user != null) {
                userDao.clearLoggedInState()
                userDao.setLoggedInState(user.id, true)
                Result.success(user.copy(isLoggedIn = true))
            } else {
                Result.failure(Exception("Email hoặc mật khẩu không đúng"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    suspend fun getLoggedInUser(): User? = userDao.getLoggedInUser()

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUser(user: User) = userDao.deleteUser(user)

    suspend fun ensureDefaultAccounts() {
        if (userDao.getUserByEmail("admin@spalab.com") == null) {
            userDao.insertUser(
                User(
                    fullName = "Nguyễn Văn A",
                    email = "admin@spalab.com",
                    password = "123456",
                    phone = "0901234567",
                    role = "admin"
                )
            )
        }
        if (userDao.getUserByEmail("user@spalab.com") == null) {
            userDao.insertUser(
                User(
                    fullName = "Trần Thị B",
                    email = "user@spalab.com",
                    password = "123456",
                    phone = "0912345678",
                    role = "user"
                )
            )
        }
    }

    suspend fun logout() {
        userDao.clearLoggedInState()
    }
}
