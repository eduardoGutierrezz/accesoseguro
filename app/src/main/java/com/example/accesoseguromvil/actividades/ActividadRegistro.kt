package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.Toast
import com.example.accesoseguromvil.databinding.ActividadRegistroBinding
import com.example.accesoseguromvil.modelos.TipoUsuario
import com.example.accesoseguromvil.modelos.Usuario
import com.example.accesoseguromvil.repositorios.RepositorioAutenticacion

class ActividadRegistro : AppCompatActivity() {

    private lateinit var binding: ActividadRegistroBinding
    private lateinit var repositorioAutenticacion: RepositorioAutenticacion

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repositorioAutenticacion = RepositorioAutenticacion(this)
        configurarListenersClic()
        forzarScrollSiempreActivo()
    }

    private fun forzarScrollSiempreActivo() {
        // Forzar que el ScrollView siempre permita scroll
        binding.scrollView.isVerticalScrollBarEnabled = true
        binding.scrollView.isScrollContainer = true

        // Agregar un listener para asegurar que siempre se pueda scrollear
        binding.scrollView.viewTreeObserver.addOnGlobalLayoutListener {
            // Forzar que el contenido sea más alto que el ScrollView
            val scrollViewHeight = binding.scrollView.height
            val contentHeight = binding.scrollView.getChildAt(0).height

            if (contentHeight <= scrollViewHeight) {
                // Si el contenido es más pequeño, forzar altura mínima
                binding.scrollView.getChildAt(0).minimumHeight = scrollViewHeight + 100
            }
        }

        // También permitir overscroll (efecto de rebote)
        binding.scrollView.overScrollMode = View.OVER_SCROLL_ALWAYS
    }

    private fun configurarListenersClic() {
        binding.botonRegistrar.setOnClickListener {
            intentarRegistro()
        }
    }

    private fun intentarRegistro() {
        val nombre = binding.campoNombre.text.toString().trim()
        val apellidos = binding.campoApellidos.text.toString().trim()
        val direccion = binding.campoDireccion.text.toString().trim()
        val telefono = binding.campoTelefono.text.toString().trim()
        val correo = binding.campoCorreo.text.toString().trim()
        val contraseña = binding.campoContrasenia.text.toString()

        if (validarEntradas(nombre, apellidos, direccion, telefono, correo, contraseña)) {
            registrarUsuario(nombre, apellidos, direccion, telefono, correo, contraseña)
        }
    }

    private fun validarEntradas(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String,
        contraseña: String
    ): Boolean {
        if (nombre.isEmpty()) {
            mostrarError("El nombre es obligatorio")
            binding.campoNombre.requestFocus()
            return false
        }

        if (apellidos.isEmpty()) {
            mostrarError("Los apellidos son obligatorios")
            binding.campoApellidos.requestFocus()
            return false
        }

        if (direccion.isEmpty()) {
            mostrarError("La dirección es obligatoria")
            binding.campoDireccion.requestFocus()
            return false
        }

        if (telefono.isEmpty()) {
            mostrarError("El teléfono es obligatorio")
            binding.campoTelefono.requestFocus()
            return false
        }

        if (correo.isEmpty()) {
            mostrarError("El correo es obligatorio")
            binding.campoCorreo.requestFocus()
            return false
        }

        if (contraseña.isEmpty()) {
            mostrarError("La contraseña es obligatoria")
            binding.campoContrasenia.requestFocus()
            return false
        }

        if (!esCorreoValido(correo)) {
            mostrarError("Por favor ingresa un correo válido")
            binding.campoCorreo.requestFocus()
            return false
        }

        if (contraseña.length < 6) {
            mostrarError("La contraseña debe tener al menos 6 caracteres")
            binding.campoContrasenia.requestFocus()
            return false
        }

        val telefonoLimpio = telefono.replace("[^0-9]".toRegex(), "")
        if (telefonoLimpio.length < 10) {
            mostrarError("El teléfono debe tener al menos 10 dígitos")
            binding.campoTelefono.requestFocus()
            return false
        }

        return true
    }

    private fun registrarUsuario(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String,
        contraseña: String
    ) {
        binding.botonRegistrar.isEnabled = false

        val usuario = Usuario(
            id = 0,
            nombre = nombre,
            apellidos = apellidos,
            correo = correo,
            contraseña = contraseña,
            direccion = direccion,
            telefono = telefono,
            tipoUsuario = determinarTipoUsuario(correo).name,
            remember_token = null
        )

        repositorioAutenticacion.registrar(usuario) { exito, error ->
            runOnUiThread {
                binding.botonRegistrar.isEnabled = true

                if (exito) {
                    mostrarExito("Cuenta creada exitosamente")
                    val intent = Intent(this, ActividadLogin::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    mostrarError(error ?: "Error al crear la cuenta")
                }
            }
        }
    }

    private fun determinarTipoUsuario(correo: String): TipoUsuario {
        return if (correo.endsWith("@accesoseguro.com")) TipoUsuario.TRABAJADOR else TipoUsuario.CLIENTE
    }

    private fun esCorreoValido(correo: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun mostrarExito(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}