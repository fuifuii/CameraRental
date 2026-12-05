package com.example.camerarental

import java.util.Locale

// DEMONSTRATION exchange rates (offline fallback). Base currency is MYR.
object CurrencyHelper {

    val CODES = arrayOf("MYR", "USD", "SGD", "EUR")

    // Value of 1 MYR in each currency (same order as CODES)
    private val RATES = doubleArrayOf(1.00, 0.21, 0.29, 0.19)

    const val RATE_NOTE =
        "Demo rates (not live): 1 MYR = 0.21 USD | 0.29 SGD | 0.19 EUR"

    fun getRate(code: String): Double {
        val index = CODES.indexOf(code)
        return if (index >= 0) RATES[index] else 1.0
    }

    fun convert(amountMyr: Double, code: String): Double = amountMyr * getRate(code)

    fun formatMyr(amountMyr: Double): String =
        String.format(Locale.US, "RM%.2f", amountMyr)

    // e.g. "USD 31.50"
    fun format(amountMyr: Double, code: String): String {
        if (code == "MYR") return formatMyr(amountMyr)
        return String.format(Locale.US, "%s %.2f", code, convert(amountMyr, code))
    }

    // e.g. "1 MYR = 0.2100 USD (demo rate)"
    fun rateText(code: String): String =
        String.format(Locale.US, "1 MYR = %.4f %s (demo rate)", getRate(code), code)
}