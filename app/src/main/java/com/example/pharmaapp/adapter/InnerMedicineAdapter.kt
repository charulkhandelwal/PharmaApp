package com.example.pharmaapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.model.OrderDetailItem

class InnerMedicineAdapter(private val items: List<OrderDetailItem>) : RecyclerView.Adapter<InnerMedicineAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMedName: TextView = view.findViewById(R.id.tvMedName)
        val tvMedBrand: TextView = view.findViewById(R.id.tvMedBrand)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvQty: TextView = view.findViewById(R.id.tvQty)
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_detail_medicine, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val med = item.medicine

        holder.tvMedName.text = med.name
        holder.tvMedBrand.text = "${med.brandName} • ${med.strength}"
        holder.tvPrice.text = "₹${item.price}"
        holder.tvQty.text = "x ${item.quantity}"

        val total = item.price * item.quantity
        holder.tvTotal.text = "₹$total.00"
    }

    override fun getItemCount() = items.size
}