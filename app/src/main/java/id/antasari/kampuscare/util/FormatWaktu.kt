package id.antasari.kampuscare.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatWaktu {
    private val lokal = Locale.forLanguageTag("id-ID")

    fun format(epochMillis: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", lokal).format(Date(epochMillis))
}