package com.coffeescheduler.backend.adapter.input.rest

data class AuthenticationRequest(
    val email: String,
    val password: String
)