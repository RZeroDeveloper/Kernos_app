package com.rzerodev.kernos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rzerodev.kernos.data.TipoMovimento
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.ui.theme.Verde

/** Tendina aperta nel riquadro, indicata dalla sua etichetta */
private val LocalMenuAperto = compositionLocalOf<MutableState<String?>?> { null }

/** Riquadro che raccoglie le righe di scelta */
@Composable
fun BloccoRighe(contenuto: @Composable ColumnScope.() -> Unit) {
    val menuAperto = remember { mutableStateOf<String?>(null) }
    CompositionLocalProvider(LocalMenuAperto provides menuAperto) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 18.dp),
            content = contenuto
        )
    }
}

@Composable
fun Separatore() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/** Riga con etichetta a sinistra e valore scelto a destra */
@Composable
fun RigaScelta(etichetta: String, valore: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etichetta)
        Text(
            valore,
            Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Riga che mostra le opzioni subito sotto, in griglia */
@Composable
fun <T> RigaMenu(
    etichetta: String,
    valore: String,
    voci: List<T>,
    nome: (T) -> String,
    onScegli: (T) -> Unit
) {
    val condiviso = LocalMenuAperto.current
    val proprio = remember { mutableStateOf<String?>(null) }
    val stato = condiviso ?: proprio
    val aperto = stato.value == etichetta
    val colonne = voci.size.coerceIn(1, 3)
    Column {
        RigaScelta(etichetta, valore) { stato.value = if (aperto) null else etichetta }
        AnimatedVisibility(aperto) {
            Column(
                Modifier.padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                voci.chunked(colonne).forEach { riga ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        riga.forEach { voce ->
                            val attiva = nome(voce) == valore
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (attiva) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                    .selectable(selected = attiva, role = Role.RadioButton) {
                                        stato.value = null
                                        onScegli(voce)
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    nome(voce),
                                    color = if (attiva) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        repeat(colonne - riga.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** Finestrella per scrivere un testo (tag, note, nuova lista) */
@Composable
fun DialogoTesto(
    titolo: String,
    iniziale: String,
    righe: Int = 1,
    onConferma: (String) -> Unit,
    onChiudi: () -> Unit
) {
    var testo by remember { mutableStateOf(iniziale) }
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text(titolo) },
        text = { Campo(testo, { testo = it }, titolo, righe = righe) },
        confirmButton = { TextButton(onClick = { onConferma(testo.trim()) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onChiudi) { Text("Annulla") } }
    )
}

/** Spesa / Entrata, da mettere dentro l'isola */
@Composable
fun SelettoreTipo(scelto: TipoMovimento, onScegli: (TipoMovimento) -> Unit) {
    Row(Modifier.background(Color(0xFF08252E), CircleShape).padding(4.dp)) {
        TipoMovimento.entries.forEach { voce ->
            val spesa = voce == TipoMovimento.SPESA
            val attivo = scelto == voce
            val sfondo = if (!attivo) Color.Transparent else if (spesa) Azzurro else Verde
            Box(
                Modifier
                    .width(110.dp)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(sfondo)
                    .selectable(selected = attivo, role = Role.RadioButton) { onScegli(voce) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (spesa) "Spesa" else "Entrata",
                    color = if (attivo) Inchiostro else Color.White
                )
            }
        }
    }
}