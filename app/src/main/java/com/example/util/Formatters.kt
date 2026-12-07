package com.example.util

import com.example.ui.theme.AppLanguage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val indonesiaLocale = Locale("id", "ID")

    private fun localeFor(language: AppLanguage): Locale = when (language) {
        AppLanguage.INDONESIAN -> indonesiaLocale
        AppLanguage.ENGLISH -> Locale.ENGLISH
    }

    fun formatRupiah(amount: Long, showSign: Boolean = false): String {
        val absValue = kotlin.math.abs(amount)
        val nf = NumberFormat.getNumberInstance(indonesiaLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        val formattedNumber = nf.format(absValue).replace(",", ".")
        return when {
            amount < 0 -> "-Rp$formattedNumber"
            showSign && amount > 0 -> "+Rp$formattedNumber"
            else -> "Rp$formattedNumber"
        }
    }

    fun formatCompactRupiah(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val abs = kotlin.math.abs(amount)
        return when {
            abs >= 1_000_000_000L -> "${sign}Rp${(abs / 1_000_000_000L)}M"
            abs >= 1_000_000L -> {
                val whole = abs / 1_000_000L
                val rem = (abs % 1_000_000L) / 100_000L
                if (rem > 0) "${sign}Rp${whole}.${rem}jt" else "${sign}Rp${whole}jt"
            }
            abs >= 1_000L -> "${sign}Rp${abs / 1_000L}rb"
            else -> "${sign}Rp$abs"
        }
    }

    fun formatDateShort(epochMillis: Long, language: AppLanguage = AppLanguage.INDONESIAN): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", localeFor(language))
        return sdf.format(Date(epochMillis))
    }

    fun formatDateTime(epochMillis: Long, language: AppLanguage = AppLanguage.INDONESIAN): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", localeFor(language))
        return sdf.format(Date(epochMillis))
    }

    fun formatMonthYear(year: Int, monthZeroIndexed: Int, language: AppLanguage = AppLanguage.INDONESIAN): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val sdf = SimpleDateFormat("MMMM yyyy", localeFor(language))
        return sdf.format(cal.time)
    }

    fun formatDayHeader(epochMillis: Long, language: AppLanguage = AppLanguage.INDONESIAN): String {
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", localeFor(language))
        return sdf.format(Date(epochMillis))
    }

    fun startOfMonthMillis(year: Int, monthZeroIndexed: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun endOfMonthMillis(year: Int, monthZeroIndexed: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun startOfDayMillis(epochMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun endOfDayMillis(epochMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun dayOfMonthKey(epochMillis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    fun yearMonthKey(year: Int, monthZeroIndexed: Int): String {
        return String.format(Locale.US, "%04d-%02d", year, monthZeroIndexed + 1)
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }
}
