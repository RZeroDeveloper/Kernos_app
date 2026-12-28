package com.rzerodev.kernos.ui

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

val formatoData: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun formattaEuro(centesimi: Long): String =
    NumberFormat.getCurrencyInstance(Locale.ITALY)
        .format(BigDecimal.valueOf(centesimi, 2))

/** Testo da mostrare nel campo importo, es. 750 -> "7,50" */
fun centesimiInTesto(centesimi: Long): String =
    BigDecimal.valueOf(centesimi, 2).toPlainString().replace('.', ',')

/** Accetta "7", "7,5", "7.50", "1.234,56". Restituisce null se non valido. */
fun testoInCentesimi(testo: String): Long? {
    var t = testo.replace("€", "").trim()
    if (',' in t) {
        t = t.replace(".", "").replace(',', '.')
    } else if (t.matches(Regex("""\d{1,3}(\.\d{3})+"""))) {
        t = t.replace(".", "")
    }
    if (!t.matches(Regex("""\d{1,12}(\.\d{1,2})?"""))) return null
    return BigDecimal(t).movePointRight(2).longValueExact().takeIf { it > 0 }
}