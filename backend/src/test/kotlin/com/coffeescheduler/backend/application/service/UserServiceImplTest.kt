package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.domain.model.DrinkType
import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.security.crypto.password.PasswordEncoder
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for UserServiceImpl
 */
class UserServiceImplTest {

    // Mock the output port (driven adapter)
    private val userRepository: UserRepository = mockk()
    private val passwordEncoder: PasswordEncoder = mockk()
    
    // Create the service under test with the mocked repository and password encoder
    private val userService = UserServiceImpl(userRepository, passwordEncoder)

    @Test
    fun `getAllUsers should return all users from repository`() {
        // Given: repository returns a list of users
        val expectedUsers = listOf(
            User(1L, "Alice", "alice.jpg", setOf(DrinkType.COFFEE, DrinkType.TEA), "alice@example.com", "hashedPassword1"),
            User(2L, "Bob", "bob.jpg", setOf(DrinkType.COFFEE), "bob@example.com", "hashedPassword2")
        )
        every { userRepository.findAll() } returns expectedUsers

        // When: getting all users
        val actualUsers = userService.getAllUsers()

        // Then: should return the expected users and call repository once
        assertEquals(expectedUsers, actualUsers)
        verify(exactly = 1) { userRepository.findAll() }
    }

    @Test
    fun `getAllUsers should return empty list when no users exist`() {
        // Given: repository returns empty list
        every { userRepository.findAll() } returns emptyList()

        // When: getting all users
        val actualUsers = userService.getAllUsers()

        // Then: should return empty list
        assertEquals(emptyList(), actualUsers)
        verify(exactly = 1) { userRepository.findAll() }
    }

    @Test
    fun `getUserById should return user when found`() {
        // Given: repository finds a user
        val expectedUser = User(1L, "Alice", "alice.jpg", setOf(DrinkType.COFFEE), "alice@example.com", "hashedPassword")
        every { userRepository.findById(1L) } returns expectedUser

        // When: getting user by ID
        val actualUser = userService.getUserById(1L)

        // Then: should return the user
        assertNotNull(actualUser)
        assertEquals(expectedUser, actualUser)
        verify(exactly = 1) { userRepository.findById(1L) }
    }

    @Test
    fun `getUserById should return null when user not found`() {
        // Given: repository returns null
        every { userRepository.findById(99L) } returns null

        // When: getting non-existent user
        val actualUser = userService.getUserById(99L)

        // Then: should return null
        assertNull(actualUser)
        verify(exactly = 1) { userRepository.findById(99L) }
    }
}
