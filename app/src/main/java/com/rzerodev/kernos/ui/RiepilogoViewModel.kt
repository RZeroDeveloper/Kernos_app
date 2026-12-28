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
    val mese: Int? = null,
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
    private val mese = MutableStateFlow<Int?>(null)

    val stato = combine(dao.tutti(), anno, mese) { movimenti, a, m ->
        calcola(movimenti, a, m)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Riepilogo())

    fun scegliAnno(valore: Int?) { anno.value = valore }
    fun scegliMese(valore: Int?) { mese.value = valore }

    private fun calcola(tutti: List<Movimento>, a: Int?, m: Int?): Riepilogo {
        val filtrati = tutti.filter {
            (a == null || it.data.year == a) && (m == null || it.data.monthValue == m)
        }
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
        val anni = (tutti.map { it.data.year } + LocalDate.now().year)
            .distinct()
            .sorted()

        // Il grafico dei mesi ignora il filtro del mese, così si può cambiare
        val delPeriodo = tutti.filter { a == null || it.data.year == a }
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
            mesi = mesi,
            categorie = filtrati.filter { it.tipo == TipoMovimento.SPESA }
                .groupBy { it.categoria }
                .map { (categoria, voci) -> categoria to voci.sumOf { it.importoCentesimi } }
                .sortedByDescending { it.second },
            speseMaggiori = filtrati.filter { it.tipo == TipoMovimento.SPESA }
                .sortedByDescending { it.importoCentesimi }
                .take(5),
            anni = anni,
            anno = a,
            mese = m,
            spese = filtrati.filter { it.tipo == TipoMovimento.SPESA }
                .sumOf { it.importoCentesimi },
            entrate = filtrati.filter { it.tipo == TipoMovimento.ENTRATA }
                .sumOf { it.importoCentesimi },
            andamento = andamento
        )
    }
}