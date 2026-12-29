package com.rzerodev.kernos.ui

import android.app.Activity
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro

private val FondoPillola = Color(0xFF08252E)
private val TestoPillola = Color(0xFFD5F1FB)

@Composable
fun BottoneAggiungi(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(16.dp)
    Box(
        modifier
            .size(54.dp)
            .shadow(4.dp, forma)
            .background(Azzurro)
            .border(1.5.dp, Inchiostro, forma)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Aggiungi" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            val spessore = 2.5.dp.toPx()
            val bordo = spessore / 2
            drawLine(
                Inchiostro, Offset(bordo, center.y),
                Offset(size.width - bordo, center.y), spessore, StrokeCap.Round
            )
            drawLine(
                Inchiostro, Offset(center.x, bordo),
                Offset(center.x, size.height - bordo), spessore, StrokeCap.Round
            )
        }
    }
}

/** Pillola da usare dentro l'isola */
@Composable
fun Pillola(testo: String, attiva: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .background(if (attiva) Azzurro else FondoPillola)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            testo,
            color = if (attiva) Inchiostro else TestoPillola,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

class Filtro(
    val testo: String,
    val attivo: Boolean,
    val opzioni: List<String>,
    val scelta: Int,
    val onScegli: (Int) -> Unit
)

fun <T> voceFiltro(
    voci: List<T>,
    scelta: T,
    nome: (T) -> String,
    attivo: Boolean = scelta != null,
    onScegli: (T) -> Unit
) = Filtro(nome(scelta), attivo, voci.map(nome), voci.indexOf(scelta)) { onScegli(voci[it]) }

/** Filtri a pillole: le opzioni si aprono sotto, dentro l'isola */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarraFiltri(filtri: List<Filtro>, prima: @Composable RowScope.() -> Unit = {}) {
    var aperto by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prima()
            filtri.forEachIndexed { indice, filtro ->
                Pillola(
                    filtro.testo + if (aperto == indice) "  ▴" else "  ▾",
                    filtro.attivo
                ) { aperto = if (aperto == indice) null else indice }
            }
        }
        aperto?.let { filtri.getOrNull(it) }?.let { filtro ->
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filtro.opzioni.forEachIndexed { indice, nome ->
                    Pillola(nome, indice == filtro.scelta) {
                        filtro.onScegli(indice)
                        aperto = null
                    }
                }
            }
        }
    }
}

@Composable
fun CampoCerca(valore: String, onCambia: (String) -> Unit) {
    TextField(
        value = valore,
        onValueChange = onCambia,
        placeholder = { Text("Cerca nella descrizione") },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = FondoPillola,
            unfocusedContainerColor = FondoPillola,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedPlaceholderColor = TestoPillola,
            unfocusedPlaceholderColor = TestoPillola,
            cursorColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Icone chiare nella barra di sistema in basso, sopra la navbar scura */
@Composable
fun IconeNavigazioneChiare() {
    val view = LocalView.current
    val sfondo = MaterialTheme.colorScheme.background
    val barre = WindowCompat.getInsetsController((view.context as Activity).window, view)
    DisposableEffect(sfondo) {
        onDispose { barre.isAppearanceLightNavigationBars = sfondo.luminance() > 0.5f }
    }
    LaunchedEffect(sfondo) { barre.isAppearanceLightNavigationBars = false }
}