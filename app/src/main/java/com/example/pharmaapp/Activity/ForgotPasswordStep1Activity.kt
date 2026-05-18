package com.example.pharmaapp.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.databinding.ActivityForgotPasswordStep1Binding
import com.example.pharmaapp.model.ForgotPasswordRequest
import com.example.pharmaapp.model.ForgotPasswordResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordStep1Activity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordStep1Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordStep1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSendCode.setOnClickListener {
            val mobileInput = binding.etMobile.text.toString().trim()

            if (mobileInput.length == 10) {
                sendResetCode(mobileInput)
            } else {
                Toast.makeText(this, "Please enter 10-digit number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendResetCode(mobileNumber: String) {
        binding.btnSendCode.isEnabled = false
        binding.btnSendCode.text = "Sending..."

        // AB SAHI KEYS BHEJ RAHE HAIN
        val request = ForgotPasswordRequest(
            identifier = mobileNumber,
            countryCode = "91"
        )

        ApiClient.getClient(this).forgotPasswordRequest(request).enqueue(object : Callback<ForgotPasswordResponse> {
            override fun onResponse(call: Call<ForgotPasswordResponse>, response: Response<ForgotPasswordResponse>) {
                binding.btnSendCode.isEnabled = true
                binding.btnSendCode.text = "Send Reset Code"

                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.success) {
                        Log.d("FORGOT_API", "otpId: ${res.results.otpId}")
                        Toast.makeText(this@ForgotPasswordStep1Activity, res.message, Toast.LENGTH_SHORT).show()

                        // Agle step par data transfer
                        val intent = Intent(this@ForgotPasswordStep1Activity, ForgotPasswordStep2Activity::class.java)
                        intent.putExtra("otpId", res.results.otpId)
                        intent.putExtra("mobile", mobileNumber)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@ForgotPasswordStep1Activity, res.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMsg = response.errorBody()?.string()
                    Log.e("FORGOT_API", "Server Error: $errorMsg")
                    Toast.makeText(this@ForgotPasswordStep1Activity, "User not found or Invalid details", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ForgotPasswordResponse>, t: Throwable) {
                binding.btnSendCode.isEnabled = true
                binding.btnSendCode.text = "Send Reset Code"
                Toast.makeText(this@ForgotPasswordStep1Activity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}