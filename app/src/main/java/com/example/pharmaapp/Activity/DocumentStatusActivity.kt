package com.example.pharmaapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.DocumentStatusResponse
import com.example.pharmaapp.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DocumentStatusActivity : AppCompatActivity() {

    private lateinit var imgAadharFront: ImageView
    private lateinit var imgAadharBack: ImageView
    private lateinit var imgLicence: ImageView
    private lateinit var imgDegree: ImageView
    private lateinit var imgPhoto: ImageView
    private lateinit var btnCheckStatus: Button
    private lateinit var sessionManager: SessionManager

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_document_status)

        sessionManager = SessionManager(this)

        // Bind all ImageViews
        imgAadharFront = findViewById(R.id.imgStatusAadhaarFront)
        imgAadharBack = findViewById(R.id.imgStatusAadhaarBack)
        imgLicence = findViewById(R.id.imgStatusLicence)
        imgDegree = findViewById(R.id.imgStatusDegree)
        imgPhoto = findViewById(R.id.imgStatusPhoto)
        btnCheckStatus = findViewById(R.id.btnCheckApproval)

        // Pehle se upload kiya hua data load karo
        fetchInitialData()

        btnCheckStatus.setOnClickListener {
            checkApprovalApi()
        }
    }

    private fun fetchInitialData() {
        ApiClient.getClient(this).getDocumentStatus().enqueue(object : Callback<DocumentStatusResponse> {
            override fun onResponse(call: Call<DocumentStatusResponse>, response: Response<DocumentStatusResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    val docs = response.body()?.results?.documents

                    // 1. Aadhaar Front & Back
                    docs?.aadhaar?.let { aadhaar ->
                        Glide.with(this@DocumentStatusActivity).load(aadhaar.front).placeholder(R.drawable.profile).into(imgAadharFront)
                        Glide.with(this@DocumentStatusActivity).load(aadhaar.back).placeholder(R.drawable.profile).into(imgAadharBack)
                    }

                    // 2. Licence
                    docs?.licence?.front?.let { url ->
                        Glide.with(this@DocumentStatusActivity).load(url).placeholder(R.drawable.profile).into(imgLicence)
                    }

                    // 3. Degree
                    docs?.degreeCertificate?.front?.let { url ->
                        Glide.with(this@DocumentStatusActivity).load(url).placeholder(R.drawable.profile).into(imgDegree)
                    }

                    // 4. Photo
                    docs?.photo?.front?.let { url ->
                        Glide.with(this@DocumentStatusActivity).load(url).placeholder(R.drawable.profile).into(imgPhoto)
                    }
                }
            }

            override fun onFailure(call: Call<DocumentStatusResponse>, t: Throwable) {
                Log.e("STATUS_API", "Error: ${t.message}")
            }
        })
    }

    private fun checkApprovalApi() {
        btnCheckStatus.text = "Verifying..."
        btnCheckStatus.isEnabled = false

        ApiClient.getClient(this).getDocumentStatus().enqueue(object : Callback<DocumentStatusResponse> {
            override fun onResponse(call: Call<DocumentStatusResponse>, response: Response<DocumentStatusResponse>) {
                btnCheckStatus.text = "Check Approval Status"
                btnCheckStatus.isEnabled = true

                if (response.isSuccessful && response.body()?.success == true) {
                    val result = response.body()?.results

                    // Final Logic Check
                    if (result?.isDocsVerified == true && result.isVerified == true) {
                        Toast.makeText(this@DocumentStatusActivity, "Approval Success!", Toast.LENGTH_SHORT).show()

                        sessionManager.setDocsUploaded(true)
                        val intent = Intent(this@DocumentStatusActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@DocumentStatusActivity, "Approval is still pending from admin.", Toast.LENGTH_LONG).show()
                    }
                }
            }

            override fun onFailure(call: Call<DocumentStatusResponse>, t: Throwable) {
                btnCheckStatus.text = "Check Approval Status"
                btnCheckStatus.isEnabled = true
                Toast.makeText(this@DocumentStatusActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}