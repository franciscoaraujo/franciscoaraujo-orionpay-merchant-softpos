package orionpay.maquinha_simulate.infrastructure.auth

import android.content.Context
import android.util.Log
import orionpay.maquinha_simulate.config.ApiConfig
import orionpay.maquinha_simulate.data.api.ApiClient
import orionpay.maquinha_simulate.data.api.AuthApi
import orionpay.maquinha_simulate.data.api.LoginRequest
import orionpay.maquinha_simulate.data.api.TokenManager
import orionpay.maquinha_simulate.domain.port.TerminalAuthPort

/**
 * Implementa o login do terminal na API /api/auth/login,
 * retornando o token para ser usado nas transações.
 */
class HttpTerminalAuthAdapter(
    private val context: Context,
    private val baseUrl: String = ApiConfig.BASE_URL
) : TerminalAuthPort {

    private val tokenManager = TokenManager(context)

    override suspend fun login(): String? {
        return try {
            val authApi = ApiClient.getAuthClient(context).create(AuthApi::class.java)
            Log.d("ORION_AUTH", "Tentando login com: ${ApiConfig.AUTH_EMAIL}")

            val response = authApi.login(LoginRequest(ApiConfig.AUTH_EMAIL, ApiConfig.AUTH_PASSWORD))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    tokenManager.saveTokens(body.accessToken, body.refreshToken)
                    Log.d("ORION_AUTH", "✅ Token obtido e salvo com sucesso")
                    Log.d("ORION_AUTH", "   AccessToken: ${body.accessToken.take(20)}...")
                    Log.d("ORION_AUTH", "   RefreshToken: ${body.refreshToken.take(20)}...")
                    body.accessToken
                } else {
                    Log.e("ORION_AUTH", "❌ Resposta de login vazia")
                    null
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Sem corpo de erro"
                Log.e("ORION_AUTH", "❌ Login falhou (${response.code()}): $errorBody")
                Log.e("ORION_AUTH", "   Email usado: ${ApiConfig.AUTH_EMAIL}")
                Log.e("ORION_AUTH", "   URL: $baseUrl/api/auth/login")
                null
            }
        } catch (e: Exception) {
            Log.e("ORION_AUTH", "❌ Erro ao autenticar: ${e.message}", e)
            Log.e("ORION_AUTH", "   Verifique se o backend está rodando em: $baseUrl")
            null
        }
    }
}
