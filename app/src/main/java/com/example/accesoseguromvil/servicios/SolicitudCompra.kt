package com.example.accesoseguromvil.servicios

import com.example.accesoseguromvil.modelos.Pago

data class SolicitudCompra(
    val eventoId: String,
    val usuarioId: String,
    val cantidad: Int,
    val pago: Pago
)