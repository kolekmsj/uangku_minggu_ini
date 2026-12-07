package com.dony.uangku.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))

    fun formatRp(amount: Long): String {
        val prefix = if (amount < 0) "-Rp " else "Rp "
        return prefix + formatter.format(kotlin.math.abs(amount))
    }

    fun formatShort(amount: Long): String {
        val absVal = kotlin.math.abs(amount)
        return when {
            absVal >= 1_000_000 -> String.format(Locale("id", "ID"), "%.1fjt", amount / 1_000_000.0)
            absVal >= 1_000 -> "${amount / 1_000}rb"
            else -> amount.toString()
        }
    }
}
