package com.example.accesoseguromvil.actividades

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.accesoseguromvil.databinding.ActividadPerfilClienteBinding
import com.example.accesoseguromvil.modelos.Usuario
import com.example.accesoseguromvil.repositorios.RepositorioAutenticacion

class ActividadPerfilCliente : AppCompatActivity() {

    private lateinit var binding: ActividadPerfilClienteBinding
    private lateinit var usuario: Usuario
    private lateinit var repositorioAutenticacion: RepositorioAutenticacion
    private var modoEdicion = false
    private var datosModificados = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadPerfilClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repositorioAutenticacion = RepositorioAutenticacion(this)

        usuario = intent.getParcelableExtra("USUARIO")!!
        configurarVistas()
        configurarListenersClic()
        configurarNavegacionAtras()
    }

    private fun configurarVistas() {
        mostrarDatosUsuario()

        cambiarModoEdicion(false)
    }

    private fun mostrarDatosUsuario() {
        binding.campoNombre.setText(usuario.nombre)
        binding.campoApellidos.setText(usuario.apellidos)
        binding.campoCorreo.setText(usuario.correo)
        binding.campoDireccion.setText(usuario.direccion)
        binding.campoTelefono.setText(usuario.telefono)
    }

    private fun configurarListenersClic() {
        binding.botonEditarPerfil.setOnClickListener {
            cambiarModoEdicion(true)
        }

        binding.botonGuardarCambios.setOnClickListener {
            guardarCambios()
        }

        binding.botonCancelarEdicion.setOnClickListener {
            cancelarEdicion()
        }

        binding.botonMetodosPago.setOnClickListener {
            irAMetodosPago()
        }

        binding.botonCerrarSesion.setOnClickListener {
            cerrarSesion()
        }

        binding.botonEliminarCuenta.setOnClickListener {
            mostrarDialogoConfirmacionEliminacion()
        }
    }

    private fun cambiarModoEdicion(editar: Boolean) {
        modoEdicion = editar
        datosModificados = false

        // Habilitar/deshabilitar campos editables
        binding.campoNombre.isEnabled = editar
        binding.campoApellidos.isEnabled = editar
        binding.campoDireccion.isEnabled = editar
        binding.campoTelefono.isEnabled = editar

        // Mostrar/ocultar botones
        if (editar) {
            binding.botonEditarPerfil.visibility = android.view.View.GONE
            binding.contenedorBotonesEdicion.visibility = android.view.View.VISIBLE
            binding.campoNombre.requestFocus()
        } else {
            binding.botonEditarPerfil.visibility = android.view.View.VISIBLE
            binding.contenedorBotonesEdicion.visibility = android.view.View.GONE
        }
    }

    private fun guardarCambios() {
        val nuevoNombre = binding.campoNombre.text.toString().trim()
        val nuevosApellidos = binding.campoApellidos.text.toString().trim()
        val nuevaDireccion = binding.campoDireccion.text.toString().trim()
        val nuevoTelefono = binding.campoTelefono.text.toString().trim()

        if (validarCampos(nuevoNombre, nuevosApellidos, nuevaDireccion, nuevoTelefono)) {
            // Verificar si hubo cambios reales
            val huboCambios = nuevoNombre != usuario.nombre ||
                    nuevosApellidos != usuario.apellidos ||
                    nuevaDireccion != usuario.direccion ||
                    nuevoTelefono != usuario.telefono

            if (huboCambios) {
                // Actualizar objeto usuario
                val usuarioActualizado = usuario.copy(
                    nombre = nuevoNombre,
                    apellidos = nuevosApellidos,
                    direccion = nuevaDireccion,
                    telefono = nuevoTelefono
                )

                actualizarUsuarioEnServidor(usuarioActualizado)
            } else {
                mostrarMensaje("No se detectaron cambios")
                cambiarModoEdicion(false)
            }
        }
    }

    private fun irAMetodosPago() {
        val intent = Intent(this, ActividadMetodosPago::class.java)
        intent.putExtra("USUARIO", usuario)
        startActivity(intent)
    }

    private fun validarCampos(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String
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

        if (telefono.length < 10) {
            mostrarError("El teléfono debe tener al menos 10 dígitos")
            binding.campoTelefono.requestFocus()
            return false
        }

        return true
    }

    private fun actualizarUsuarioEnServidor(usuarioActualizado: Usuario) {
        binding.botonGuardarCambios.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        repositorioAutenticacion.actualizarUsuario(
            id = usuario.id,
            nombre = usuarioActualizado.nombre,
            apellidos = usuarioActualizado.apellidos,
            direccion = usuarioActualizado.direccion ?: "",
            telefono = usuarioActualizado.telefono ?: ""
        ) { exito, mensaje ->
            runOnUiThread {
                binding.botonGuardarCambios.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE

                if (exito) {
                    usuario = usuarioActualizado
                    datosModificados = true
                    cambiarModoEdicion(false)
                    mostrarExito(mensaje ?: "Perfil actualizado correctamente")
                    mostrarDatosUsuario()
                } else {
                    mostrarError(mensaje ?: "Error al actualizar el perfil")
                    // Restaurar valores originales en caso de error
                    mostrarDatosUsuario()
                }
            }
        }
    }

    private fun cancelarEdicion() {
        // Restaurar valores originales
        mostrarDatosUsuario()
        cambiarModoEdicion(false)
        mostrarMensaje("Cambios cancelados")
    }

    // FUNCIONALIDAD DE ELIMINACIÓN DE CUENTA
    private fun mostrarDialogoConfirmacionEliminacion() {
        val dialogo = android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Cuenta")
            .setMessage("¿Estás seguro de que quieres eliminar tu cuenta? Esta acción no se puede deshacer y se perderán todos tus datos.")
            .setPositiveButton("Eliminar Cuenta") { dialog, _ ->
                mostrarDialogoConfirmacionFinal()
            }
            .setNegativeButton("Cancelar", null)
            .create()
        dialogo.show()
    }

    private fun mostrarDialogoConfirmacionFinal() {
        val dialogo = android.app.AlertDialog.Builder(this)
            .setTitle("Confirmación Final")
            .setMessage("¿ESTÁS SEGURO? Esta acción es irreversible.")
            .setPositiveButton("SÍ, ELIMINAR CUENTA") { dialog, _ ->
                eliminarCuenta()
            }
            .setNegativeButton("Cancelar", null)
            .create()
        dialogo.show()
    }

    private fun eliminarCuenta() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        repositorioAutenticacion.eliminarUsuario(usuario.id) { exito, mensaje ->
            runOnUiThread {
                binding.progressBar.visibility = android.view.View.GONE

                if (exito) {
                    mostrarExito(mensaje ?: "Cuenta eliminada exitosamente")
                    // Redirigir al login después de eliminar la cuenta
                    redirigirALogin()
                } else {
                    mostrarError(mensaje ?: "Error al eliminar la cuenta")
                }
            }
        }
    }

    private fun redirigirALogin() {
        val intent = Intent(this, ActividadLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()

        Toast.makeText(this, "Cuenta eliminada exitosamente", Toast.LENGTH_SHORT).show()
    }

    private fun cerrarSesion() {
        val dialogo = android.app.AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí, Cerrar Sesión") { dialog, _ ->
                realizarCierreSesion()
            }
            .setNegativeButton("Cancelar", null)
            .create()
        dialogo.show()
    }

    private fun realizarCierreSesion() {
        // Aquí iría la lógica de cierre de sesión (limpiar tokens, etc.)
        val intent = android.content.Intent(this, ActividadLogin::class.java)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
    }

    private fun finalizarActividad() {
        if (datosModificados) {
            val intent = Intent()
            intent.putExtra("USUARIO_ACTUALIZADO", usuario)
            setResult(RESULT_OK, intent)
        }
        finish()
    }

    private fun configurarNavegacionAtras() {
        // Para Android más recientes (API 34+)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finalizarActividad()
            }
        })
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun mostrarExito(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}