package com.example.pharmaapp.model

import com.google.gson.annotations.SerializedName

// API ko bhejne wala data (Request)
data class RegisterRequest(
    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("speciality")
    val speciality: String,

    @SerializedName("type")
    val type: String, // "mobile" ya "email"

    @SerializedName("countryCode")
    val countryCode: String? = "91",

    @SerializedName("mobile")
    val mobile: String? = null,

    @SerializedName("email")
    val email: String? = null
)

// API se wapas aane wala data (Response)
data class RegisterResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("results")
    val results: RegisterResultData? // Made nullable safe
)

data class RegisterResultData(
    @SerializedName("_id")
    val _id: String?,

    @SerializedName("mobile")
    val mobile: Long?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("speciality")
    val speciality: String?,

    @SerializedName("mobileOtpId")
    val mobileOtpId: String? // Yeh ID hume OtpActivity me bhejni hai
)