package com.rzerodev.kernos.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

enum class Tema(val nome: String) { SISTEMA("Sistema"), CHIARO("Chiaro"), SCURO("Scuro") }

class ImpostazioniViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("impostazioni", Context.MODE_PRIVATE)

    var tema by mutableStateOf(Tema.valueOf(prefs.getString("tema", null) ?: Tema.SISTEMA.name))
        private set
    var impronta by mutableStateOf(prefs.getBoolean("impronta", false))
        private set
    /** Limite di spesa mensile in centesimi, 0 se non impostato */
    var limite by mutableStateOf(prefs.getLong("limite", 0L))
        private set
    var bloccato by mutableStateOf(impronta)
        private set

    /** Evita di riaprire la richiesta a ripetizione dopo un annullamento */
    var richiestaMostrata = false
    private var ignoraUscita = false

    fun scegliTema(valore: Tema) {
        tema = valore
        prefs.edit().putString("tema", valore.name).apply()
    }

    fun impostaImpronta(attiva: Boolean) {
        impronta = attiva
        prefs.edit().putBoolean("impronta", attiva).apply()
    }

    fun impostaLimite(centesimi: Long) {
        limite = centesimi
        prefs.edit().putLong("limite", centesimi).apply()
    }

    fun sblocca() { bloccato = false }

    fun ignoraProssimaUscita() { ignoraUscita = true }

    fun uscita() {
        if (impronta && !ignoraUscita) {
            bloccato = true
            richiestaMostrata = false
        }
    }

    fun rientro() { ignoraUscita = false }
}