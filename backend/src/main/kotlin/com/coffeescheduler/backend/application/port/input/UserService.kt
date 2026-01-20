package com.coffeescheduler.backend.application.port.input

import com.coffeescheduler.backend.domain.model.User

/**
 * INPUT PORT (Driver/Primary Port)
 */
interface UserService {
    fun getAllUsers(): List<User>

    fun getUserById(id: Long): User?

    fun createUser(user: User): User

    fun deleteUser(id: Long)
}
