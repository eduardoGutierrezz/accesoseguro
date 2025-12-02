package com.example.accesoseguromvil.servicios

import com.example.accesoseguromvil.modelos.Boleto

data class RespuestaValidacion(
    val esValido: Boolean,
    val boleto: Boleto?,
    val mensaje: String
)