package com.example.pharmaapp.Activity

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.model.DocumentUploadResponse
import com.example.pharmaapp.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DocumentUploadActivity : AppCompatActivity() {

    private lateinit var viewFlipperDocs: ViewFlipper
    private lateinit var tvStepTitle: TextView
    private lateinit var uploadProgressBar: ProgressBar
    private lateinit var btnBack: TextView
    private lateinit var btnNext: Button
    private lateinit var sessionManager: SessionManager

    // Icons
    private lateinit var iconStep1: ImageView
    private lateinit var iconStep2: ImageView
    private lateinit var iconStep3: ImageView
    private lateinit var iconStep4: ImageView

    // ImageViews inside boxes to show preview
    private lateinit var imgPreviewAadhaarFront: ImageView
    private lateinit var imgPreviewAadhaarBack: ImageView
    private lateinit var imgPreviewLicence: ImageView
    private lateinit var imgPreviewDegree: ImageView
    private lateinit var imgPreviewPhoto: ImageView

    private var currentStep = 0 // 0=Aadhaar, 1=Licence, 2=Degree, 3=Photo

    // Variables to hold selected URIs
    private var uriAadhaarFront: Uri? = null
    private var uriAadhaarBack: Uri? = null
    private var uriLicence: Uri? = null
    private var uriDegree: Uri? = null
    private var uriPhoto: Uri? = null

    private var currentSelectionType = ""
    private var cameraUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_document_upload)
        sessionManager = SessionManager(this)

        initViews()
        setupClickListeners()
        updateUIForStep()
    }

    private fun initViews() {
        viewFlipperDocs = findViewById(R.id.viewFlipperDocs)
        tvStepTitle = findViewById(R.id.tvStepTitle)
        uploadProgressBar = findViewById(R.id.uploadProgressBar)
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)

        iconStep1 = findViewById(R.id.iconStep1)
        iconStep2 = findViewById(R.id.iconStep2)
        iconStep3 = findViewById(R.id.iconStep3)
        iconStep4 = findViewById(R.id.iconStep4)

        imgPreviewAadhaarFront = findViewById(R.id.imgPreviewAadhaarFront)
        imgPreviewAadhaarBack = findViewById(R.id.imgPreviewAadhaarBack)
        imgPreviewLicence = findViewById(R.id.imgPreviewLicence)
        imgPreviewDegree = findViewById(R.id.imgPreviewDegree)
        imgPreviewPhoto = findViewById(R.id.imgPreviewPhoto)

        findViewById<FrameLayout>(R.id.btnUploadAadhaarFront).setOnClickListener { showImageSourceDialog("aadhaar_front") }
        findViewById<FrameLayout>(R.id.btnUploadAadhaarBack).setOnClickListener { showImageSourceDialog("aadhaar_back") }
        findViewById<FrameLayout>(R.id.btnUploadLicence).setOnClickListener { showImageSourceDialog("licence") }
        findViewById<FrameLayout>(R.id.btnUploadDegree).setOnClickListener { showImageSourceDialog("degreeCertificate") }
        findViewById<FrameLayout>(R.id.btnUploadPhoto).setOnClickListener { showImageSourceDialog("photo") }
    }

    private fun setupClickListeners() {
        btnNext.setOnClickListener {
            uploadDocumentBasedOnStep()
        }

        btnBack.setOnClickListener {
            if (currentStep > 0) {
                currentStep--
                viewFlipperDocs.showPrevious()
                updateUIForStep()
            }
        }
    }

    private fun uploadDocumentBasedOnStep() {
        val rawToken = sessionManager.getToken()
        if (rawToken.isNullOrEmpty()) {
            Toast.makeText(this, "Session Expired!", Toast.LENGTH_SHORT).show()
            return
        }

        val apiDocTypeStr = when (currentStep) {
            0 -> "aadhaar"
            1 -> "licence"
            2 -> "degreeCertificate"
            3 -> "photo"
            else -> ""
        }

        val partsList = ArrayList<MultipartBody.Part>()

        // Add docType
        partsList.add(MultipartBody.Part.createFormData("docType", apiDocTypeStr))
        when (currentStep) {
            0 -> {
                getMultipartFromUri(uriAadhaarFront, "aadharFront", "aadhaar_f.jpg")?.let { partsList.add(it) }
                getMultipartFromUri(uriAadhaarBack, "aadharBack", "aadhaar_b.jpg")?.let { partsList.add(it) }
            }
            1 -> {
                getMultipartFromUri(uriLicence, "licence", "licence.jpg")?.let { partsList.add(it) }
            }
            2 -> {
                getMultipartFromUri(uriDegree, "degreeCertificate", "degree.jpg")?.let { partsList.add(it) }
            }
            3 -> {
                getMultipartFromUri(uriPhoto, "photo", "photo.jpg")?.let { partsList.add(it) }
            }
        }

        if (partsList.size < 2) {
            Toast.makeText(this, "Please select image first", Toast.LENGTH_SHORT).show()
            return
        }

        setLoadingState(true)

        // Ensure you remove this hardcoded token for production!
        Log.e("token","eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJfaWQiOiI2OWZjMTQyMjRkNGU4ZjQxZGFmNWM3ZjciLCJyb2xlIjoicGhhcm1hY3kiLCJzdGF0dXMiOiJhY3RpdmUiLCJpYXQiOjE3NzgxMjc5MzQsImV4cCI6MTc3ODkxNDQ3OX0.lQ0YBZvG5tDkasqLjjXEBfGEvGq5w0KedjfEyWXojfJSRTLQWIpIona_ElaQqMOpSIYjN6TUICuLQMHl1CI8Vg" )
        Log.e("doc request type", apiDocTypeStr)

        ApiClient.getClient(this).uploadDocument(partsList).enqueue(object : Callback<DocumentUploadResponse> {
            override fun onResponse(
                call: Call<DocumentUploadResponse>,
                response: Response<DocumentUploadResponse>
            ) {
                setLoadingState(false)
                if (response.isSuccessful && response.body()?.success == true) {
                    if (currentStep == 3) {
                        sessionManager.setDocsUploaded(true)
                        // Verify your DocumentStatusActivity is correct here
                        startActivity(Intent(this@DocumentUploadActivity, DocumentStatusActivity::class.java))
                        finish()
                    } else {
                        moveToNextStep()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("UPLOAD_API1", "Code: ${response.code()} | Body: $errorBody")
                    Toast.makeText(
                        this@DocumentUploadActivity,
                        "Upload Failed: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<DocumentUploadResponse>, t: Throwable) {
                setLoadingState(false)
                Log.e("UPLOAD_API2", "Crash: ${t.message}")
            }
        })
    }

    private fun getMultipartFromUri(
        uri: Uri?,
        paramName: String,
        fileName: String
    ): MultipartBody.Part? {
        if (uri == null) return null
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes() ?: return null
            inputStream.close()
            val reqFile = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull(), 0, bytes.size)
            MultipartBody.Part.createFormData(paramName, fileName, reqFile)
        } catch (e: Exception) {
            null
        }
    }

    private fun moveToNextStep() {
        currentStep++
        viewFlipperDocs.showNext()
        updateUIForStep()
    }

    private fun setLoadingState(isLoading: Boolean) {
        btnNext.isEnabled = !isLoading
        btnNext.text =
            if (isLoading) "UPLOADING..." else if (currentStep == 3) "FINISH →" else "UPLOAD & CONTINUE →"
    }

    private fun updateUIForStep() {
        val colorTeal = Color.parseColor("#0D9488")
        val colorGrey = Color.parseColor("#9CA3AF")

        btnBack.visibility = if (currentStep == 0) View.INVISIBLE else View.VISIBLE

        val icons = listOf(iconStep1, iconStep2, iconStep3, iconStep4)
        icons.forEach { it.setColorFilter(colorGrey) }

        when (currentStep) {
            0 -> {
                tvStepTitle.text = "Step 1 of 4: Aadhaar Card"
                uploadProgressBar.progress = 25
                iconStep1.setColorFilter(colorTeal)
            }
            1 -> {
                tvStepTitle.text = "Step 2 of 4: Pharmacy Licence"
                uploadProgressBar.progress = 50
                iconStep1.setImageResource(R.drawable.ic_check_circle)
                iconStep1.clearColorFilter()
                iconStep2.setColorFilter(colorTeal)
            }
            2 -> {
                tvStepTitle.text = "Step 3 of 4: Degree Certificate"
                uploadProgressBar.progress = 75
                iconStep2.setImageResource(R.drawable.ic_check_circle)
                iconStep2.clearColorFilter()
                iconStep3.setColorFilter(colorTeal)
            }
            3 -> {
                tvStepTitle.text = "Step 4 of 4: Professional Photo"
                uploadProgressBar.progress = 100
                iconStep3.setImageResource(R.drawable.ic_check_circle)
                iconStep3.clearColorFilter()
                iconStep4.setColorFilter(colorTeal)
            }
        }
        checkIfNextEnabled()
    }

    private fun checkIfNextEnabled() {
        val isReady = when (currentStep) {
            0 -> (uriAadhaarFront != null && uriAadhaarBack != null)
            1 -> (uriLicence != null)
            2 -> (uriDegree != null)
            3 -> (uriPhoto != null)
            else -> false
        }
        btnNext.isEnabled = isReady
        btnNext.setBackgroundColor(if (isReady) Color.parseColor("#0D9488") else Color.parseColor("#9CA3AF"))
    }

    // ---------------------------------------------------------
    // MODERN CAMERA AND GALLERY LOGIC (THE FIX)
    // ---------------------------------------------------------
    private fun showImageSourceDialog(type: String) {
        currentSelectionType = type
        val options = arrayOf("Take Photo", "Choose from Gallery", "Cancel")
        AlertDialog.Builder(this).apply {
            setTitle("Select Image Source")
            setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> galleryLauncher.launch("image/*")
                    2 -> dialog.dismiss()
                }
            }
            show()
        }
    }

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
            }
        }

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            // This safely asks for permission and triggers the launcher above
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.TITLE, "New Picture")
                put(MediaStore.Images.Media.DESCRIPTION, "From the Camera")
            }
            cameraUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, cameraUri)
            }
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open camera", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) cameraUri?.let { processSelectedUri(it) }
        }

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { processSelectedUri(it) }
        }

    private fun processSelectedUri(uri: Uri) {
        when (currentSelectionType) {
            "aadhaar_front" -> {
                uriAadhaarFront = uri
                imgPreviewAadhaarFront.setImageURI(uri)
                imgPreviewAadhaarFront.visibility = View.VISIBLE
                findViewById<View>(R.id.placeholderAadhaarFront).visibility = View.GONE
            }
            "aadhaar_back" -> {
                uriAadhaarBack = uri
                imgPreviewAadhaarBack.setImageURI(uri)
                imgPreviewAadhaarBack.visibility = View.VISIBLE
                findViewById<View>(R.id.placeholderAadhaarBack).visibility = View.GONE
            }
            "licence" -> {
                uriLicence = uri
                imgPreviewLicence.setImageURI(uri)
                imgPreviewLicence.visibility = View.VISIBLE
                findViewById<View>(R.id.placeholderLicence).visibility = View.GONE
            }
            "degreeCertificate" -> {
                uriDegree = uri
                imgPreviewDegree.setImageURI(uri)
                imgPreviewDegree.visibility = View.VISIBLE
                findViewById<View>(R.id.placeholderDegree).visibility = View.GONE
            }
            "photo" -> {
                uriPhoto = uri
                imgPreviewPhoto.setImageURI(uri)
                imgPreviewPhoto.visibility = View.VISIBLE
                findViewById<View>(R.id.placeholderPhoto).visibility = View.GONE
            }
        }
        checkIfNextEnabled()
    }
}