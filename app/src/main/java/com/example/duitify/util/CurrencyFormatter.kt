
package com.example.duitify.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {

    private fun getLocale(currency: String): Locale {
        return when (currency.uppercase()) {
            "IDR" -> Locale("id", "ID")
            "USD" -> Locale.US
            "SGD" -> Locale("en", "SG")
            "MYR" -> Locale("ms", "MY")
            else -> Locale("id", "ID")
        }
    }

    fun getSymbol(currency: String): String {
        return when (currency.uppercase()) {
            "IDR" -> "Rp"
            "USD" -> "$"
            "SGD" -> "S$"
            "MYR" -> "RM"
            else -> "Rp"
        }
    }

    fun format(
        amount: Long,
        currency: String = "IDR"
    ): String {
        val formatter = NumberFormat.getNumberInstance(
            getLocale(currency)
        ).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }

        val symbol = getSymbol(currency)
        val value = formatter.format(amount)

        return when (currency.uppercase()) {
            "USD", "SGD" -> "$symbol$value"
            else -> "$symbol $value"
        }
    }

    fun formatCompact(
        amount: Long,
        currency: String = "IDR"
    ): String {
        val absoluteAmount = abs(amount)

        val (value, suffix) = when {
            absoluteAmount >= 1_000_000_000L ->
                amount / 1_000_000_000L to "B"

            absoluteAmount >= 1_000_000L ->
                amount / 1_000_000L to "M"

            absoluteAmount >= 1_000L ->
                amount / 1_000L to if (currency.uppercase() == "IDR") "rb" else "K"

            else -> return format(amount, currency)
        }

        val symbol = getSymbol(currency)
        val prefix = when (currency.uppercase()) {
            "USD", "SGD" -> symbol
            else -> "$symbol "
        }

        return "$prefix$value$suffix"
    }
}
