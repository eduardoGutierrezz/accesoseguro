package com.example.accesoseguromvil.repositorios

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.accesoseguromvil.modelos.Pago
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import kotlin.coroutines.resume

class RepositorioPagos(private val context: Context) {

    private val requestQueue: RequestQueue = Volley.newRequestQueue(context)
    private val urlBase = "http://10.109.80.251/var/www/accesoseguro"

    suspend fun registrarPago(pago: Pago): Pago? = suspendCancellableCoroutine { continuation ->
        val url = "$urlBase/pagos.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    println("DEBUG - Respuesta pago: $response")
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val pagoJson = jsonObject.getJSONObject("pago")
                        val pagoRegistrado = Pago(
                            id = pagoJson.getInt("id"),
                            boletoId = pagoJson.getInt("boletoId"),
                            numeroTarjeta = pagoJson.getString("numeroTarjeta"),
                            titularTarjeta = pagoJson.getString("titularTarjeta"),
                            fechaExpiracion = pagoJson.getString("fechaExpiracion"),
                            cvv = pagoJson.getString("cvv"),
                            monto = pagoJson.getDouble("monto"),
                            fechaCompra = pagoJson.getString("fechaCompra")
                        )
                        continuation.resume(pagoRegistrado)
                    } else {
                        val error = jsonObject.getString("message")
                        println("DEBUG - Error registrando pago: $error")
                        continuation.resume(null)
                    }
                } catch (e: Exception) {
                    println("DEBUG - Error al procesar pago: ${e.message}")
                    continuation.resume(null)
                }
            },
            { error ->
                println("DEBUG - Error de conexión pago: ${error.message}")
                continuation.resume(null)
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["boletoId"] = pago.boletoId.toString()
                params["numeroTarjeta"] = pago.numeroTarjeta
                params["titularTarjeta"] = pago.titularTarjeta
                params["fechaExpiracion"] = pago.fechaExpiracion
                params["cvv"] = pago.cvv
                params["monto"] = pago.monto.toString()
                return params
            }
        }

        continuation.invokeOnCancellation {
            stringRequest.cancel()
        }

        requestQueue.add(stringRequest)
    }
}