package com.example.pharmaapp.model
import com.example.pharmaapp.model.DocumentsList

data class DocumentStatusResponse(
    val success: Boolean,
    val message: String,
    val results: StatusResults?
)

data class StatusResults(
    val documents: DocumentsList?,
    val isDocsVerified: Boolean, // 🚀 Ye check karna hai
    val isVerified: Boolean      // 🚀 Ye bhi true hona chahiye
)