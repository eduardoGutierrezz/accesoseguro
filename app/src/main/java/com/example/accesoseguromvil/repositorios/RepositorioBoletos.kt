package com.example.accesoseguromvil.repositorios

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.accesoseguromvil.modelos.Boleto
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class RepositorioBoletos(private val context: Context) {

    private val requestQueue: RequestQueue = Volley.newRequestQueue(context)
    private val urlBase = "http://10.109.80.251/var/www/accesoseguro"

    suspend fun obtenerBoletosUsuario(usuarioId: Int): List<Boleto> = suspendCancellableCoroutine { continuation ->
        val url = "$urlBase/boleto.php?usuarioId=$usuarioId"

        println("DEBUG - Solicitando boletos para usuario: $usuarioId")
        println("DEBUG - URL: $url")

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    println("DEBUG - Respuesta bruta del servidor: $response")

                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val boletosArray = jsonObject.getJSONArray("boletos")
                        val boletos = mutableListOf<Boleto>()

                        println("DEBUG - Número de boletos recibidos: ${boletosArray.length()}")

                        for (i in 0 until boletosArray.length()) {
                            try {
                                val boletoJson = boletosArray.getJSONObject(i)

                                // Parsear campos con manejo de valores nulos/missing
                                val fechaCompra = if (boletoJson.has("fechaCompra") && !boletoJson.isNull("fechaCompra")) {
                                    boletoJson.getString("fechaCompra")
                                } else {
                                    null
                                }

                                val boleto = Boleto(
                                    id = boletoJson.getInt("id"),
                                    eventoId = boletoJson.getInt("eventoId"),
                                    usuarioId = boletoJson.getInt("usuarioId"),
                                    fechaCompra = fechaCompra,
                                    cantidad = boletoJson.getInt("cantidad"),
                                    precioTotal = boletoJson.getDouble("precioTotal"),
                                    codigoQr = boletoJson.getString("codigoQr"),
                                    estaUsado = boletoJson.getBoolean("estaUsado")
                                )

                                boletos.add(boleto)
                                println("DEBUG - Boleto $i parseado: ID=${boleto.id}, FechaCompra='${boleto.fechaCompra}'")

                            } catch (e: Exception) {
                                println("DEBUG - Error parseando boleto $i: ${e.message}")
                                e.printStackTrace()
                            }
                        }

                        println("DEBUG - Boletos parseados exitosamente: ${boletos.size}")
                        continuation.resume(boletos)
                    } else {
                        val message = jsonObject.optString("message", "Error desconocido")
                        println("DEBUG - Error del servidor: $message")
                        continuation.resumeWithException(Exception(message))
                    }
                } catch (e: Exception) {
                    println("DEBUG - Error procesando respuesta JSON: ${e.message}")
                    e.printStackTrace()
                    continuation.resumeWithException(e)
                }
            },
            { error ->
                println("DEBUG - Error de conexión Volley: ${error.message}")
                if (error.networkResponse?.data != null) {
                    println("DEBUG - Datos de error: ${String(error.networkResponse.data)}")
                }
                continuation.resumeWithException(error)
            }
        )

        continuation.invokeOnCancellation {
            stringRequest.cancel()
        }

        requestQueue.add(stringRequest)
    }

    suspend fun comprarBoleto(
        eventoId: Int,
        usuarioId: Int,
        cantidad: Int,
        precioTotal: Double
    ): Boleto = suspendCancellableCoroutine { continuation ->
        val url = "$urlBase/boleto.php"  //

        val fechaCompra = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        println("DEBUG - Comprando boleto: eventoId=$eventoId, usuarioId=$usuarioId, cantidad=$cantidad, precioTotal=$precioTotal")

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    println("DEBUG - Respuesta compra boleto: $response")

                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val boletoJson = jsonObject.getJSONObject("boleto")
                        val boleto = Boleto(
                            id = boletoJson.getInt("id"),
                            eventoId = boletoJson.getInt("eventoId"),
                            usuarioId = boletoJson.getInt("usuarioId"),
                            fechaCompra = boletoJson.getString("fechaCompra"),
                            cantidad = boletoJson.getInt("cantidad"),
                            precioTotal = boletoJson.getDouble("precioTotal"),
                            codigoQr = boletoJson.getString("codigoQr"),
                            estaUsado = boletoJson.getBoolean("estaUsado")
                        )
                        println("DEBUG - Boleto comprado exitosamente: ID=${boleto.id}, QR=${boleto.codigoQr}")
                        continuation.resume(boleto)
                    } else {
                        val message = jsonObject.getString("message")
                        println("DEBUG - Error del servidor al comprar: $message")
                        continuation.resumeWithException(Exception(message))
                    }
                } catch (e: Exception) {
                    println("DEBUG - Error procesando respuesta de compra: ${e.message}")
                    continuation.resumeWithException(e)
                }
            },
            { error ->
                println("DEBUG - Error de conexión al comprar boleto: ${error.message}")
                continuation.resumeWithException(error)
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["eventoId"] = eventoId.toString()
                params["usuarioId"] = usuarioId.toString()
                params["cantidad"] = cantidad.toString()
                params["precioTotal"] = precioTotal.toString()
                params["fechaCompra"] = fechaCompra
                return params
            }

            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Content-Type"] = "application/x-www-form-urlencoded"
                return headers
            }
        }

        continuation.invokeOnCancellation {
            stringRequest.cancel()
        }

        requestQueue.add(stringRequest)
    }
}