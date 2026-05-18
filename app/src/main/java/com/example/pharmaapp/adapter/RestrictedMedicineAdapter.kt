package com.example.pharmaapp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.pharmaapp.R
import com.example.pharmaapp.model.RestrictedMedicineItem

class RestrictedMedicineAdapter(
    private val medicineList: ArrayList<RestrictedMedicineItem>,

    private val onCartClick: (RestrictedMedicineItem) -> Unit
) : RecyclerView.Adapter<RestrictedMedicineAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivMedicine: ImageView = view.findViewById(R.id.ivMedicine)
        val tvMedicineName: TextView = view.findViewById(R.id.tvMedicineName)
        val tvBrand: TextView = view.findViewById(R.id.tvBrand)
        val tvGeneric: TextView = view.findViewById(R.id.tvGeneric)
        val tvType: TextView = view.findViewById(R.id.tvType)
        val tvAddStatus: TextView = view.findViewById(R.id.tvAddStatus)
        val tvPrescribed: TextView = view.findViewById(R.id.tvPrescribed)
        val ivActionCart: ImageView = view.findViewById(R.id.ivActionCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_restricted_medicine, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = medicineList[position]

        holder.tvMedicineName.text = data.name
        holder.tvBrand.text = data.brandName
        holder.tvGeneric.text = "Generic: ${data.genericName}"
        holder.tvType.text = data.type.replaceFirstChar { it.uppercase() }


        if (data.isAdd) {
            holder.tvAddStatus.text = "✔ Added"
            holder.tvAddStatus.setTextColor(Color.parseColor("#059669"))
            holder.tvAddStatus.setBackgroundResource(R.drawable.bg_status_green)
        } else {
            holder.tvAddStatus.text = "✖ Not Added"
            holder.tvAddStatus.setTextColor(Color.parseColor("#64748B"))
            holder.tvAddStatus.setBackgroundResource(R.drawable.bg_input_box)
        }


        if (data.isPrescriptionRequired) {
            holder.tvPrescribed.text = "Rx Required"
            holder.tvPrescribed.setTextColor(Color.parseColor("#EF4444"))
            holder.tvPrescribed.visibility = View.VISIBLE
        } else {
            holder.tvPrescribed.text = "No Rx"
            holder.tvPrescribed.setTextColor(Color.parseColor("#059669"))
            holder.tvPrescribed.visibility = View.GONE
        }

        if (data.image.isNotEmpty() && data.image[0].isNotBlank()) {

            holder.ivMedicine.setPadding(0, 0, 0, 0)
            Glide.with(holder.itemView.context)
                .load(data.image[0])
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(holder.ivMedicine)
        } else {

            val dpToPx = (12 * holder.itemView.context.resources.displayMetrics.density).toInt()
            holder.ivMedicine.setPadding(dpToPx, dpToPx, dpToPx, dpToPx)
            holder.ivMedicine.setImageResource(android.R.drawable.ic_input_add)
            holder.ivMedicine.setColorFilter(Color.parseColor("#14B8A6"))
        }


        holder.ivActionCart.setOnClickListener {
            onCartClick(data)
        }
    }

    override fun getItemCount() = medicineList.size

    fun addData(newList: List<RestrictedMedicineItem>) {
        val start = medicineList.size
        medicineList.addAll(newList)
        notifyItemRangeInserted(start, newList.size)
    }
}