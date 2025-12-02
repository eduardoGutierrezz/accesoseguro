package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.accesoseguromvil.databinding.ActividadRestablecerContrasenaBinding
import com.example.accesoseguromvil.repositorios.RepositorioAutenticacion

class ActividadRestablecerContraseña : AppCompatActivity() {

    private lateinit var binding: ActividadRestablecerContrasenaBinding
    private lateinit var repositorioAutenticacion: RepositorioAutenticacion
    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadRestablecerContrasenaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repositorioAutenticacion = RepositorioAutenticacion(this)
        token = intent.getStringExtra("TOKEN") ?: ""

        if (token.isEmpty()) {
            Toast.makeText(this, "Token inválido", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        configurarListenersClic()
    }

    private fun configurarListenersClic() {
        binding.botonRestablecer.setOnClickListener {
            restablecerContraseña()
        }
    }

    private fun restablecerContraseña() {
        val nuevaContraseña = binding.campoNuevaContrasena.text.toString()
        val confirmarContraseña = binding.campoConfirmarContrasena.text.toString()

        if (validarContraseñas(nuevaContraseña, confirmarContraseña)) {
            binding.botonRestablecer.isEnabled = false
            binding.progressBar.visibility = android.view.View.VISIBLE

            repositorioAutenticacion.restablecerContraseña(token, nuevaContraseña) { exito, mensaje ->
                runOnUiThread {
                    binding.botonRestablecer.isEnabled = true
                    binding.progressBar.visibility = android.view.View.GONE

                    if (exito) {
                        mostrarExito(mensaje ?: "Contraseña restablecida exitosamente")
                        // Regresar al login después de 2 segundos
                        android.os.Handler().postDelayed({
                            val intent = android.content.Intent(this, ActividadLogin::class.java)
                            startActivity(intent)
                            finish()
                        }, 2000)
                    } else {
                        mostrarError(mensaje ?: "Error al restablecer la contraseña")
                    }
                }
            }
        }
    }

    private fun validarContraseñas(contraseña: String, confirmacion: String): Boolean {
        if (contraseña.isEmpty() || confirmacion.isEmpty()) {
            mostrarError("Por favor completa ambos campos")
            return false
        }

        if (contraseña.length < 6) {
            mostrarError("La contraseña debe tener al menos 6 caracteres")
            return false
        }

        if (contraseña != confirmacion) {
            mostrarError("Las contraseñas no coinciden")
            return false
        }

        return true
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun mostrarExito(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}