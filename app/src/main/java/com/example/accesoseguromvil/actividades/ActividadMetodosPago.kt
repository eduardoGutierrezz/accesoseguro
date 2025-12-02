package com.example.accesoseguromvil.actividades

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.accesoseguromvil.adaptadores.AdaptadorTarjetas
import com.example.accesoseguromvil.databinding.ActividadMetodosPagoBinding
import com.example.accesoseguromvil.modelos.Tarjeta
import com.example.accesoseguromvil.modelos.Usuario
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.AsyncHttpResponseHandler
import com.loopj.android.http.RequestParams // ⬅️ Import corregido
import cz.msebera.android.httpclient.Header
import org.json.JSONObject

class ActividadMetodosPago : AppCompatActivity() {

    private lateinit var binding: ActividadMetodosPagoBinding
    private lateinit var usuario: Usuario
    private lateinit var adaptadorTarjetas: AdaptadorTarjetas
    private val tarjetasGuardadas = mutableListOf<Tarjeta>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadMetodosPagoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usuario = intent.getParcelableExtra("USUARIO")!!
        configurarRecyclerView()
        configurarVista()
        configurarListeners()
        configurarFormateadoresEntrada()
        cargarTarjetasGuardadas()
    }

    private fun configurarVista() {
        binding.textoTitulo.text = "Métodos de Pago"
    }

    private fun configurarListeners() {
        binding.botonAgregarTarjeta.setOnClickListener {
            validarYGuardarTarjeta()
        }

        binding.botonVolver.setOnClickListener {
            finish()
        }
    }

    private fun configurarRecyclerView() {
        adaptadorTarjetas = AdaptadorTarjetas(tarjetasGuardadas) { tarjeta ->
            mostrarDialogoEliminarTarjeta(tarjeta)
        }
        binding.recyclerViewTarjetas.adapter = adaptadorTarjetas
        binding.recyclerViewTarjetas.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
    }

    private fun validarYGuardarTarjeta() {
        val numeroTarjeta = binding.editNumeroTarjeta.text.toString().trim()
        val titular = binding.editTitularTarjeta.text.toString().trim()
        val fechaExpiracion = binding.editFechaExpiracion.text.toString().trim()
        val cvv = binding.editCvv.text.toString().trim()

        if (numeroTarjeta.isEmpty() || titular.isEmpty() || fechaExpiracion.isEmpty() || cvv.isEmpty()) {
            mostrarMensaje("Todos los campos son obligatorios")
            return
        }

        if (numeroTarjeta.length < 16) {
            mostrarMensaje("Número de tarjeta inválido")
            return
        }

        if (cvv.length != 3) {
            mostrarMensaje("CVV debe tener 3 dígitos")
            return
        }

        guardarTarjeta(numeroTarjeta, titular, fechaExpiracion, cvv)
    }

    private fun guardarTarjeta(numeroTarjeta: String, titular: String, fechaExpiracion: String, cvv: String) {
        binding.botonAgregarTarjeta.isEnabled = false
        binding.botonAgregarTarjeta.text = "Guardando..."

        // ⬅️ URL CORREGIDA - usa la misma ruta para todos
        val url = "http://10.109.80.251/var/www/accesoseguro/guardar_tarjeta.php"

        // ⬅️ REQUESTPARAMS CORREGIDO - sin "com.loopj.android.http."
        val params = RequestParams().apply {
            put("usuarioId", usuario.id.toString())
            put("numeroTarjeta", numeroTarjeta)
            put("titularTarjeta", titular)
            put("fechaExpiracion", fechaExpiracion)
            put("cvv", cvv)
        }

        val cliente = AsyncHttpClient()
        cliente.post(url, params, object : AsyncHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<Header>, responseBody: ByteArray) {
                try {
                    val respuesta = JSONObject(String(responseBody))
                    if (respuesta.getBoolean("success")) {
                        mostrarMensaje("Tarjeta guardada exitosamente")
                        limpiarFormulario()
                        cargarTarjetasGuardadas()
                    } else {
                        mostrarMensaje("Error: ${respuesta.getString("message")}")
                    }
                } catch (e: Exception) {
                    mostrarMensaje("Error al procesar respuesta: ${e.message}")
                }
                binding.botonAgregarTarjeta.isEnabled = true
                binding.botonAgregarTarjeta.text = "Agregar Tarjeta"
            }

            override fun onFailure(statusCode: Int, headers: Array<Header>?, responseBody: ByteArray?, error: Throwable?) {
                mostrarMensaje("Error de conexión: $statusCode")
                binding.botonAgregarTarjeta.isEnabled = true
                binding.botonAgregarTarjeta.text = "Agregar Tarjeta"
            }
        })
    }

    private fun configurarFormateadoresEntrada() {
        binding.editFechaExpiracion.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                if (s.isNullOrEmpty()) return

                val texto = s.toString()

                // Auto-insertar "/" después de 2 dígitos
                if (texto.length == 2 && !texto.contains("/")) {
                    s.append("/")
                }

                // Limitar a 5 caracteres (MM/AA)
                if (texto.length > 5) {
                    s.delete(5, texto.length)
                }
            }
        })
    }

    private fun cargarTarjetasGuardadas() {
        val url = "http://10.109.80.251/var/www/accesoseguro/obtener_tarjetas.php?usuarioId=${usuario.id}"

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
                                    tipoTarjeta = tarjetaJson.getString("tipoTarjeta"),
                                    fechaRegistro = tarjetaJson.optString("fechaRegistro", "")
                                )
                                tarjetasGuardadas.add(tarjeta)
                            }

                            adaptadorTarjetas.actualizarTarjetas(tarjetasGuardadas)
                            binding.recyclerViewTarjetas.visibility = android.view.View.VISIBLE
                            binding.textoTarjetasVacio.visibility = android.view.View.GONE
                        } else {
                            binding.recyclerViewTarjetas.visibility = android.view.View.GONE
                            binding.textoTarjetasVacio.visibility = android.view.View.VISIBLE
                        }
                    }
                } catch (e: Exception) {
                    // Error silencioso al cargar
                }
            }

            override fun onFailure(statusCode: Int, headers: Array<Header>?, responseBody: ByteArray?, error: Throwable?) {
                // Error silencioso al cargar
            }
        })
    }

    private fun mostrarDialogoEliminarTarjeta(tarjeta: Tarjeta) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Tarjeta")
            .setMessage("¿Estás seguro de que quieres eliminar la tarjeta ${tarjeta.numeroTarjeta}?")
            .setPositiveButton("Eliminar") { dialog, which ->
                eliminarTarjeta(tarjeta.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarTarjeta(tarjetaId: String) {
        val url = "http://10.109.80.251/var/www/accesoseguro/eliminar_tarjeta.php"

        val params = RequestParams().apply {
            put("tarjetaId", tarjetaId)
        }

        val cliente = AsyncHttpClient()
        cliente.post(url, params, object : AsyncHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<Header>, responseBody: ByteArray) {
                try {
                    val respuesta = JSONObject(String(responseBody))
                    if (respuesta.getBoolean("success")) {
                        mostrarMensaje("Tarjeta eliminada exitosamente")
                        cargarTarjetasGuardadas()
                    } else {
                        mostrarMensaje("Error: ${respuesta.getString("message")}")
                    }
                } catch (e: Exception) {
                    mostrarMensaje("Error al procesar respuesta")
                }
            }

            override fun onFailure(statusCode: Int, headers: Array<Header>?, responseBody: ByteArray?, error: Throwable?) {
                mostrarMensaje("Error de conexión al eliminar tarjeta")
            }
        })
    }

    private fun limpiarFormulario() {
        binding.editNumeroTarjeta.setText("")
        binding.editTitularTarjeta.setText("")
        binding.editFechaExpiracion.setText("")
        binding.editCvv.setText("")
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}