package com.example.pharmaapp.model

import com.google.gson.annotations.SerializedName

// ✅ Added @SerializedName to guarantee exact JSON keys mapping
data class VerifySignUpOtpRequest(
    @SerializedName("mobileOtpId")
    val mobileOtpId: String,

    @SerializedName("otpMobile")
    val otpMobile: String
)

data class VerifySignUpOtpResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    // ✅ Made results nullable (?) because on 422 error, results might be missing from JSON
    @SerializedName("results")
    val results: SignUpOtpResults?
)

data class SignUpOtpResults(
    @SerializedName("tempToken")
    val tempToken: String?,

    @SerializedName("nextStep")
    val nextStep: String?
)