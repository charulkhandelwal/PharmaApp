package com.example.pharmaapp.Activity

import VerifyForgotOtpRequest
import VerifyForgotOtpResponse
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordStep2Activity : AppCompatActivity() {

    private lateinit var etOtp1: EditText
    private lateinit var etOtp2: EditText
    private lateinit var etOtp3: EditText
    private lateinit var etOtp4: EditText
    private lateinit var btnVerify: Button

    private var otpId: String? = null
    private var mobile: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password_step2)

        // Step 1 se data receive karein
        otpId = intent.getStringExtra("otpId")
        mobile = intent.getStringExtra("mobile")

        etOtp1 = findViewById(R.id.etOtp1)
        etOtp2 = findViewById(R.id.etOtp2)
        etOtp3 = findViewById(R.id.etOtp3)
        etOtp4 = findViewById(R.id.etOtp4)
        btnVerify = findViewById(R.id.btnVerify)

        setupOtpInputs(etOtp1, etOtp2, etOtp3, etOtp4)

        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }

        btnVerify.setOnClickListener {
            val otpCode = "${etOtp1.text}${etOtp2.text}${etOtp3.text}${etOtp4.text}"

            if (otpCode.length < 4) {
                Toast.makeText(this, "Please enter full 4-digit OTP", Toast.LENGTH_SHORT).show()
            } else {
                verifyOtpApi(otpCode)
            }
        }
    }

    private fun verifyOtpApi(otp: String) {
        if (otpId == null) {
            Toast.makeText(this, "Session expired, please go back", Toast.LENGTH_SHORT).show()
            return
        }

        btnVerify.isEnabled = false
        btnVerify.text = "Verifying..."

        val request = VerifyForgotOtpRequest(otpId!!, otp)

        ApiClient.getClient(this).verifyForgotOtp(request).enqueue(object : Callback<VerifyForgotOtpResponse> {
            override fun onResponse(call: Call<VerifyForgotOtpResponse>, response: Response<VerifyForgotOtpResponse>) {
                btnVerify.isEnabled = true
                btnVerify.text = "Verify & Proceed"

                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.success) {
                        val resetToken = res.results.resetToken

                        Toast.makeText(this@ForgotPasswordStep2Activity, res.message, Toast.LENGTH_SHORT).show()

                        // Step 3 par resetToken le kar jayein
                        val intent = Intent(this@ForgotPasswordStep2Activity, ForgotPasswordStep3Activity::class.java)
                        intent.putExtra("resetToken", resetToken)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@ForgotPasswordStep2Activity, res.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ForgotPasswordStep2Activity, "Invalid OTP, try again", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<VerifyForgotOtpResponse>, t: Throwable) {
                btnVerify.isEnabled = true
                btnVerify.text = "Verify & Proceed"
                Toast.makeText(this@ForgotPasswordStep2Activity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupOtpInputs(vararg editTexts: EditText) {
        for (i in editTexts.indices) {
            val currentBox = editTexts[i]
            val nextBox = if (i < editTexts.size - 1) editTexts[i + 1] else null
            val prevBox = if (i > 0) editTexts[i - 1] else null

            currentBox.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1) {
                        nextBox?.requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            currentBox.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentBox.text.isEmpty()) {
                    prevBox?.requestFocus()
                    true
                } else {
                    false
                }
            }
        }
    }
}