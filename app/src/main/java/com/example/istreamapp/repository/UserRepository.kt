package com.example.istreamapp.repository

import com.example.istreamapp.data.User
import com.example.istreamapp.data.UserDao

class UserRepository(private val userDao: UserDao) {

    suspend fun register(user: User) = userDao.insert(user)

    suspend fun login(username: String, password: String) =
        userDao.login(username, password)

    suspend fun checkUser(username: String) =
        userDao.checkUser(username)
}