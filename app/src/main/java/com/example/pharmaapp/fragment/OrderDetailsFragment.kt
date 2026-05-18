package com.example.pharmaapp.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.pharmaapp.adapter.InnerMedicineAdapter
import com.example.pharmaapp.databinding.FragmentOrderDetailsBinding
import com.example.pharmaapp.model.OrderDetailResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderDetailsFragment : Fragment() {

    private var _binding: FragmentOrderDetailsBinding? = null
    private val binding get() = _binding!!

    private var orderId: String? = null

    companion object {
        fun newInstance(id: String): OrderDetailsFragment {
            val fragment = OrderDetailsFragment()
            val args = Bundle()
            args.putString("ORDER_ID", id)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        orderId = arguments?.getString("ORDER_ID")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.llBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.rvInnerMedicines.layoutManager = LinearLayoutManager(requireContext())

        if (orderId != null) {
            fetchDetails(orderId!!)
        } else {
            Toast.makeText(context, "Invalid Order ID", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchDetails(id: String) {

        binding.progressBar.visibility = View.VISIBLE
        binding.llDataContainer.visibility = View.GONE

        ApiClient.getClient(requireContext()).getOrderDetails(id).enqueue(object : Callback<OrderDetailResponse> {
            override fun onResponse(call: Call<OrderDetailResponse>, response: Response<OrderDetailResponse>) {
                if (_binding == null) return


                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null && response.body()!!.results != null) {

                    binding.llDataContainer.visibility = View.VISIBLE

                    val data = response.body()!!.results!!


                    binding.tvPaymentStatus.text = data.status?.uppercase() ?: "N/A"
                    binding.tvPaymentMode.text = "MODE: ${data.paymentMode?.uppercase() ?: "N/A"}"
                    binding.tvProcessStatus.text = "Order ${data.status?.capitalize() ?: "Processing"}"
                    binding.tvFinalAmount.text = "₹${data.totalAmount ?: 0}"


                    if (!data.prescription.isNullOrEmpty() && data.prescription[0].isNotBlank()) {
                        binding.cvPrescription.visibility = View.VISIBLE
                        Glide.with(requireContext())
                            .load(data.prescription[0])
                            .into(binding.ivPrescription)
                    } else {
                        binding.cvPrescription.visibility = View.GONE
                    }


                    if (!data.items.isNullOrEmpty()) {
                        val innerAdapter = InnerMedicineAdapter(data.items)
                        binding.rvInnerMedicines.adapter = innerAdapter
                    }

                } else {
                    Log.e("DETAIL_API", "Failed Code: ${response.code()}")
                    Toast.makeText(context, "Failed to load details", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderDetailResponse>, t: Throwable) {
                if (_binding == null) return


                binding.progressBar.visibility = View.GONE

                Log.e("DETAIL_API", "Network Failure: ${t.message}")
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}