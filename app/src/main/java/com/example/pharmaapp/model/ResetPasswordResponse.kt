// Request Body
data class ResetPasswordRequest(
    val password: String,
    val confirmPassword: String
)

// Response Body
data class ResetPasswordResponse(
    val success: Boolean,
    val message: String,
    val results: Any? // Kyunki results empty {} aa raha hai screenshot mein
)