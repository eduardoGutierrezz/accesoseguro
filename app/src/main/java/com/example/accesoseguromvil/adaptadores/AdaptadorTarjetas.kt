package com.example.accesoseguromvil.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.modelos.Tarjeta


class AdaptadorTarjetas(
    private var tarjetas: List<Tarjeta>,
    private val onEliminarClickListener: (tarjeta: Tarjeta) -> Unit
) : RecyclerView.Adapter<AdaptadorTarjetas.TarjetaViewHolder>() {

    class TarjetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textoTipoTarjeta: TextView = itemView.findViewById(R.id.textoTipoTarjeta)
        val textoNumeroTarjeta: TextView = itemView.findViewById(R.id.textoNumeroTarjeta)
        val textoTitular: TextView = itemView.findViewById(R.id.textoTitular)
        val textoExpiracion: TextView = itemView.findViewById(R.id.textoExpiracion)
        val botonEliminar: Button = itemView.findViewById(R.id.botonEliminar)
        val textoPrincipal: TextView = itemView.findViewById(R.id.textoPrincipal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarjetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarjeta, parent, false)
        return TarjetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TarjetaViewHolder, position: Int) {
        val tarjeta = tarjetas[position]

        holder.textoTipoTarjeta.text = tarjeta.tipoTarjeta
        holder.textoNumeroTarjeta.text = tarjeta.numeroTarjeta
        holder.textoTitular.text = tarjeta.titularTarjeta
        holder.textoExpiracion.text = "Exp: ${tarjeta.fechaExpiracion}"

        // Mostrar "Principal" solo para la primera tarjeta
        holder.textoPrincipal.visibility = if (position == 0) View.VISIBLE else View.GONE

        // Configurar botón eliminar
        holder.botonEliminar.setOnClickListener {
            onEliminarClickListener(tarjeta)
        }
    }

    override fun getItemCount(): Int = tarjetas.size

    fun actualizarTarjetas(nuevasTarjetas: List<Tarjeta>) {
        tarjetas = nuevasTarjetas
        notifyDataSetChanged()
    }
}