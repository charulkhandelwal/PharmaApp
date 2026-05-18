package com.example.pharmaapp.model


data class DashboardResponse(
    val success: Boolean,
    val message: String,
    val results: DashboardResult
)


data class DashboardResult(
    val summary: Summary,
    val yearlyStats: ArrayList<YearlyStat>,
    val monthlyStats: ArrayList<MonthlyStat>,
    val today: Today,
    val topSellingMedicines: ArrayList<TopSellingMedicine>,
    val statusSummary: ArrayList<StatusSummary>,
    val recentOrders: ArrayList<RecentOrder>
)


data class Summary(
    val totalOrders: Int,
    val totalRevenue: Int,
    val pendingOrders: Int,
    val completedOrders: Int,
    val cancelledOrders: Int,
    val paymentPendingOrders: Int,
    val confirmedOrders: Int
)

data class RecentOrder(
    val _id: String,
    val subOrderId: String,
    val totalAmount: Int,
    val status: String,
    val createdAt: String
)
data class TopSellingMedicine(
    val _id: String,
    val name: String,
    val brandName: String,
    val type: String,
    val totalQuantitySold: Int,
    val totalRevenue: Int
)


data class StatusSummary(
    val _id: String,
    val count: Int
)


data class MonthlyStat(val totalRevenue: Int)
data class YearlyStat(val totalRevenue: Int)
data class Today(val totalRevenue: Int? = 0)