package com.example.pharmaapp.adapter
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pharmaapp.R
import com.example.pharmaapp.model.RecentOrder // Sahi model import karein

class OrderAdapter(private val orders: List<RecentOrder>) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvOrderId)
        val tvAmt: TextView = view.findViewById(R.id.tvAmount)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvDate: TextView = view.findViewById(R.id.tvOrderDate) // XML se Date view add kiya
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recent_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        holder.tvId.text = "#${order.subOrderId.takeLast(6).uppercase()}"


        holder.tvAmt.text = "₹${order.totalAmount}"


        holder.tvStatus.text = order.status.uppercase()

        if (order.createdAt.length >= 10) {
            holder.tvDate.text = order.createdAt.substring(0, 10)
        } else {
            holder.tvDate.text = order.createdAt
        }

        when (order.status.lowercase()) {
            "completed", "confirmed", "paid" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#1E8E59")) // Dark Green
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_green)
            }
            "pending", "payment_pending" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#B45309")) // Dark Orange/Yellow
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_yellow)
            }
            "cancelled" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#EF4444")) // Red
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_red)
            }
            else -> {

                holder.tvStatus.setTextColor(Color.GRAY)
                holder.tvStatus.setBackgroundColor(Color.LTGRAY)
            }
        }
    }

    override fun getItemCount() = orders.size
}