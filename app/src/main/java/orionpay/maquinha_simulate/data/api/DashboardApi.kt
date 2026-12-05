package orionpay.maquinha_simulate.data.api

import retrofit2.Response
import retrofit2.http.GET

data class DashboardSummary(
    val totalSales: Double,
    val totalWithdrawals: Double,
    // Add other fields as needed
)

interface DashboardApi {
    @GET("/api/v1/dashboard/summary")
    suspend fun getSummary(): Response<DashboardSummary>
}
