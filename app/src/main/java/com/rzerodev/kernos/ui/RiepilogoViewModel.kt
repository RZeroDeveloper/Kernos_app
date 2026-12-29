package com.rzerodev.kernos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.KernosDatabase
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.data.TipoMovimento
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class PuntoSaldo(val data: LocalDate, val saldo: Long)

data class TotaleMese(val entrate: Long = 0, val spese: Long = 0)

data class Riepilogo(
    val anni: List<Int> = emptyList(),
    val anno: Int? = null,
    /** Mesi selezionati, vuoto = tutti */
    val scelti: Set<Int> = emptySet(),
    val spese: Long = 0,
    val entrate: Long = 0,
    val andamento: List<PuntoSaldo> = emptyList(),
    val mesi: List<TotaleMese> = List(12) { TotaleMese() },
    val speseMaggiori: List<Movimento> = emptyList(),
    val categorie: List<Pair<Categoria, Long>> = emptyList()
) {
    val saldo: Long get() = entrate - spese
}

class RiepilogoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KernosDatabase.get(application).movimentoDao()

    // null significa "Tutti"
    private val anno = MutableStateFlow<Int?>(LocalDate.now().year)
    private val scelti = MutableStateFlow<Set<Int>>(emptySet())

    val stato = combine(dao.tutti(), anno, scelti) { movimenti, a, m ->
        calcola(movimenti, a, m)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Riepilogo())

    fun scegliAnno(valore: Int?) { anno.value = valore }

    fun alternaMese(mese: Int) {
        scelti.value = if (mese in scelti.value) scelti.value - mese else scelti.value + mese
    }

    fun azzeraMesi() { scelti.value = emptySet() }

    private fun calcola(tutti: List<Movimento>, a: Int?, m: Set<Int>): Riepilogo {
        val delPeriodo = tutti.filter { a == null || it.data.year == a }
        val filtrati = delPeriodo.filter { m.isEmpty() || it.data.monthValue in m }
        val spese = filtrati.filter { it.tipo == TipoMovimento.SPESA }

        var progressivo = 0L
        val andamento = filtrati
            .groupBy { it.data }
            .toSortedMap()
            .map { (data, delGiorno) ->
                progressivo += delGiorno.sumOf {
                    if (it.tipo == TipoMovimento.ENTRATA) it.importoCentesimi
                    else -it.importoCentesimi
                }
                PuntoSaldo(data, progressivo)
            }

        // Il grafico dei mesi ignora la selezione, così si può cambiare
        val mesi = (1..12).map { numero ->
            val delMese = delPeriodo.filter { it.data.monthValue == numero }
            TotaleMese(
                entrate = delMese.filter { it.tipo == TipoMovimento.ENTRATA }
                    .sumOf { it.importoCentesimi },
                spese = delMese.filter { it.tipo == TipoMovimento.SPESA }
                    .sumOf { it.importoCentesimi }
            )
        }

        return Riepilogo(
            anni = (tutti.map { it.data.year } + LocalDate.now().year).distinct().sorted(),
            anno = a,
            scelti = m,
            spese = spese.sumOf { it.importoCentesimi },
            entrate = filtrati.filter { it.tipo == TipoMovimento.ENTRATA }
                .sumOf { it.importoCentesimi },
            andamento = andamento,
            mesi = mesi,
            speseMaggiori = spese.sortedByDescending { it.importoCentesimi }.take(5),
            categorie = spese.groupBy { it.categoria }
                .map { (categoria, voci) -> categoria to voci.sumOf { it.importoCentesimi } }
                .sortedByDescending { it.second }
        )
    }
}