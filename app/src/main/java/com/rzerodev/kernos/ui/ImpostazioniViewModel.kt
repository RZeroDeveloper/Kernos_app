package com.rzerodev.kernos.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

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
    /** Ogni quanti giorni salvare il backup, 0 = mai */
    var backupGiorni by mutableStateOf(prefs.getInt("backupGiorni", 0))
        private set
    var backupCartella by mutableStateOf(prefs.getString("backupCartella", null))
        private set
    var backupUltimo by mutableStateOf(prefs.getLong("backupUltimo", 0L))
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

    fun impostaFrequenzaBackup(giorni: Int) {
        backupGiorni = giorni
        prefs.edit().putInt("backupGiorni", giorni).apply()
        eseguiBackup()
    }

    fun impostaCartellaBackup(uri: Uri) {
        // Mantiene il permesso anche dopo il riavvio del telefono
        getApplication<Application>().contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        backupCartella = uri.toString()
        prefs.edit().putString("backupCartella", uri.toString()).apply()
        eseguiBackup(forza = true)
    }

    fun eseguiBackup(forza: Boolean = false) {
        viewModelScope.launch {
            val esito = backupAutomatico(getApplication(), forza) ?: return@launch
            backupUltimo = prefs.getLong("backupUltimo", 0L)
            if (!esito) {
                Toast.makeText(getApplication(), "Backup automatico non riuscito", Toast.LENGTH_LONG)
                    .show()
            }
        }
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