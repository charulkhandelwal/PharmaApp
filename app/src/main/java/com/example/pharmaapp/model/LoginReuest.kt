package com.example.pharmaapp.model

data class LoginRequest(
    val identifier: String,    // Mobile number
    val loginMode: String,
    val countryCode: String
)