package com.example.accesoseguromvil.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.modelos.Evento

class AdaptadorEventos(
    private val alHacerClic: (Evento) -> Unit
) : ListAdapter<Evento, AdaptadorEventos.SoporteEventos>(ComparadorEventos()) {

    override fun onCreateViewHolder(parent: ViewGroup, tipoVista: Int): SoporteEventos {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evento, parent, false)
        return SoporteEventos(view)
    }

    override fun onBindViewHolder(soporte: SoporteEventos, posicion: Int) {
        soporte.vincular(getItem(posicion))
    }

    fun establecerLista(nuevaLista: List<Evento>) {
        submitList(nuevaLista)
    }

    inner class SoporteEventos(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imagenEvento: ImageView = itemView.findViewById(R.id.imagenEvento)
        private val textoTitulo: TextView = itemView.findViewById(R.id.textoTituloEvento)
        private val textoFecha: TextView = itemView.findViewById(R.id.textoFechaEvento)
        private val textoUbicacion: TextView = itemView.findViewById(R.id.textoUbicacionEvento)
        private val textoPrecio: TextView = itemView.findViewById(R.id.textoPrecioEvento)
        private val botonComprar: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.botonComprarEvento)

        init {
            // Click en toda la tarjeta
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    alHacerClic(getItem(adapterPosition))
                }
            }

            // Click específico en el botón comprar
            botonComprar.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    alHacerClic(getItem(adapterPosition))
                }
            }
        }

        fun vincular(evento: Evento) {
            // Configurar título
            textoTitulo.text = evento.titulo

            // Configurar fecha y hora
            textoFecha.text = "${evento.fecha} • ${evento.hora}"

            // Configurar ubicación
            textoUbicacion.text = evento.ubicacion

            // Configurar precio
            textoPrecio.text = "$${evento.precio}"

            // Aquí puedes cargar la imagen si tienes una URL
            // Por ejemplo usando Glide:
            /*
            Glide.with(itemView.context)
                .load(evento.urlImagen)
                .placeholder(R.drawable.placeholder_evento)
                .error(R.drawable.placeholder_evento)
                .into(imagenEvento)
            */

            // Opcional: Mostrar boletos disponibles en el botón
            if (evento.boletosDisponibles > 0) {
                botonComprar.text = "Comprar"
                botonComprar.isEnabled = true
            } else {
                botonComprar.text = "Agotado"
                botonComprar.isEnabled = false
            }
        }
    }
}

class ComparadorEventos : DiffUtil.ItemCallback<Evento>() {
    override fun areItemsTheSame(itemViejo: Evento, itemNuevo: Evento): Boolean {
        return itemViejo.id == itemNuevo.id
    }

    override fun areContentsTheSame(itemViejo: Evento, itemNuevo: Evento): Boolean {
        return itemViejo == itemNuevo
    }
}