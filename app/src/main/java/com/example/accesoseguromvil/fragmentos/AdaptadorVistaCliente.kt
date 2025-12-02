package com.example.accesoseguromvil.fragmentos

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class AdaptadorVistaCliente(actividad: FragmentActivity) : FragmentStateAdapter(actividad) {

    override fun getItemCount(): Int = 2

    override fun createFragment(posicion: Int): Fragment {
        return when (posicion) {
            0 -> FragmentoEventos()
            1 -> FragmentoBoletos()
            else -> FragmentoEventos()
        }
    }
}