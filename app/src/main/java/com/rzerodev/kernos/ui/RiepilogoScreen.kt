package com.rzerodev.kernos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rzerodev.kernos.R
import com.rzerodev.kernos.data.Movimento
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Corallo
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.ui.theme.Verde
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RiepilogoScreen(
    onImpostazioni: () -> Unit,
    viewModel: RiepilogoViewModel = viewModel(),
    impostazioni: ImpostazioniViewModel = viewModel()
) {
    val stato by viewModel.stato.collectAsStateWithLifecycle()

    IconeStatoChiare()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Inchiostro)
                    .statusBarsPadding()
                    .padding(top = 8.dp, bottom = 16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Selettore dell'anno: null significa tutti
                    val anni = listOf<Int?>(null) + stato.anni
                    val posizione = anni.indexOf(stato.anno)
                    TextButton(
                        enabled = posizione > 0,
                        onClick = { viewModel.scegliAnno(anni[posizione - 1]) }
                    ) { Text("‹", color = Color.White, style = MaterialTheme.typography.headlineSmall) }
                    Text(
                        stato.anno?.toString() ?: "Sempre",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(
                        enabled = posizione in 0 until anni.lastIndex,
                        onClick = { viewModel.scegliAnno(anni[posizione + 1]) }
                    ) { Text("›", color = Color.White, style = MaterialTheme.typography.headlineSmall) }

                    Row(Modifier.weight(1f), Arrangement.End) {
                        IconButton(onClick = onImpostazioni) {
                            Icon(
                                painterResource(R.drawable.ic_impostazioni),
                                contentDescription = "Impostazioni",
                                tint = Color.White
                            )
                        }
                    }
                }

                Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Text("Saldo", color = Color.White.copy(alpha = 0.7f))
                    Text(
                        formattaEuro(stato.saldo),
                        color = if (stato.saldo < 0) Corallo else Color.White,
                        style = MaterialTheme.typography.displayMedium
                    )
                }
                GraficoSaldo(stato.andamento, Modifier.fillMaxWidth().height(130.dp))
            }

            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Riquadro("Entrate", stato.entrate, Verde, Modifier.weight(1f))
                    Riquadro("Spese", stato.spese, Azzurro, Modifier.weight(1f))
                }

                Scheda {
                    Row(
                        Modifier.fillMaxWidth().height(48.dp),
                        Arrangement.SpaceBetween,
                        Alignment.CenterVertically
                    ) {
                        Text("Mese per mese", style = MaterialTheme.typography.titleMedium)
                        if (stato.scelti.isNotEmpty()) {
                            TextButton(onClick = viewModel::azzeraMesi) { Text("Tutti i mesi") }
                        }
                    }
                    GraficoMesi(stato.mesi, stato.scelti, viewModel::alternaMese)
                }

                // Mesi scelti, oppure quello in corso se si guarda l'anno attuale
                val oggi = LocalDate.now()
                val mesiLimite = stato.scelti.ifEmpty {
                    if (stato.anno == oggi.year) setOf(oggi.monthValue) else emptySet()
                }
                if (impostazioni.limite > 0 && stato.anno != null && mesiLimite.isNotEmpty()) {
                    RiquadroLimite(
                        if (mesiLimite.size == 1) "Limite di " + Month.of(mesiLimite.first())
                            .getDisplayName(TextStyle.FULL_STANDALONE, Locale.ITALY)
                        else "Limite di ${mesiLimite.size} mesi",
                        mesiLimite.sumOf { stato.mesi[it - 1].spese },
                        impostazioni.limite * mesiLimite.size
                    )
                }

                if (stato.categorie.isNotEmpty()) {
                    Titolo("Dove vanno i soldi")
                    Scheda {
                        stato.categorie.forEachIndexed { indice, (categoria, centesimi) ->
                            if (indice > 0) Separatore()
                            BarraCategoria(categoria.nome, centesimi, stato.spese)
                        }
                    }
                }

                if (stato.speseMaggiori.isNotEmpty()) {
                    Titolo("Spese più alte")
                    Scheda {
                        stato.speseMaggiori.forEachIndexed { indice, spesa ->
                            if (indice > 0) Separatore()
                            RigaSpesa(indice + 1, spesa)
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(Inchiostro)
        )
    }
}

@Composable
private fun Titolo(testo: String) {
    Text(
        testo,
        Modifier.padding(start = 4.dp, top = 8.dp),
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
private fun Scheda(contenuto: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        content = contenuto
    )
}

@Composable
private fun Riquadro(nome: String, centesimi: Long, colore: Color, modifier: Modifier) {
    Column(
        modifier.background(colore, MaterialTheme.shapes.large).padding(16.dp)
    ) {
        Text(nome, color = Inchiostro, style = MaterialTheme.typography.labelLarge)
        Text(formattaEuro(centesimi), color = Inchiostro, style = MaterialTheme.typography.titleLarge)
    }
}

/** Barra arrotondata senza il puntino di quella standard */
@Composable
private fun Barra(quota: Float, colore: Color, fondo: Color) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(fondo)) {
        Box(
            Modifier
                .fillMaxWidth(quota.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(colore, CircleShape)
        )
    }
}

/** Quota di una categoria sul totale delle spese */
@Composable
private fun BarraCategoria(nome: String, centesimi: Long, totale: Long) {
    val quota = centesimi.toFloat() / totale.coerceAtLeast(1)
    Column(
        Modifier.padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            Text(nome)
            Text(
                "${(quota * 100).roundToInt()}%",
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(formattaEuro(centesimi), style = MaterialTheme.typography.titleMedium)
        }
        Barra(quota, Azzurro, MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun RigaSpesa(posizione: Int, spesa: Movimento) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(posizione.toString(), style = MaterialTheme.typography.labelLarge) }
        Column(Modifier.weight(1f)) {
            Text(spesa.descrizione)
            Text(
                spesa.data.format(formatoData),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(formattaEuro(spesa.importoCentesimi), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun RiquadroLimite(titolo: String, speso: Long, limite: Long) {
    val superato = speso > limite
    Scheda {
        Column(
            Modifier.padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(titolo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (superato) "Superato di " + formattaEuro(speso - limite)
                else "Ti restano " + formattaEuro(limite - speso),
                color = if (superato) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall
            )
            Barra(
                speso.toFloat() / limite,
                if (superato) Corallo else Azzurro,
                MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                formattaEuro(speso) + " spesi su " + formattaEuro(limite),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}