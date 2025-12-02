package com.example.accesoseguromvil.servicios

data class RespuestaApi<T>(
    val exito: Boolean,
    val datos: T? = null,
    val mensaje: String? = null
)