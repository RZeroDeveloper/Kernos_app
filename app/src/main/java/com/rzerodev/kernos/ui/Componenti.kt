package com.rzerodev.kernos.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.rzerodev.kernos.R
import com.rzerodev.kernos.ui.theme.Inchiostro

/** Intestazione scura comune alle schermate */
@Composable
fun Testata(
    titolo: String,
    onIndietro: (() -> Unit)? = null,
    azione: @Composable () -> Unit = {},
    contenuto: @Composable ColumnScope.() -> Unit = {}
) {
    IconeStatoChiare()
    Column(
        Modifier
            .fillMaxWidth()
            .background(Inchiostro, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onIndietro != null) {
                IconButton(onClick = onIndietro) {
                    Icon(
                        painterResource(R.drawable.ic_indietro),
                        contentDescription = "Indietro",
                        tint = Color.White
                    )
                }
            }
            Text(
                titolo,
                Modifier.weight(1f),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
            azione()
        }
        contenuto()
    }
}

/** Pannello dal basso con l'isola in alto */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Foglio(
    titolo: String,
    onChiudi: () -> Unit,
    testata: @Composable ColumnScope.() -> Unit = {},
    contenuto: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onChiudi,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).imePadding()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Inchiostro,
                        RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(titolo, color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                testata()
            }
            Column(
                Modifier.padding(20.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = contenuto
            )
        }
    }
}

/** Cifra grande da scrivere nella testata */
@Composable
fun CampoImporto(valore: String, onCambia: (String) -> Unit) {
    val errore = valore.isNotEmpty() && testoInCentesimi(valore) == null
    val stile = MaterialTheme.typography.displayMedium.copy(
        color = if (errore) Color(0xFFF08A7A) else Color.White,
        textAlign = TextAlign.Center
    )
    BasicTextField(
        value = valore,
        onValueChange = onCambia,
        textStyle = stile,
        singleLine = true,
        cursorBrush = SolidColor(Color.White),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { campo ->
            Box(contentAlignment = Alignment.Center) {
                if (valore.isEmpty()) {
                    Text("0,00 €", style = stile.copy(color = Color.White.copy(alpha = 0.4f)))
                }
                campo()
            }
        }
    )
}

@Composable
fun Campo(
    valore: String,
    onCambia: (String) -> Unit,
    etichetta: String,
    modifier: Modifier = Modifier,
    righe: Int = 1,
    numerico: Boolean = false
) {
    TextField(
        value = valore,
        onValueChange = onCambia,
        label = { Text(etichetta) },
        singleLine = righe == 1,
        minLines = righe,
        keyboardOptions = if (numerico) KeyboardOptions(keyboardType = KeyboardType.Decimal)
        else KeyboardOptions.Default,
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Filtro con menu a tendina */
@Composable
fun <T> FiltroMenu(voci: List<T>, scelta: T, nome: (T) -> String, onScegli: (T) -> Unit) {
    var aperto by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = scelta != null,
            onClick = { aperto = true },
            label = { Text(nome(scelta) + "  ▾") }
        )
        DropdownMenu(expanded = aperto, onDismissRequest = { aperto = false }) {
            voci.forEach { voce ->
                DropdownMenuItem(
                    text = { Text(nome(voce)) },
                    onClick = {
                        onScegli(voce)
                        aperto = false
                    }
                )
            }
        }
    }
}

@Composable
fun BottonePrincipale(
    testo: String,
    attivo: Boolean = true,
    onElimina: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Button(onClick = onClick, enabled = attivo, modifier = Modifier.weight(1f).height(48.dp)) {
            Text(testo, style = MaterialTheme.typography.titleMedium)
        }
        if (onElimina != null) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .clickable(role = Role.Button, onClick = onElimina),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_cestino),
                    contentDescription = "Elimina",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

/** Richiede un secondo tocco per confermare */
@Composable
fun BottoneElimina(chiediConferma: Boolean = true, onElimina: () -> Unit) {
    var conferma by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), Arrangement.Center) {
        TextButton(onClick = { if (conferma || !chiediConferma) onElimina() else conferma = true }) {
            Text(
                if (conferma) "Tocca di nuovo per eliminare" else "Elimina",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun StatoVuoto(titolo: String, testo: String) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(titolo, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            testo,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** Icone bianche nella barra di stato, per gli sfondi scuri */
@Composable
fun IconeStatoChiare() {
    val view = LocalView.current
    val sfondo = MaterialTheme.colorScheme.background
    val barre = WindowCompat.getInsetsController((view.context as Activity).window, view)
    DisposableEffect(sfondo) {
        onDispose { barre.isAppearanceLightStatusBars = sfondo.luminance() > 0.5f }
    }
    LaunchedEffect(sfondo) { barre.isAppearanceLightStatusBars = false }
}

/** Messaggio in basso con il tasto per annullare un'eliminazione */
suspend fun SnackbarHostState.proponiAnnulla(messaggio: String, onAnnulla: () -> Unit) {
    currentSnackbarData?.dismiss()
    val esito = showSnackbar(messaggio, actionLabel = "Annulla", duration = SnackbarDuration.Long)
    if (esito == SnackbarResult.ActionPerformed) onAnnulla()
}