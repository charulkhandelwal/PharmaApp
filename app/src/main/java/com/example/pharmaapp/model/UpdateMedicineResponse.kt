package com.example.pharmaapp.model

data class UpdateMedicineRequest(
    val price: Int,
    val status: String
)

data class UpdateMedicineResponse(
    val success: Boolean,
    val message: String
)