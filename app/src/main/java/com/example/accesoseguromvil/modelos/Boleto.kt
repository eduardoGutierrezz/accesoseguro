package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Boleto(
    val id: Int = 0,
    val eventoId: Int = 0,
    val usuarioId: Int = 0,
    val fechaCompra: String?,
    val cantidad: Int = 0,
    val precioTotal: Double = 0.0,
    val codigoQr: String = "",
    var estaUsado: Boolean = false
) : Parcelable