package com.example.pharmaapp.fragment

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.pharmaapp.MainActivity
import com.example.pharmaapp.R
import com.example.pharmaapp.databinding.FragmentProfileBinding
import com.example.pharmaapp.model.ProfileResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var isDataLoaded = false
    private var selectedImgUri: Uri? = null

    private var cameraUri: Uri? = null

    private val pickImageFromGallery = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImgUri = result.data?.data
            binding.ivProfilePic.setImageURI(selectedImgUri)
            setUpdateButtonState(true)
        }
    }

    private val takePhotoFromCamera = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            cameraUri?.let {
                selectedImgUri = it
                binding.ivProfilePic.setImageURI(selectedImgUri)
                setUpdateButtonState(true)
            }
        }
    }

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(requireContext(), "Camera permission is required", Toast.LENGTH_SHORT).show()
            }
        }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpdateButtonState(false)
        fetchProfile()
        setupWatchers()

        binding.fabChangeImg.setOnClickListener {
            showImageSourceDialog()
        }

        binding.btnSaveChanges.setOnClickListener {
            performUpdate()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery", "Cancel")
        AlertDialog.Builder(requireContext()).apply {
            setTitle("Select Image Source")
            setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> openGallery()
                    2 -> dialog.dismiss()
                }
            }
            show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageFromGallery.launch(intent)
    }

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.TITLE, "Profile Picture")
                put(MediaStore.Images.Media.DESCRIPTION, "From the Camera")
            }
            cameraUri = requireContext().contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, cameraUri)
            }
            takePhotoFromCamera.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Unable to open camera", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }


    private fun setUpdateButtonState(enabled: Boolean) {
        binding.btnSaveChanges.isEnabled = enabled
        binding.btnSaveChanges.backgroundTintList = ColorStateList.valueOf(
            if (enabled) Color.parseColor("#14B8A6") else Color.parseColor("#94A3B8")
        )
    }

    private fun fetchProfile() {
        binding.profileProgressBar.visibility = View.VISIBLE
        binding.mainContentLayout.visibility = View.GONE

        ApiClient.getClient(requireContext()).getProfile().enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (!isAdded || _binding == null) return

                binding.profileProgressBar.visibility = View.GONE
                binding.mainContentLayout.visibility = View.VISIBLE

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.results

                    // Populate UI
                    binding.tvProfileName.text = data.name ?: "Pharmacy"
                    binding.tvProfileSpeciality.text = data.speciality ?: "General"
                    binding.tvContact.text = "+${data.countryCode ?: "91"} ${data.mobile ?: ""}"

                    try {
                        val inputF = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                        val outputF = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        binding.tvMemberSince.text = outputF.format(inputF.parse(data.createdAt)!!)
                    } catch (e: Exception) {
                        binding.tvMemberSince.text = "Joined recently"
                    }

                    binding.etPharmacyName.setText(data.name ?: "")
                    binding.etSpeciality.setText(data.speciality ?: "")

                    if (!data.address.isNullOrEmpty()) {
                        val addr = data.address[0]
                        binding.etStreet.setText(addr.line1 ?: "")
                        binding.etCity.setText(addr.city ?: "")
                        binding.etState.setText(addr.state ?: "")
                        binding.etPincode.setText(addr.pincode ?: "")
                    }

                    binding.tvVerifiedBadge.visibility = if (data.isVerified) View.VISIBLE else View.GONE

                    Glide.with(this@ProfileFragment)
                        .load(data.profilePic)
                        .placeholder(R.drawable.profile)
                        .into(binding.ivProfilePic)

                    isDataLoaded = true
                    setUpdateButtonState(false)
                } else {
                    Toast.makeText(context, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                if (!isAdded || _binding == null) return
                binding.profileProgressBar.visibility = View.GONE
                Toast.makeText(context, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun performUpdate() {
        val name = binding.etPharmacyName.text.toString().trim()
        val speciality = binding.etSpeciality.text.toString().trim()
        val street = binding.etStreet.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val state = binding.etState.text.toString().trim()
        val pincode = binding.etPincode.text.toString().trim()

        if (name.isEmpty() || speciality.isEmpty() || street.isEmpty() || city.isEmpty() || state.isEmpty() || pincode.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSaveChanges.text = "Updating..."
        setUpdateButtonState(false)

        val addrJson = JSONArray().put(JSONObject().apply {
            put("line1", street)
            put("city", city)
            put("state", state)
            put("pincode", pincode)
        })

        val plainType = "text/plain".toMediaTypeOrNull()

        val nameReq = name.toRequestBody(plainType)
        val specReq = speciality.toRequestBody(plainType)
        val addrReq = addrJson.toString().toRequestBody(plainType)

        var imgPart: MultipartBody.Part? = null
        selectedImgUri?.let { uri ->
            val file = File(requireContext().cacheDir, "upload_profile.jpg")
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            imgPart = MultipartBody.Part.createFormData("profilePic", file.name, requestFile)
        }

        ApiClient.getClient(requireContext()).updateProfile(nameReq, specReq, addrReq, imgPart)
            .enqueue(object : Callback<ProfileResponse> {
                override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                    if (!isAdded || _binding == null) return

                    binding.btnSaveChanges.text = "SAVE CHANGES"

                    if (response.isSuccessful) {
                        Toast.makeText(context, "Updated Successfully!", Toast.LENGTH_SHORT).show()

                        isDataLoaded = false
                        fetchProfile()

                        (activity as? MainActivity)?.updateNavHeader()
                    } else {
                        Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show()
                        setUpdateButtonState(true)
                    }
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    if (!isAdded || _binding == null) return

                    Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()

                    binding.btnSaveChanges.text = "SAVE CHANGES"
                    setUpdateButtonState(true)
                }
            })
    }

    private fun setupWatchers() {
        val tw = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {
                if (isDataLoaded) setUpdateButtonState(true)
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        binding.etPharmacyName.addTextChangedListener(tw)
        binding.etSpeciality.addTextChangedListener(tw) // Doesn't hurt, but won't trigger since it's disabled
        binding.etStreet.addTextChangedListener(tw)
        binding.etCity.addTextChangedListener(tw)
        binding.etState.addTextChangedListener(tw)
        binding.etPincode.addTextChangedListener(tw)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}