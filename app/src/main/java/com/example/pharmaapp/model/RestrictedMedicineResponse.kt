package com.example.pharmaapp.model

data class RestrictedMedicineResponse(
    val success: Boolean,
    val message: String,
    val results: List<RestrictedMedicineResult>
)

data class RestrictedMedicineResult(
    val data: List<RestrictedMedicineItem>,
    val totalMedicines: Int,
    val totalDocs: Int,
    val page: Int,
    val pageSize: Int
)

data class RestrictedMedicineItem(
    val _id: String,
    val name: String,
    val brandName: String,
    val genericName: String,
    val type: String,
    val strength: String,
    val image: List<String>,
    val isPrescriptionRequired: Boolean,
    val isRestricted: Boolean,
    val status: String,
    val isAdd: Boolean // ✅ Determines "Added" or "Not Added" state
)