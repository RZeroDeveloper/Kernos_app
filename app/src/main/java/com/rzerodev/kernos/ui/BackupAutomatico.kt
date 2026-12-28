package com.rzerodev.kernos.ui

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.rzerodev.kernos.data.KernosDatabase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
            val file = DocumentsContract.createDocument(
                context.contentResolver, padre, "application/json",
                "kernos-auto-${LocalDate.now()}.json"
            )!!
            context.contentResolver.openOutputStream(file, "wt")!!
                .bufferedWriter()
                .use { it.write(creaJson(dati)) }
        }
    }.isSuccess

    if (riuscito) prefs.edit().putLong("backupUltimo", oggi).apply()
    return riuscito
}