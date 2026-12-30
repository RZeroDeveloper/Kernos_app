package com.rzerodev.kernos.ui

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rzerodev.kernos.data.Categoria
import com.rzerodev.kernos.data.Frequenza
import com.rzerodev.kernos.data.Ricorrente
import com.rzerodev.kernos.data.TipoMovimento
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoRicorrente(
    voce: Ricorrente,
    onChiudi: () -> Unit,
    onSalva: (Ricorrente) -> Unit
) {
    var tipo by remember { mutableStateOf(voce.tipo) }
    var importo by remember { mutableStateOf(centesimiInTesto(voce.importoCentesimi)) }
    var descrizione by remember { mutableStateOf(voce.descrizione) }
    var categoria by remember { mutableStateOf(voce.categoria) }
    var frequenza by remember { mutableStateOf(voce.frequenza) }
    var prossima by remember { mutableStateOf(voce.prossima) }
    var scegliData by remember { mutableStateOf(false) }
    val centesimi = testoInCentesimi(importo)

    Foglio(
        "Modifica ricorrente",
        onChiudi,
        testata = {
            SelettoreTipo(tipo) { tipo = it }
            CampoImporto(importo) { importo = it }
        }
    ) {
        Campo(descrizione, { descrizione = it }, "Descrizione")
        BloccoRighe {
            if (tipo == TipoMovimento.SPESA) {
                RigaMenu("Categoria", categoria.nome, Categoria.entries, { it.nome }) {
                    categoria = it
                }
                Separatore()
            }
            RigaMenu("Ripeti", frequenza.nome, Frequenza.entries, { it.nome }) { frequenza = it }
            Separatore()
            RigaScelta("Prossima data", prossima.format(formatoData)) { scegliData = true }
        }
        BottonePrincipale("Salva", attivo = centesimi != null && descrizione.isNotBlank()) {
            // Non va nel passato, per non registrare doppioni
            val data = maxOf(prossima, LocalDate.now())
            onSalva(
                voce.copy(
                    tipo = tipo,
                    importoCentesimi = centesimi!!,
                    descrizione = descrizione.trim(),
                    categoria = if (tipo == TipoMovimento.SPESA) categoria else Categoria.ALTRO,
                    frequenza = frequenza,
                    prossima = data,
                    // Se la data non cambia, il giorno 31 resta 31
                    giorno = if (data == voce.prossima) voce.giorno else data.dayOfMonth
                )
            )
        }
    }

    if (scegliData) {
        val stato = rememberDatePickerState(
            initialSelectedDateMillis = prossima.toEpochDay() * 86_400_000L
        )
        DatePickerDialog(
            onDismissRequest = { scegliData = false },
            confirmButton = {
                TextButton(onClick = {
                    stato.selectedDateMillis?.let {
                        prossima = LocalDate.ofEpochDay(it / 86_400_000L)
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