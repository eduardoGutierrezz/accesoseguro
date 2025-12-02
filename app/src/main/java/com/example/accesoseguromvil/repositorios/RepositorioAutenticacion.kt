package com.example.accesoseguromvil.repositorios

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.accesoseguromvil.modelos.Usuario
import org.json.JSONObject

class RepositorioAutenticacion(private val context: Context) {

    private val requestQueue: RequestQueue = Volley.newRequestQueue(context)
    private val urlBase = "http://10.109.80.251/var/www/accesoseguro"

    // ⬅️ ELIMINAR el parámetro tipoUsuario
    fun iniciarSesion(
        correo: String,
        contraseña: String,
        callback: (Boolean, Usuario?, String?) -> Unit
    ) {
        val url = "$urlBase/login.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val usuarioJson = jsonObject.getJSONObject("usuario")
                        val usuario = Usuario(
                            id = usuarioJson.getInt("id"),
                            nombre = usuarioJson.getString("nombre"),
                            apellidos = usuarioJson.getString("apellidos"),
                            correo = usuarioJson.getString("correo"),
                            contraseña = "", // No guardamos la contraseña
                            direccion = usuarioJson.optString("direccion", ""),
                            telefono = usuarioJson.optString("telefono", ""),
                            tipoUsuario = usuarioJson.getString("tipoUsuario"),
                            remember_token = usuarioJson.optString("remember_token", "")
                        )
                        callback(true, usuario, null)
                    } else {
                        val error = jsonObject.getString("message")
                        callback(false, null, error)
                    }
                } catch (e: Exception) {
                    callback(false, null, "Error al procesar la respuesta: ${e.message}")
                }
            },
            { error ->
                callback(false, null, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["correo"] = correo
                params["contraseña"] = contraseña
                return params
            }
        }

        requestQueue.add(stringRequest)
    }

    fun recuperarContraseña(correo: String, callback: (Boolean, String?) -> Unit) {
        val url = "$urlBase/recuperar_password.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")
                    val message = jsonObject.getString("message")
                    callback(success, message)
                } catch (e: Exception) {
                    callback(false, "Error al procesar la respuesta")
                }
            },
            { error ->
                callback(false, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["correo"] = correo
                return params
            }
        }

        requestQueue.add(stringRequest)
    }

    fun actualizarUsuario(
        id: Int,
        nombre: String,
        apellidos: String,
        direccion: String?,
        telefono: String?,
        callback: (Boolean, String?) -> Unit
    ) {
        val url = "$urlBase/actualizar_usuario.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")
                    val message = jsonObject.getString("message")
                    callback(success, message)
                } catch (e: Exception) {
                    callback(false, "Error al procesar la respuesta")
                }
            },
            { error ->
                callback(false, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["id"] = id.toString()
                params["nombre"] = nombre
                params["apellidos"] = apellidos
                params["direccion"] = direccion ?: ""
                params["telefono"] = telefono ?: ""
                return params
            }
        }

        requestQueue.add(stringRequest)
    }

    fun eliminarUsuario(
        id: Int,
        callback: (Boolean, String?) -> Unit
    ) {
        val url = "$urlBase/eliminar_usuario.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")
                    val message = jsonObject.getString("message")
                    callback(success, message)
                } catch (e: Exception) {
                    callback(false, "Error al procesar la respuesta")
                }
            },
            { error ->
                callback(false, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["id"] = id.toString()
                return params
            }
        }

        requestQueue.add(stringRequest)
    }

    fun registrar(
        usuario: Usuario,
        callback: (Boolean, String?) -> Unit
    ) {
        val url = "$urlBase/registro.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    println("DEBUG - Respuesta del registro: $response")

                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")

                    if (success) {
                        val message = jsonObject.getString("message")
                        callback(true, message)
                    } else {
                        val error = jsonObject.getString("message")
                        callback(false, error)
                    }
                } catch (e: Exception) {
                    println("DEBUG - Error al procesar registro: ${e.message}")
                    callback(false, "Error al procesar la respuesta del servidor")
                }
            },
            { error ->
                callback(false, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["nombre"] = usuario.nombre
                params["apellidos"] = usuario.apellidos
                params["correo"] = usuario.correo
                params["contraseña"] = usuario.contraseña
                params["direccion"] = usuario.direccion ?: ""
                params["telefono"] = usuario.telefono ?: ""
                params["tipoUsuario"] = usuario.tipoUsuario
                return params
            }
        }

        requestQueue.add(stringRequest)
    }

    fun restablecerContraseña(
        token: String,
        nuevaContraseña: String,
        callback: (Boolean, String?) -> Unit
    ) {
        val url = "$urlBase/reset_password.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    println("DEBUG - Respuesta restablecimiento: $response")
                    val jsonObject = JSONObject(response)
                    val success = jsonObject.getBoolean("success")
                    val message = jsonObject.getString("message")
                    callback(success, message)
                } catch (e: Exception) {
                    println("DEBUG - Error al procesar restablecimiento: ${e.message}")
                    callback(false, "Error al procesar la respuesta del servidor")
                }
            },
            { error ->
                callback(false, "Error de conexión: ${error.message}")
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["token"] = token
                params["nueva_contraseña"] = nuevaContraseña
                return params
            }
        }

        requestQueue.add(stringRequest)
    }
}