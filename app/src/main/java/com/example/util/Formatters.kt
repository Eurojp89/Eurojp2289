package com.example.util

import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionStatus
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val esVeLocale = Locale("es", "VE")

    private val veSymbols = DecimalFormatSymbols(esVeLocale).apply {
        decimalSeparator = ','
        groupingSeparator = '.'
    }

    private val amountFormatter = DecimalFormat("#,##0.00", veSymbols)
    private val dateTimeFormatter = SimpleDateFormat("dd MMM yyyy · hh:mm a", esVeLocale)
    private val shortTimeFormatter = SimpleDateFormat("hh:mm a", esVeLocale)
    private val dayHeaderFormatter = SimpleDateFormat("dd/MM/yyyy", esVeLocale)

    fun formatBs(amount: Double): String = "Bs. ${amountFormatter.format(amount)}"

    fun formatAmountOnly(amount: Double): String = amountFormatter.format(amount)

    fun formatUsd(amount: Double): String = "$ ${amountFormatter.format(amount)}"

    fun formatDateTime(timestampMillis: Long): String =
        dateTimeFormatter.format(Date(timestampMillis))

    fun formatShortTime(timestampMillis: Long): String =
        shortTimeFormatter.format(Date(timestampMillis))

    fun formatDayKey(timestampMillis: Long): String =
        dayHeaderFormatter.format(Date(timestampMillis))

    fun parseUserAmount(raw: String): Double {
        val cleaned = raw.trim()
            .replace("Bs.", "", ignoreCase = true)
            .replace(" ", "")
        if (cleaned.isEmpty()) return 0.0
        val normalized = if (cleaned.contains(",") && cleaned.contains(".")) {
            // Assume Venezuelan format: 1.234,56
            cleaned.replace(".", "").replace(",", ".")
        } else if (cleaned.contains(",")) {
            cleaned.replace(",", ".")
        } else {
            cleaned
        }
        return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
    }

    fun maskOtp(code: String): String {
        if (code.length <= 2) return "*".repeat(code.length)
        return "*".repeat(code.length - 2) + code.takeLast(2)
    }

    fun buildReceiptShareText(tx: TransactionEntity): String {
        val methodLabel = if (tx.paymentMethod == PaymentMethod.PATRIA) {
            "Plataforma Patria (Monedero)"
        } else {
            "Cobro Inmediato C2P · ${tx.bankName} (${tx.bankCode})"
        }
        val statusLabel = when (tx.transactionStatus) {
            TransactionStatus.APROBADO -> "APROBADO"
            TransactionStatus.RECHAZADO -> "RECHAZADO"
            TransactionStatus.PENDIENTE -> "PENDIENTE"
        }
        return buildString {
            if (tx.isSimulation) {
                append("*** COMPROBANTE DE PRUEBA (SIMULACIÓN) ***\n")
                append("No representa un movimiento bancario real.\n\n")
            }
            append("CobroYa · Comprobante de Pago\n")
            append("-----------------------------\n")
            append("Estado: $statusLabel\n")
            append("Monto: ${formatBs(tx.amountBs)}\n")
            if (tx.exchangeRate > 0.0) {
                append("Ref. USD: ${formatUsd(tx.amountUsd)}\n")
            }
            append("Referencia: ${tx.referenceNumber}\n")
            append("Método: $methodLabel\n")
            append("Cliente: ${tx.formattedDoc}\n")
            append("Teléfono: ${tx.formattedPhone}\n")
            if (tx.concept.isNotBlank()) {
                append("Concepto: ${tx.concept}\n")
            }
            append("Comercio: ${tx.merchantName} (${tx.merchantRif})\n")
            append("Fecha: ${formatDateTime(tx.timestampMillis)}\n")
        }
    }
}
