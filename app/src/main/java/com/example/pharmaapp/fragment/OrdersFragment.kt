package com.example.pharmaapp.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.adapter.OrderListAdapter
import com.example.pharmaapp.databinding.FragmentOrdersBinding
import com.example.pharmaapp.model.OrderListResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private lateinit var orderAdapter: OrderListAdapter

    private var currentPage = 1
    private val pageSize = 10
    private var isLoading = false
    private var isLastPage = false

    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrderList.layoutManager = layoutManager


        setupAdapter()

        fetchOrdersList(currentPage, currentSearchQuery)

        binding.tvRefresh.setOnClickListener {
            resetAndFetchData(binding.etSearch.text.toString().trim())
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length >= 3 || query.isEmpty()) {
                    resetAndFetchData(query)
                }
            }
        })

        binding.rvOrderList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (dy > 0) {
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()

                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                            currentPage++
                            fetchOrdersList(currentPage, currentSearchQuery)
                        }
                    }
                }
            }
        })
    }


    private fun setupAdapter() {
        orderAdapter = OrderListAdapter(ArrayList()) { orderId ->
            val detailFragment = OrderDetailsFragment.newInstance(orderId)
            parentFragmentManager.beginTransaction()
                .replace(R.id.frameContainer, detailFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.rvOrderList.adapter = orderAdapter
    }

    private fun resetAndFetchData(searchQuery: String) {
        currentSearchQuery = searchQuery
        currentPage = 1
        isLastPage = false

        setupAdapter()

        fetchOrdersList(currentPage, currentSearchQuery)
    }

    private fun fetchOrdersList(page: Int, searchQuery: String) {
        isLoading = true
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getClient(requireContext()).getOrdersList(page, pageSize, searchQuery).enqueue(object : Callback<OrderListResponse> {
            override fun onResponse(call: Call<OrderListResponse>, response: Response<OrderListResponse>) {
                if (_binding == null) return

                isLoading = false
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val resultArray = response.body()!!.results

                    if (resultArray.isNotEmpty() && resultArray[0].data.isNotEmpty()) {
                        val orderDataList = resultArray[0].data
                        val totalDocs = resultArray[0].totalDocs

                        orderAdapter.addData(orderDataList)
                        if (orderAdapter.itemCount >= totalDocs) {
                            isLastPage = true
                        }
                    } else {
                        isLastPage = true
                        if (page == 1 && searchQuery.isNotEmpty()) {
                            Toast.makeText(requireContext(), "No matching orders found", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Log.e("ORDERS_API", "Error: ${response.code()}")
                    Toast.makeText(requireContext(), "Failed to load orders", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderListResponse>, t: Throwable) {
                if (_binding == null) return
                isLoading = false
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}