package com.example.pharmaapp.model

data class AddSellListRequest(
    val price: Int
)

data class AddSellListResponse(
    val success: Boolean,
    val message: String
)