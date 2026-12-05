package orionpay.maquinha_simulate.data.api

import retrofit2.Response
import retrofit2.http.GET

data class SettlementSchedule(
    val id: String,
    val amount: Double,
    val scheduledDate: String,
    // Add other fields as needed
)

interface SettlementsApi {
    @GET("/api/v1/settlements/schedule")
    suspend fun getSchedule(): Response<List<SettlementSchedule>>
}
