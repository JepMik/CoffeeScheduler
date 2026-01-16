package com.coffeescheduler.backend.domain.model

import com.coffeescheduler.backend.domain.model.User

interface UserRepository {
    fun findAll(): List<User>
    fun findById(id: Long): User?
    fun save(user: User): User
    fun deleteById(id: Long)
}