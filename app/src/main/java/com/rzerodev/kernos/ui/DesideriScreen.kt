package com.rzerodev.kernos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rzerodev.kernos.data.Desiderio
import com.rzerodev.kernos.data.DesiderioConTag
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.ui.theme.Verde
import kotlinx.coroutines.launch

@Composable
fun DesideriScreen(viewModel: DesideriViewModel = viewModel()) {
    val desideri by viewModel.desideri.collectAsStateWithLifecycle()
    val saldo by viewModel.saldo.collectAsStateWithLifecycle()
    var acquistati by rememberSaveable { mutableStateOf(false) }
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }
    var listeAperte by rememberSaveable { mutableStateOf(listOf<String>()) }
    var ordine by rememberSaveable { mutableStateOf("Priorità") }
    val avvisi = remember { SnackbarHostState() }
    val ambito = rememberCoroutineScope()
    var dialogoAperto by remember { mutableStateOf(false) }
    var selezionato by remember { mutableStateOf<DesiderioConTag?>(null) }
    var daAcquistare by remember { mutableStateOf<Desiderio?>(null) }

    val tuttiITag = desideri.flatMap { voce -> voce.tag.map { it.nome } }.distinct().sorted()
    val filtroAttivo = filtro?.takeIf { it in tuttiITag }
    val liste = desideri.map { it.desiderio.lista }.filter { it.isNotEmpty() }.distinct().sorted()
    val visibili = desideri
        .filter { voce ->
            voce.desiderio.acquistato == acquistati &&
                    (filtroAttivo == null || voce.tag.any { it.nome == filtroAttivo })
        }
        .let { lista ->
            when (ordine) {
                "Meno cari" -> lista.sortedBy { it.desiderio.prezzoCentesimi }
                "Più cari" -> lista.sortedByDescending { it.desiderio.prezzoCentesimi }
                "Priorità" -> lista.sortedWith(
                    compareByDescending<DesiderioConTag> { it.desiderio.priorita }
                        .thenBy { it.desiderio.id }
                )
                else -> lista
            }
        }

    val assegnato = mutableMapOf<Long, Long>()
    var disponibile = saldo.coerceAtLeast(0)
    desideri.map { it.desiderio }
        .filter { !it.acquistato }
        .sortedWith(compareByDescending<Desiderio> { it.priorita }.thenBy { it.id })
        .forEach {
            val quota = minOf(disponibile, it.prezzoCentesimi)
            assegnato[it.id] = quota
            disponibile -= quota
        }

    Box(Modifier.fillMaxSize()) {
        Column {
            Testata("Desideri") {
                Text(
                    if (acquistati) "Valore di quelli acquistati" else "Per comprare tutto servono",
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    formattaEuro(visibili.sumOf { it.desiderio.prezzoCentesimi }),
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium
                )
                Text("Il tuo saldo è " + formattaEuro(saldo), color = Azzurro)
            }
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(!acquistati, { acquistati = false }, { Text("Da comprare") })
                FilterChip(acquistati, { acquistati = true }, { Text("Acquistati") })
                FiltroMenu(listOf<String?>(null) + tuttiITag, filtroAttivo, { it ?: "Ogni tag" }) {
                    filtro = it
                }
                FiltroMenu(listOf("Priorità", "Nome", "Meno cari", "Più cari"), ordine, { it }) { ordine = it }
            }
            if (visibili.isEmpty()) {
                StatoVuoto(
                    "Niente da mostrare",
                    if (desideri.isEmpty()) "Tocca + e segna la prossima cosa che vuoi comprare."
                    else "Prova a cambiare i filtri."
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val gruppi = visibili.groupBy { it.desiderio.lista }
                    .toSortedMap(compareBy<String> { it.isEmpty() }.thenBy { it.lowercase() })
                gruppi.forEach { (nomeLista, voci) ->
                    val aperta = nomeLista in listeAperte
                    if (nomeLista.isNotEmpty()) {
                        item(key = "lista-$nomeLista") {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable {
                                        listeAperte =
                                            if (aperta) listeAperte - nomeLista else listeAperte + nomeLista
                                    }
                                    .padding(20.dp),
                                Arrangement.spacedBy(12.dp),
                                Alignment.CenterVertically
                            ) {
                                Text(
                                    (if (aperta) "▾  " else "▸  ") + nomeLista,
                                    Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    formattaEuro(voci.sumOf { it.desiderio.prezzoCentesimi }),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    items(
                        if (nomeLista.isEmpty() || aperta) voci else emptyList(),
                        key = { it.desiderio.id }
                    ) { voce ->
                        val d = voce.desiderio
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = if (nomeLista.isEmpty()) 0.dp else 16.dp)
                                .clip(MaterialTheme.shapes.large)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable {
                                    selezionato = voce
                                    dialogoAperto = true
                                }
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                                Text(
                                    d.nome,
                                    Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    formattaEuro(d.prezzoCentesimi),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                "Priorità " + nomePriorita(d.priorita).lowercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (d.note.isNotBlank()) {
                                Text(d.note, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (voce.tag.isNotEmpty()) {
                                Text(
                                    voce.tag.joinToString("  ") { "#${it.nome}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!d.acquistato) {
                                val quota = assegnato[d.id] ?: 0L
                                val coperto = quota.toFloat() / d.prezzoCentesimi
                                LinearProgressIndicator(
                                    progress = { coperto },
                                    color = if (coperto >= 1f) Verde else Azzurro,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                        .height(8.dp)
                                )
                                Row(
                                    Modifier.fillMaxWidth(),
                                    Arrangement.SpaceBetween,
                                    Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (coperto >= 1f) "Il saldo basta"
                                        else "Mancano " + formattaEuro(d.prezzoCentesimi - quota)
                                    )
                                    Button(onClick = { daAcquistare = d }) { Text("Compra") }
                                }
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(
            avvisi,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 88.dp)
        )
        FloatingActionButton(
            onClick = {
                selezionato = null
                dialogoAperto = true
            },
            containerColor = Azzurro,
            contentColor = Inchiostro,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) { Text("+", fontSize = 28.sp) }
    }

    if (dialogoAperto) {
        DialogoDesiderio(
            iniziale = selezionato,
            liste = liste,
            onChiudi = { dialogoAperto = false },
            onSalva = { desiderio, tag ->
                viewModel.salva(desiderio, tag)
                dialogoAperto = false
            },
            onElimina = {
                val tag = selezionato?.tag?.map { voce -> voce.nome }.orEmpty()
                viewModel.elimina(it)
                ambito.launch {
                    avvisi.proponiAnnulla("Desiderio eliminato") { viewModel.salva(it, tag) }
                }
                dialogoAperto = false
            }
        )
    }

    daAcquistare?.let { desiderio ->
        DialogoAcquisto(
            desiderio = desiderio,
            onChiudi = { daAcquistare = null },
            onConferma = {
                viewModel.acquista(desiderio, it)
                daAcquistare = null
            }
        )
    }
}

@Composable
private fun DialogoDesiderio(
    iniziale: DesiderioConTag?,
    liste: List<String>,
    onChiudi: () -> Unit,
    onSalva: (Desiderio, List<String>) -> Unit,
    onElimina: (Desiderio) -> Unit
) {
    val esistente = iniziale?.desiderio
    var nome by remember { mutableStateOf(esistente?.nome ?: "") }
    var prezzo by remember {
        mutableStateOf(esistente?.let { centesimiInTesto(it.prezzoCentesimi) } ?: "")
    }
    var priorita by remember { mutableStateOf(esistente?.priorita ?: 1) }
    var note by remember { mutableStateOf(esistente?.note ?: "") }
    var lista by remember { mutableStateOf(esistente?.lista ?: "") }
    var tag by remember {
        mutableStateOf(iniziale?.tag?.joinToString(", ") { it.nome } ?: "")
    }
    val centesimi = testoInCentesimi(prezzo)

    Foglio(
        if (esistente == null) "Nuovo desiderio" else "Modifica desiderio",
        onChiudi,
        testata = { CampoImporto(prezzo) { prezzo = it } }
    ) {
        Campo(nome, { nome = it }, "Nome")
        Text("Priorità", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 1, 0).forEach { livello ->
                FilterChip(
                    priorita == livello,
                    { priorita = livello },
                    { Text(nomePriorita(livello)) }
                )
            }
        }
        Campo(note, { note = it }, "Note", righe = 3)
        Campo(lista, { lista = it }, "Lista (es. Setup PC)")
        if (liste.isNotEmpty()) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                liste.forEach { voce ->
                    FilterChip(lista == voce, { lista = if (lista == voce) "" else voce }, { Text(voce) })
                }
            }
        }
        Campo(tag, { tag = it }, "Tag (separati da virgola)")

        BottonePrincipale("Salva", attivo = nome.isNotBlank() && centesimi != null) {
            onSalva(
                Desiderio(
                    id = esistente?.id ?: 0,
                    nome = nome.trim(),
                    prezzoCentesimi = centesimi!!,
                    note = note.trim(),
                    acquistato = esistente?.acquistato ?: false,
                    priorita = priorita,
                    lista = liste.firstOrNull { it.equals(lista.trim(), ignoreCase = true) } ?: lista.trim()
                ),
                tag.split(",")
            )
        }
        if (esistente != null) BottoneElimina(chiediConferma = false) { onElimina(esistente) }
    }
}

@Composable
private fun DialogoAcquisto(
    desiderio: Desiderio,
    onChiudi: () -> Unit,
    onConferma: (Long) -> Unit
) {
    var prezzo by remember { mutableStateOf(centesimiInTesto(desiderio.prezzoCentesimi)) }
    val centesimi = testoInCentesimi(prezzo)

    Foglio(
        "Quanto hai pagato ${desiderio.nome}?",
        onChiudi,
        testata = { CampoImporto(prezzo) { prezzo = it } }
    ) {
        BottonePrincipale("Aggiungi alle spese", attivo = centesimi != null) {
            onConferma(centesimi!!)
        }
    }
}

private fun nomePriorita(livello: Int) = when (livello) {
    2 -> "Alta"
    0 -> "Bassa"
    else -> "Media"
}