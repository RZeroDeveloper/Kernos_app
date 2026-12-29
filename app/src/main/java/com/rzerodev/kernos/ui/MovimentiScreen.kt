package com.rzerodev.kernos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rzerodev.kernos.R
import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.data.TipoMovimento
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.ui.theme.Verde
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private val formatoMese = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ITALY)

@Composable
fun MovimentiScreen(viewModel: MovimentiViewModel = viewModel()) {
    val movimenti by viewModel.movimenti.collectAsStateWithLifecycle()
    var cerca by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf<TipoMovimento?>(null) }
    var anno by rememberSaveable { mutableStateOf<Int?>(null) }
    var mese by rememberSaveable { mutableStateOf<Int?>(null) }
    var categoria by rememberSaveable { mutableStateOf<Categoria?>(null) }
    val avvisi = remember { SnackbarHostState() }
    val ambito = rememberCoroutineScope()
    var dialogoAperto by remember { mutableStateOf(false) }
    var selezionato by remember { mutableStateOf<Movimento?>(null) }
    var ricorrentiAperti by remember { mutableStateOf(false) }

    val visibili = movimenti.filter {
        (tipo == null || it.tipo == tipo) &&
                (categoria == null ||
                        (it.tipo == TipoMovimento.SPESA && it.categoria == categoria)) &&
                (anno == null || it.data.year == anno) &&
                (mese == null || it.data.monthValue == mese) &&
                it.descrizione.contains(cerca.trim(), ignoreCase = true)
    }
    val totale = visibili.sumOf {
        if (it.tipo == TipoMovimento.SPESA) -it.importoCentesimi else it.importoCentesimi
    }
    val anni = listOf<Int?>(null) + movimenti.map { it.data.year }.distinct().sortedDescending()

    Box(Modifier.fillMaxSize()) {
        Column {
            Testata(
                "Movimenti",
                azione = {
                    IconButton(onClick = { ricorrentiAperti = true }) {
                        Icon(
                            painterResource(R.drawable.ic_ricorrenti),
                            contentDescription = "Movimenti ricorrenti",
                            tint = Color.White
                        )
                    }
                }
            ) {
                CampoCerca(cerca) { cerca = it }
                BarraFiltri(
                    listOf(
                        voceFiltro(
                            listOf(null, TipoMovimento.SPESA, TipoMovimento.ENTRATA), tipo,
                            { when (it) { null -> "Tutti"; TipoMovimento.SPESA -> "Spese"; else -> "Entrate" } }
                        ) { tipo = it },
                        voceFiltro(anni, anno, { it?.toString() ?: "Ogni anno" }) { anno = it },
                        voceFiltro(
                            listOf<Int?>(null) + (1..12).toList(), mese,
                            { m ->
                                m?.let {
                                    Month.of(it).getDisplayName(TextStyle.FULL_STANDALONE, Locale.ITALY)
                                } ?: "Ogni mese"
                            }
                        ) { mese = it },
                        voceFiltro(
                            listOf<Categoria?>(null) + Categoria.entries, categoria,
                            { it?.nome ?: "Ogni categoria" }
                        ) { categoria = it }
                    )
                )
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), Arrangement.SpaceBetween) {
                Text(
                    if (visibili.size == 1) "1 movimento" else "${visibili.size} movimenti",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Totale " + formattaEuro(totale), style = MaterialTheme.typography.titleMedium)
            }

            if (visibili.isEmpty()) {
                StatoVuoto(
                    "Nessun movimento",
                    if (movimenti.isEmpty()) "Tocca + per aggiungerne uno."
                    else "Prova a cambiare i filtri."
                )
            }
            val gruppi = visibili.groupBy { YearMonth.from(it.data) }
            LazyColumn(contentPadding = PaddingValues(bottom = 128.dp)) {
                gruppi.forEach { (periodo, voci) ->
                    item(key = periodo.toString()) {
                        Text(
                            periodo.format(formatoMese).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 4.dp)
                        )
                    }
                    items(voci, key = { it.id }) { movimento ->
                        RigaMovimento(movimento) {
                            selezionato = movimento
                            dialogoAperto = true
                        }
                    }
                }
            }
        }
        SnackbarHost(
            avvisi,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp)
        )
        BottoneAggiungi(
            onClick = {
                selezionato = null
                dialogoAperto = true
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 52.dp)
        )
    }

    if (ricorrentiAperti) {
        FoglioRicorrenti(viewModel) { ricorrentiAperti = false }
    }

    if (dialogoAperto) {
        DialogoMovimento(
            iniziale = selezionato,
            precedenti = movimenti,
            onChiudi = { dialogoAperto = false },
            onSalva = { movimento, ripeti ->
                viewModel.salva(movimento, ripeti)
                dialogoAperto = false
            },
            onElimina = {
                viewModel.elimina(it)
                ambito.launch {
                    avvisi.proponiAnnulla("Movimento eliminato") { viewModel.salva(it, false) }
                }
                dialogoAperto = false
            }
        )
    }
}

@Composable
private fun RigaMovimento(movimento: Movimento, onClick: () -> Unit) {
    val spesa = movimento.tipo == TipoMovimento.SPESA
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(46.dp).background(if (spesa) Azzurro else Verde, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                movimento.data.dayOfMonth.toString(),
                color = Inchiostro,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Column(Modifier.weight(1f)) {
            Text(movimento.descrizione, style = MaterialTheme.typography.bodyLarge)
            Text(
                if (spesa) movimento.categoria.nome else "Entrata",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            (if (spesa) "−" else "+") + formattaEuro(movimento.importoCentesimi),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DialogoMovimento(
    iniziale: Movimento?,
    precedenti: List<Movimento>,
    onChiudi: () -> Unit,
    onSalva: (Movimento, Boolean) -> Unit,
    onElimina: (Movimento) -> Unit
) {
    var tipo by remember { mutableStateOf(iniziale?.tipo ?: TipoMovimento.SPESA) }
    var data by remember { mutableStateOf(iniziale?.data ?: LocalDate.now()) }
    var importo by remember {
        mutableStateOf(iniziale?.let { centesimiInTesto(it.importoCentesimi) } ?: "")
    }
    var descrizione by remember { mutableStateOf(iniziale?.descrizione ?: "") }
    var categoria by remember { mutableStateOf(iniziale?.categoria ?: Categoria.ALTRO) }
    var ripeti by remember { mutableStateOf(false) }
    var scegliData by remember { mutableStateOf(false) }
    val centesimi = testoInCentesimi(importo)
    val oggi = LocalDate.now()

    Foglio(
        if (iniziale == null) "Nuovo movimento" else "Modifica movimento",
        onChiudi,
        onElimina = iniziale?.let { { onElimina(it) } },
        testata = {
            SelettoreTipo(tipo) { tipo = it }
            CampoImporto(importo) { importo = it }
        }
    ) {
        val proposte = if (iniziale != null) emptyList() else
            precedenti
                .filter { it.tipo == tipo }
                .groupBy { it.descrizione.lowercase() }
                .values
                .sortedByDescending { it.size }
                .map { it.first() }
        CampoCompletamento(
            descrizione,
            { testo ->
                descrizione = testo
                proposte.firstOrNull { it.descrizione.equals(testo, ignoreCase = true) }
                    ?.let { categoria = it.categoria }
            },
            "Descrizione",
            proposte.map { it.descrizione }
        )

        BloccoRighe {
            if (tipo == TipoMovimento.SPESA) {
                RigaMenu("Categoria", categoria.nome, Categoria.entries, { it.nome }) {
                    categoria = it
                }
                Separatore()
            }
            val valoreData = when (data) {
                oggi -> "Oggi"
                oggi.minusDays(1) -> "Ieri"
                else -> data.format(formatoData)
            }
            RigaMenu(
                "Data", valoreData, listOf(0, 1, 2),
                { listOf("Oggi", "Ieri", "Altra data…")[it] }
            ) {
                when (it) {
                    0 -> data = oggi
                    1 -> data = oggi.minusDays(1)
                    else -> scegliData = true
                }
            }
            if (iniziale == null) {
                Separatore()
                RigaMenu(
                    "Ripeti", if (ripeti) "Ogni mese" else "Mai", listOf(false, true),
                    { if (it) "Ogni mese" else "Mai" }
                ) { ripeti = it }
            }
        }

        BottonePrincipale("Salva", attivo = centesimi != null && descrizione.isNotBlank()) {
            onSalva(
                Movimento(
                    id = iniziale?.id ?: 0,
                    tipo = tipo,
                    data = data,
                    importoCentesimi = centesimi!!,
                    descrizione = descrizione.trim(),
                    categoria = if (tipo == TipoMovimento.SPESA) categoria else Categoria.ALTRO
                ),
                ripeti
            )
        }
    }

    if (scegliData) {
        val stato = rememberDatePickerState(
            initialSelectedDateMillis = data.toEpochDay() * 86_400_000L
        )
        DatePickerDialog(
            onDismissRequest = { scegliData = false },
            confirmButton = {
                TextButton(onClick = {
                    stato.selectedDateMillis?.let {
                        data = LocalDate.ofEpochDay(it / 86_400_000L)
                    }
                    scegliData = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { scegliData = false }) { Text("Annulla") }
            }
        ) { DatePicker(state = stato) }
    }
}

@Composable
private fun FoglioRicorrenti(viewModel: MovimentiViewModel, onChiudi: () -> Unit) {
    val ricorrenti by viewModel.ricorrenti.collectAsStateWithLifecycle()

    Foglio("Movimenti ricorrenti", onChiudi) {
        if (ricorrenti.isEmpty()) {
            Text("Attiva \"Ripeti ogni mese\" quando aggiungi un movimento.")
        }
        ricorrenti.forEach { voce ->
            key(voce.id) {
                Column {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(voce.descrizione, style = MaterialTheme.typography.titleMedium)
                        Text(
                            formattaEuro(voce.importoCentesimi),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        (if (voce.tipo == TipoMovimento.SPESA) "Spesa" else "Entrata") +
                                ", prossima il " + voce.prossima.format(formatoData),
                        style = MaterialTheme.typography.bodySmall
                    )
                    BottoneElimina { viewModel.eliminaRicorrente(voce) }
                }
            }
        }
    }
}