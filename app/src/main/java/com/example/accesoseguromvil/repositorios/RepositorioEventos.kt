package com.example.accesoseguromvil.repositorios

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.accesoseguromvil.modelos.Evento
import com.example.accesoseguromvil.modelos.Pago
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class RepositorioEventos(private val context: Context) {

    private val requestQueue: RequestQueue = Volley.newRequestQueue(context)
    private val urlBase = "http://10.109.80.251/var/www/accesoseguro"

    suspend fun obtenerEventos(): List<Evento> {
        return try {
            obtenerEventosDesdeServidor()
        } catch (e: Exception) {
            println("DEBUG - Error obteniendo eventos: ${e.message}")
            emptyList()
        }
    }

    private suspend fun obtenerEventosDesdeServidor(): List<Evento> = suspendCancellableCoroutine { continuation ->
        val url = "$urlBase/eventos.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val eventosArray = jsonObject.getJSONArray("eventos")
                        val eventos = parseEventosFromJson(eventosArray)
                        continuation.resume(eventos)
                    } else {
                        continuation.resume(emptyList())
                    }
                } catch (e: Exception) {
                    println("DEBUG - Error al procesar eventos: ${e.message}")
                    continuation.resume(emptyList())
                }
            },
            { error ->
                println("DEBUG - Error de conexión eventos: ${error.message}")
                continuation.resume(emptyList())
            }
        )

        continuation.invokeOnCancellation {
            stringRequest.cancel()
        }

        requestQueue.add(stringRequest)
    }

    private fun parseEventosFromJson(eventosArray: org.json.JSONArray): List<Evento> {
        val eventos = mutableListOf<Evento>()
        for (i in 0 until eventosArray.length()) {
            try {
                val eventoJson = eventosArray.getJSONObject(i)
                val evento = Evento(
                    id = eventoJson.getInt("id"),
                    titulo = eventoJson.getString("titulo"),
                    descripcion = eventoJson.getString("descripcion"),
                    fecha = eventoJson.getString("fecha"),
                    hora = eventoJson.getString("hora"),
                    ubicacion = eventoJson.getString("ubicacion"),
                    precio = eventoJson.getDouble("precio"),
                    urlImagen = eventoJson.getString("urlImagen"),
                    boletosDisponibles = eventoJson.getInt("boletosDisponibles")
                )
                eventos.add(evento)
            } catch (e: Exception) {
                println("DEBUG - Error parseando evento: ${e.message}")
            }
        }
        return eventos
    }

    suspend fun comprarBoletos(eventoId: Int, usuarioId: Int, cantidad: Int, pago: Pago): com.example.accesoseguromvil.modelos.Boleto {
        return com.example.accesoseguromvil.modelos.Boleto(
            id = Random().nextInt(100000),
            eventoId = eventoId,
            usuarioId = usuarioId,
            fechaCompra = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
            cantidad = cantidad,
            precioTotal = 0.0,
            codigoQr = "ACCSG-$eventoId-$usuarioId-${UUID.randomUUID().toString().substring(0, 8).uppercase()}"
        )
    }

    suspend fun obtenerEventoPorId(eventoId: Int): Evento? {
        val eventos = obtenerEventos()
        return eventos.find { it.id == eventoId }
    }
}