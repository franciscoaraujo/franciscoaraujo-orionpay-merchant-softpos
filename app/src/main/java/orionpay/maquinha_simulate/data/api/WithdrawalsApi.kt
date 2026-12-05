package orionpay.maquinha_simulate.data.api

import retrofit2.Response
import retrofit2.http.POST
import retrofit2.http.Body

data class WithdrawalRequest(
    val amount: Double,
    // Add other fields as needed
)

data class WithdrawalResponse(
    val id: String,
    val status: String,
    // Add other fields as needed
)

interface WithdrawalsApi {
    @POST("/api/v1/merchants/withdrawals")
    suspend fun requestWithdrawal(@Body request: WithdrawalRequest): Response<WithdrawalResponse>
}
