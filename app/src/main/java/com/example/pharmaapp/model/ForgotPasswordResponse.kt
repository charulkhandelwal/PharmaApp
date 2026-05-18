package com.example.pharmaapp.model

import com.google.gson.annotations.SerializedName

// 1. Request Model (Jo hum bhej rahe hain)
data class ForgotPasswordRequest(
    @SerializedName("identifier")
    val identifier: String,     // Isme mobile number jayega

    @SerializedName("countryCode")
    val countryCode: String = "91" // Isme "91" jayega
)

// 2. Response Model (Jo server se aa raha hai)
data class ForgotPasswordResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("results")
    val results: ForgotResults
)

// 3. Results Model
data class ForgotResults(
    @SerializedName("otpId")
    val otpId: String
)