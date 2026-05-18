package com.example.pharmaapp.Activity

import ResetPasswordRequest
import ResetPasswordResponse
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.R
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordStep3Activity : AppCompatActivity() {

    private lateinit var etPass: TextInputEditText
    private lateinit var etConfirmPass: TextInputEditText
    private lateinit var btnUpdate: Button
    private var resetToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password_step3)

        // Step 2 se token receive karein
        resetToken = intent.getStringExtra("resetToken")

        etPass = findViewById(R.id.etNewPassword)
        etConfirmPass = findViewById(R.id.etConfirmPassword)
        btnUpdate = findViewById(R.id.btnUpdatePass)

        findViewById<TextView>(R.id.tvBack2).setOnClickListener { finish() }

        btnUpdate.setOnClickListener {
            val pass = etPass.text.toString().trim()
            val confirmPass = etConfirmPass.text.toString().trim()

            if (pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 8) {
                Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            updatePasswordApi(pass, confirmPass)
        }
    }

    private fun updatePasswordApi(pass: String, confirmPass: String) {
        if (resetToken == null) {
            Toast.makeText(this, "Session Expired", Toast.LENGTH_SHORT).show()
            return
        }

        btnUpdate.isEnabled = false
        btnUpdate.text = "Updating..."

        val request = ResetPasswordRequest(pass, confirmPass)

        // Token ko Bearer format mein bhej rahe hain
        val authToken = "Bearer $resetToken"

        ApiClient.getClient(this).resetPassword(authToken, request).enqueue(object : Callback<ResetPasswordResponse> {
            override fun onResponse(call: Call<ResetPasswordResponse>, response: Response<ResetPasswordResponse>) {
                btnUpdate.isEnabled = true
                btnUpdate.text = "Update Password"

                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!
                    if (res.success) {
                        Toast.makeText(this@ForgotPasswordStep3Activity, "Password Updated Successfully!", Toast.LENGTH_LONG).show()

                        // Sab clear karke login screen par bhej dein
                        val intent = Intent(this@ForgotPasswordStep3Activity, SignInActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@ForgotPasswordStep3Activity, res.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("RESET_API", "Error: ${response.errorBody()?.string()}")
                    Toast.makeText(this@ForgotPasswordStep3Activity, "Reset Link Expired", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResetPasswordResponse>, t: Throwable) {
                btnUpdate.isEnabled = true
                btnUpdate.text = "Update Password"
                Toast.makeText(this@ForgotPasswordStep3Activity, "Connection Error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}