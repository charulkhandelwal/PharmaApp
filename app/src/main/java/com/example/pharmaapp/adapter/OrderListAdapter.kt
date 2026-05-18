package com.example.pharmaapp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.model.OrderData
import java.text.SimpleDateFormat
import java.util.Locale

class OrderListAdapter(
    private val orderList: ArrayList<OrderData>,
    private val onViewClick: (String) -> Unit
) : RecyclerView.Adapter<OrderListAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvUserPhone: TextView = view.findViewById(R.id.tvUserPhone)
        val tvUserId: TextView = view.findViewById(R.id.tvUserId)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvPayable: TextView = view.findViewById(R.id.tvPayable)
        val tvPaid: TextView = view.findViewById(R.id.tvPaid)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val ivViewOrder: ImageView = view.findViewById(R.id.ivViewOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_list, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orderList[position]

        holder.tvCustomerName.text = order.user?.fullName ?: "Unknown Customer"
        holder.tvUserPhone.text = order.user?.mobile ?: "No Phone"
        holder.tvUserId.text = "UserID: ${order.userId ?: "N/A"}"

        holder.tvPayable.text = "₹${order.payableAmount ?: 0}"
        holder.tvPaid.text = "₹${order.paidAmount ?: 0}"

        val statusText = order.status?.uppercase()?.replace("_", " ") ?: "UNKNOWN"
        holder.tvStatus.text = statusText


        try {

            val dateStr = order.subOrders?.createdAt
            if (!dateStr.isNullOrEmpty()) {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                val date = inputFormat.parse(dateStr)

                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

                if (date != null) {
                    holder.tvDate.text = dateFormat.format(date)
                    holder.tvTime.text = timeFormat.format(date)
                }
            } else {
                holder.tvDate.text = "N/A"
                holder.tvTime.text = ""
            }
        } catch (e: Exception) {
            holder.tvDate.text = "N/A"
            holder.tvTime.text = ""
        }


        val status = order.status?.lowercase() ?: ""
        when (status) {
            "completed", "confirmed" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#10B981"))
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_green)
            }
            "payment_pending", "pending" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#D97706"))
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_yellow)
            }
            else -> {
                holder.tvStatus.setTextColor(Color.parseColor("#64748B"))
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_gray)
            }
        }

        holder.ivViewOrder.setOnClickListener {

            order.subOrders?._id?.let { id ->
                onViewClick(id)
            }
        }
    }

    override fun getItemCount() = orderList.size

    fun addData(newOrders: List<OrderData>) {
        val startPosition = orderList.size
        orderList.addAll(newOrders)
        notifyItemRangeInserted(startPosition, newOrders.size)
    }
}