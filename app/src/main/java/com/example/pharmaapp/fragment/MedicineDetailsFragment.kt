package com.example.pharmaapp.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.pharmaapp.databinding.FragmentMedicineDetailsBinding
import com.example.pharmaapp.model.MedicineDetailResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MedicineDetailsFragment : Fragment() {

    private var _binding: FragmentMedicineDetailsBinding? = null
    private val binding get() = _binding!!

    private var targetMedicineId: String? = null

    companion object {
        fun newInstance(id: String): MedicineDetailsFragment {
            val fragment = MedicineDetailsFragment()
            val args = Bundle()
            args.putString("MED_ID", id)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetMedicineId = arguments?.getString("MED_ID")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicineDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        if (targetMedicineId != null) {
            fetchDetails(targetMedicineId!!)
        } else {
            Toast.makeText(context, "Invalid ID", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchDetails(id: String) {
        ApiClient.getClient(requireContext()).getMedicineDetails(id).enqueue(object : Callback<MedicineDetailResponse> {
            override fun onResponse(call: Call<MedicineDetailResponse>, response: Response<MedicineDetailResponse>) {
                if (_binding == null) return

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!.results
                    val coreMed = result.medicine
                    val pharmaMed = result.pharmacyMedicine

                    binding.tvDetailName.text = coreMed.name
                    binding.tvDetailBrand.text = coreMed.brandName
                    binding.tvDetailPrice.text = "₹${pharmaMed.price}"

                    binding.tvGeneric.text = coreMed.genericName
                    binding.tvType.text = coreMed.type
                    binding.tvStrength.text = coreMed.strength
                    binding.tvDetailStatus.text = pharmaMed.status.uppercase()

                    if (coreMed.image.isNotEmpty()) {
                        Glide.with(requireContext())
                            .load(coreMed.image[0])
                            .into(binding.ivDetailImg)
                    }
                } else {
                    Log.e("DETAIL_API", "Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<MedicineDetailResponse>, t: Throwable) {
                if (_binding == null) return
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}