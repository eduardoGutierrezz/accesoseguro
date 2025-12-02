package com.example.accesoseguromvil.fragmentos

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.adaptadores.AdaptadorBoletos
import com.example.accesoseguromvil.databinding.FragmentoBoletosBinding
import com.example.accesoseguromvil.modelos.Boleto
import com.example.accesoseguromvil.modelos.BoletoConEvento
import com.example.accesoseguromvil.modelos.Evento
import com.example.accesoseguromvil.repositorios.RepositorioBoletos
import com.example.accesoseguromvil.repositorios.RepositorioEventos
import com.example.accesoseguromvil.utilidades.SessionManager
import kotlinx.coroutines.launch

class FragmentoBoletos : Fragment() {

    private var _binding: FragmentoBoletosBinding? = null
    private val binding get() = _binding!!
    private lateinit var adaptadorBoletos: AdaptadorBoletos
    private lateinit var repositorioBoletos: RepositorioBoletos
    private lateinit var repositorioEventos: RepositorioEventos
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        contenedor: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentoBoletosBinding.inflate(inflater, contenedor, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repositorioBoletos = RepositorioBoletos(requireContext())
        repositorioEventos = RepositorioEventos(requireContext())
        sessionManager = SessionManager(requireContext())

        configurarRecyclerView()
        cargarBoletosConEventos()
    }

    override fun onResume() {
        super.onResume()
        cargarBoletosConEventos()
    }

    private fun configurarRecyclerView() {
        adaptadorBoletos = AdaptadorBoletos { boletoConEvento ->
            mostrarDialogoQR(boletoConEvento)
        }
        binding.recyclerViewBoletos.apply {
            adapter = adaptadorBoletos
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun cargarBoletosConEventos() {
        binding.barraProgreso.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val usuarioId = sessionManager.getCurrentUserId()

                // Obtener boletos y eventos en paralelo
                val boletos = repositorioBoletos.obtenerBoletosUsuario(usuarioId)
                val eventos = repositorioEventos.obtenerEventos()

                println("DEBUG - Boletos obtenidos: ${boletos.size}")
                println("DEBUG - Eventos obtenidos: ${eventos.size}")

                // Combinar boletos con sus eventos correspondientes
                val boletosConEvento = combinarBoletosConEventos(boletos, eventos)

                adaptadorBoletos.establecerLista(boletosConEvento)

                if (boletosConEvento.isEmpty()) {
                    mostrarEstadoVacio()
                } else {
                    ocultarEstadoVacio()
                }
            } catch (e: Exception) {
                mostrarError("Error al cargar boletos: ${e.message}")
                e.printStackTrace()
            } finally {
                binding.barraProgreso.visibility = View.GONE
            }
        }
    }

    private fun combinarBoletosConEventos(boletos: List<Boleto>, eventos: List<Evento>): List<BoletoConEvento> {
        return boletos.map { boleto ->
            val eventoCorrespondiente = eventos.find { evento ->
                evento.id == boleto.eventoId
            } ?: crearEventoPorDefecto(boleto.eventoId)

            BoletoConEvento(boleto, eventoCorrespondiente)
        }
    }

    private fun crearEventoPorDefecto(eventoId: Int): Evento {
        return Evento(
            id = eventoId,
            titulo = "Evento no disponible",
            descripcion = "Información del evento no encontrada",
            fecha = "Fecha no disponible",
            hora = "Hora no disponible",
            ubicacion = "Ubicación no disponible",
            precio = 0.0,
            urlImagen = "",
            boletosDisponibles = 0
        )
    }

    private fun mostrarDialogoQR(boletoConEvento: BoletoConEvento) {
        val boleto = boletoConEvento.boleto
        val evento = boletoConEvento.evento

        try {
            val barcodeEncoder = com.journeyapps.barcodescanner.BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(
                boleto.codigoQr,
                com.google.zxing.BarcodeFormat.QR_CODE,
                400,
                400
            )

            val dialog = android.app.AlertDialog.Builder(requireContext())
                .setTitle("Código QR del Boleto")
                .setView(crearVistaQR(bitmap, boletoConEvento))
                .setPositiveButton("Cerrar", null)
                .create()

            dialog.setOnShowListener {
                // Personalizar botones
                val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPrimaryDark))
                positiveButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.backround))

                // Personalizar título
                val titleView = dialog.findViewById<TextView>(android.R.id.title)
                titleView?.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPrimaryDark))
                titleView?.textSize = 18f

                // Personalizar fondo
                dialog.window?.setBackgroundDrawableResource(R.drawable.negro)
            }

            dialog.show()

        } catch (e: Exception) {
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Código QR del Boleto")
                .setMessage("Evento: ${evento.titulo}\\nCantidad: ${boleto.cantidad} entrada(s)\nCódigo: ${boleto.codigoQr}")
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }

    private fun crearVistaQR(bitmap: android.graphics.Bitmap, boletoConEvento: BoletoConEvento): View {
        val boleto = boletoConEvento.boleto
        val evento = boletoConEvento.evento

        val inflater = LayoutInflater.from(requireContext())
        val view = inflater.inflate(com.example.accesoseguromvil.R.layout.dialogo_qr, null)

        val imageView = view.findViewById<android.widget.ImageView>(com.example.accesoseguromvil.R.id.imageViewQR)
        val textoEvento = view.findViewById<android.widget.TextView>(com.example.accesoseguromvil.R.id.textoEventoQR)
        val textoDetalles = view.findViewById<android.widget.TextView>(com.example.accesoseguromvil.R.id.textoDetallesQR)

        imageView.setImageBitmap(bitmap)

        // Información principal
        textoEvento.text = "Evento: ${evento.titulo}\nFecha: ${evento.fecha}"

        // Información detallada
        val estado = if (boleto.estaUsado) "USADO" else "VÁLIDO"
        textoDetalles.text = "Cantidad: ${boleto.cantidad} entrada(s)\n" +
                "Estado: $estado\n" +
                "Código: ${boleto.codigoQr}\n" +
                "Comprado: ${boleto.fechaCompra ?: "N/A"}"

        return view
    }

    private fun mostrarEstadoVacio() {
        binding.textoEstadoVacio.visibility = View.VISIBLE
        binding.recyclerViewBoletos.visibility = View.GONE
    }

    private fun ocultarEstadoVacio() {
        binding.textoEstadoVacio.visibility = View.GONE
        binding.recyclerViewBoletos.visibility = View.VISIBLE
    }

    private fun mostrarError(mensaje: String) {
        android.widget.Toast.makeText(requireContext(), mensaje, android.widget.Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}