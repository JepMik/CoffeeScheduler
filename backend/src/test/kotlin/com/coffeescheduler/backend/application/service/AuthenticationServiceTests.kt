package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.domain.model.DrinkType
import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.password.PasswordEncoder
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/**
 * Unit tests for Authentication-related UserService functionality
 * These tests focus on password encoding during user creation
 */
class AuthenticationServiceTests {  
    // Mock the output port (driven adapter)
    private val userRepository: UserRepository = mockk()
    private val passwordEncoder: PasswordEncoder = mockk()
    
    // Create the service under test with the mocked repository and password encoder
    private val userService = UserServiceImpl(userRepository, passwordEncoder) 
    @Test
    fun `createUser should encode password and save user with generated ID`() {
        // Given: user to create with plain text password
        val plainPassword = "myPlainPassword123"
        val encodedPassword = "encodedHashedPassword"
        val userToCreate = User(null, "Charlie", "charlie.jpg", setOf(DrinkType.JUICE), "charlie@example.com", plainPassword)
        val userWithEncodedPassword = userToCreate.copy(passwordHash = encodedPassword)
        val savedUser = User(3L, "Charlie", "charlie.jpg", setOf(DrinkType.JUICE), "charlie@example.com", encodedPassword)
        
        every { passwordEncoder.encode(plainPassword) } returns encodedPassword
        every { userRepository.save(userWithEncodedPassword) } returns savedUser

        // When: creating a user
        val actualUser = userService.createUser(userToCreate)

        // Then: should encode password and return saved user with ID
        assertNotNull(actualUser.id)
        assertEquals(3L, actualUser.id)
        assertEquals("Charlie", actualUser.name)
        assertEquals(encodedPassword, actualUser.passwordHash)
        assertNotEquals(plainPassword, actualUser.passwordHash)
        verify(exactly = 1) { passwordEncoder.encode(plainPassword) }
        verify(exactly = 1) { userRepository.save(userWithEncodedPassword) }
    }

    @Test
    fun `deleteUser should call repository delete`() {
        // Given: repository delete method exists
        every { userRepository.deleteById(1L) } returns Unit

        // When: deleting a user
        userService.deleteUser(1L)

        // Then: should call repository delete once
        verify(exactly = 1) { userRepository.deleteById(1L) }
    }

    @Test
    fun `createUser should handle user with empty likes`() {
        // Given: user with no drink preferences
        val plainPassword = "password"
        val encodedPassword = "encodedPassword"
        val userToCreate = User(null, "Dave", "dave.jpg", emptySet(), "dave@example.com", plainPassword)
        val userWithEncodedPassword = userToCreate.copy(passwordHash = encodedPassword)
        val savedUser = User(4L, "Dave", "dave.jpg", emptySet(), "dave@example.com", encodedPassword)
        
        every { passwordEncoder.encode(plainPassword) } returns encodedPassword
        every { userRepository.save(userWithEncodedPassword) } returns savedUser

        // When: creating a user
        val actualUser = userService.createUser(userToCreate)

        // Then: should save successfully
        assertEquals(4L, actualUser.id)
        assertEquals(emptySet(), actualUser.likes)
        assertEquals(encodedPassword, actualUser.passwordHash)
        verify(exactly = 1) { passwordEncoder.encode(plainPassword) }
        verify(exactly = 1) { userRepository.save(userWithEncodedPassword) }
    }

    @Test
    fun `createUser should always encode password even if it looks encoded`() {
        // Given: user with a password that might look already encoded
        val inputPassword = "alreadyLooksEncoded123"
        val freshlyEncodedPassword = "freshEncodedHash"
        val userToCreate = User(null, "Eve", "eve.jpg", setOf(DrinkType.TEA), "eve@example.com", inputPassword)
        val userWithEncodedPassword = userToCreate.copy(passwordHash = freshlyEncodedPassword)
        val savedUser = User(5L, "Eve", "eve.jpg", setOf(DrinkType.TEA), "eve@example.com", freshlyEncodedPassword)
        
        every { passwordEncoder.encode(inputPassword) } returns freshlyEncodedPassword
        every { userRepository.save(userWithEncodedPassword) } returns savedUser

        // When: creating a user
        val actualUser = userService.createUser(userToCreate)

        // Then: should encode password regardless of input format
        assertEquals(freshlyEncodedPassword, actualUser.passwordHash)
        verify(exactly = 1) { passwordEncoder.encode(inputPassword) }
        verify(exactly = 1) { userRepository.save(userWithEncodedPassword) }
    }

    @Test
    fun `createUser should encode different passwords differently`() {
        // Given: two users with different passwords
        val password1 = "password1"
        val password2 = "password2"
        val encodedPassword1 = "encodedHash1"
        val encodedPassword2 = "encodedHash2"
        
        val user1 = User(null, "User1", "user1.jpg", emptySet(), "user1@example.com", password1)
        val user2 = User(null, "User2", "user2.jpg", emptySet(), "user2@example.com", password2)
        
        val userWithEncoded1 = user1.copy(passwordHash = encodedPassword1)
        val userWithEncoded2 = user2.copy(passwordHash = encodedPassword2)
        
        val savedUser1 = User(1L, "User1", "user1.jpg", emptySet(), "user1@example.com", encodedPassword1)
        val savedUser2 = User(2L, "User2", "user2.jpg", emptySet(), "user2@example.com", encodedPassword2)
        
        every { passwordEncoder.encode(password1) } returns encodedPassword1
        every { passwordEncoder.encode(password2) } returns encodedPassword2
        every { userRepository.save(userWithEncoded1) } returns savedUser1
        every { userRepository.save(userWithEncoded2) } returns savedUser2

        // When: creating both users
        val actualUser1 = userService.createUser(user1)
        val actualUser2 = userService.createUser(user2)

        // Then: passwords should be encoded differently
        assertNotEquals(actualUser1.passwordHash, actualUser2.passwordHash)
        assertEquals(encodedPassword1, actualUser1.passwordHash)
        assertEquals(encodedPassword2, actualUser2.passwordHash)
    }
}
