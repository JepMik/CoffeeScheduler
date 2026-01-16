package com.coffeescheduler.backend.application.service

import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Unit tests for UserServiceImpl
 * 
 * Testing Strategy:
 * - Tests are isolated from external dependencies (database, web layer)
 * - UserRepository is mocked using MockK
 * - Each test focuses on a single behavior/use case
 * - Tests verify both the return values and that correct repository methods are called
 * 
 * This follows the hexagonal architecture testing principle:
 * Test the application layer independently by mocking the output ports (repositories)
 */
class UserServiceImplTest {

    // Mock the output port (driven adapter)
    private val userRepository: UserRepository = mockk()
    
    // Create the service under test with the mocked repository
    private val userService = UserServiceImpl(userRepository)

    @Test
    fun `getAllUsers should return all users from repository`() {
        // Given: repository returns a list of users
        val expectedUsers = listOf(
            User(1L, "Alice", "alice.jpg", setOf("Espresso", "Latte")),
            User(2L, "Bob", "bob.jpg", setOf("Cappuccino"))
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
        val expectedUser = User(1L, "Alice", "alice.jpg", setOf("Espresso"))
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

    @Test
    fun `createUser should save and return user with generated ID`() {
        // Given: user to create and saved user with ID
        val userToCreate = User(null, "Charlie", "charlie.jpg", setOf("Mocha"))
        val savedUser = User(3L, "Charlie", "charlie.jpg", setOf("Mocha"))
        every { userRepository.save(userToCreate) } returns savedUser

        // When: creating a user
        val actualUser = userService.createUser(userToCreate)

        // Then: should return saved user with ID
        assertNotNull(actualUser.id)
        assertEquals(3L, actualUser.id)
        assertEquals("Charlie", actualUser.name)
        verify(exactly = 1) { userRepository.save(userToCreate) }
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
        val userToCreate = User(null, "Dave", "dave.jpg", emptySet())
        val savedUser = User(4L, "Dave", "dave.jpg", emptySet())
        every { userRepository.save(userToCreate) } returns savedUser

        // When: creating a user
        val actualUser = userService.createUser(userToCreate)

        // Then: should save successfully
        assertEquals(4L, actualUser.id)
        assertEquals(emptySet(), actualUser.likes)
        verify(exactly = 1) { userRepository.save(userToCreate) }
    }
}
