package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.modelos.Usuario
import com.example.accesoseguromvil.repositorios.RepositorioAutenticacion
import com.example.accesoseguromvil.utilidades.SessionManager

class ActividadLogin : AppCompatActivity() {

    private lateinit var campoCorreo: EditText
    private lateinit var campoContraseña: EditText
    private lateinit var botonIniciarSesion: Button
    private lateinit var textoOlvidasteContraseña: TextView
    private lateinit var textoCrearCuenta: TextView

    private lateinit var repositorioAutenticacion: RepositorioAutenticacion
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.actividad_login)

        // Inicializar vistas manualmente
        campoCorreo = findViewById(R.id.campoCorreo)
        campoContraseña = findViewById(R.id.campoContraseña)
        botonIniciarSesion = findViewById(R.id.botonIniciarSesion)
        textoOlvidasteContraseña = findViewById(R.id.textoOlvidasteContraseña)
        textoCrearCuenta = findViewById(R.id.textoCrearCuenta)

        // Inicializar RepositorioAutenticacion y SessionManager
        repositorioAutenticacion = RepositorioAutenticacion(this)
        sessionManager = SessionManager(this)

        configurarListenersClic()

        // Verificar si ya hay una sesión activa
        //verificarSesionActiva()
    }

    private fun verificarSesionActiva() {
        if (sessionManager.isLoggedIn()) {
            val usuario = sessionManager.getCurrentUser()
            if (usuario != null) {
                navegarAInicioUsuario(usuario.tipoUsuario, usuario)
            }
        }
    }

    private fun configurarListenersClic() {
        botonIniciarSesion.setOnClickListener {
            intentarInicioSesion()
        }

        textoCrearCuenta.setOnClickListener {
            val intent = Intent(this, ActividadRegistro::class.java)
            startActivity(intent)
        }

        textoOlvidasteContraseña.setOnClickListener {
            mostrarDialogoRecuperarContraseña()
        }
    }

    private fun intentarInicioSesion() {
        val correo = campoCorreo.text.toString().trim()
        val contraseña = campoContraseña.text.toString()

        if (validarEntradas(correo, contraseña)) {
            iniciarSesionUsuario(correo, contraseña)
        }
    }

    private fun validarEntradas(correo: String, contraseña: String): Boolean {
        if (correo.isEmpty() || contraseña.isEmpty()) {
            mostrarError("Por favor completa todos los campos")
            return false
        }

        if (!esCorreoValido(correo)) {
            mostrarError("Por favor ingresa un correo válido")
            return false
        }

        return true
    }

    private fun iniciarSesionUsuario(correo: String, contraseña: String) {
        botonIniciarSesion.isEnabled = false

        // ⬅️ AGREGAR LOG PARA DEPURACIÓN
        println("DEBUG - Intentando login con: $correo")

        // ELIMINAR la llamada a determinarTipoUsuario y pasar null o eliminar el parámetro
        repositorioAutenticacion.iniciarSesion(correo, contraseña) { exito, usuario, error ->
            runOnUiThread {
                botonIniciarSesion.isEnabled = true

                // DEPURACIÓN
                println("DEBUG - Respuesta login: exito=$exito, error=$error")
                if (usuario != null) {
                    println("DEBUG - Usuario recibido: ${usuario.nombre} ${usuario.correo}")
                }

                if (exito && usuario != null) {
                    // Guardar usuario en sesión
                    sessionManager.saveUser(usuario)
                    navegarAInicioUsuario(usuario.tipoUsuario, usuario)
                } else {
                    mostrarError(error ?: "Error al iniciar sesión")
                }
            }
        }
    }

    private fun navegarAInicioUsuario(tipoUsuario: String, usuario: Usuario) {
        val intent = when (tipoUsuario) {
            "CLIENTE" -> Intent(this, ActividadInicioCliente::class.java)
            "TRABAJADOR" -> Intent(this, ActividadInicioTrabajador::class.java)
            else -> Intent(this, ActividadInicioCliente::class.java)
        }
        intent.putExtra("USUARIO", usuario)
        startActivity(intent)
        finish()
    }

    private fun esCorreoValido(correo: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
    }

    private fun mostrarDialogoRecuperarContraseña() {
        val editText = EditText(this).apply {
            hint = "Correo electrónico"
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        val dialogo = AlertDialog.Builder(this)
            .setTitle("Recuperar Contraseña")
            .setMessage("Ingresa tu correo electrónico para recuperar tu contraseña")
            .setView(editText)
            .setPositiveButton("Enviar") { dialog, _ ->
                val correo = editText.text.toString().trim()
                if (correo.isNotEmpty()) {
                    repositorioAutenticacion.recuperarContraseña(correo) { exito, error ->
                        runOnUiThread {
                            if (exito) {
                                mostrarMensaje("Se ha enviado un enlace de recuperación a tu correo")
                            } else {
                                mostrarError(error ?: "Error al enviar el correo de recuperación")
                            }
                        }
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .create()
        dialogo.show()
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}