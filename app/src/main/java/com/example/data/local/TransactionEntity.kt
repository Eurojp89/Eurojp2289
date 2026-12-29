package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PaymentMethod {
    C2P,
    PATRIA
}

enum class TransactionStatus {
    APROBADO,
    RECHAZADO,
    PENDIENTE
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val referenceNumber: String,
    val method: String, // PaymentMethod.name
    val status: String, // TransactionStatus.name
    val amountBs: Double,
    val exchangeRate: Double,
    val customerDocType: String, // V, E, J, G, P, C
    val customerDocNumber: String,
    val customerPhonePrefix: String,
    val customerPhoneNumber: String,
    val bankCode: String, // Sudeban 4 digits or "PATRIA"
    val bankName: String,
    val concept: String,
    val otpMasked: String,
    val isSimulation: Boolean,
    val gatewayMessage: String,
    val merchantName: String,
    val merchantRif: String,
    val timestampMillis: Long = System.currentTimeMillis()
) {
    val paymentMethod: PaymentMethod
        get() = if (method == PaymentMethod.PATRIA.name) PaymentMethod.PATRIA else PaymentMethod.C2P

    val transactionStatus: TransactionStatus
        get() = runCatching { TransactionStatus.valueOf(status) }.getOrDefault(TransactionStatus.PENDIENTE)

    val formattedDoc: String
        get() = "$customerDocType-$customerDocNumber"

    val formattedPhone: String
        get() = "$customerPhonePrefix-$customerPhoneNumber"

    val amountUsd: Double
        get() = if (exchangeRate > 0.0) amountBs / exchangeRate else 0.0
}
