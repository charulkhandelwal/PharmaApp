package com.example.pharmaapp.model

data class OrderListResponse(
    val success: Boolean,
    val message: String,
    val results: List<OrderListResult>
)

data class OrderListResult(
    val data: List<OrderData>,
    val totalSubOrders: Int,
    val pendingCount: Int,
    val paymentPendingCount: Int,
    val completedCount: Int,
    val totalDocs: Int,
    val page: Int,
    val pageSize: Int
)

data class OrderData(
    val _id: String,
    val userId: String,
    val totalAmount: Int,
    val payableAmount: Int,
    val paidAmount: Int,
    val status: String,
    val subOrders: SubOrders,
    val createdAt: String,
    val user: OrderUser
)

data class SubOrders(
    val _id: String,
    val totalAmount: Int,
    val status: String,
    val items: List<OrderItem>,
    val createdAt: String,
    val prescription: List<Any>
)

data class OrderItem(
    val _id: String,
    val quantity: Int,
    val price: Int,
    val status: String,
    val medicine: OrderMedicine
)

data class OrderMedicine(
    val _id: String,
    val name: String,
    val image: List<Any>
)

data class OrderUser(
    val _id: String,
    val fullName: String,
    val mobile: String,
    val email: String
)