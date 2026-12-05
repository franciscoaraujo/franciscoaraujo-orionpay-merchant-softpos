package orionpay.maquinha_simulate.infrastructure.network

import android.util.Log
import orionpay.maquinha_simulate.utils.maskSensitiveLog

/** tag:ORION_
 * Utilitário para rastrear o envio e o retorno de transações (Filtro de Log).
 */
object NetworkTrace {
    private const val TAG = "ORION_NETWORK_TRACE"

    fun logRequest(url: String, method: String, headers: Map<String, String>, body: String?) {
        Log.d(TAG, "┏━━━━━ [REQUEST SENDING] ━━━━━")
        Log.d(TAG, "┃ URL: $url")
        Log.d(TAG, "┃ Method: $method")
        headers.forEach { (k, v) ->
            val value = if (k.equals("Authorization", ignoreCase = true)) "Bearer ********" else v
            Log.d(TAG, "┃ Header: $k: $value")
        }
        body?.let {
            Log.d(TAG, "┃ Body: ${maskSensitiveLog(it)}")
        }
        Log.d(TAG, "┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    }

    fun logResponse(url: String, code: Int, body: String?) {
        Log.d(TAG, "┏━━━━━ [RESPONSE RECEIVED] ━━━━━")
        Log.d(TAG, "┃ URL: $url")
        Log.d(TAG, "┃ Status Code: $code")
        body?.let {
            Log.d(TAG, "┃ Body: $it")
        }
        Log.d(TAG, "┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    }

    fun logError(url: String, message: String, e: Throwable) {
        Log.e(TAG, "┏━━━━━ [NETWORK ERROR] ━━━━━")
        Log.e(TAG, "┃ URL: $url")
        Log.e(TAG, "┃ Message: $message")
        Log.e(TAG, "┃ Exception: ${e.javaClass.simpleName}: ${e.message}")
        Log.e(TAG, "┗━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    }
}
