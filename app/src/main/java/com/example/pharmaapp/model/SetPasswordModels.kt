package com.example.pharmaapp.model

data class SetPasswordRequest(
    val password: String,
    val confirmPassword: String
)

data class SetPasswordResponse(
    val success: Boolean,
    val message: String,
    val results: SetPasswordResults
)

data class SetPasswordResults(
    val token: String,
    val refreshToken: String
)