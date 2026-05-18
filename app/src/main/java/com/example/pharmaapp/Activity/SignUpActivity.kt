package com.example.pharmaapp.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.RegisterRequest
import com.example.pharmaapp.model.RegisterResponse
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignUpActivity : AppCompatActivity() {

    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilSpeciality: TextInputLayout
    private lateinit var containerMobileInput: LinearLayout
    private lateinit var tilMobileInput: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var btnRegister: Button

    private var registerMode = "mobile"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val toggleGroup = findViewById<MaterialButtonToggleGroup>(R.id.registerToggleGroup)
        tilFullName = findViewById(R.id.tilFullName)
        tilSpeciality = findViewById(R.id.tilSpeciality)
        containerMobileInput = findViewById(R.id.containerMobileInput)
        tilMobileInput = findViewById(R.id.tilMobileInput)
        tilEmail = findViewById(R.id.tilEmail)
        btnRegister = findViewById(R.id.btnRegister)
        val tvBackToLogin = findViewById<TextView>(R.id.btnBackToLogin)

        setupLoginText(tvBackToLogin)

        toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnRegMobile) {
                    registerMode = "mobile"
                    containerMobileInput.visibility = View.VISIBLE
                    tilEmail.visibility = View.GONE
                    btnRegister.text = "Register & Send OTP"
                } else if (checkedId == R.id.btnRegEmail) {
                    registerMode = "email"
                    containerMobileInput.visibility = View.GONE
                    tilEmail.visibility = View.VISIBLE
                    btnRegister.text = "Register with Email"
                }
            }
        }

        btnRegister.setOnClickListener {
            val name = tilFullName.editText?.text.toString().trim()
            val speciality = tilSpeciality.editText?.text.toString().trim()

            if (name.isEmpty()) {
                tilFullName.error = "Enter Full Name"
                return@setOnClickListener
            } else {
                tilFullName.error = null
            }

            if (speciality.isEmpty()) {
                tilSpeciality.error = "Enter Speciality"
                return@setOnClickListener
            } else {
                tilSpeciality.error = null
            }

            if (registerMode == "mobile") {
                val mobile = tilMobileInput.editText?.text.toString().trim()
                if (mobile.isEmpty() || mobile.length < 10) {
                    tilMobileInput.error = "Enter a valid 10-digit mobile number"
                    return@setOnClickListener
                } else {
                    tilMobileInput.error = null
                }

                val request = RegisterRequest(
                    fullName = name,
                    speciality = speciality,
                    type = "mobile",
                    countryCode = "91",
                    mobile = mobile
                )
                callRegisterApi(request, mobile)

            } else {
                val email = tilEmail.editText?.text.toString().trim()
                if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.error = "Enter a valid email address"
                    return@setOnClickListener
                } else {
                    tilEmail.error = null
                }

                val request = RegisterRequest(
                    fullName = name,
                    speciality = speciality,
                    type = "email",
                    email = email
                )
                callRegisterApi(request, email)
            }
        }
    }
    private fun callRegisterApi(request: RegisterRequest, identifier: String) {
        btnRegister.isEnabled = false
        btnRegister.text = "Registering..."

        // ✅ Ye line logcat me JSON print karegi jo hum bhej rahe hain
        android.util.Log.d("REG_DEBUG", "Bheja gaya Data: $request")

        ApiClient.getClient(this).registerPharmacy(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {

                btnRegister.isEnabled = true
                btnRegister.text = if (registerMode == "mobile") "Register & Send OTP" else "Register with Email"

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    if (data.success) {
                        Toast.makeText(this@SignUpActivity, data.message, Toast.LENGTH_SHORT).show()

                        val otpId = data.results?.mobileOtpId

                        if (!otpId.isNullOrEmpty()) {
                            val intent = Intent(this@SignUpActivity, OtpActivity::class.java)
                            intent.putExtra("mobile", identifier)
                            intent.putExtra("otpId", otpId)
                            intent.putExtra("source", "signup")
                            startActivity(intent)
                            finish()
                        } else {
                            finish()
                        }
                    } else {
                        Toast.makeText(this@SignUpActivity, data.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // 🔥 ASLI JADOO YAHAN HAI 🔥
                    // Ye response ki body se error nikalega jo server ne bheja hai (e.g. "Mobile already exists")
                    val errorString = response.errorBody()?.string() ?: "Unknown Error"

                    android.util.Log.e("REG_DEBUG", "Server Ne Reject Kiya! Code: ${response.code()} | Reason: $errorString")

                    // Screen par Toast aayega jisme exact error likha hoga
                    Toast.makeText(this@SignUpActivity, "API Error: $errorString", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                btnRegister.isEnabled = true
                btnRegister.text = if (registerMode == "mobile") "Register & Send OTP" else "Register with Email"
                Toast.makeText(this@SignUpActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupLoginText(textView: TextView) {
        val fullText = "Already have an account? Login here"
        val spannableString = SpannableString(fullText)

        val greySpan = ForegroundColorSpan(Color.parseColor("#6B7280"))
        spannableString.setSpan(greySpan, 0, 25, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                finish()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.parseColor("#0D9488")
                ds.isUnderlineText = false
                ds.isFakeBoldText = true
            }
        }

        spannableString.setSpan(clickableSpan, 25, fullText.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        textView.text = spannableString
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.highlightColor = Color.TRANSPARENT
    }
}