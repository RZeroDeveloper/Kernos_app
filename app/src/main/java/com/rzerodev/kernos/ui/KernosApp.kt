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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro
import com.rzerodev.kernos.R

@Composable
fun KernosApp() {
    var sezione by rememberSaveable { mutableIntStateOf(0) }
    var impostazioniAperte by rememberSaveable { mutableStateOf(false) }

    if (impostazioniAperte) {
        ImpostazioniScreen(onIndietro = { impostazioniAperte = false })
        return
    }

    IconeNavigazioneChiare()

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                containerColor = Inchiostro
            ) {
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
                            label = { Text(nome) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Inchiostro,
                                selectedTextColor = Color.White,
                                indicatorColor = Azzurro,
                                unselectedIconColor = Color(0xFF8FB0BB),
                                unselectedTextColor = Color(0xFF8FB0BB)
                            )
                        )
                    }
            }
        }
    ) { padding ->
        val basso = PaddingValues(bottom = padding.calculateBottomPadding() - 32.dp)
        Box(Modifier.padding(basso).consumeWindowInsets(basso)) {
            when (sezione) {
                0 -> RiepilogoScreen(onImpostazioni = { impostazioniAperte = true })
                1 -> MovimentiScreen()
                else -> DesideriScreen()
            }
        }
    }
}