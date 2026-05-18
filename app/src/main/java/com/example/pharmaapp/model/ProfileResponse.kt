package com.example.pharmaapp.model

data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val results: ProfileData
)

data class ProfileData(
    val _id: String,
    val countryCode: String,
    val mobile: Long,
    val createdAt: String,
    val isDocsVerified: Boolean,
    val isVerified: Boolean,
    val name: String,
    val profilePic: String,
    val speciality: String,
    val address: List<ProfileAddress>
)

data class ProfileAddress(
    val line1: String,
    val city: String,
    val state: String,
    val pincode: String
)