package com.rzerodev.kernos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rzerodev.kernos.R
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
                    .background(Inchiostro, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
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
                GraficoMesi(stato.mesi, stato.mese, viewModel::scegliMese)

                // Mese scelto, oppure quello in corso se si guarda l'anno attuale
                val oggi = LocalDate.now()
                val meseLimite = stato.mese ?: oggi.monthValue.takeIf { stato.anno == oggi.year }
                if (impostazioni.limite > 0 && stato.anno != null && meseLimite != null) {
                    RiquadroLimite(
                        meseLimite,
                        stato.mesi[meseLimite - 1].spese,
                        impostazioni.limite
                    )
                }

                if (stato.categorie.isNotEmpty()) {
                    Text("Dove vanno i soldi", style = MaterialTheme.typography.titleLarge)
                    stato.categorie.forEach { (categoria, centesimi) ->
                        BarraCategoria(categoria.nome, centesimi, stato.spese)
                    }
                }

                if (stato.speseMaggiori.isNotEmpty()) {
                    Text("Spese più alte", style = MaterialTheme.typography.titleLarge)
                    stato.speseMaggiori.forEach { spesa ->
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(spesa.descrizione)
                                Text(
                                    spesa.data.format(formatoData),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                formattaEuro(spesa.importoCentesimi),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
        // Resta scura dietro l'orologio anche quando si scorre
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(Inchiostro)
        )
    }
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

/** Quota di una categoria sul totale delle spese */
@Composable
private fun BarraCategoria(nome: String, centesimi: Long, totale: Long) {
    val quota = centesimi.toFloat() / totale.coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("$nome  ${(quota * 100).roundToInt()}%")
            Text(formattaEuro(centesimi), style = MaterialTheme.typography.titleMedium)
        }
        LinearProgressIndicator(
            progress = { quota },
            color = Azzurro,
            trackColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().height(10.dp)
        )
    }
}

@Composable
private fun RiquadroLimite(mese: Int, speso: Long, limite: Long) {
    val superato = speso > limite
    val nome = Month.of(mese).getDisplayName(TextStyle.FULL_STANDALONE, Locale.ITALY)
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Limite di $nome", style = MaterialTheme.typography.labelLarge)
        Text(
            if (superato) "Superato di " + formattaEuro(speso - limite)
            else "Ti restano " + formattaEuro(limite - speso),
            style = MaterialTheme.typography.headlineSmall,
            color = if (superato) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
        LinearProgressIndicator(
            progress = { (speso.toFloat() / limite).coerceAtMost(1f) },
            color = if (superato) Corallo else Azzurro,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.fillMaxWidth().height(10.dp)
        )
        Text(
            formattaEuro(speso) + " spesi su " + formattaEuro(limite),
            style = MaterialTheme.typography.bodySmall
        )
    }
}