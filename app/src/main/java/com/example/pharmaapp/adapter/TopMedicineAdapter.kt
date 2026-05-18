package com.example.pharmaapp.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.model.TopSellingMedicine

class TopMedicineAdapter(private val medicines: List<TopSellingMedicine>) : RecyclerView.Adapter<TopMedicineAdapter.ViewHolder>() {


    private val maxQuantity = medicines.maxOfOrNull { it.totalQuantitySold } ?: 100

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvMedicineName)
        val tvQty: TextView = view.findViewById(R.id.tvMedicineQty)
        val progressBar: ProgressBar = view.findViewById(R.id.pbMedicineSales)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_top_medicine, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val medicine = medicines[position]


        holder.tvName.text = medicine.name


        holder.tvQty.text = medicine.totalQuantitySold.toString()
        
        holder.progressBar.max = maxQuantity
        holder.progressBar.progress = medicine.totalQuantitySold
    }

    override fun getItemCount() = medicines.size
}