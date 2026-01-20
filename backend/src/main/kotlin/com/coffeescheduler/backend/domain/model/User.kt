// Package declaration
package com.coffeescheduler.backend.domain.model

/**
 * DOMAIN MODEL (Core/Business Logic Layer)
 * @property id Unique identifier (nullable for new users not yet persisted)
 * @property name User's display name
 * @property img Avatar URL
 * @property likes Set of drink types the user prefers
 */
data class User(
    val id: Long? = null,
    val name: String,
    val img: String,
    val likes: Set<DrinkType> = emptySet(),
    val email: String,
    val passwordHash: String? = null,
)
