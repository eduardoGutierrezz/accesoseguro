package com.example.accesoseguromvil.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.modelos.Tarjeta

class AdaptadorSeleccionTarjetas(
    private var tarjetas: List<Tarjeta>,
    private var tarjetaSeleccionadaId: String = "",
    private val onTarjetaSeleccionada: (Tarjeta) -> Unit
) : RecyclerView.Adapter<AdaptadorSeleccionTarjetas.TarjetaViewHolder>() {

    class TarjetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val radioButton: RadioButton = itemView.findViewById(R.id.radioTarjeta)
        val textoNumeroTarjeta: TextView = itemView.findViewById(R.id.textoNumeroTarjeta)
        val textoTitular: TextView = itemView.findViewById(R.id.textoTitular)
        val textoExpiracion: TextView = itemView.findViewById(R.id.textoExpiracion)
        val textoTipoTarjeta: TextView = itemView.findViewById(R.id.textoTipoTarjeta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarjetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarjeta_seleccion, parent, false)
        return TarjetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TarjetaViewHolder, position: Int) {
        val tarjeta = tarjetas[position]

        holder.textoNumeroTarjeta.text = tarjeta.numeroTarjeta
        holder.textoTitular.text = tarjeta.titularTarjeta
        holder.textoExpiracion.text = "Exp: ${tarjeta.fechaExpiracion}"
        holder.textoTipoTarjeta.text = tarjeta.tipoTarjeta

        // Marcar la tarjeta seleccionada
        holder.radioButton.isChecked = tarjeta.id == tarjetaSeleccionadaId

        holder.radioButton.setOnClickListener {
            tarjetaSeleccionadaId = tarjeta.id
            onTarjetaSeleccionada(tarjeta)
            notifyDataSetChanged() // Actualizar para mostrar solo una seleccionada
        }

        // Hacer toda la tarjeta clickeable
        holder.itemView.setOnClickListener {
            holder.radioButton.isChecked = true
            tarjetaSeleccionadaId = tarjeta.id
            onTarjetaSeleccionada(tarjeta)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = tarjetas.size

    fun actualizarTarjetas(nuevasTarjetas: List<Tarjeta>) {
        tarjetas = nuevasTarjetas
        notifyDataSetChanged()
    }

    fun getTarjetaSeleccionada(): Tarjeta? {
        return tarjetas.find { it.id == tarjetaSeleccionadaId }
    }
}