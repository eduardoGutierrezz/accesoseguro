package com.example.accesoseguromvil.actividades

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.accesoseguromvil.databinding.ActividadInicioTrabajadorBinding
import com.example.accesoseguromvil.modelos.Usuario
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.loopj.android.http.AsyncHttpClient
import org.json.JSONObject
import com.loopj.android.http.AsyncHttpResponseHandler
import cz.msebera.android.httpclient.Header

class ActividadInicioTrabajador : AppCompatActivity() {

    private lateinit var binding: ActividadInicioTrabajadorBinding
    private lateinit var usuario: Usuario

    // Contrato para el escáner QR
    private val escanerQR = registerForActivityResult(ScanContract()) { resultado ->
        if (resultado.contents != null) {
            validarBoleto(resultado.contents)
        } else {
            mostrarMensaje("Escaneo cancelado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadInicioTrabajadorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usuario = intent.getParcelableExtra("USUARIO")!!
        configurarListenersClic()
    }

    private fun configurarListenersClic() {
        binding.botonEscanearQR.setOnClickListener {
            iniciarEscaneoQR()
        }

        binding.botonCerrarSesion.setOnClickListener {
            cerrarSesion()
        }
    }

    private fun iniciarEscaneoQR() {
        val opciones = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Escanea el código QR del boleto")
            setCameraId(0)
            setBeepEnabled(false)
            setBarcodeImageEnabled(true)
            setOrientationLocked(false)
        }
        escanerQR.launch(opciones)
    }

    private fun validarBoleto(codigoQR: String) {
        binding.textoEstadoValidacion.text = "Validando boleto..."
        binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_blue_dark))

        val url = "http://10.109.80.251/var/www/accesoseguro/validar_qr.php?codigoQr=$codigoQR"

        val cliente = AsyncHttpClient()
        cliente.setTimeout(30000) // 30 segundos timeout

        cliente.get(url, object : AsyncHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<Header>, responseBody: ByteArray) {
                val respuestaJson = String(responseBody)

                try {
                    val respuesta = JSONObject(respuestaJson)
                    val success = respuesta.getBoolean("success")
                    val mensaje = respuesta.getString("message")
                    val estado = respuesta.optString("estado", "")

                    runOnUiThread {
                        if (success) {
                            // Boleto válido y actualizado
                            binding.textoEstadoValidacion.text = "ACCESO PERMITIDO"
                            binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_green_dark))

                            // Mostrar información del boleto si está disponible
                            if (respuesta.has("boleto")) {
                                val boleto = respuesta.getJSONObject("boleto")
                                val eventoTitulo = boleto.getString("eventoTitulo")
                                val usuarioNombre = boleto.getString("usuarioNombre")
                                mostrarMensaje(" $mensaje\nEvento: $eventoTitulo\nUsuario: $usuarioNombre")
                            } else {
                                mostrarMensaje(" $mensaje")
                            }
                        } else {
                            // Boleto inválido o ya usado
                            when (estado) {
                                "YA_USADO" -> {
                                    binding.textoEstadoValidacion.text = " BOLETO YA USADO"
                                    binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_red_dark))
                                    if (respuesta.has("boleto")) {
                                        val boleto = respuesta.getJSONObject("boleto")
                                        val eventoTitulo = boleto.getString("eventoTitulo")
                                        val usuarioNombre = boleto.getString("usuarioNombre")
                                        mostrarMensaje(" $mensaje\nEvento: $eventoTitulo\nUsuario: $usuarioNombre")
                                    } else {
                                        mostrarMensaje(" $mensaje")
                                    }
                                }
                                "NO_ENCONTRADO" -> {
                                    binding.textoEstadoValidacion.text = "QR NO VÁLIDO"
                                    binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_orange_dark))
                                    mostrarMensaje("$mensaje")
                                }
                                else -> {
                                    binding.textoEstadoValidacion.text = "ERROR"
                                    binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_red_dark))
                                    mostrarMensaje("$mensaje")
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        binding.textoEstadoValidacion.text = "ERROR JSON"
                        binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_red_dark))
                        mostrarMensaje("Error al procesar respuesta: ${e.message}\nRespuesta: $respuestaJson")
                    }
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<Header>?,
                responseBody: ByteArray?,
                error: Throwable?
            ) {
                val errorMsg = responseBody?.let { String(it) } ?: "Sin respuesta"
                runOnUiThread {
                    binding.textoEstadoValidacion.text = "FALLA CONEXIÓN"
                    binding.textoEstadoValidacion.setTextColor(getColor(android.R.color.holo_red_dark))
                    mostrarMensaje("Error $statusCode: ${error?.message}\nDetalle: $errorMsg")
                }
            }
        })
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun cerrarSesion() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { dialog, which ->
                realizarCierreSesion()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun realizarCierreSesion() {
        val intent = Intent(this, ActividadLogin::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
    }
}