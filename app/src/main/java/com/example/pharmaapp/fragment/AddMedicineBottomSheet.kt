package com.example.pharmaapp.fragment

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.pharmaapp.databinding.FragmentAddMedicineBinding
import com.example.pharmaapp.model.AddMedicineResponse
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class AddMedicineBottomSheet(private val onSuccess: () -> Unit) : BottomSheetDialogFragment() {

    private var _binding: FragmentAddMedicineBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.llImagePlaceholder.visibility = View.GONE
            binding.ivSelectedImg.visibility = View.VISIBLE
            binding.ivSelectedImg.setImageURI(uri)
        }
    }

    // 🚀 THE ULTIMATE FIX: Stops the BottomSheet from closing when you scroll up!
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->
                val behavior = BottomSheetBehavior.from(sheet)

                // Set layout params to match_parent height
                val layoutParams = sheet.layoutParams
                layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                sheet.layoutParams = layoutParams

                // Force it to stay expanded
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true

                // 🔥 MOST IMPORTANT: Stop it from hiding when swiping down (scrolling up)
                behavior.isHideable = false

                // Optional: Disable dragging entirely if it still fights with the ScrollView
                behavior.isDraggable = false
            }
        }
        return dialog
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddMedicineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val typeOptions = listOf("tablet", "syrup", "injection", "capsule", "drops")
        binding.spinType.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, typeOptions))

        val statusOptions = listOf("active", "inactive")
        binding.spinStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, statusOptions))

        binding.ivClose.setOnClickListener { dismiss() }
        binding.btnCancel.setOnClickListener { dismiss() }

        binding.cvUploadImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun validateAndSubmit() {
        val name = binding.etName.text.toString().trim()
        val brand = binding.etBrand.text.toString().trim()
        val generic = binding.etGeneric.text.toString().trim()
        val type = binding.spinType.text.toString().trim()
        val strength = binding.etStrength.text.toString().trim()
        val barcode = binding.etBarcode.text.toString().trim()
        val price = binding.etPrice.text.toString().trim()
        val status = binding.spinStatus.text.toString().trim()
        val isPrescription = binding.cbPrescription.isChecked

        if (name.isEmpty() || type.isEmpty() || status.isEmpty() || price.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill mandatory fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSave.isEnabled = false
        binding.btnSave.text = "Saving..."

        val mediaType = "text/plain".toMediaTypeOrNull()
        val nameBody = name.toRequestBody(mediaType)
        val brandBody = brand.toRequestBody(mediaType)
        val genericBody = generic.toRequestBody(mediaType)
        val typeBody = type.toRequestBody(mediaType)
        val strengthBody = strength.toRequestBody(mediaType)
        val barcodeBody = barcode.toRequestBody(mediaType)
        val priceBody = price.toRequestBody(mediaType)
        val statusBody = status.toRequestBody(mediaType)
        val rxBody = isPrescription.toString().toRequestBody(mediaType)

        var imagePart: MultipartBody.Part? = null
        if (selectedImageUri != null) {
            val file = getFileFromUri(selectedImageUri!!)
            if (file != null) {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)
            }
        }

        ApiClient.getClient(requireContext()).addMedicine(
            nameBody, brandBody, genericBody, typeBody, strengthBody, barcodeBody, priceBody, statusBody, rxBody, imagePart
        ).enqueue(object : Callback<AddMedicineResponse> {
            override fun onResponse(call: Call<AddMedicineResponse>, response: Response<AddMedicineResponse>) {
                binding.btnSave.isEnabled = true
                binding.btnSave.text = "Save Medicine"

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Medicine Added!", Toast.LENGTH_SHORT).show()
                    onSuccess()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AddMedicineResponse>, t: Throwable) {
                binding.btnSave.isEnabled = true
                binding.btnSave.text = "Save Medicine"
                Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val tempFile = File(requireContext().cacheDir, "med_img_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(tempFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            tempFile
        } catch (e: Exception) {
            null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}