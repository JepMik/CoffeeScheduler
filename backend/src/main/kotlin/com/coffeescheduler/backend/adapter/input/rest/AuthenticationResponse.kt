package com.coffeescheduler.backend.adapter.input.rest

data class AuthenticationResponse(
    val token: String,
    val userId: Long,
    val email: String,
    val name: String
)