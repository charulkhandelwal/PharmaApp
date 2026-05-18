package com.example.pharmaapp.fragment

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.adapter.RestrictedMedicineAdapter
import com.example.pharmaapp.databinding.FragmentRestrictedBinding
import com.example.pharmaapp.model.AddSellListRequest
import com.example.pharmaapp.model.AddSellListResponse
import com.example.pharmaapp.model.RestrictedMedicineItem
import com.example.pharmaapp.model.RestrictedMedicineResponse
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RestrictedFragment : Fragment() {

    private var _binding: FragmentRestrictedBinding? = null
    private val binding get() = _binding!!

    private lateinit var listAdapter: RestrictedMedicineAdapter

    private var currentPage = 1
    private val pageSize = 10
    private var isLoading = false
    private var isLastPage = false

    private var currentKeyword = ""
    private var isPrescriptionRequired: Boolean? = null
    private var currentType: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRestrictedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        setupRecyclerView()


        fetchRestrictedList(currentPage)


        binding.tvRefresh.setOnClickListener {
            resetAndFetch()
        }

        binding.tvClearFilters.setOnClickListener {
            binding.etSearch.setText("")
            binding.spinnerPrescription.setSelection(0)
            binding.spinnerType.setSelection(0)
            currentKeyword = ""
            isPrescriptionRequired = null
            currentType = null
            resetAndFetch()
        }


        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length >= 3 || query.isEmpty()) {
                    currentKeyword = query
                    resetAndFetch()
                }
            }
        })
    }

    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvRestrictedList.layoutManager = layoutManager

        listAdapter = RestrictedMedicineAdapter(ArrayList()) { clickedMedicine ->
            if (!clickedMedicine.isAdd) {
                showAddSellListDialog(clickedMedicine)
            } else {
                Toast.makeText(requireContext(), "Already Added to Sell List", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvRestrictedList.adapter = listAdapter

        binding.rvRestrictedList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 0) {
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()

                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                            currentPage++
                            fetchRestrictedList(currentPage)
                        }
                    }
                }
            }
        })
    }

    private fun setupSpinners() {

        val rxOptions = arrayOf("Prescription: All", "Required", "Not Required")
        val rxAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, rxOptions)
        binding.spinnerPrescription.adapter = rxAdapter

        binding.spinnerPrescription.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                isPrescriptionRequired = when (position) {
                    1 -> true
                    2 -> false
                    else -> null
                }
                if (view != null) resetAndFetch()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val typeOptions = arrayOf("Type: All", "Tablet", "Syrup", "Injection", "Capsule")
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, typeOptions)
        binding.spinnerType.adapter = typeAdapter

        binding.spinnerType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentType = if (position > 0) typeOptions[position].lowercase() else null
                if (view != null) resetAndFetch()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun resetAndFetch() {
        currentPage = 1
        isLastPage = false

        listAdapter = RestrictedMedicineAdapter(ArrayList()) { clickedMedicine ->
            if (!clickedMedicine.isAdd) {
                showAddSellListDialog(clickedMedicine)
            } else {
                Toast.makeText(requireContext(), "Already Added to Sell List", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvRestrictedList.adapter = listAdapter
        fetchRestrictedList(currentPage)
    }

    private fun showAddSellListDialog(medicine: RestrictedMedicineItem) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_sell_list)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val tvName = dialog.findViewById<TextView>(R.id.tvDialogMedName)
        val tvBrand = dialog.findViewById<TextView>(R.id.tvDialogBrand)
        val tvGeneric = dialog.findViewById<TextView>(R.id.tvDialogGeneric)
        val etPrice = dialog.findViewById<EditText>(R.id.etSellingPrice)
        val btnCancel = dialog.findViewById<MaterialButton>(R.id.btnCancel)
        val btnAdd = dialog.findViewById<MaterialButton>(R.id.btnAddToList)
        val ivClose = dialog.findViewById<ImageView>(R.id.ivClose)

        tvName.text = medicine.name
        tvBrand.text = medicine.brandName
        tvGeneric.text = medicine.genericName

        ivClose.setOnClickListener { dialog.dismiss() }
        btnCancel.setOnClickListener { dialog.dismiss() }

        btnAdd.setOnClickListener {
            val priceStr = etPrice.text.toString().trim()
            if (priceStr.isEmpty()) {
                etPrice.error = "Please enter price"
                return@setOnClickListener
            }


            val priceInt = priceStr.toIntOrNull()
            if (priceInt == null) {
                etPrice.error = "Price is too large or invalid"
                return@setOnClickListener
            }

            dialog.dismiss()


            addMedicineToSellList(medicine._id, priceInt)
        }

        dialog.show()
    }

    private fun addMedicineToSellList(medicineId: String, price: Int) {
        isLoading = true
        binding.progressBar.visibility = View.VISIBLE

        val request = AddSellListRequest(price)

        ApiClient.getClient(requireContext()).addToSellList(medicineId, request).enqueue(object : Callback<AddSellListResponse> {
            override fun onResponse(call: Call<AddSellListResponse>, response: Response<AddSellListResponse>) {
                if (_binding == null) return

                isLoading = false
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val msg = response.body()!!.message
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

                    resetAndFetch()
                } else {
                    Toast.makeText(requireContext(), "Failed to add medicine", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AddSellListResponse>, t: Throwable) {
                if (_binding == null) return
                isLoading = false
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchRestrictedList(page: Int) {
        isLoading = true
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getClient(requireContext()).getRestrictedMedicines(
            page, pageSize, currentKeyword, true, isPrescriptionRequired, currentType
        ).enqueue(object : Callback<RestrictedMedicineResponse> {
            override fun onResponse(call: Call<RestrictedMedicineResponse>, response: Response<RestrictedMedicineResponse>) {
                if (_binding == null) return
                isLoading = false
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val results = response.body()!!.results
                    if (results.isNotEmpty() && results[0].data.isNotEmpty()) {
                        val list = results[0].data
                        listAdapter.addData(list)

                        if (listAdapter.itemCount >= results[0].totalDocs) {
                            isLastPage = true
                        }
                    } else {
                        isLastPage = true
                        if (page == 1) Toast.makeText(requireContext(), "No medicines found", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<RestrictedMedicineResponse>, t: Throwable) {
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