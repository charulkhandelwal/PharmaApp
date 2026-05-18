// Request Model
data class VerifyForgotOtpRequest(
    val otpId: String,
    val otp: String
)

// Response Model
data class VerifyForgotOtpResponse(
    val success: Boolean,
    val message: String,
    val results: VerifyForgotResults
)

data class VerifyForgotResults(
    val resetToken: String,
    val expiresIn: Int,
    val nextStep: String
)