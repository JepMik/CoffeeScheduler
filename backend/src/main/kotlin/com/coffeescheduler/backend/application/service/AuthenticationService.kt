package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.adapter.input.rest.AuthenticationResponse
import com.coffeescheduler.backend.adapter.output.security.JwtService
import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthenticationService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
) {
    fun register(user: User): User {
        // Encode password and save user
        val passwordToEncode = user.passwordHash ?: throw IllegalArgumentException("Password is required")
        val userWithEncodedPassword = user.copy(
            passwordHash = passwordEncoder.encode(passwordToEncode)
        )
        return userRepository.save(userWithEncodedPassword)
    }
    
    fun authenticate(email: String, password: String): AuthenticationResponse {
        // Find user by email
        val user = userRepository.findByEmail(email)
            ?: throw IllegalArgumentException("Invalid credentials")
        
        // Verify password
        if (!passwordEncoder.matches(password, user.passwordHash)) {
            throw IllegalArgumentException("Invalid credentials")
        }
        
        // Generate JWT token
        val token = jwtService.generateToken(user.email)
        
        return AuthenticationResponse(
            token = token,
            userId = user.id ?: throw IllegalStateException("User ID cannot be null"),
            email = user.email,
            name = user.name
        )
    }
}