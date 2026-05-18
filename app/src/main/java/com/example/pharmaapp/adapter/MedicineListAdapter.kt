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
import com.example.pharmaapp.model.PharmacyMedicineData

class MedicineListAdapter(
    private val medicineList: ArrayList<PharmacyMedicineData>,
    private val onViewClick: (String) -> Unit,
    private val onEditClick: (PharmacyMedicineData) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<MedicineListAdapter.MedicineViewHolder>() {

    class MedicineViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivMedicine: ImageView = view.findViewById(R.id.ivMedicine)
        val tvMedicineName: TextView = view.findViewById(R.id.tvMedicineName)
        val tvBrand: TextView = view.findViewById(R.id.tvBrand)
        val tvTypeStrength: TextView = view.findViewById(R.id.tvTypeStrength)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvPrescribed: TextView = view.findViewById(R.id.tvPrescribed)

        val ivView: ImageView = view.findViewById(R.id.ivView)
        val ivEdit: ImageView = view.findViewById(R.id.ivEdit)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete) // ✅ Delete icon
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_medicine_list, parent, false)
        return MedicineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        val data = medicineList[position]
        val coreMed = data.medicine

        holder.tvMedicineName.text = coreMed.name
        holder.tvBrand.text = coreMed.brandName
        holder.tvTypeStrength.text = "${coreMed.type} • ${coreMed.strength}"
        holder.tvPrice.text = "₹${data.price}"

        holder.tvStatus.text = data.status.uppercase()
        if (data.status.lowercase() == "active") {
            holder.tvStatus.setTextColor(Color.parseColor("#10B981"))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_green)
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#EF4444"))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_red)
        }

        if (coreMed.isPrescriptionRequired) {
            holder.tvPrescribed.text = "YES"
            holder.tvPrescribed.setTextColor(Color.parseColor("#EF4444"))
        } else {
            holder.tvPrescribed.text = "NO"
            holder.tvPrescribed.setTextColor(Color.parseColor("#10B981"))
        }

        if (coreMed.image.isNotEmpty() && coreMed.image[0].isNotBlank()) {
            Glide.with(holder.itemView.context)
                .load(coreMed.image[0])
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.ivMedicine)
        } else {
            holder.ivMedicine.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.ivView.setOnClickListener {
            onViewClick(coreMed._id)
        }


        holder.ivEdit.setOnClickListener {
            onEditClick(data)
        }
        holder.ivDelete.setOnClickListener {
            onDeleteClick(data._id)
        }
    }

    override fun getItemCount() = medicineList.size

    fun addData(newMedicines: List<PharmacyMedicineData>) {
        val startPosition = medicineList.size
        medicineList.addAll(newMedicines)
        notifyItemRangeInserted(startPosition, newMedicines.size)
    }
    fun updateList(newList: List<PharmacyMedicineData>) {
        medicineList.clear()
        medicineList.addAll(newList)
        notifyDataSetChanged()
    }
}