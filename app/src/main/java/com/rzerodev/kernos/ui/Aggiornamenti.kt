package com.rzerodev.kernos.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import java.time.OffsetDateTime
import java.time.ZoneId
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val REPO = "RZeroDeveloper/Kernos_app"

private data class Versione(val nome: String, val apk: String)

private suspend fun ultimaVersione(): Versione = withContext(Dispatchers.IO) {
    val connessione = URL("https://api.github.com/repos/$REPO/releases/latest")
        .openConnection() as HttpURLConnection
    try {
        connessione.connectTimeout = 10_000
        connessione.readTimeout = 10_000
        val json = JSONObject(connessione.inputStream.bufferedReader().use { it.readText() })
        val allegati = json.getJSONArray("assets")
        val apk = (0 until allegati.length())
            .map { allegati.getJSONObject(it) }
            .first { it.getString("name").endsWith(".apk") }
        Versione(
            json.getString("tag_name").removePrefix("v"),
            apk.getString("browser_download_url")
        )
    } finally {
        connessione.disconnect()
    }
}

private fun piuRecente(nuova: String, attuale: String): Boolean {
    val a = nuova.split('.').map { it.toIntOrNull() ?: 0 }
    val b = attuale.split('.').map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(a.size, b.size)) {
        val differenza = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (differenza != 0) return differenza > 0
    }
    return false
}

private suspend fun dataPubblicazione(context: Context, versione: String): String? =
    withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("impostazioni", Context.MODE_PRIVATE)
        val chiave = "dataVersione_$versione"
        prefs.getString(chiave, null) ?: runCatching {
            val connessione = URL("https://api.github.com/repos/$REPO/releases/tags/v$versione")
                .openConnection() as HttpURLConnection
            try {
                connessione.connectTimeout = 10_000
                connessione.readTimeout = 10_000
                val json = JSONObject(connessione.inputStream.bufferedReader().use { it.readText() })
                OffsetDateTime.parse(json.getString("published_at"))
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .format(formatoData)
                    .also { prefs.edit().putString(chiave, it).apply() }
            } finally {
                connessione.disconnect()
            }
        }.getOrNull()
    }

@Composable
fun VoceAggiornamenti() {
    val context = LocalContext.current
    val ambito = rememberCoroutineScope()
    val attuale = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
    }
    var messaggio by remember { mutableStateOf("") }
    var data by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(attuale) { data = dataPubblicazione(context, attuale) }
    var nuova by remember { mutableStateOf<Versione?>(null) }
    var cercando by remember { mutableStateOf(false) }

    Column {
        RigaScelta("Versione $attuale", data ?: "") {}
        Separatore()
        RigaScelta("Cerca aggiornamenti", "") {
            if (!cercando) {
                cercando = true
                nuova = null
                messaggio = "Controllo in corso…"
                ambito.launch {
                    runCatching { ultimaVersione() }
                        .onSuccess {
                            if (piuRecente(it.nome, attuale)) {
                                nuova = it
                                messaggio = "Disponibile la versione ${it.nome}"
                            } else {
                                messaggio = "Hai già l'ultima versione"
                            }
                        }
                        .onFailure { messaggio = "Impossibile controllare gli aggiornamenti" }
                    cercando = false
                }
            }
        }
        if (messaggio.isNotEmpty()) Text(messaggio)
        nuova?.let { versione ->
            BottonePrincipale("Scarica") {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(versione.apk)))
            }
        }
        if (messaggio.isNotEmpty()) Spacer(Modifier.height(14.dp))
    }
}