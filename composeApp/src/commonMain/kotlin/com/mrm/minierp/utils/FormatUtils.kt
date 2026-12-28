package com.mrm.minierp.utils

import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.roundToLong

fun formatCurrency(amount: Double): String {
    val totalCents = (amount * 100.0).roundToLong()
    val sign = if (totalCents < 0) "-" else ""
    val absCents = abs(totalCents)
    val integerPart = absCents / 100
    val decimalPart = absCents % 100

    val intStr = integerPart.toString()
    val grouped = StringBuilder()
    for (i in intStr.indices) {
        if (i > 0 && (intStr.length - i) % 3 == 0) {
            grouped.append('.')
        }
        grouped.append(intStr[i])
    }

    return "$sign$grouped,${decimalPart.toString().padStart(2, '0')} €"
}

fun Double.toDisplayString(): String {
    return if (this % 1.0 == 0.0) this.toLong().toString() else this.toString()
}

fun LocalDate.toSpanishFormat(): String {
    val day = dayOfMonth.toString().padStart(2, '0')
    val month = monthNumber.toString().padStart(2, '0')
    return "$day/$month/$year"
}

fun parseLocalDateOrNull(value: String): LocalDate? {
    return try {
        LocalDate.parse(value.trim())
    } catch (_: Exception) {
        null
    }
}
