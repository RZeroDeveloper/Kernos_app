package com.rzerodev.kernos.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.rzerodev.kernos.R

@Composable
fun KernosApp() {
    var sezione by rememberSaveable { mutableIntStateOf(0) }
    var impostazioniAperte by rememberSaveable { mutableStateOf(false) }

    if (impostazioniAperte) {
        ImpostazioniScreen(onIndietro = { impostazioniAperte = false })
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(
                    R.drawable.ic_riepilogo to "Riepilogo",
                    R.drawable.ic_movimenti to "Movimenti",
                    R.drawable.ic_desideri to "Desideri"
                )
                    .forEachIndexed { indice, (icona, nome) ->
                        NavigationBarItem(
                            selected = sezione == indice,
                            onClick = { sezione = indice },
                            icon = { Icon(painterResource(icona), contentDescription = null) },
                            label = { Text(nome) }
                        )
                    }
            }
        }
    ) { padding ->
        // Solo il margine in basso: quello in alto lo gestisce ogni schermata
        val basso = PaddingValues(bottom = padding.calculateBottomPadding())
        Box(Modifier.padding(basso).consumeWindowInsets(basso)) {
            when (sezione) {
                0 -> RiepilogoScreen(onImpostazioni = { impostazioniAperte = true })
                1 -> MovimentiScreen()
                else -> DesideriScreen()
            }
        }
    }
}