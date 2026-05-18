package com.example.pharmaapp.fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.pharmaapp.databinding.BottomSheetEditMedicineBinding
import com.example.pharmaapp.model.PharmacyMedicineData
import com.example.pharmaapp.model.UpdateMedicineRequest
import com.example.pharmaapp.model.UpdateMedicineResponse
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditMedicineBottomSheet(
    private val onUpdateSuccess: () -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetEditMedicineBinding? = null
    private val binding get() = _binding!!
    private var pharmacyMedicineId: String = ""
    private var currentStatus: String = "active"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetEditMedicineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        arguments?.let {
            pharmacyMedicineId = it.getString("ID") ?: ""
            val price = it.getInt("PRICE", 0)
            currentStatus = it.getString("STATUS") ?: "active"

            val name = it.getString("NAME") ?: ""
            val brand = it.getString("BRAND") ?: ""
            val generic = it.getString("GENERIC") ?: ""
            val type = it.getString("TYPE") ?: ""
            val strength = it.getString("STRENGTH") ?: ""
            val isReq = it.getBoolean("PRESCRIPTION", false)
            val imgUrl = it.getString("IMAGE") ?: ""


            binding.etMedicineName.setText(name)
            binding.etBrandName.setText(brand)
            binding.etGenericName.setText(generic)
            binding.etType.setText(type)
            binding.etStrength.setText(strength)
            binding.etPrice.setText(price.toString())
            binding.etStatus.setText(if(currentStatus.lowercase() == "active") "Active (Available)" else "Inactive")
            binding.cbPrescription.isChecked = isReq

            if (imgUrl.isNotEmpty()) {
                Glide.with(requireContext()).load(imgUrl).into(binding.ivMedicineDetail)
            }
        }

        binding.ivClose.setOnClickListener { dismiss() }
        binding.btnCancel.setOnClickListener { dismiss() }


        binding.btnUpdatePrice.setOnClickListener {
            val newPriceStr = binding.etPrice.text.toString().trim()
            if (newPriceStr.isEmpty()) {
                binding.etPrice.error = "Price cannot be empty"
                return@setOnClickListener
            }

            val newPrice = newPriceStr.toIntOrNull()
            if (newPrice == null || newPrice < 0) {
                binding.etPrice.error = "Enter a valid price"
                return@setOnClickListener
            }

            updatePriceInApi(newPrice)
        }
    }

    private fun updatePriceInApi(newPrice: Int) {
        binding.btnUpdatePrice.isEnabled = false
        binding.btnUpdatePrice.text = "Updating..."

        val request = UpdateMedicineRequest(price = newPrice, status = currentStatus)

        ApiClient.getClient(requireContext()).updateMedicine(pharmacyMedicineId, request)
            .enqueue(object : Callback<UpdateMedicineResponse> {
                override fun onResponse(call: Call<UpdateMedicineResponse>, response: Response<UpdateMedicineResponse>) {
                    if (isAdded) {
                        binding.btnUpdatePrice.isEnabled = true
                        binding.btnUpdatePrice.text = "Update Price"
                    }

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(requireContext(), "Price updated successfully", Toast.LENGTH_SHORT).show()
                        onUpdateSuccess()
                        dismiss()
                    } else {
                        Toast.makeText(requireContext(), "Failed to update price", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<UpdateMedicineResponse>, t: Throwable) {
                    if (isAdded) {
                        binding.btnUpdatePrice.isEnabled = true
                        binding.btnUpdatePrice.text = "Update Price"
                    }
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(data: PharmacyMedicineData, onSuccess: () -> Unit): EditMedicineBottomSheet {
            val fragment = EditMedicineBottomSheet(onSuccess)

            val bundle = Bundle().apply {
                putString("ID", data._id) // API ke liye Mapping ID
                putInt("PRICE", data.price)
                putString("STATUS", data.status)
                putString("NAME", data.medicine.name)
                putString("BRAND", data.medicine.brandName)
                putString("GENERIC", data.medicine.genericName)
                putString("TYPE", data.medicine.type)
                putString("STRENGTH", data.medicine.strength)
                putBoolean("PRESCRIPTION", data.medicine.isPrescriptionRequired)
                putString("IMAGE", if (data.medicine.image.isNotEmpty()) data.medicine.image[0] else "")
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}