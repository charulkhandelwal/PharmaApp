package com.example.pharmaapp.model

import com.google.gson.annotations.SerializedName

data class DocumentUploadResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("results")
    val results: DocumentResultsData?
)

data class DocumentResultsData(
    @SerializedName("_id")
    val id: String?,

    @SerializedName("userId")
    val userId: String?,

    @SerializedName("userType")
    val userType: String?,

    @SerializedName("documents")
    val documents: DocumentsList?
)

data class DocumentsList(
    @SerializedName("aadhaar")
    val aadhaar: AadhaarDetails?,

    @SerializedName("licence")
    val licence: SingleDocumentDetails?,

    @SerializedName("photo")
    val photo: SingleDocumentDetails?,

    @SerializedName("degreeCertificate")
    val degreeCertificate: SingleDocumentDetails?,

    @SerializedName("businessReg")
    val businessReg: SingleDocumentDetails?,

    @SerializedName("taxReg")
    val taxReg: SingleDocumentDetails?
)

// Aadhaar mein front aur back dono hote hain
data class AadhaarDetails(
    @SerializedName("status")
    val status: String?,

    @SerializedName("front")
    val front: String?,

    @SerializedName("back")
    val back: String?
)

// Baaki sab mein ek hi image hoti hai (ya sirf pending status hota hai)
data class SingleDocumentDetails(
    @SerializedName("status")
    val status: String?,

    @SerializedName("front")
    val front: String? // Jab pending hota hai toh ye null aata hai, isliye nullable (?) rakha hai
)