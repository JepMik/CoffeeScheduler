package com.coffeescheduler.backend.domain.model

import com.coffeescheduler.backend.domain.model.User

interface UserService {
    fun getAllUsers(): List<User>
    fun getUserById(id: Long): User?
    fun createUser(user: User): User
    fun deleteUserById(id: Long)
}