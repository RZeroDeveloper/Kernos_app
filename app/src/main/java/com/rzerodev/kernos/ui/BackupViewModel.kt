package com.rzerodev.kernos.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rzerodev.kernos.data.DatiBackup
import com.rzerodev.kernos.data.KernosDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BackupViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KernosDatabase.get(application).backupDao()

    var daRipristinare by mutableStateOf<DatiBackup?>(null)
        private set

    fun esportaCsv(uri: Uri) = esegui("CSV esportato", "Esportazione non riuscita") {
        scrivi(uri, creaCsv(dao.movimenti()))
    }

    fun salvaBackup(uri: Uri) = esegui("Backup salvato", "Salvataggio non riuscito") {
        val limite = getApplication<Application>()
            .getSharedPreferences("impostazioni", Context.MODE_PRIVATE)
            .getLong("limite", 0L)
        scrivi(uri, creaJson(dao.leggiTutto().copy(limite = limite)))
    }

    fun apriBackup(uri: Uri) = esegui(null, "Questo file non è un backup di Kernos") {
        val testo = withContext(Dispatchers.IO) {
            getApplication<Application>().contentResolver
                .openInputStream(uri)!!
                .bufferedReader()
                .use { it.readText() }
        }
        daRipristinare = leggiJson(testo)
    }

    fun confermaRipristino(onLimite: (Long) -> Unit) {
        val dati = daRipristinare ?: return
        daRipristinare = null
        esegui("Dati ripristinati", "Ripristino non riuscito") {
            dao.ripristina(dati)
            dati.limite?.let(onLimite)
        }
    }

    fun annullaRipristino() { daRipristinare = null }

    private suspend fun scrivi(uri: Uri, testo: String) = withContext(Dispatchers.IO) {
        getApplication<Application>().contentResolver
            .openOutputStream(uri, "wt")!!
            .bufferedWriter()
            .use { it.write(testo) }
    }

    private fun esegui(riuscito: String?, errore: String, azione: suspend () -> Unit) {
        viewModelScope.launch {
            val messaggio = runCatching { azione() }.fold({ riuscito }, { errore })
            if (messaggio != null) {
                Toast.makeText(getApplication(), messaggio, Toast.LENGTH_LONG).show()
            }
        }
    }
}