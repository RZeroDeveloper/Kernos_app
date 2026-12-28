package com.rzerodev.kernos.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Verde

/** Entrate e spese dei 12 mesi: toccando un mese si filtra, ritoccandolo si torna a tutti */
@Composable
fun GraficoMesi(mesi: List<TotaleMese>, scelto: Int?, onScegli: (Int?) -> Unit) {
    val massimo = mesi.maxOf { maxOf(it.entrate, it.spese) }.coerceAtLeast(1)
    Row(Modifier.fillMaxWidth()) {
        mesi.forEachIndexed { indice, totale ->
            val mese = indice + 1
            val attivo = scelto == null || scelto == mese
            Column(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (scelto == mese) MaterialTheme.colorScheme.secondaryContainer
                        else Color.Transparent
                    )
                    .clickable { onScegli(if (scelto == mese) null else mese) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    Modifier.height(96.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    listOf(totale.entrate to Verde, totale.spese to Azzurro)
                        .forEach { (valore, colore) ->
                            Box(
                                Modifier
                                    .width(7.dp)
                                    .height(maxOf(4.dp, 96.dp * (valore.toFloat() / massimo)))
                                    .background(
                                        colore.copy(alpha = if (attivo) 1f else 0.35f),
                                        CircleShape
                                    )
                            )
                        }
                }
                Text("GFMAMGLASOND"[indice].toString(), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** Andamento del saldo, disegnato dentro l'intestazione scura */
@Composable
fun GraficoSaldo(punti: List<PuntoSaldo>, modifier: Modifier = Modifier) {
    if (punti.isEmpty()) return
    // Parte da zero, come il saldo del periodo
    val valori = listOf(0L) + punti.map { it.saldo }
    val minimo = valori.min()
    val intervallo = (valori.max() - minimo).coerceAtLeast(1L).toFloat()

    Canvas(modifier) {
        val margine = 4.dp.toPx()
        val altezza = size.height - 2 * margine
        fun y(v: Long) = margine + altezza * (1 - (v - minimo) / intervallo)

        val primo = punti.first().data.toEpochDay() - 1
        val giorni = (punti.last().data.toEpochDay() - primo).toFloat()
        val posizioni = listOf(Offset(0f, y(0))) + punti.map {
            Offset(size.width * (it.data.toEpochDay() - primo) / giorni, y(it.saldo))
        }
        val linea = Path().apply {
            moveTo(posizioni.first().x, posizioni.first().y)
            posizioni.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val area = Path().apply {
            addPath(linea)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(Azzurro.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(
            linea, Azzurro,
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}