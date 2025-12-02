package com.example.accesoseguromvil.actividades

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.accesoseguromvil.R
import com.example.accesoseguromvil.databinding.ActividadInicioClienteBinding
import com.example.accesoseguromvil.fragmentos.AdaptadorVistaCliente
import com.example.accesoseguromvil.modelos.Usuario
import com.google.android.material.tabs.TabLayoutMediator

class ActividadInicioCliente : AppCompatActivity() {

    private lateinit var binding: ActividadInicioClienteBinding
    private lateinit var usuario: Usuario

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActividadInicioClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        usuario = intent.getParcelableExtra("USUARIO")!!

        // Configurar toolbar
        setSupportActionBar(binding.barraHerramientas)
        supportActionBar?.title = "Bienvenido ${usuario.nombre}"
        binding.barraHerramientas.setPadding(0, 10, 0, 0)
        binding.barraHerramientas.setBackgroundColor(ContextCompat.getColor(this, R.color.pinkdark))

        configurarViewPager()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_cliente, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_perfil -> {
                navegarAPerfil()
                true
            }
            R.id.menu_cerrar_sesion -> {
                cerrarSesion()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun configurarViewPager() {
        val adaptador = AdaptadorVistaCliente(this)
        binding.viewPager.adapter = adaptador

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { pestaña, posicion ->
            pestaña.text = when (posicion) {
                0 -> "Eventos"
                1 -> "Mis Boletos"
                else -> ""
            }
        }.attach()
    }

    private fun navegarAPerfil() {
        val intent = Intent(this, ActividadPerfilCliente::class.java).apply {
            putExtra("USUARIO", usuario)
        }
        startActivity(intent)
    }

    private fun cerrarSesion() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { dialog, which ->
                realizarCierreSesion()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun realizarCierreSesion() {
        val intent = Intent(this, ActividadLogin::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
    }
}