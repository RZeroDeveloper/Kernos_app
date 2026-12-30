package com.rzerodev.kernos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.Desiderio
import com.rzerodev.kernos.data.KernosDatabase
import com.rzerodev.kernos.data.TipoMovimento
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DesideriViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KernosDatabase.get(application).desiderioDao()

    val desideri = dao.tutti().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    /** Saldo di tutti i movimenti, per capire cosa ci si può permettere */
    val saldo = KernosDatabase.get(application).movimentoDao().tutti()
        .map { movimenti ->
            movimenti.sumOf {
                if (it.tipo == TipoMovimento.ENTRATA) it.importoCentesimi
                else -it.importoCentesimi
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun salva(desiderio: Desiderio, tag: List<String>) {
        viewModelScope.launch { dao.salva(desiderio, tag) }
    }

    fun elimina(desiderio: Desiderio) {
        viewModelScope.launch { dao.elimina(desiderio) }
    }

    fun acquista(desiderio: Desiderio, importoCentesimi: Long, categoria: Categoria) {
        viewModelScope.launch {
            dao.acquista(desiderio, importoCentesimi, LocalDate.now(), categoria)
        }
    }

    fun annullaAcquisto(desiderio: Desiderio) {
        viewModelScope.launch { dao.annullaAcquisto(desiderio) }
    }
}