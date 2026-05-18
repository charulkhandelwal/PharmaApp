package com.example.pharmaapp.model

data class OrderDetailResponse(
    val success: Boolean,
    val message: String,
    val results: OrderDetailResult
)

data class OrderDetailResult(
    val _id: String,
    val parentOrderId: String,
    val paymentMode: String,
    val status: String,
    val totalAmount: Int,
    val createdAt: String,
    val items: List<OrderDetailItem>,
    val userName: String,
    val userMobile: String,
    val pharmacyName: String,
    val prescription: List<String>
)

data class OrderDetailItem(
    val _id: String,
    val medicineId: String,
    val quantity: Int,
    val price: Int,
    val status: String,
    val medicine: CoreMedicine // Pehle se bani hui hai
)