package com.example.accesoseguromvil.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.modelos.BoletoConEvento

class AdaptadorBoletos(
    private val alHacerClic: (BoletoConEvento) -> Unit
) : RecyclerView.Adapter<AdaptadorBoletos.SoporteBoletos>() {

    private var listaBoletosConEvento: List<BoletoConEvento> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, tipoVista: Int): SoporteBoletos {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_boleto, parent, false)
        return SoporteBoletos(view)
    }

    override fun onBindViewHolder(soporte: SoporteBoletos, posicion: Int) {
        soporte.vincular(listaBoletosConEvento[posicion])
    }

    override fun getItemCount(): Int = listaBoletosConEvento.size

    fun establecerLista(nuevaLista: List<BoletoConEvento>) {
        listaBoletosConEvento = nuevaLista
        notifyDataSetChanged()
    }

    inner class SoporteBoletos(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textoNombreEvento: TextView = itemView.findViewById(R.id.textoNombreEvento)
        private val textoFechaEvento: TextView = itemView.findViewById(R.id.textoFechaEvento)
        private val textoHoraEvento: TextView = itemView.findViewById(R.id.textoHoraEvento)
        private val textoFechaCompra: TextView = itemView.findViewById(R.id.textoFechaCompra)
        private val textoCantidad: TextView = itemView.findViewById(R.id.textoCantidad)
        private val textoPrecioTotal: TextView = itemView.findViewById(R.id.textoPrecioTotal)
        private val textoEstado: TextView = itemView.findViewById(R.id.textoEstado)
        private val botonVerQr: Button = itemView.findViewById(R.id.botonVerQr)

        init {
            botonVerQr.setOnClickListener {
                alHacerClic(listaBoletosConEvento[adapterPosition])
            }
        }

        fun vincular(boletoConEvento: BoletoConEvento) {
            val boleto = boletoConEvento.boleto
            val evento = boletoConEvento.evento

            textoNombreEvento.text = "Evento: ${evento.titulo}"
            textoFechaEvento.text = "Fecha del evento: ${evento.fecha}"
            textoHoraEvento.text = "Hora del evento: ${evento.hora}"
            textoFechaCompra.text = "Comprado: ${boleto.fechaCompra ?: "Fecha no disponible"}"
            textoCantidad.text = boleto.cantidad.toString()
            textoPrecioTotal.text = "$${String.format("%.2f", boleto.precioTotal)}"

            when {
                boleto.estaUsado -> {
                    textoEstado.setTextColor(ContextCompat.getColor(itemView.context, R.color.red))
                    textoEstado.text = "USADO"
                }
                else -> {
                    textoEstado.setTextColor(ContextCompat.getColor(itemView.context, R.color.green))
                    textoEstado.text = "VÁLIDO"
                }
            }
        }
    }
}