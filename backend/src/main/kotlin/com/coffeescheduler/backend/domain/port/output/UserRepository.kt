package com.coffeescheduler.backend.domain.port.output

import com.coffeescheduler.backend.domain.model.User

/**
 * OUTPUT PORT (Driven/Secondary Port)
 */
interface UserRepository {
    fun findAll(): List<User>

    fun findById(id: Long): User?

    fun findByEmail(email: String): User?

    fun save(user: User): User

    fun deleteById(id: Long)
}
