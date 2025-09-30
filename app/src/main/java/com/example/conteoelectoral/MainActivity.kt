package com.example.conteoelectoral

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {
    private lateinit var etTotalElectores: EditText
    private lateinit var btnIniciar: Button
    private lateinit var tvEstado: TextView
    private lateinit var etEdad: EditText
    private lateinit var btnCand1: Button
    private lateinit var btnCand2: Button
    private lateinit var btnCand3: Button
    private lateinit var btnTerminar: Button
    private lateinit var tvResultados: TextView

    private var totalElectores = 0
    private var electorActual = 0
    private var votos1 = 0
    private var votos2 = 0
    private var votos3 = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTotalElectores = findViewById(R.id.etTotalElectores)
        btnIniciar = findViewById(R.id.btnIniciar)
        tvEstado = findViewById(R.id.tvEstado)
        etEdad = findViewById(R.id.etEdad)
        btnCand1 = findViewById(R.id.btnCand1)
        btnCand2 = findViewById(R.id.btnCand2)
        btnCand3 = findViewById(R.id.btnCand3)
        btnTerminar = findViewById(R.id.btnTerminar)
        tvResultados = findViewById(R.id.tvResultados)

        setVotingEnabled(false)

        btnIniciar.setOnClickListener { iniciarProceso() }
        btnCand1.setOnClickListener { votar(1) }
        btnCand2.setOnClickListener { votar(2) }
        btnCand3.setOnClickListener { votar(3) }
        btnTerminar.setOnClickListener { mostrarResultados() }
    }

    private fun iniciarProceso() {
        val n = etTotalElectores.text.toString().trim().toIntOrNull()
        if (n == null || n <= 0) {
            toast("Ingresa N electores válido")
            return
        }
        totalElectores = n
        electorActual = 1
        votos1 = 0; votos2 = 0; votos3 = 0

        etTotalElectores.isEnabled = false
        btnIniciar.isEnabled = false
        setVotingEnabled(true)
        actualizarEstado()
        tvResultados.text = "Resultados: —"
        etEdad.setText("")
    }

    private fun votar(candidato: Int) {
        val edad = etEdad.text.toString().trim().toIntOrNull()
        if (edad == null) {
            toast("Ingresa una edad válida")
            return
        }
        if (edad < 18) {
            toast("Menor de edad: no puede votar")
            avanzarElector()
            return
        }
        when (candidato) {
            1 -> votos1++
            2 -> votos2++
            3 -> votos3++
        }
        avanzarElector()
    }

    private fun avanzarElector() {
        etEdad.setText("")
        electorActual++
        if (electorActual > totalElectores) {
            setVotingEnabled(false)
            tvEstado.text = "Votación finalizada — presiona Terminar"
        } else {
            actualizarEstado()
        }
    }

    private fun actualizarEstado() {
        tvEstado.text = "Elector: $electorActual de $totalElectores"
    }

    private fun setVotingEnabled(enabled: Boolean) {
        etEdad.isEnabled = enabled
        btnCand1.isEnabled = enabled
        btnCand2.isEnabled = enabled
        btnCand3.isEnabled = enabled
        btnTerminar.isEnabled = true
    }

    private fun mostrarResultados() {
        val resultados = listOf(1 to votos1, 2 to votos2, 3 to votos3)
        val maxVotos = resultados.maxOf { it.second }
        val ganadores = resultados.filter { it.second == maxVotos }.map { it.first }

        val mensaje = if (ganadores.size > 1) {
            "Empate entre: ${ganadores.joinToString(", ") { "#$it" }} con $maxVotos votos"
        } else {
            val ganador = ganadores.first()
            val segundo = resultados.sortedByDescending { it.second }[1].second
            val margen = maxVotos - segundo
            "Ganador: Candidato #$ganador con $maxVotos votos (margen $margen)"
        }

        tvResultados.text = "C1=$votos1, C2=$votos2, C3=$votos3\n$mensaje"

        AlertDialog.Builder(this)
            .setTitle("Resultados")
            .setMessage("C1=$votos1, C2=$votos2, C3=$votos3\n$mensaje")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}