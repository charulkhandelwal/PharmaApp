package com.example.pharmaapp.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.LoginRequest
import com.example.pharmaapp.model.LoginResponse
import com.example.pharmaapp.utils.SessionManager
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignInActivity : AppCompatActivity() {

    private lateinit var tilMobileInput: TextInputLayout
    private lateinit var tilEmailInput: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tvForgotPassword: TextView
    private lateinit var btnMainAction: Button
    private var otpId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val sessionManager = SessionManager(this)
        val token = sessionManager.getToken()


        if (!token.isNullOrEmpty()) {

            val intent = Intent(this, MainActivity::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }


        setContentView(R.layout.activity_sign_in)

        val toggleUserMode = findViewById<MaterialButtonToggleGroup>(R.id.toggleUserMode)
        val toggleAuthMode = findViewById<MaterialButtonToggleGroup>(R.id.toggleAuthMode)

        tilEmailInput = findViewById(R.id.tilEmailInput)
        tilMobileInput = findViewById(R.id.tilMobileInput)
        tilPassword = findViewById(R.id.tilPassword)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        btnMainAction = findViewById(R.id.btnMainAction)
        val tvRegisterLink = findViewById<TextView>(R.id.tvRegisterLink)


        toggleUserMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnModeMobile) {
                    tilMobileInput.visibility = View.VISIBLE
                    tilEmailInput.visibility = View.GONE
                } else {
                    tilMobileInput.visibility = View.GONE
                    tilEmailInput.visibility = View.VISIBLE
                }
            }
        }


        toggleAuthMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnModePassword) {
                    tilPassword.visibility = View.VISIBLE
                    tvForgotPassword.visibility = View.VISIBLE
                    btnMainAction.text = "Sign In"
                } else {
                    tilPassword.visibility = View.GONE
                    tvForgotPassword.visibility = View.GONE
                    btnMainAction.text = "Send OTP"
                }
            }
        }


        tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordStep1Activity::class.java)
            startActivity(intent)
        }


        btnMainAction.setOnClickListener {
            val isEmailMode = toggleUserMode.checkedButtonId == R.id.btnModeEmail
            val identifier = if (isEmailMode) tilEmailInput.editText?.text.toString()
            else tilMobileInput.editText?.text.toString()

            if (identifier.isEmpty()) {
                val msg = if (isEmailMode) "Enter Email Address" else "Enter Mobile Number"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (btnMainAction.text.toString() == "Send OTP") {
                sendOtpApi(identifier)
            } else {
                val pass = tilPassword.editText?.text.toString()
                if (pass.isEmpty()) {
                    Toast.makeText(this, "Enter Password", Toast.LENGTH_SHORT).show()
                } else {
                    performPasswordLogin(identifier, pass)
                }
            }
        }

        setupRegisterText(tvRegisterLink)
    }

    private fun sendOtpApi(mobile: String) {
        btnMainAction.isEnabled = false
        btnMainAction.text = "Sending..."

        val request = LoginRequest(identifier = mobile, loginMode = "otp", countryCode = "91")

        ApiClient.getClient(this).sendOtp(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                btnMainAction.isEnabled = true
                btnMainAction.text = "Send OTP"

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    otpId = data.results.otpId

                    val intent = Intent(this@SignInActivity, OtpActivity::class.java)
                    intent.putExtra("mobile", mobile)
                    intent.putExtra("otpId", otpId)
                    startActivity(intent)

                } else {
                    Toast.makeText(this@SignInActivity, "Failed to send OTP", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                btnMainAction.isEnabled = true
                btnMainAction.text = "Send OTP"
                Toast.makeText(this@SignInActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun performPasswordLogin(id: String, pass: String) {
        Toast.makeText(this, "Signing in with password...", Toast.LENGTH_SHORT).show()

    }

    private fun setupRegisterText(textView: TextView) {
        val fullText = "Don't have a pharmacy account? Register Pharmacy"
        val spannableString = SpannableString(fullText)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#6B7280")), 0, 31, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        val clickable = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@SignInActivity, SignUpActivity::class.java))
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.color = Color.parseColor("#0D9488")
                ds.isUnderlineText = false
                ds.isFakeBoldText = true
            }
        }
        spannableString.setSpan(clickable, 31, fullText.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        textView.text = spannableString
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.highlightColor = Color.TRANSPARENT
    }
}