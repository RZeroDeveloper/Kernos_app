package com.rzerodev.kernos

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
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
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { scuro },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { scuro }
                )
            }
            SideEffect {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    setRecentsScreenshotEnabled(!impostazioni.impronta)
                } else if (impostazioni.impronta) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            KernosTheme(scuro) {
                if (impostazioni.bloccato) SchermataBlocco(impostazioni) else KernosApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        impostazioni.rientro()
        lifecycleScope.launch {
            KernosDatabase.get(applicationContext).ricorrenteDao().genera(LocalDate.now())
            impostazioni.eseguiBackup()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) impostazioni.uscita()
    }
}