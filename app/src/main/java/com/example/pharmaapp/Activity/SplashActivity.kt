package com.example.pharmaapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.pharmaapp.Activity.DocumentStatusActivity
import com.example.pharmaapp.Activity.DocumentUploadActivity
import com.example.pharmaapp.Activity.SignInActivity
import com.example.pharmaapp.Activity.SetPasswordActivity
import com.example.pharmaapp.model.DocumentStatusResponse
import com.example.pharmaapp.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val sessionManager = SessionManager(this)

        Handler(Looper.getMainLooper()).postDelayed({
            val mainToken = sessionManager.getToken()
            val tempToken = sessionManager.getTempToken()

            when {
                // CASE 1: Main Token hai (User Login hai) -> Server se Status check karo 🚀
                !mainToken.isNullOrEmpty() -> {
                    checkVerificationStatusFromServer()
                }

                // CASE 2: Sirf Temp Token hai -> Password Set pe bhejo
                !tempToken.isNullOrEmpty() -> {
                    val intent = Intent(this, SetPasswordActivity::class.java)
                    intent.putExtra("tempToken", tempToken)
                    startActivity(intent)
                    finish()
                }


                else -> {
                    startActivity(Intent(this, SignInActivity::class.java))
                    finish()
                }
            }
        }, 2000)
    }

    private fun checkVerificationStatusFromServer() {
        ApiClient.getClient(this).getDocumentStatus().enqueue(object : Callback<DocumentStatusResponse> {
            override fun onResponse(call: Call<DocumentStatusResponse>, response: Response<DocumentStatusResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    val results = response.body()?.results


                    if (results?.isDocsVerified == true && results.isVerified == true) {
                        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    } else {

                        startActivity(Intent(this@SplashActivity, DocumentStatusActivity::class.java))
                    }
                } else {

                    startActivity(Intent(this@SplashActivity, DocumentStatusActivity::class.java))
                }
                finish()
            }

            override fun onFailure(call: Call<DocumentStatusResponse>, t: Throwable) {

                startActivity(Intent(this@SplashActivity, DocumentStatusActivity::class.java))
                finish()
            }
        })
    }
}