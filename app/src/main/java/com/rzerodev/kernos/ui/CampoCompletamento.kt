package com.rzerodev.kernos.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue

/** Campo che completa il testo con la prima proposta che inizia allo stesso modo */
@Composable
fun CampoCompletamento(
    valore: String,
    onCambia: (String) -> Unit,
    etichetta: String,
    proposte: List<String>
) {
    var campo by remember { mutableStateOf(TextFieldValue(valore)) }
    TextField(
        value = campo,
        onValueChange = { nuovo ->
            val scritto = campo.text.take(campo.selection.min)
            // Completa solo quando si aggiungono lettere in fondo
            val aggiunta = nuovo.text != campo.text &&
                    nuovo.text.length > scritto.length &&
                    nuovo.text.startsWith(scritto, ignoreCase = true) &&
                    nuovo.selection.collapsed &&
                    nuovo.selection.end == nuovo.text.length
            val proposta = if (!aggiunta) null else proposte.firstOrNull {
                it.startsWith(nuovo.text, ignoreCase = true)
            }
            campo = if (proposta == null) nuovo
            else TextFieldValue(proposta, TextRange(nuovo.text.length, proposta.length))
            onCambia(campo.text)
        },
        label = { Text(etichetta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done
        ),
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )
}