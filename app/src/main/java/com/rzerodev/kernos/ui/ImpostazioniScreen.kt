package com.rzerodev.kernos.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.ui.theme.Verde
import java.time.LocalDate

@Composable
fun ImpostazioniScreen(
    onIndietro: () -> Unit,
    impostazioni: ImpostazioniViewModel = viewModel(),
    movimenti: MovimentiViewModel = viewModel(),
    backup: BackupViewModel = viewModel()
) {
    val activity = LocalActivity.current as FragmentActivity
    val disponibile = puoAutenticare(activity)
    var scriviLimite by remember { mutableStateOf(false) }
    val sceltaFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            movimenti.importa(uri) { Toast.makeText(activity, it, Toast.LENGTH_LONG).show() }
        }
    }
    val esportaCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) backup.esportaCsv(uri) }
    val salvaBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) backup.salvaBackup(uri) }
    val apriBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) backup.apriBackup(uri) }
    val sceltaCartella = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) impostazioni.impostaCartellaBackup(uri) }

    fun apriSelettore(azione: () -> Unit) {
        impostazioni.ignoraProssimaUscita()
        azione()
    }
    BackHandler(onBack = onIndietro)
    ConfermaRipristino(backup, impostazioni)

    Scaffold { padding ->
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            Testata("Impostazioni", onIndietro = onIndietro)
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Gruppo("Aspetto") {
                    Row(
                        Modifier.padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tema.entries.forEach { tema ->
                            AnteprimaTema(
                                tema = tema,
                                scelto = impostazioni.tema == tema,
                                onClick = { impostazioni.scegliTema(tema) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Gruppo("Sicurezza") {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        Arrangement.spacedBy(16.dp),
                        Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Blocco con impronta")
                            Text(
                                if (disponibile) "Richiesta all'apertura dell'app"
                                else "Prima imposta un'impronta o un PIN nel telefono",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = impostazioni.impronta,
                            enabled = disponibile || impostazioni.impronta,
                            onCheckedChange = { attiva ->
                                if (!disponibile) impostazioni.impostaImpronta(false)
                                else autentica(activity, "Conferma la tua identità") {
                                    impostazioni.impostaImpronta(attiva)
                                }
                            }
                        )
                    }
                }
                Gruppo("Spese") {
                    RigaScelta(
                        "Limite mensile",
                        if (impostazioni.limite > 0) formattaEuro(impostazioni.limite)
                        else "Nessuno"
                    ) { scriviLimite = true }
                }
                Gruppo("Backup automatico") {
                    RigaScelta(
                        "Cartella",
                        impostazioni.backupCartella
                            ?.let { Uri.decode(it).substringAfterLast(':').ifBlank { "Scelta" } }
                            ?: "Scegli"
                    ) { apriSelettore { sceltaCartella.launch(null) } }
                    Separatore()
                    val frequenza: (Int) -> String = {
                        when (it) {
                            1 -> "Ogni giorno"
                            7 -> "Ogni settimana"
                            30 -> "Ogni 30 giorni"
                            else -> "Mai"
                        }
                    }
                    RigaMenu(
                        "Ogni quanto", frequenza(impostazioni.backupGiorni),
                        listOf(0, 1, 7, 30), frequenza
                    ) { impostazioni.impostaFrequenzaBackup(it) }
                    Separatore()
                    Text(
                        if (impostazioni.backupUltimo == 0L) "Nessun backup automatico finora"
                        else "Ultimo: " +
                                LocalDate.ofEpochDay(impostazioni.backupUltimo).format(formatoData),
                        Modifier.padding(vertical = 14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Gruppo("Dati") {
                    Voce("Importa CSV", "Aggiunge i movimenti esportati da Excel") {
                        apriSelettore { sceltaFile.launch(arrayOf("*/*")) }
                    }
                    Separatore()
                    Voce("Esporta CSV", "Solo i movimenti, per aprirli in Excel") {
                        apriSelettore { esportaCsv.launch("kernos-${LocalDate.now()}.csv") }
                    }
                    Separatore()
                    Voce("Salva backup", "Movimenti, desideri e tag in un file") {
                        apriSelettore { salvaBackup.launch("kernos-${LocalDate.now()}.json") }
                    }
                    Separatore()
                    Voce("Ripristina backup", "Sostituisce i dati presenti nell'app") {
                        apriSelettore { apriBackup.launch(arrayOf("*/*")) }
                    }
                }
                Gruppo("Aggiornamenti") { VoceAggiornamenti() }
            }
        }
    }

    if (scriviLimite) {
        var testo by remember {
            mutableStateOf(
                if (impostazioni.limite > 0) centesimiInTesto(impostazioni.limite) else ""
            )
        }
        val valore = if (testo.isBlank()) 0L else testoInCentesimi(testo)
        Foglio(
            "Limite mensile",
            { scriviLimite = false },
            testata = { CampoImporto(testo) { testo = it } }
        ) {
            Text("Lascia vuoto per non avere un limite")
            BottonePrincipale("Salva", attivo = valore != null) {
                impostazioni.impostaLimite(valore!!)
                scriviLimite = false
            }
        }
    }
}

@Composable
private fun ConfermaRipristino(backup: BackupViewModel, impostazioni: ImpostazioniViewModel) {
    val dati = backup.daRipristinare ?: return
    Foglio("Ripristinare il backup?", backup::annullaRipristino) {
        Text(
            "Il file contiene ${dati.movimenti.size} movimenti e " +
                    "${dati.desideri.size} desideri. I dati ora presenti nell'app verranno sostituiti."
        )
        BottonePrincipale("Sostituisci i dati") {
            backup.confermaRipristino(impostazioni::impostaLimite)
        }
        TextButton(onClick = backup::annullaRipristino, modifier = Modifier.fillMaxWidth()) {
            Text("Annulla")
        }
    }
}

@Composable
private fun Voce(titolo: String, descrizione: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titolo)
            Text(
                descrizione,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Gruppo(titolo: String, contenuto: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titolo, style = MaterialTheme.typography.titleLarge)
        BloccoRighe(contenuto)
    }
}

@Composable
private fun AnteprimaTema(tema: Tema, scelto: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val chiaro = Color.White
    val scuro = Color(0xFF0F1213)
    Column(
        modifier.selectable(selected = scelto, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(104.dp)
                .border(
                    if (scelto) 3.dp else 1.dp,
                    if (scelto) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    MaterialTheme.shapes.medium
                )
                .padding(5.dp)
                .clip(MaterialTheme.shapes.small)
        ) {
            Row(Modifier.fillMaxSize()) {
                if (tema != Tema.SCURO) Box(Modifier.weight(1f).fillMaxHeight().background(chiaro))
                if (tema != Tema.CHIARO) Box(Modifier.weight(1f).fillMaxHeight().background(scuro))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth().height(32.dp).background(Inchiostro))
                listOf(Verde, Azzurro).forEach { colore ->
                    Box(
                        Modifier
                            .padding(horizontal = 8.dp)
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(colore, CircleShape)
                    )
                }
            }
        }
        Text(tema.nome, style = MaterialTheme.typography.labelLarge)
    }
}