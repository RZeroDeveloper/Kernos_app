<p align="center">
  <img src="docs/icona.webp" alt="Icona di Kernos" width="128">
</p>

# Kernos

App Android per tenere traccia di spese, entrate e desideri. Nata per sostituire un foglio Excel.

## Funzioni

**Riepilogo**
- Saldo, entrate e spese per anno o di sempre
- Andamento del saldo e confronto mese per mese, con selezione di più mesi
- Spese divise per categoria e classifica delle più alte
- Limite di spesa mensile

**Movimenti**
- Spese ed entrate, con categorie per le spese
- Completamento automatico della descrizione
- Ricerca e filtri per tipo, anno, mese e categoria
- Movimenti ricorrenti: ogni settimana, mese, 3 mesi o anno
- Annullamento dell’eliminazione

**Desideri**
- Priorità, liste, tag e note
- Indica quanto del prezzo è già coperto dal saldo, partendo dalle priorità più alte
- All’acquisto registra la spesa con il prezzo pagato (l’acquisto si può annullare)

**Impostazioni**
- Tema chiaro, scuro o di sistema
- Blocco con impronta o PIN
- Importazione ed esportazione CSV
- Backup manuale e automatico
- Controllo degli aggiornamenti

## Installazione

Serve Android 8.0 o successivo.

1. Apri la pagina [Releases](https://github.com/RZeroDeveloper/Kernos_app/releases/latest).
2. Scarica il file `.apk`.
3. Aprilo sul telefono e, se richiesto, consenti l’installazione da questa fonte.

Per aggiornare: **Impostazioni → Cerca aggiornamenti → Scarica**, poi installa il nuovo APK sopra quello esistente, senza disinstallare.

## Dati e privacy

I dati sono salvati in un database sul dispositivo. L’app usa internet per interrogare GitHub sulle versioni disponibili.

## Backup

- **Manuale:** salva in un file JSON movimenti, desideri, tag, ricorrenti e limite mensile.
- **Automatico:** ogni giorno, settimana o 30 giorni nella cartella scelta; conserva gli ultimi 3 file. Viene eseguito quando si apre l’app.

Il ripristino **sostituisce** tutti i dati presenti. I file di backup non sono cifrati.

## Importare un CSV

Serve questa riga di intestazione:

```csv
Tipo;Data;Importo;Descrizione;Categoria
Spesa;15/01/2026;12,50;Pranzo;Cibo
Entrata;27/01/2026;1.200,00;Stipendio;
```

- `Tipo`: `Spesa` o `Entrata`
- `Data`: giorno/mese/anno
- `Categoria`: facoltativa. Valori: Cibo, Uscite, Salute, Cura Personale, Trasporti, Viaggi, Shopping, Regali, Casa, Abbonamenti, Istruzione, Altro

Le righe già presenti vengono saltate.

## Tecnologie

Kotlin, Jetpack Compose (Material 3), Room, AndroidX Biometric.

## Compilare dal codice

```bash
git clone https://github.com/RZeroDeveloper/Kernos_app.git
cd Kernos_app
./gradlew assembleDebug
```

In alternativa, apri la cartella con Android Studio. L’APK di debug si trova in `app/build/outputs/apk/debug/`.