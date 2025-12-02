package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Evento(
    val id: Int = 0,
    val titulo: String = "",
    val descripcion: String = "",
    val fecha: String = "",
    val hora: String = "",
    val ubicacion: String = "",
    val precio: Double = 0.0,
    val urlImagen: String = "",
    val boletosDisponibles: Int = 0
) : Parcelable