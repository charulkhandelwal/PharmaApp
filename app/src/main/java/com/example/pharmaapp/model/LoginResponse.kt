package com.example.pharmaapp.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val results: Results
)

data class Results(
    val otpId: String,
    val loginMode: String
)