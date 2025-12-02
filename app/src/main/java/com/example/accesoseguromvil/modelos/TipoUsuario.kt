package com.example.accesoseguromvil.modelos

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
enum class TipoUsuario : Parcelable {
    CLIENTE, TRABAJADOR
}