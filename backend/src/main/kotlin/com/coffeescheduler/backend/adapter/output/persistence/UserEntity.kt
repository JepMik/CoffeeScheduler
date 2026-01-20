package com.coffeescheduler.backend.adapter.output.persistence

import jakarta.persistence.*

@Entity
@Table(name = "users")
data class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val name: String,

    @Column(nullable = false)
    val img: String,

    @ElementCollection
    @CollectionTable(name = "user_drinks", joinColumns = [JoinColumn(name = "user_id")])
    @Column(name = "drink_type")
    val likes: Set<String> = emptySet(),

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(nullable = true)
    val passwordHash: String? = null
)