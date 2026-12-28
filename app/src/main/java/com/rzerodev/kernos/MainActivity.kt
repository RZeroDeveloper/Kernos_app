package com.rzerodev.kernos

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.rzerodev.kernos.data.KernosDatabase
import com.rzerodev.kernos.ui.ImpostazioniViewModel
import com.rzerodev.kernos.ui.KernosApp
import com.rzerodev.kernos.ui.SchermataBlocco
import com.rzerodev.kernos.ui.Tema
import com.rzerodev.kernos.ui.theme.KernosTheme
import java.time.LocalDate
import kotlinx.coroutines.launch

// FragmentActivity serve per la richiesta dell'impronta
class MainActivity : FragmentActivity() {
    private val impostazioni: ImpostazioniViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scuro = when (impostazioni.tema) {
                Tema.SISTEMA -> isSystemInDarkTheme()
                Tema.CHIARO -> false
                Tema.SCURO -> true
            }
            SideEffect {
                // In alto c'è spesso l'intestazione scura, in basso segue il tema
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { scuro },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { scuro }
                )
            }
            KernosTheme(scuro) {
                if (impostazioni.bloccato) SchermataBlocco(impostazioni) else KernosApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        impostazioni.rientro()
        // Registra i movimenti ricorrenti arrivati a scadenza
        lifecycleScope.launch {
            KernosDatabase.get(applicationContext).ricorrenteDao().genera(LocalDate.now())
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) impostazioni.uscita()
    }
}