package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Pago(
    val id: Int = 0,
    val boletoId: Int = 0,
    val numeroTarjeta: String = "",
    val titularTarjeta: String = "",
    val fechaExpiracion: String = "",
    val cvv: String = "",
    val monto: Double = 0.0,
    val fechaCompra: String = ""
) : Parcelable