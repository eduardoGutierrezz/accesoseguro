package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Tarjeta(
    val id: String,
    val numeroTarjeta: String,
    val titularTarjeta: String,
    val fechaExpiracion: String,
    val tipoTarjeta: String,
    val fechaRegistro: String = ""
) : Parcelable