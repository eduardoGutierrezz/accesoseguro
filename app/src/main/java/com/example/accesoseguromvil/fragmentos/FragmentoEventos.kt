package com.example.accesoseguromvil.fragmentos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accesoseguromvil.actividades.ActividadDetalleEvento
import com.example.accesoseguromvil.adaptadores.AdaptadorEventos
import com.example.accesoseguromvil.databinding.FragmentoEventosBinding
import com.example.accesoseguromvil.modelos.Evento
import com.example.accesoseguromvil.repositorios.RepositorioEventos
import kotlinx.coroutines.launch

class FragmentoEventos : Fragment() {

    private var _binding: FragmentoEventosBinding? = null
    private val binding get() = _binding!!
    private lateinit var adaptadorEventos: AdaptadorEventos
    private lateinit var repositorioEventos: RepositorioEventos

    override fun onCreateView(
        inflater: LayoutInflater,
        contenedor: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentoEventosBinding.inflate(inflater, contenedor, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ⬅️ INICIALIZAR EL REPOSITORIO
        repositorioEventos = RepositorioEventos(requireContext())

        configurarRecyclerView()
        cargarEventos()

        // Configurar el botón flotante
        binding.botonFlotanteBoletos.setOnClickListener {
            // Navegar a la pestaña de boletos (posición 1)
            val viewPager = requireActivity().findViewById<androidx.viewpager2.widget.ViewPager2>(com.example.accesoseguromvil.R.id.viewPager)
            viewPager?.currentItem = 1
        }
    }

    private fun configurarRecyclerView() {
        adaptadorEventos = AdaptadorEventos { evento ->
            navegarADetalleEvento(evento)
        }
        binding.recyclerViewEventos.apply {
            adapter = adaptadorEventos
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun cargarEventos() {
        binding.barraProgreso.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                // ⬅️ USAR EL REPOSITORIO REAL
                val eventos = repositorioEventos.obtenerEventos()

                // ⬅️ AGREGAR LOGS PARA DEPURACIÓN
                println("DEBUG - Eventos obtenidos: ${eventos.size}")
                eventos.forEachIndexed { index, evento ->
                    println("DEBUG - Evento $index: ${evento.titulo} - ${evento.boletosDisponibles} boletos")
                }

                adaptadorEventos.establecerLista(eventos)

                // ⬅️ ELIMINAR LA REFERENCIA A textoEstadoVacio QUE NO EXISTE
                // El RecyclerView se manejará automáticamente

            } catch (e: Exception) {
                mostrarError("Error al cargar eventos: ${e.message}")
            } finally {
                binding.barraProgreso.visibility = View.GONE
            }
        }
    }

    private fun navegarADetalleEvento(evento: Evento) {
        val intent = android.content.Intent(requireContext(), ActividadDetalleEvento::class.java).apply {
            putExtra("EVENTO", evento)
        }
        startActivity(intent)
    }

    private fun mostrarError(mensaje: String) {
        android.widget.Toast.makeText(requireContext(), mensaje, android.widget.Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}