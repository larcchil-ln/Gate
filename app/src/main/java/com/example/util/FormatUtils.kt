package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val currencyFormat = NumberFormat.getNumberInstance(indonesiaLocale)
    private val shortDateFormat = SimpleDateFormat("dd MMM yyyy", indonesiaLocale)
    private val dayMonthFormat = SimpleDateFormat("dd MMM", indonesiaLocale)
    private val monthYearFormat = SimpleDateFormat("MMM yy", indonesiaLocale)
    private val dateTimeFormat = SimpleDateFormat("dd MMM, HH:mm", indonesiaLocale)

    fun formatRupiah(amount: Long): String {
        val prefix = if (amount < 0) "-Rp " else "Rp "
        return prefix + currencyFormat.format(kotlin.math.abs(amount))
    }

    fun formatCompactRupiah(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000_000L -> "${sign}${String.format(Locale.US, "%.1fM", abs / 1_000_000_000.0)}"
            abs >= 1_000_000L -> "${sign}${String.format(Locale.US, "%.1fJt", abs / 1_000_000.0)}"
            abs >= 1_000L -> "${sign}${abs / 1_000L}Rb"
            else -> "$sign$abs"
        }
    }

    fun formatDimensionCm(widthCm: Double, heightCm: Double): String {
        if (widthCm <= 0.0 && heightCm <= 0.0) return "Belum diukur"
        val w = if (widthCm % 1.0 == 0.0) widthCm.toInt().toString() else String.format(Locale.US, "%.1f", widthCm)
        val h = if (heightCm % 1.0 == 0.0) heightCm.toInt().toString() else String.format(Locale.US, "%.1f", heightCm)
        return "$w × $h cm"
    }

    fun formatQuantity(value: Double): String {
        return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
    }

    fun formatTodayLabel(): String = shortDateFormat.format(Date())

    fun formatDateMillis(epochMillis: Long): String = shortDateFormat.format(Date(epochMillis))

    fun formatDayMonth(epochMillis: Long): String = dayMonthFormat.format(Date(epochMillis))

    fun formatMonthYear(epochMillis: Long): String = monthYearFormat.format(Date(epochMillis))

    fun formatTimestamp(epochMillis: Long): String {
        if (epochMillis <= 0L) return "Baru saja"
        return dateTimeFormat.format(Date(epochMillis))
    }

    fun formatWhatsAppUrl(rawPhone: String): String? {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.length < 8) return null
        val normalized = when {
            digits.startsWith("0") -> "62" + digits.drop(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
        return "https://wa.me/$normalized"
    }
}
