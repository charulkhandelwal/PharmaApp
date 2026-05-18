package com.example.pharmaapp.model

data class VerifyOtpRequest(
    val mobileOtpId: String,
    val otp: String
)