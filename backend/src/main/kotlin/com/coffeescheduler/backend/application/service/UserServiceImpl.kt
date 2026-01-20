package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.application.port.input.UserService
import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

/**
 * APPLICATION SERVICE (Use Case Implementation / Business Logic Orchestration)
 * @property userRepository Injected OUTPUT PORT
 * @property passwordEncoder Injected for password hashing
 */
@Service
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : UserService {
    
    override fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }
    
    override fun getUserById(id: Long): User? {
        return userRepository.findById(id)
    }
    
    override fun createUser(user: User): User {
        // Encode password before saving
        val userWithEncodedPassword = user.copy(
            passwordHash = passwordEncoder.encode(user.passwordHash ?: "")
        )
        return userRepository.save(userWithEncodedPassword)
    }
    
    override fun deleteUser(id: Long) {
        userRepository.deleteById(id)
    }
}
