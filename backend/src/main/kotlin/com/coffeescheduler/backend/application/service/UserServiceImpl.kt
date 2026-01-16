package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.application.port.input.UserService
import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import org.springframework.stereotype.Service

/**
 * APPLICATION SERVICE (Use Case Implementation / Business Logic Orchestration)
 * @property userRepository Injected OUTPUT PORT
 */
@Service
class UserServiceImpl(
    private val userRepository: UserRepository 
) : UserService {
    
    override fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }
    
    override fun getUserById(id: Long): User? {
        return userRepository.findById(id)
    }
    
    override fun createUser(user: User): User {
        return userRepository.save(user)
    }
    
    override fun deleteUser(id: Long) {
        userRepository.deleteById(id)
    }
}
