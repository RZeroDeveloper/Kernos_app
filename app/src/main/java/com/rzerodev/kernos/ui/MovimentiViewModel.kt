package com.rzerodev.kernos.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.KernosDatabase
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.data.Ricorrente
import com.rzerodev.kernos.data.Frequenza
import com.rzerodev.kernos.data.scadenzaSuccessiva
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MovimentiViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KernosDatabase.get(application).movimentoDao()

    val movimenti = dao.tutti().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val ricorrenteDao = KernosDatabase.get(application).ricorrenteDao()

    val ricorrenti = ricorrenteDao.tutti().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun salva(movimento: Movimento, ripeti: Frequenza?) {
        viewModelScope.launch {
            dao.salva(movimento)
            if (ripeti != null) {
                val giorno = movimento.data.dayOfMonth
                ricorrenteDao.inserisci(
                    Ricorrente(
                        tipo = movimento.tipo,
                        descrizione = movimento.descrizione,
                        importoCentesimi = movimento.importoCentesimi,
                        categoria = movimento.categoria,
                        giorno = giorno,
                        prossima = scadenzaSuccessiva(movimento.data, giorno, ripeti),
                        frequenza = ripeti
                    )
                )
                ricorrenteDao.genera(LocalDate.now())
            }
        }
    }

    fun eliminaRicorrente(ricorrente: Ricorrente) {
        viewModelScope.launch { ricorrenteDao.elimina(ricorrente) }
    }

    fun aggiornaRicorrente(ricorrente: Ricorrente) {
        viewModelScope.launch {
            ricorrenteDao.aggiorna(ricorrente)
            ricorrenteDao.genera(LocalDate.now())
        }
    }

    fun importa(uri: Uri, onEsito: (String) -> Unit) {
        viewModelScope.launch {
            val messaggio = runCatching {
                val testo = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver
                        .openInputStream(uri)!!
                        .bufferedReader()
                        .use { it.readText() }
                }
                val esito = leggiCsv(testo)
                if (esito == null) {
                    "Intestazione non trovata nel file"
                } else {
                    // Salta le righe già presenti, così puoi reimportare senza doppioni
                    val presenti = dao.elenco()
                        .groupingBy { it.copy(id = 0, categoria = Categoria.ALTRO) }
                        .eachCount()
                        .toMutableMap()
                    val nuovi = esito.movimenti.filter {
                        val chiave = it.copy(categoria = Categoria.ALTRO)
                        val quante = presenti[chiave] ?: 0
                        if (quante > 0) presenti[chiave] = quante - 1
                        quante == 0
                    }
                    dao.inserisci(nuovi)
                    "Importati: ${nuovi.size}, già presenti: " +
                            "${esito.movimenti.size - nuovi.size}, scartati: ${esito.scartate}"
                }
            }.getOrElse { "Impossibile leggere il file" }
            onEsito(messaggio)
        }
    }

    fun elimina(movimento: Movimento) {
        viewModelScope.launch { dao.elimina(movimento) }
    }
}