package com.example.madevaluationfinals.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val apiService = ApiService.create()

    // Flow of users from the local Room database
    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    // Function to fetch from API and save to Room
    fun refreshUsers() {
        viewModelScope.launch {
            try {
                val usersFromApi = apiService.getUsers()
                userDao.deleteAll() // Clear old data
                usersFromApi.forEach { user ->
                    userDao.insertUser(user)
                }
            } catch (e: Exception) {
                // Handle error (e.g., no internet)
                e.printStackTrace()
            }
        }
    }
    
    fun addUser(name: String, email: String) {
        viewModelScope.launch {
            userDao.insertUser(User(name = name, email = email))
        }
    }
}
