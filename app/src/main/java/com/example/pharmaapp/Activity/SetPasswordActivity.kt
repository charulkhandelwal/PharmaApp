package com.example.pharmaapp.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.SetPasswordRequest
import com.example.pharmaapp.model.SetPasswordResponse
import com.example.pharmaapp.utils.SessionManager
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SetPasswordActivity : AppCompatActivity() {

    private lateinit var etNewPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnComplete: Button
    private lateinit var btnBack: TextView

    // Requirements TextViews
    private lateinit var reqLength: TextView
    private lateinit var reqLower: TextView
    private lateinit var reqUpper: TextView
    private lateinit var reqNumber: TextView
    private lateinit var reqSpecial: TextView

    private lateinit var sessionManager: SessionManager
    private var tempToken: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_password)

        sessionManager = SessionManager(this)

        // Pehle Intent se token nikalne ki koshish karo.
        // Agar Intent me nahi hai (jaise app kill ho gayi thi), toh SessionManager se nikalo
        tempToken = intent.getStringExtra("tempToken") ?: sessionManager.getTempToken() ?: ""

        if (tempToken.isEmpty()) {
            Toast.makeText(this, "Session Expired. Please verify OTP again.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, SignInActivity::class.java)) // Ya SignUp bhej do
            finish()
            return
        }

        initViews()
        setupValidationWatcher()

        btnBack.setOnClickListener {
            finish()
        }

        btnComplete.setOnClickListener {
            val pass = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()

            if (isValidPassword(pass) && pass == confirmPass) {
                callSetPasswordApi(pass, confirmPass)
            } else {
                if (pass != confirmPass) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please meet all password requirements", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun callSetPasswordApi(password: String, confirmPassword: String) {
        btnComplete.isEnabled = false
        btnComplete.text = "Loading..."

        val request = SetPasswordRequest(password, confirmPassword)

        // Bearer token format mein bhejna zaroori hota hai zyadatar APIs mein
        val authHeader = "Bearer $tempToken"

        Log.d("SETPASS_DEBUG", "Calling API with Token: $authHeader")

        ApiClient.getClient(this).setPassword(authHeader, request).enqueue(object : Callback<SetPasswordResponse> {
            override fun onResponse(call: Call<SetPasswordResponse>, response: Response<SetPasswordResponse>) {
                btnComplete.isEnabled = true
                btnComplete.text = "Complete Registration"

                Log.d("SETPASS_DEBUG", "Code: ${response.code()} | Body: ${response.body()} | Err: ${response.errorBody()?.string()}")

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    if (data.success) {
                        Toast.makeText(this@SetPasswordActivity, data.message, Toast.LENGTH_SHORT).show()

                        val finalToken = data.results.token
                        val refreshToken = data.results.refreshToken


                        sessionManager.clearTempToken()
                        sessionManager.saveToken(finalToken)
                        sessionManager.saveRefreshToken(refreshToken)

                        // Yahan se MainActivity ya DocumentUploadActivity par bhejo
                        val intent = Intent(this@SetPasswordActivity, DocumentUploadActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(this@SetPasswordActivity, data.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@SetPasswordActivity, "Failed to set password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<SetPasswordResponse>, t: Throwable) {
                btnComplete.isEnabled = true
                btnComplete.text = "Complete Registration"
                Log.e("SETPASS_DEBUG", "API Error: ${t.message}")
                Toast.makeText(this@SetPasswordActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initViews() {
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnComplete = findViewById(R.id.btnCompleteRegistration)
        btnBack = findViewById(R.id.btnBack)

        reqLength = findViewById(R.id.reqLength)
        reqLower = findViewById(R.id.reqLower)
        reqUpper = findViewById(R.id.reqUpper)
        reqNumber = findViewById(R.id.reqNumber)
        reqSpecial = findViewById(R.id.reqSpecial)
    }

    // Live validation check for premium feel
    private fun setupValidationWatcher() {
        etNewPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val pass = s.toString()

                // Color updates based on requirements matching
                val colorSuccess = Color.parseColor("#0D9488")
                val colorDefault = Color.parseColor("#6B7280")

                reqLength.setTextColor(if (pass.length >= 8) colorSuccess else colorDefault)
                reqLower.setTextColor(if (pass.any { it.isLowerCase() }) colorSuccess else colorDefault)
                reqUpper.setTextColor(if (pass.any { it.isUpperCase() }) colorSuccess else colorDefault)
                reqNumber.setTextColor(if (pass.any { it.isDigit() }) colorSuccess else colorDefault)
                reqSpecial.setTextColor(if (pass.any { !it.isLetterOrDigit() }) colorSuccess else colorDefault)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun isValidPassword(password: String): Boolean {
        if (password.length < 8) return false
        if (!password.any { it.isLowerCase() }) return false
        if (!password.any { it.isUpperCase() }) return false
        if (!password.any { it.isDigit() }) return false
        if (!password.any { !it.isLetterOrDigit() }) return false
        return true
    }
}