package com.example.pharmaapp.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pharmaapp.adapter.OrderAdapter
import com.example.pharmaapp.adapter.TopMedicineAdapter
import com.example.pharmaapp.databinding.FragmentDashboardBinding
import com.example.pharmaapp.model.DashboardResponse
import com.example.pharmaapp.model.DashboardResult
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.rvTopMedicines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentOrders.layoutManager = LinearLayoutManager(requireContext())

        loadDashboardData()
    }

    private fun loadDashboardData() {
        Log.d("PHARMA_API", "Fetching dashboard data...")


        binding.progressBar.visibility = View.VISIBLE
        binding.contentLayout.visibility = View.GONE
        binding.layoutNoData.visibility = View.GONE

        ApiClient.getClient(requireContext()).getDashboard().enqueue(object : Callback<DashboardResponse> {
            override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                if (_binding == null) return


                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val dashboardData = response.body()?.results

                    if (dashboardData == null || (dashboardData.recentOrders.isEmpty() && dashboardData.summary.totalOrders == 0)) {
                        showNoDataView(true)
                    } else {

                        updateUI(dashboardData)
                        showNoDataView(false)
                    }
                    Log.d("PHARMA_API", "Dashboard fully loaded!")
                } else {
                    Log.e("PHARMA_API", "API Error: Code ${response.code()}")
                    showNoDataView(true)
                }
            }

            override fun onFailure(call: Call<DashboardResponse>, t: Throwable) {
                if (_binding == null) return
                binding.progressBar.visibility = View.GONE
                Log.e("PHARMA_API", "Network Fail: ${t.message}")
                showNoDataView(true)
                Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: DashboardResult) {
        val summary = data.summary

        binding.tvRevenue.text = "₹${summary.totalRevenue}"
        binding.tvTotalOrders.text = summary.totalOrders.toString()
        binding.tvStatusPending.text = summary.pendingOrders.toString()
        binding.tvStatusCompleted.text = summary.completedOrders.toString()
        binding.tvStatusCancelled.text = summary.cancelledOrders.toString()
        binding.tvStatusConfirmed.text = summary.confirmedOrders.toString()
        binding.tvStatusPayPending.text = summary.paymentPendingOrders.toString()

        val paidCount = data.statusSummary.find { it._id == "paid" }?.count ?: 0
        binding.tvStatusPaid.text = paidCount.toString()

        if (data.topSellingMedicines.isNotEmpty()) {
            binding.rvTopMedicines.adapter = TopMedicineAdapter(data.topSellingMedicines)
        }

        if (data.recentOrders.isNotEmpty()) {
            binding.rvRecentOrders.adapter = OrderAdapter(data.recentOrders)
        }
    }

    private fun showNoDataView(isEmpty: Boolean) {
        if (isEmpty) {
            binding.contentLayout.visibility = View.GONE
            binding.layoutNoData.visibility = View.VISIBLE
        } else {
            binding.contentLayout.visibility = View.VISIBLE
            binding.layoutNoData.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}