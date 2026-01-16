package com.coffeescheduler.backend.adapter.input.rest

import com.coffeescheduler.backend.application.port.input.UserService
import com.coffeescheduler.backend.domain.model.User
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * INPUT ADAPTER / REST CONTROLLER (Driver Adapter)
 *
 * Key Principles:
 * - Depends on INPUT PORT (UserService interface), NOT implementation
 * - Handles HTTP-specific concerns (status codes, request/response mapping)
 * - Translates between HTTP and domain language
 * - Replaceable: Could swap for GraphQL, gRPC, CLI without touching core
 * 
 * @property userService Injected INPUT PORT
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = ["http://localhost:5173"])  // Allow frontend access
class UserController(
    private val userService: UserService  
) {
    
    @GetMapping
    fun getAllUsers(): List<User> {
        return userService.getAllUsers()
    }
    
    @GetMapping("/{id}")
    fun getUserById(@PathVariable id: Long): ResponseEntity<User> {
        return userService.getUserById(id)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()
    }
    
    @PostMapping
    fun createUser(@RequestBody user: User): ResponseEntity<User> {
        val created = userService.createUser(user)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }
    
    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        userService.deleteUser(id)
        return ResponseEntity.noContent().build()
    }
}