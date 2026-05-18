package com.example.pharmaapp.model

import java.util.Date

data class VerifyOtpResponse(
    val success: Boolean,
    val message: String,
    val results: UserData
)

data class UserData(
    val _id: String,
    val countryCode: String,
    val mobile: Long,
    val createdAt: String, // Date ko String rakhna better hai API ke liye
    val updatedAt: String,

    val email: String?, // nullable because Object tha
    val isDocsVerified: Boolean,
    val isEmailVerified: Boolean,
    val isMobileVerified: Boolean,
    val isPasswordSet: Boolean,
    val isVerified: Boolean,

    val name: String,
    val profilePic: String?,
    val role: String?,
    val speciality: String?,
    val status: String?,

    val address: List<Address>,

    val token: String,
    val refreshToken: String?
)

data class Address(
    val line1: String?,
    val city: String?,
    val state: String?,
    val pincode: String?
)