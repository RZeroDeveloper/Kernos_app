package com.rzerodev.kernos.ui

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import com.rzerodev.kernos.data.KernosDatabase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BACKUP_DA_TENERE = 3
private val nomeBackup = Regex("""kernos-auto-\d{4}-\d{2}-\d{2}( \(\d+\))?\.json""")

/** Backup automatici nella cartella, dal più recente */
private fun elencoBackup(context: Context, albero: Uri): List<Pair<String, Uri>> {
    val figli = DocumentsContract.buildChildDocumentsUriUsingTree(
        albero, DocumentsContract.getTreeDocumentId(albero)
    )
    val trovati = mutableListOf<Pair<String, Uri>>()
    context.contentResolver.query(
        figli,
        arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME),
        null, null, null
    )?.use { cursore ->
        while (cursore.moveToNext()) {
            val nome = cursore.getString(1) ?: continue
            if (nomeBackup.matches(nome)) {
                trovati.add(
                    nome to DocumentsContract.buildDocumentUriUsingTree(albero, cursore.getString(0))
                )
            }
        }
    }
    return trovati.sortedByDescending { it.first }
}

suspend fun backupAutomatico(context: Context, forza: Boolean = false): Boolean? {
    val prefs = context.getSharedPreferences("impostazioni", Context.MODE_PRIVATE)
    val giorni = prefs.getInt("backupGiorni", 0)
    val cartella = prefs.getString("backupCartella", null)
    if (giorni == 0 || cartella == null) return null
    val oggi = LocalDate.now().toEpochDay()
    if (!forza && oggi - prefs.getLong("backupUltimo", 0L) < giorni) return null

    val riuscito = runCatching {
        withContext(Dispatchers.IO) {
            val dati = KernosDatabase.get(context).backupDao().leggiTutto()
                .copy(limite = prefs.getLong("limite", 0L))
            val albero = Uri.parse(cartella)
            val padre = DocumentsContract.buildDocumentUriUsingTree(
                albero, DocumentsContract.getTreeDocumentId(albero)
            )
            val nome = "kernos-auto-${LocalDate.now()}.json"
            // Se il file di oggi esiste già lo sovrascrive, senza creare copie
            val file = elencoBackup(context, albero).firstOrNull { it.first == nome }?.second
                ?: DocumentsContract.createDocument(
                    context.contentResolver, padre, "application/json", nome
                )!!
            context.contentResolver.openOutputStream(file, "wt")!!
                .bufferedWriter()
                .use { it.write(creaJson(dati)) }

            // Un errore nella pulizia non annulla il backup appena fatto
            runCatching {
                elencoBackup(context, albero).drop(BACKUP_DA_TENERE).forEach {
                    DocumentsContract.deleteDocument(context.contentResolver, it.second)
                }
            }
        }
    }.isSuccess

    if (riuscito) prefs.edit().putLong("backupUltimo", oggi).apply()
    return riuscito
}