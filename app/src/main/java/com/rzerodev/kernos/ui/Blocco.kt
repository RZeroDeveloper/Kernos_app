package com.rzerodev.kernos.ui

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.rzerodev.kernos.ui.theme.Azzurro
import com.rzerodev.kernos.ui.theme.Inchiostro

// Impronta (o volto), con PIN del telefono come riserva
private const val METODI = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

fun puoAutenticare(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(METODI) == BiometricManager.BIOMETRIC_SUCCESS

fun autentica(activity: FragmentActivity, titolo: String, onSuccesso: () -> Unit) {
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccesso()
            }
        }
    )
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(titolo)
            .setAllowedAuthenticators(METODI)
            .build()
    )
}

@Composable
fun SchermataBlocco(impostazioni: ImpostazioniViewModel) {
    val activity = LocalContext.current as FragmentActivity
    fun richiedi() {
        // Se il blocco del telefono è stato rimosso, non lasciare l'utente chiuso fuori
        if (!puoAutenticare(activity)) impostazioni.sblocca()
        else autentica(activity, "Sblocca Kernos") { impostazioni.sblocca() }
    }

    IconeStatoChiare()

    LifecycleResumeEffect(Unit) {
        if (!impostazioni.richiestaMostrata) {
            impostazioni.richiestaMostrata = true
            richiedi()
        }
        onPauseOrDispose { }
    }

    Column(
        Modifier.fillMaxSize().background(Inchiostro),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Kernos", color = Color.White, style = MaterialTheme.typography.displayMedium)
        Button(
            onClick = { richiedi() },
            colors = ButtonDefaults.buttonColors(containerColor = Azzurro, contentColor = Inchiostro)
        ) { Text("Sblocca") }
    }
}