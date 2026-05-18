package com.example.pharmaapp.model

data class MedicineDetailResponse(
    val success: Boolean,
    val message: String,
    val results: MedicineDetailResult
)

data class MedicineDetailResult(
    val medicine: CoreMedicine,
    val pharmacyMedicine: PharmacyMedicineDetails
)

data class CoreMedicine(
    val _id: String,
    val name: String,
    val brandName: String,
    val genericName: String,
    val type: String,
    val strength: String,
    val uniqueId: String,
    val barcode: String,
    val image: List<String>,
    val isPrescriptionRequired: Boolean,
    val isRestricted: Boolean,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

data class PharmacyMedicineDetails(
    val _id: String,
    val price: Int,
    val status: String
)