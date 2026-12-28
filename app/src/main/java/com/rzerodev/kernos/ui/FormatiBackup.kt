package com.rzerodev.kernos.ui

import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.DatiBackup
import com.rzerodev.kernos.data.Desiderio
import com.rzerodev.kernos.data.DesiderioTag
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.data.Ricorrente
import com.rzerodev.kernos.data.Tag
import com.rzerodev.kernos.data.TipoMovimento
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Stesso formato letto dall'importazione, apribile anche con Excel */
fun creaCsv(movimenti: List<Movimento>): String = buildString {
    append("\uFEFFTipo;Data;Importo;Descrizione;Categoria\r\n")
    movimenti.forEach {
        val tipo = if (it.tipo == TipoMovimento.SPESA) "Spesa" else "Entrata"
        val descrizione = "\"" + it.descrizione.replace("\"", "\"\"") + "\""
        append("$tipo;${it.data.format(formatoData)};")
        append("${centesimiInTesto(it.importoCentesimi)};$descrizione;${it.categoria.nome}\r\n")
    }
}

private fun <T> List<T>.inJson(converti: (T) -> JSONObject) = JSONArray(map(converti))

private fun <T> JSONObject.lista(nome: String, converti: (JSONObject) -> T): List<T> {
    val voci = getJSONArray(nome)
    return List(voci.length()) { converti(voci.getJSONObject(it)) }
}

fun creaJson(dati: DatiBackup): String = JSONObject()
    .put("versione", 1)
    .put("movimenti", dati.movimenti.inJson {
        JSONObject()
            .put("id", it.id)
            .put("tipo", it.tipo.name)
            .put("data", it.data.toString())
            .put("importo", it.importoCentesimi)
            .put("descrizione", it.descrizione)
            .put("categoria", it.categoria.name)
    })
    .put("desideri", dati.desideri.inJson {
        JSONObject()
            .put("id", it.id)
            .put("nome", it.nome)
            .put("prezzo", it.prezzoCentesimi)
            .put("note", it.note)
            .put("acquistato", it.acquistato)
            .put("priorita", it.priorita)
    })
    .put("tag", dati.tag.inJson { JSONObject().put("id", it.id).put("nome", it.nome) })
    .put("legami", dati.legami.inJson {
        JSONObject().put("desiderio", it.desiderioId).put("tag", it.tagId)
    })
    .put("ricorrenti", dati.ricorrenti.inJson {
        JSONObject()
            .put("id", it.id)
            .put("tipo", it.tipo.name)
            .put("descrizione", it.descrizione)
            .put("importo", it.importoCentesimi)
            .put("categoria", it.categoria.name)
            .put("giorno", it.giorno)
            .put("prossima", it.prossima.toString())
    })
    .toString(2)

/** Lancia un'eccezione se il file non è un backup valido */
fun leggiJson(testo: String): DatiBackup {
    val radice = JSONObject(testo)
    require(radice.getInt("versione") == 1)
    return DatiBackup(
        movimenti = radice.lista("movimenti") {
            Movimento(
                id = it.getLong("id"),
                tipo = TipoMovimento.valueOf(it.getString("tipo")),
                data = LocalDate.parse(it.getString("data")),
                importoCentesimi = it.getLong("importo"),
                descrizione = it.getString("descrizione"),
                // I backup precedenti non hanno la categoria
                categoria = Categoria.valueOf(it.optString("categoria", "ALTRO"))
            )
        },
        desideri = radice.lista("desideri") {
            Desiderio(
                id = it.getLong("id"),
                nome = it.getString("nome"),
                prezzoCentesimi = it.getLong("prezzo"),
                note = it.getString("note"),
                acquistato = it.getBoolean("acquistato"),
                priorita = it.optInt("priorita", 1)
            )
        },
        tag = radice.lista("tag") { Tag(it.getLong("id"), it.getString("nome")) },
        legami = radice.lista("legami") {
            DesiderioTag(it.getLong("desiderio"), it.getLong("tag"))
        },
        // I backup precedenti non hanno i ricorrenti
        ricorrenti = if (!radice.has("ricorrenti")) emptyList() else radice.lista("ricorrenti") {
            Ricorrente(
                id = it.getLong("id"),
                tipo = TipoMovimento.valueOf(it.getString("tipo")),
                descrizione = it.getString("descrizione"),
                importoCentesimi = it.getLong("importo"),
                categoria = Categoria.valueOf(it.getString("categoria")),
                giorno = it.getInt("giorno"),
                prossima = LocalDate.parse(it.getString("prossima"))
            )
        }
    )
}