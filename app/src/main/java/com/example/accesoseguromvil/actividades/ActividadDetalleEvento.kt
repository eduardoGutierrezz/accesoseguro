package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.accesoseguromvil.databinding.ActividadDetalleEventoBinding
import com.example.accesoseguromvil.modelos.Evento

class ActividadDetalleEvento : AppCompatActivity() {

    private lateinit var binding: ActividadDetalleEventoBinding
    private lateinit var evento: Evento
    private var cantidadSeleccionada = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadDetalleEventoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtener el evento del intent
        evento = intent.getParcelableExtra("EVENTO") ?: run {
            Toast.makeText(this, "Error: No se pudo cargar el evento", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        configurarVistas()
        configurarSelectorCantidad()
        actualizarPrecioTotal()
    }

    private fun configurarVistas() {
        binding.textoTituloEvento.text = evento.titulo
        binding.textoFechaHora.text = "${evento.fecha} - ${evento.hora}"
        binding.textoUbicacion.text = evento.ubicacion
        binding.textoPrecio.text = "$${evento.precio}"
        binding.textoDescripcion.text = evento.descripcion

        // Cargar imagen con Glide
        Glide.with(this)
            .load(evento.urlImagen)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_dialog_alert)
            .into(binding.imagenEvento)

        binding.botonComprarEntradas.setOnClickListener {
            procederAPago()
        }
    }

    private fun configurarSelectorCantidad() {
        // Usa binding en lugar de findViewById
        binding.botonMenos.setOnClickListener {
            if (cantidadSeleccionada > 1) {
                cantidadSeleccionada--
                binding.textoCantidad.text = cantidadSeleccionada.toString()
                actualizarPrecioTotal()
            }
        }

        binding.botonMas.setOnClickListener {
            if (cantidadSeleccionada < minOf(8, evento.boletosDisponibles)) {
                cantidadSeleccionada++
                binding.textoCantidad.text = cantidadSeleccionada.toString()
                actualizarPrecioTotal()
            }
        }

        // Mostrar cantidad inicial
        binding.textoCantidad.text = cantidadSeleccionada.toString()
    }

    private fun actualizarPrecioTotal() {
        val total = evento.precio * cantidadSeleccionada
        binding.textoPrecioTotal.text = "Total: $${String.format("%.2f", total)}"
    }

    private fun procederAPago() {
        if (cantidadSeleccionada > evento.boletosDisponibles) {
            mostrarError("No hay suficientes entradas disponibles")
            return
        }

        val intent = Intent(this, ActividadPago::class.java).apply {
            putExtra("EVENTO", evento)
            putExtra("CANTIDAD", cantidadSeleccionada)
            putExtra("MONTO_TOTAL", evento.precio * cantidadSeleccionada)
        }
        startActivityForResult(intent, CODIGO_SOLICITUD_PAGO)
    }

    override fun onActivityResult(codigoSolicitud: Int, codigoResultado: Int, datos: Intent?) {
        super.onActivityResult(codigoSolicitud, codigoResultado, datos)
        if (codigoSolicitud == CODIGO_SOLICITUD_PAGO && codigoResultado == RESULT_OK) {
            // ⬅️ PASAR el resultado a ActividadInicioCliente
            setResult(RESULT_OK, datos)
            finish()
        }
    }


    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    companion object {
        const val CODIGO_SOLICITUD_PAGO = 1001
    }
}