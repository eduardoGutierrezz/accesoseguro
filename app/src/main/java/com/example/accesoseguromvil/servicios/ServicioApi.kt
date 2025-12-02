package com.example.accesoseguromvil.servicios

import com.example.accesoseguromvil.modelos.*
import retrofit2.http.*

interface ServicioApi {

    @POST("auth/iniciarSesion")
    suspend fun iniciarSesion(@Body solicitudLogin: SolicitudLogin): RespuestaApi<Usuario>

    @POST("auth/registrar")
    suspend fun registrar(@Body usuario: Usuario): RespuestaApi<Usuario>

    @GET("eventos")
    suspend fun obtenerEventos(): RespuestaApi<List<Evento>>

    @POST("boletos/comprar")
    suspend fun comprarBoletos(@Body solicitudCompra: SolicitudCompra): RespuestaApi<Boleto>

    @GET("boletos/usuario/{usuarioId}")
    suspend fun obtenerBoletosUsuario(@Path("usuarioId") usuarioId: String): RespuestaApi<List<Boleto>>

    @POST("boletos/validar")
    suspend fun validarBoleto(@Body solicitudValidacion: SolicitudValidacion): RespuestaApi<RespuestaValidacion>

    @POST("auth/recuperarContraseña")
    suspend fun recuperarContraseña(@Body solicitudRecuperacion: SolicitudRecuperacion): RespuestaApi<Unit>
}