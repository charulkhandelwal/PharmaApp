package com.example.pharmaapp.model

data class MedicineListResponse(
    val success: Boolean,
    val message: String,
    val results: List<MedicineListResult>
)

data class MedicineListResult(
    val data: List<PharmacyMedicineData>,
    val totalDocs: Int,
    val prescriptionRequiredCount: Int,
    val nonPrescriptionCount: Int,
    val page: Int,
    val pageSize: Int
)

data class PharmacyMedicineData(
    val _id: String,
    val price: Int,
    val status: String,
    val medicine: CoreMedicineDetails
)

data class CoreMedicineDetails(
    val _id: String,
    val name: String,
    val brandName: String,
    val genericName: String,
    val type: String,
    val strength: String,
    val isPrescriptionRequired: Boolean,
    val image: List<String>
)