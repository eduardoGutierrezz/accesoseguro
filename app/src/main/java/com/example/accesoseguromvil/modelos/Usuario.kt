package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Usuario(

    val id: Int,
    val nombre: String,
    val apellidos: String,
    val correo: String,
    val contraseña: String,
    val direccion: String?,
    val telefono: String?,
    val tipoUsuario: String,
    val remember_token: String?

) : Parcelable