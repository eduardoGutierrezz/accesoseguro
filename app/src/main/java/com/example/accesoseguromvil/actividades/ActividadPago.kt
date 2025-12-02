package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accesoseguromvil.adaptadores.AdaptadorSeleccionTarjetas
import com.example.accesoseguromvil.databinding.ActividadPagoBinding
import com.example.accesoseguromvil.modelos.Evento
import com.example.accesoseguromvil.modelos.Pago
import com.example.accesoseguromvil.modelos.Tarjeta
import com.example.accesoseguromvil.repositorios.RepositorioBoletos
import com.example.accesoseguromvil.repositorios.RepositorioPagos
import com.example.accesoseguromvil.utilidades.SessionManager
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.AsyncHttpResponseHandler
import cz.msebera.android.httpclient.Header
import kotlinx.coroutines.launch
import org.json.JSONObject

class ActividadPago : AppCompatActivity() {

    private lateinit var vinculacion: ActividadPagoBinding
    private lateinit var evento: Evento
    private var cantidad: Int = 0
    private var montoTotal: Double = 0.0
    private lateinit var sessionManager: SessionManager
    private lateinit var adaptadorTarjetas: AdaptadorSeleccionTarjetas
    private val tarjetasGuardadas = mutableListOf<Tarjeta>()
    private var tarjetaSeleccionada: Tarjeta? = null
    private var usarTarjetaNueva: Boolean = false
    private lateinit var repositorioBoletos: RepositorioBoletos
    private lateinit var repositorioPagos: RepositorioPagos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vinculacion = ActividadPagoBinding.inflate(layoutInflater)
        setContentView(vinculacion.root)

        evento = intent.getParcelableExtra("EVENTO")!!
        cantidad = intent.getIntExtra("CANTIDAD", 1)
        montoTotal = intent.getDoubleExtra("MONTO_TOTAL", 0.0)

        sessionManager = SessionManager(this)
        repositorioBoletos = RepositorioBoletos(this)
        repositorioPagos = RepositorioPagos(this)

        configurarRecyclerView()
        configurarVistas()
        configurarListenersClic()
        configurarFormateadoresEntrada()
        cargarTarjetasGuardadas()
    }

    private fun configurarRecyclerView() {
        adaptadorTarjetas = AdaptadorSeleccionTarjetas(tarjetasGuardadas) { tarjeta ->
            tarjetaSeleccionada = tarjeta
            usarTarjetaNueva = false
            actualizarVistaFormulario()
        }
        vinculacion.recyclerViewTarjetas.adapter = adaptadorTarjetas
        vinculacion.recyclerViewTarjetas.layoutManager = LinearLayoutManager(this)
    }

    private fun configurarVistas() {
        vinculacion.textoNombreEvento.text = "Evento: ${evento.titulo}"
        vinculacion.textoCantidadEntradas.text = "Cantidad: $cantidad entrada(s)"
        vinculacion.textoMontoTotal.text = "Total: $${String.format("%.2f", montoTotal)}"
    }

    private fun configurarListenersClic() {
        vinculacion.botonProcesarPago.setOnClickListener {
            procesarPago()
        }
        vinculacion.textoUsarTarjetaNueva.setOnClickListener {
            usarTarjetaNueva = true
            tarjetaSeleccionada = null
            actualizarVistaFormulario()
        }
    }

    private fun actualizarVistaFormulario() {
        if (usarTarjetaNueva) {
            // Mostrar formulario de tarjeta nueva
            vinculacion.contenedorTarjetaNueva.visibility = android.view.View.VISIBLE
            vinculacion.recyclerViewTarjetas.visibility = android.view.View.GONE
            vinculacion.textoNoTarjetas.visibility = android.view.View.GONE
            vinculacion.textoUsarTarjetaNueva.visibility = android.view.View.GONE
        } else {
            // Mostrar tarjetas guardadas
            vinculacion.contenedorTarjetaNueva.visibility = android.view.View.GONE
            actualizarVisibilidadTarjetas()
            vinculacion.textoUsarTarjetaNueva.visibility = android.view.View.VISIBLE
        }
    }

    private fun cargarTarjetasGuardadas() {
        val usuarioId = sessionManager.getCurrentUserId()
        val url = "http://10.109.80.251/var/www/accesoseguro/obtener_tarjetas.php?usuarioId=$usuarioId"

        val cliente = AsyncHttpClient()
        cliente.get(url, object : AsyncHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<Header>, responseBody: ByteArray) {
                try {
                    val respuesta = JSONObject(String(responseBody))
                    if (respuesta.getBoolean("success")) {
                        val tarjetasArray = respuesta.getJSONArray("tarjetas")
                        tarjetasGuardadas.clear()

                        if (tarjetasArray.length() > 0) {
                            for (i in 0 until tarjetasArray.length()) {
                                val tarjetaJson = tarjetasArray.getJSONObject(i)
                                val tarjeta = Tarjeta(
                                    id = tarjetaJson.getString("id"),
                                    numeroTarjeta = tarjetaJson.getString("numeroTarjeta"),
                                    titularTarjeta = tarjetaJson.getString("titularTarjeta"),
                                    fechaExpiracion = tarjetaJson.getString("fechaExpiracion"),
                                    tipoTarjeta = tarjetaJson.getString("tipoTarjeta")
                                )
                                tarjetasGuardadas.add(tarjeta)
                            }

                            runOnUiThread {
                                adaptadorTarjetas.actualizarTarjetas(tarjetasGuardadas)

                                // Seleccionar la primera tarjeta por defecto
                                if (tarjetasGuardadas.isNotEmpty()) {
                                    tarjetaSeleccionada = tarjetasGuardadas[0]
                                }

                                actualizarVisibilidadTarjetas()
                            }
                        } else {
                            runOnUiThread {
                                actualizarVisibilidadTarjetas()
                            }
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        actualizarVisibilidadTarjetas()
                    }
                }
            }

            override fun onFailure(statusCode: Int, headers: Array<Header>?, responseBody: ByteArray?, error: Throwable?) {
                runOnUiThread {
                    actualizarVisibilidadTarjetas()
                }
            }
        })
    }

    private fun procesarPago() {
        if (!validarEntradas()) return

        vinculacion.barraProgreso.visibility = android.view.View.VISIBLE
        vinculacion.botonProcesarPago.isEnabled = false

        lifecycleScope.launch {
            try {
                val usuarioId = sessionManager.getCurrentUserId()

                // 1. COMPRAR BOLETO usando el repositorio
                val boleto = repositorioBoletos.comprarBoleto(
                    eventoId = evento.id,
                    usuarioId = usuarioId,
                    cantidad = cantidad,
                    precioTotal = montoTotal
                )

                // 2. REGISTRAR PAGO
                val pago = if (usarTarjetaNueva) {
                    // Usar tarjeta nueva del formulario
                    Pago(
                        boletoId = boleto.id,
                        numeroTarjeta = vinculacion.campoNumeroTarjeta.text.toString(),
                        titularTarjeta = vinculacion.campoTitularTarjeta.text.toString(),
                        fechaExpiracion = vinculacion.campoFechaExpiracion.text.toString(),
                        cvv = vinculacion.campoCvv.text.toString(),
                        monto = montoTotal
                    )
                } else {
                    // Usar tarjeta guardada seleccionada
                    Pago(
                        boletoId = boleto.id,
                        numeroTarjeta = tarjetaSeleccionada?.numeroTarjeta ?: "",
                        titularTarjeta = tarjetaSeleccionada?.titularTarjeta ?: "",
                        fechaExpiracion = tarjetaSeleccionada?.fechaExpiracion ?: "",
                        cvv = "***", // No tenemos CVV de tarjetas guardadas
                        monto = montoTotal
                    )
                }

                val pagoRegistrado = repositorioPagos.registrarPago(pago)

                if (pagoRegistrado != null) {
                    mostrarExito(boleto, pagoRegistrado)
                } else {
                    mostrarError("Error al registrar el pago")
                }

            } catch (e: Exception) {
                mostrarError("Error en el pago: ${e.message}")
                e.printStackTrace()
            } finally {
                runOnUiThread {
                    vinculacion.barraProgreso.visibility = android.view.View.GONE
                    vinculacion.botonProcesarPago.isEnabled = true
                }
            }
        }
    }

    private fun validarEntradas(): Boolean {
        if (usarTarjetaNueva) {
            // Validar formulario de tarjeta nueva
            val numeroTarjeta = vinculacion.campoNumeroTarjeta.text.toString()
            val titularTarjeta = vinculacion.campoTitularTarjeta.text.toString()
            val fechaExpiracion = vinculacion.campoFechaExpiracion.text.toString()
            val cvv = vinculacion.campoCvv.text.toString()

            if (numeroTarjeta.length != 16) {
                mostrarError("Número de tarjeta inválido")
                return false
            }

            if (titularTarjeta.isEmpty()) {
                mostrarError("Ingresa el nombre del titular")
                return false
            }

            if (!esFechaExpiracionValida(fechaExpiracion)) {
                mostrarError("Fecha de expiración inválida (MM/AA)")
                return false
            }

            if (cvv.length != 3) {
                mostrarError("CVV inválido")
                return false
            }
        } else {
            // Validar que se seleccionó una tarjeta guardada
            if (tarjetaSeleccionada == null) {
                mostrarError("Selecciona una tarjeta para el pago")
                return false
            }
        }

        return true
    }

    private fun esFechaExpiracionValida(fechaExpiracion: String): Boolean {
        return fechaExpiracion.matches(Regex("\\d{2}/\\d{2}"))
    }

    private fun mostrarExito(boleto: com.example.accesoseguromvil.modelos.Boleto, pago: Pago) {
        val intent = android.content.Intent().apply {
            putExtra("BOLETO", boleto)
            putExtra("PAGO", pago)
            putExtra("ACTUALIZAR_LISTA", true)
        }
        setResult(RESULT_OK, intent)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("¡Pago Exitoso!")
            .setMessage("Tu compra se ha procesado correctamente.\n\n" +
                    "Evento: ${evento.titulo}\n" +
                    "Cantidad: $cantidad entrada(s)\n" +
                    "Total: $${String.format("%.2f", montoTotal)}\n" +
                    "Código de boleto: ${boleto.codigoQr}\n\n" +
                    "Los boletos también han sido enviados a tu correo electrónico.")
            .setPositiveButton("Aceptar") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun configurarFormateadoresEntrada() {
        vinculacion.campoFechaExpiracion.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) return

                val texto = s.toString()
                if (texto.length == 2 && !texto.contains("/")) {
                    s.append("/")
                }
            }
        })
    }

    private fun actualizarVisibilidadTarjetas() {
        if (tarjetasGuardadas.isNotEmpty()) {
            vinculacion.recyclerViewTarjetas.visibility = android.view.View.VISIBLE
            vinculacion.textoNoTarjetas.visibility = android.view.View.GONE
        } else {
            vinculacion.recyclerViewTarjetas.visibility = android.view.View.GONE
            vinculacion.textoNoTarjetas.visibility = android.view.View.VISIBLE
        }
    }
}