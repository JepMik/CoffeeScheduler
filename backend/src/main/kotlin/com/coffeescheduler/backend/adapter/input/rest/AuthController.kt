package com.coffeescheduler.backend.adapter.input.rest

import com.coffeescheduler.backend.application.service.AuthenticationService
import com.coffeescheduler.backend.domain.model.User
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["http://localhost:5173"])
class AuthController(
    private val authenticationService: AuthenticationService
){
    @PostMapping("/login")
    fun login(@RequestBody request: AuthenticationRequest): ResponseEntity<AuthenticationResponse> {
        val response = authenticationService.authenticate(request.email, request.password)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/logout")
    fun logout(): ResponseEntity<Void> {
        // JWT is stateless - logout is typically handled client-side by removing the token
        return ResponseEntity.noContent().build()
    }
    
    @PostMapping("/register")
    fun register(@RequestBody user: User): ResponseEntity<User> {
        val registeredUser = authenticationService.register(user)
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser)
    }
}
