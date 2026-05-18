package com.example.pharmaapp.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.VerifyOtpRequest
import com.example.pharmaapp.model.VerifyOtpResponse
import com.example.pharmaapp.model.VerifySignUpOtpRequest
import com.example.pharmaapp.model.VerifySignUpOtpResponse
import com.example.pharmaapp.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OtpActivity : AppCompatActivity() {

    lateinit var otp1: EditText
    lateinit var otp2: EditText
    lateinit var otp3: EditText
    lateinit var otp4: EditText
    lateinit var btnVerify: Button
    lateinit var tvTimer: TextView
    lateinit var tvResend: TextView

    private var timer: CountDownTimer? = null
    private var otpId: String = ""
    private var source: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        otpId = intent.getStringExtra("otpId") ?: ""
        source = intent.getStringExtra("source") ?: "login"

        Log.d("OTP_FLOW", "Screen Opened | Source: $source | OTP ID received: $otpId")

        otp1 = findViewById(R.id.otp1)
        otp2 = findViewById(R.id.otp2)
        otp3 = findViewById(R.id.otp3)
        otp4 = findViewById(R.id.otp4)
        btnVerify = findViewById(R.id.btnVerify)
        tvTimer = findViewById(R.id.tvTimer)
        tvResend = findViewById(R.id.tvResend)

        setupOtpInputs()
        startTimer()

        btnVerify.setOnClickListener {
            val otpCode = otp1.text.toString() + otp2.text.toString() + otp3.text.toString() + otp4.text.toString()

            if (otpCode.length == 4) {
                if (source == "signup") {
                    Log.d("OTP_FLOW", "User clicked verify -> Going to verifySignUpOtpApi")
                    verifySignUpOtpApi(otpCode)
                } else {
                    Log.d("OTP_FLOW", "User clicked verify -> Going to verifyLoginOtpApi")
                    verifyLoginOtpApi(otpCode)
                }
            } else {
                Toast.makeText(this, "Enter complete OTP", Toast.LENGTH_SHORT).show()
            }
        }

        tvResend.setOnClickListener {
            if (tvResend.isEnabled) {
                Toast.makeText(this, "OTP Resent", Toast.LENGTH_SHORT).show()
                startTimer()
            }
        }
    }

    // -----------------------------------------------------
    // API CALL: FOR REGISTRATION (SIGN UP)
    // -----------------------------------------------------
    private fun verifySignUpOtpApi(otp: String) {
        val request = VerifySignUpOtpRequest(
            mobileOtpId = otpId,
            otpMobile = otp
        )

        Log.d("OTP_FLOW", "Hitting SignUp API with: mobileOtpId=$otpId, otpMobile=$otp")

        ApiClient.getClient(this).verifySignUpOtp(request).enqueue(object : Callback<VerifySignUpOtpResponse> {
            override fun onResponse(call: Call<VerifySignUpOtpResponse>, response: Response<VerifySignUpOtpResponse>) {

                Log.d("OTP_FLOW", "SignUp API Response Code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    Log.d("OTP_FLOW", "SignUp API Success Response: $data")

                    if (data.success) {
                        Toast.makeText(this@OtpActivity, data.message, Toast.LENGTH_SHORT).show()

                        val tempToken = data.results?.tempToken ?: ""
                        Log.d("OTP_FLOW", "Extracted Temp Token from SignUp: $tempToken")

                        SessionManager(this@OtpActivity).saveTempToken(tempToken)
                        Log.d("OTP_FLOW", "Temp Token saved in SessionManager. Moving to SetPasswordActivity.")

                        val intent = Intent(this@OtpActivity, SetPasswordActivity::class.java)
                        intent.putExtra("tempToken", tempToken)
                        startActivity(intent)
                        finish()
                    } else {
                        Log.w("OTP_FLOW", "SignUp API returned success=false | Message: ${data.message}")
                        Toast.makeText(this@OtpActivity, data.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorStr = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("OTP_FLOW", "SignUp API Failed (e.g. 422) | Error Body: $errorStr")
                    Toast.makeText(this@OtpActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<VerifySignUpOtpResponse>, t: Throwable) {
                Log.e("OTP_FLOW", "SignUp API Network Crash: ${t.message}")
                Toast.makeText(this@OtpActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // -----------------------------------------------------
    private fun verifyLoginOtpApi(otp: String) {
        val request = VerifyOtpRequest(
            mobileOtpId = otpId,
            otp = otp
        )

        Log.d("OTP_FLOW", "Hitting Login API with: mobileOtpId=$otpId, otp=$otp")

        ApiClient.getClient(this).verifyOtp(request).enqueue(object : Callback<VerifyOtpResponse> {
            override fun onResponse(call: Call<VerifyOtpResponse>, response: Response<VerifyOtpResponse>) {

                // 🚀 FIX: response.body() ko 'data' variable mein store karo
                val data = response.body()

                if (response.isSuccessful && data != null) {

                    if (data.success) {
                        val user = data.results // Model ke results se user data nikaalo
                        val receivedToken = user?.token ?: ""

                        if (receivedToken.isNotEmpty()) {
                            SessionManager(this@OtpActivity).saveToken(receivedToken)
                        }

                        Toast.makeText(this@OtpActivity, data.message, Toast.LENGTH_SHORT).show()

                        if (user != null) {
                            // 🚀 Sequential Checks using 'user' object
                            when {
                                // 1. Password set check
                                user.isPasswordSet == false -> {
                                    SessionManager(this@OtpActivity).saveTempToken(receivedToken)
                                    val intent = Intent(this@OtpActivity, SetPasswordActivity::class.java)
                                    intent.putExtra("tempToken", receivedToken)
                                    startActivity(intent)
                                }

                                // 2. Docs verified check -> MainActivity
                                user.isDocsVerified == true && user.isVerified == true -> {
                                    SessionManager(this@OtpActivity).setDocsUploaded(true)
                                    val intent = Intent(this@OtpActivity, com.example.pharmaapp.MainActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                }

                                // 3. Fallback -> DocumentStatusActivity (Pending review)
                                else -> {
                                    val intent = Intent(this@OtpActivity, DocumentStatusActivity::class.java)
                                    startActivity(intent)
                                }
                            }
                            finish()
                        }
                    } else {
                        Toast.makeText(this@OtpActivity, data.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@OtpActivity, "Invalid OTP / Server Error", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                Log.e("OTP_FLOW", "Login API Network Crash: ${t.message}")
                Toast.makeText(this@OtpActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // -----------------------------------------------------
    // TIMER & UI HELPERS
    // -----------------------------------------------------
    private fun startTimer() {
        tvResend.isEnabled = false
        tvResend.setTextColor(Color.parseColor("#A9A9A9"))
        timer?.cancel()

        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                tvTimer.text = "00:${if (seconds < 10) "0$seconds" else seconds}"
            }
            override fun onFinish() {
                tvTimer.text = "00:00"
                tvResend.isEnabled = true
                tvResend.setTextColor(Color.parseColor("#0D9488"))
            }
        }.start()
    }

    private fun setupOtpInputs() {
        otp1.addTextChangedListener(GenericTextWatcher(otp1, otp2))
        otp2.addTextChangedListener(GenericTextWatcher(otp2, otp3))
        otp3.addTextChangedListener(GenericTextWatcher(otp3, otp4))
        otp4.addTextChangedListener(GenericTextWatcher(otp4, null))

        otp2.setOnKeyListener(GenericKeyEvent(otp2, otp1))
        otp3.setOnKeyListener(GenericKeyEvent(otp3, otp2))
        otp4.setOnKeyListener(GenericKeyEvent(otp4, otp3))
    }

    class GenericTextWatcher(private val currentView: EditText, private val nextView: EditText?) : TextWatcher {
        override fun afterTextChanged(s: Editable?) {
            if (s?.length == 1) nextView?.requestFocus()
        }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }

    class GenericKeyEvent(private val currentView: EditText, private val previousView: EditText) : View.OnKeyListener {
        override fun onKey(v: View?, keyCode: Int, event: KeyEvent?): Boolean {
            if (event?.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentView.text.isEmpty()) {
                previousView.requestFocus()
                previousView.text.clear()
                return true
            }
            return false
        }
    }
}