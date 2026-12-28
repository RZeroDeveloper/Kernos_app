package com.rzerodev.kernos.ui

import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.data.TipoMovimento
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class EsitoLettura(val movimenti: List<Movimento>, val scartate: Int)

private val formatoCsv = DateTimeFormatter.ofPattern("d/M/[uuuu][uu]")

/** Divide il testo in righe e celle, rispettando le virgolette */
private fun dividi(testo: String, separatore: Char): List<List<String>> {
    val righe = mutableListOf<List<String>>()
    var riga = mutableListOf<String>()
    val cella = StringBuilder()
    var traVirgolette = false
    var i = 0
    while (i < testo.length) {
        val c = testo[i]
        when {
            traVirgolette && c == '"' && testo.getOrNull(i + 1) == '"' -> {
                cella.append('"')
                i++
            }
            c == '"' -> traVirgolette = !traVirgolette
            !traVirgolette && c == separatore -> {
                riga.add(cella.toString().trim())
                cella.clear()
            }
            !traVirgolette && c == '\n' -> {
                riga.add(cella.toString().trim())
                cella.clear()
                righe.add(riga)
                riga = mutableListOf()
            }
            else -> cella.append(c)
        }
        i++
    }
    riga.add(cella.toString().trim())
    righe.add(riga)
    return righe
}

/** Restituisce null se non trova l'intestazione */
fun leggiCsv(testo: String): EsitoLettura? {
    val pulito = testo.removePrefix("\uFEFF")
    for (separatore in listOf(';', ',', '\t')) {
        val righe = dividi(pulito, separatore)
        for ((numero, riga) in righe.withIndex()) {
            val inizio = riga.indexOfFirst { it.equals("Tipo", ignoreCase = true) }
            if (inizio < 0) continue
            val intestazione = riga.drop(inizio).take(4).map { it.lowercase() }
            if (intestazione != listOf("tipo", "data", "importo", "descrizione")) continue

            val movimenti = mutableListOf<Movimento>()
            var scartate = 0
            for (dati in righe.drop(numero + 1)) {
                val celle = List(4) { dati.getOrElse(inizio + it) { "" } }
                if (celle.all { it.isEmpty() }) continue

                val tipo = when (celle[0].lowercase()) {
                    "spesa" -> TipoMovimento.SPESA
                    "entrata" -> TipoMovimento.ENTRATA
                    else -> null
                }
                val data = runCatching { LocalDate.parse(celle[1], formatoCsv) }.getOrNull()
                val importo = testoInCentesimi(celle[2])

                if (tipo == null || data == null || importo == null) {
                    scartate++
                } else {
                    movimenti.add(
                        Movimento(
                            tipo = tipo,
                            data = data,
                            importoCentesimi = importo,
                            descrizione = celle[3],
                            // La quinta colonna è facoltativa
                            categoria = Categoria.entries.firstOrNull {
                                it.nome.equals(dati.getOrElse(inizio + 4) { "" }, ignoreCase = true)
                            } ?: Categoria.ALTRO
                        )
                    )
                }
            }
            return EsitoLettura(movimenti, scartate)
        }
    }
    return null
}