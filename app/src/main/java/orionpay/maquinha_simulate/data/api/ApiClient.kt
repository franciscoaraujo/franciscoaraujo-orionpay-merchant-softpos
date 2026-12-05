package orionpay.maquinha_simulate.data.api

import android.content.Context
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import orionpay.maquinha_simulate.config.ApiConfig

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = tokenManager.getAccessToken()
        val newRequest = if (token != null && request.url.toString().contains("/api/v1/")) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}

class AuthAuthenticator(
    private val context: Context,
    private val tokenManager: TokenManager
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null

        // Try to refresh token
        val newTokens = runBlocking { refreshAccessToken(refreshToken) } ?: return null

        // Save new tokens
        tokenManager.saveTokens(newTokens.accessToken, newTokens.refreshToken)

        // Retry the original request with new token
        return response.request.newBuilder()
            .header("Authorization", "Bearer ${newTokens.accessToken}")
            .build()
    }

    private suspend fun refreshAccessToken(refreshToken: String): LoginResponse? {
        return try {
            val authApi = ApiClient.getAuthClient(context).create(AuthApi::class.java)
            val response = authApi.refresh(RefreshRequest(refreshToken))
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}

object ApiClient {
    private var retrofit: Retrofit? = null
    private var authRetrofit: Retrofit? = null

    fun getClient(context: Context): Retrofit {
        if (retrofit == null) {
            val tokenManager = TokenManager(context)

            val okHttpClient = okhttp3.OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .authenticator(AuthAuthenticator(context, tokenManager))
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(ApiConfig.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }

    fun getAuthClient(context: Context): Retrofit {
        if (authRetrofit == null) {
            val okHttpClient = okhttp3.OkHttpClient.Builder()
                .build()

            authRetrofit = Retrofit.Builder()
                .baseUrl(ApiConfig.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return authRetrofit!!
    }
}
