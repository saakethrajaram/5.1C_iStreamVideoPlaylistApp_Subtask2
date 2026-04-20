package com.example.istreamapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.istreamapp.data.AppDatabase
import com.example.istreamapp.data.User
import com.example.istreamapp.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: UserRepository

    init {
        val dao = AppDatabase.getDatabase(application).userDao()
        repo = UserRepository(dao)
    }

    fun register(user: User) = viewModelScope.launch {
        repo.register(user)
    }

    suspend fun login(username: String, password: String): User? {
        return repo.login(username, password)
    }

    suspend fun checkUser(username: String): User? {
        return repo.checkUser(username)
    }
}