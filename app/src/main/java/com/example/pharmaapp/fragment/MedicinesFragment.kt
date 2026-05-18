package com.example.pharmaapp.fragment



import android.app.AlertDialog

import android.os.Bundle

import android.util.Log

import android.view.LayoutInflater

import android.view.View

import android.view.ViewGroup

import android.widget.ArrayAdapter

import android.widget.Toast

import androidx.fragment.app.Fragment

import androidx.recyclerview.widget.LinearLayoutManager

import com.example.pharmaapp.R

import com.example.pharmaapp.adapter.MedicineListAdapter

import com.example.pharmaapp.databinding.FragmentMedicinesBinding

import com.example.pharmaapp.model.DeleteMedicineResponse

import com.example.pharmaapp.model.MedicineListResponse

import com.example.pharmaapp.model.PharmacyMedicineData

import retrofit2.Call

import retrofit2.Callback

import retrofit2.Response



class MedicinesFragment : Fragment() {



    private var _binding: FragmentMedicinesBinding? = null

    private val binding get() = _binding!!



    private lateinit var medicineAdapter: MedicineListAdapter

    private var allMedicinesList = ArrayList<PharmacyMedicineData>()



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {

        _binding = FragmentMedicinesBinding.inflate(inflater, container, false)

        return binding.root

    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)



        setupRecyclerView()

        setupFilters()

        fetchMedicines()



        binding.ivRefresh.setOnClickListener { resetAndFetchData() }

        binding.btnAddMedicine.setOnClickListener {

            AddMedicineBottomSheet { resetAndFetchData() }.show(parentFragmentManager, "AddMedicine")

        }

    }



    private fun setupFilters() {

// Prescription Filter Dropdown

        val prescriptionOptions = arrayOf("Show All", "Prescription Required", "No Prescription")

        val pAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, prescriptionOptions)

        binding.filterPrescription.setAdapter(pAdapter)

        binding.filterPrescription.setText(prescriptionOptions[0], false)



// Status Filter Dropdown

        val statusOptions = arrayOf("All Status", "Active", "Inactive")

        val sAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)

        binding.filterStatus.setAdapter(sAdapter)

        binding.filterStatus.setText(statusOptions[0], false)



// Listener for changes

        binding.filterPrescription.setOnItemClickListener { _, _, _, _ -> applyFilters() }

        binding.filterStatus.setOnItemClickListener { _, _, _, _ -> applyFilters() }

    }



    private fun applyFilters() {

        val selectedP = binding.filterPrescription.text.toString()

        val selectedS = binding.filterStatus.text.toString()



        var filteredList = allMedicinesList



// Filter by Prescription

        if (selectedP != "Show All") {

            filteredList = filteredList.filter {

                if (selectedP == "Prescription Required") it.medicine.isPrescriptionRequired

                else !it.medicine.isPrescriptionRequired

            } as ArrayList<PharmacyMedicineData>

        }



// Filter by Status

        if (selectedS != "All Status") {

            filteredList = filteredList.filter {

                it.status.equals(selectedS, ignoreCase = true)

            } as ArrayList<PharmacyMedicineData>

        }



        medicineAdapter.updateList(filteredList)

        binding.tvTotalRecords.text = "Total Records: ${filteredList.size}"

    }



    private fun setupRecyclerView() {

        medicineAdapter = MedicineListAdapter(ArrayList(),

            onViewClick = { id ->

                parentFragmentManager.beginTransaction()

                    .replace(R.id.frameContainer, MedicineDetailsFragment.newInstance(id))

                    .addToBackStack(null).commit()

            },

            onEditClick = { data ->

                EditMedicineBottomSheet.newInstance(data) { resetAndFetchData() }.show(parentFragmentManager, "Edit")

            },

            onDeleteClick = { id -> showDeleteConfirmation(id) }

        )

        binding.rvMedicineList.layoutManager = LinearLayoutManager(requireContext())

        binding.rvMedicineList.adapter = medicineAdapter

    }



    private fun fetchMedicines() {

        binding.progressBar.visibility = View.VISIBLE

// Note: Filters usually server-side hote hain, but yahan maine client-side logic diya hai full list ke liye.

        ApiClient.getClient(requireContext()).getMedicinesList(1, 100).enqueue(object : Callback<MedicineListResponse> {

            override fun onResponse(call: Call<MedicineListResponse>, response: Response<MedicineListResponse>) {

                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {

                    val data = response.body()!!.results[0].data

                    allMedicinesList.clear()

                    allMedicinesList.addAll(data)

                    applyFilters() // Initially display data

                }

            }

            override fun onFailure(call: Call<MedicineListResponse>, t: Throwable) {

                binding.progressBar.visibility = View.GONE

                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()

            }

        })

    }



    private fun resetAndFetchData() {

        binding.filterPrescription.setText("Show All", false)

        binding.filterStatus.setText("All Status", false)

        fetchMedicines()

    }



    private fun showDeleteConfirmation(id: String) {

        AlertDialog.Builder(requireContext())

            .setTitle("Delete")

            .setMessage("Confirm delete?")

            .setPositiveButton("Yes") { _, _ -> deleteMedicineApi(id) }

            .setNegativeButton("No", null)

            .show()

    }



    private fun deleteMedicineApi(id: String) {

        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getClient(requireContext()).deleteMedicine(id).enqueue(object : Callback<DeleteMedicineResponse> {

            override fun onResponse(call: Call<DeleteMedicineResponse>, response: Response<DeleteMedicineResponse>) {

                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {

                    Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()

                    resetAndFetchData()

                }

            }

            override fun onFailure(call: Call<DeleteMedicineResponse>, t: Throwable) {

                binding.progressBar.visibility = View.GONE

            }

        })

    }



    override fun onDestroyView() { super.onDestroyView(); _binding = null }

}