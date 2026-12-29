package com.example.data.repository

import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionStatus
import com.example.data.preferences.MerchantPreferences
import com.example.data.preferences.MerchantSettings
import com.example.data.remote.C2pChargeRequest
import com.example.data.remote.PatriaConfirmRequest
import com.example.data.remote.PatriaOtpRequest
import com.example.data.remote.PaymentGatewayClient
import com.example.domain.VenezuelaCatalog
import com.example.util.Formatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

data class PatriaChallenge(
    val sessionId: String,
    val message: String,
    val expiresInSeconds: Int,
    val isSimulation: Boolean
)

class PaymentRepository(
    private val dao: TransactionDao,
    private val preferences: MerchantPreferences
) {
    val transactions: Flow<List<TransactionEntity>> = dao.observeAll()
    val settings: Flow<MerchantSettings> = preferences.settingsFlow

    suspend fun saveMerchantProfile(
        name: String,
        rif: String,
        phone: String,
        bankCode: String
    ) = preferences.updateMerchantProfile(name, rif, phone, bankCode)

    suspend fun saveReferenceRate(rate: Double) = preferences.updateReferenceRate(rate)

    suspend fun saveGatewayConfig(
        simulationMode: Boolean,
        baseUrl: String,
        apiKey: String
    ) = preferences.updateGatewayConfig(simulationMode, baseUrl, apiKey)

    suspend fun deleteTransaction(id: Long) = dao.deleteById(id)

    suspend fun clearHistory() = dao.clearAll()

    suspend fun processC2pCharge(
        settings: MerchantSettings,
        bankCode: String,
        docType: String,
        docNumber: String,
        phonePrefix: String,
        phoneNumber: String,
        amountBs: Double,
        otpCode: String,
        concept: String
    ): Result<TransactionEntity> {
        val bank = VenezuelaCatalog.findByCode(bankCode)
            ?: return Result.failure(IllegalArgumentException("Banco no válido"))
        val cleanPhone = "$phonePrefix$phoneNumber"

        return if (settings.isRealGatewayReady) {
            runCatching {
                val api = PaymentGatewayClient.create(settings.gatewayBaseUrl.trim())
                val response = api.chargeC2p(
                    bearerToken = "Bearer ${settings.gatewayApiKey.trim()}",
                    request = C2pChargeRequest(
                        bankCode = bankCode,
                        customerDocType = docType,
                        customerDocNumber = docNumber,
                        customerPhone = cleanPhone,
                        amountBs = amountBs,
                        otpCode = otpCode,
                        concept = concept.trim(),
                        merchantRif = settings.merchantRif,
                        merchantPhone = settings.merchantPhone.replace("-", "")
                    )
                )
                val status = if (response.approved) {
                    TransactionStatus.APROBADO
                } else {
                    TransactionStatus.RECHAZADO
                }
                val entity = TransactionEntity(
                    referenceNumber = response.referenceNumber.ifBlank { generateReference("C2P") },
                    method = PaymentMethod.C2P.name,
                    status = status.name,
                    amountBs = amountBs,
                    exchangeRate = settings.referenceRateBsPerUsd,
                    customerDocType = docType,
                    customerDocNumber = docNumber,
                    customerPhonePrefix = phonePrefix,
                    customerPhoneNumber = phoneNumber,
                    bankCode = bank.code,
                    bankName = bank.shortName,
                    concept = concept.trim().ifEmpty { "Cobro inmediato C2P" },
                    otpMasked = Formatters.maskOtp(otpCode),
                    isSimulation = false,
                    gatewayMessage = response.message,
                    merchantName = settings.merchantName,
                    merchantRif = settings.merchantRif
                )
                val insertedId = dao.insert(entity)
                entity.copy(id = insertedId)
            }
        } else {
            delay(1100)
            // In simulation mode, codes ending in "00" simulate a declined OTP for easy testing
            val simulatedDecline = otpCode.endsWith("00")
            val status = if (simulatedDecline) TransactionStatus.RECHAZADO else TransactionStatus.APROBADO
            val message = if (simulatedDecline) {
                "SIMULACIÓN: Clave dinámica inválida o expirada (prueba de rechazo)."
            } else {
                "SIMULACIÓN: Cobro C2P aprobado en entorno de pruebas. No se debitó dinero real."
            }
            val entity = TransactionEntity(
                referenceNumber = generateReference("SIM-C2P"),
                method = PaymentMethod.C2P.name,
                status = status.name,
                amountBs = amountBs,
                exchangeRate = settings.referenceRateBsPerUsd,
                customerDocType = docType,
                customerDocNumber = docNumber,
                customerPhonePrefix = phonePrefix,
                customerPhoneNumber = phoneNumber,
                bankCode = bank.code,
                bankName = bank.shortName,
                concept = concept.trim().ifEmpty { "Cobro inmediato C2P" },
                otpMasked = Formatters.maskOtp(otpCode),
                isSimulation = true,
                gatewayMessage = message,
                merchantName = settings.merchantName,
                merchantRif = settings.merchantRif
            )
            val insertedId = dao.insert(entity)
            Result.success(entity.copy(id = insertedId))
        }
    }

    suspend fun requestPatriaVerification(
        settings: MerchantSettings,
        docType: String,
        docNumber: String,
        phonePrefix: String,
        phoneNumber: String,
        amountBs: Double,
        concept: String
    ): Result<PatriaChallenge> {
        val cleanPhone = "$phonePrefix$phoneNumber"
        return if (settings.isRealGatewayReady) {
            runCatching {
                val api = PaymentGatewayClient.create(settings.gatewayBaseUrl.trim())
                val response = api.requestPatriaOtp(
                    bearerToken = "Bearer ${settings.gatewayApiKey.trim()}",
                    request = PatriaOtpRequest(
                        customerDocType = docType,
                        customerDocNumber = docNumber,
                        customerPhone = cleanPhone,
                        amountBs = amountBs,
                        concept = concept.trim(),
                        merchantRif = settings.merchantRif
                    )
                )
                PatriaChallenge(
                    sessionId = response.sessionId,
                    message = response.message,
                    expiresInSeconds = response.expiresInSeconds,
                    isSimulation = false
                )
            }
        } else {
            delay(850)
            Result.success(
                PatriaChallenge(
                    sessionId = "SIM-${UUID.randomUUID().toString().take(8).uppercase()}",
                    message = "Modo simulación: ingresa cualquier código de 6 dígitos (terminado en 00 simula rechazo).",
                    expiresInSeconds = 180,
                    isSimulation = true
                )
            )
        }
    }

    suspend fun confirmPatriaCharge(
        settings: MerchantSettings,
        sessionId: String,
        docType: String,
        docNumber: String,
        phonePrefix: String,
        phoneNumber: String,
        amountBs: Double,
        confirmationCode: String,
        concept: String
    ): Result<TransactionEntity> {
        val cleanPhone = "$phonePrefix$phoneNumber"
        return if (settings.isRealGatewayReady) {
            runCatching {
                val api = PaymentGatewayClient.create(settings.gatewayBaseUrl.trim())
                val response = api.confirmPatriaCharge(
                    bearerToken = "Bearer ${settings.gatewayApiKey.trim()}",
                    request = PatriaConfirmRequest(
                        sessionId = sessionId,
                        customerDocType = docType,
                        customerDocNumber = docNumber,
                        customerPhone = cleanPhone,
                        amountBs = amountBs,
                        confirmationCode = confirmationCode,
                        merchantRif = settings.merchantRif
                    )
                )
                val status = if (response.approved) {
                    TransactionStatus.APROBADO
                } else {
                    TransactionStatus.RECHAZADO
                }
                val entity = TransactionEntity(
                    referenceNumber = response.referenceNumber.ifBlank { generateReference("PAT") },
                    method = PaymentMethod.PATRIA.name,
                    status = status.name,
                    amountBs = amountBs,
                    exchangeRate = settings.referenceRateBsPerUsd,
                    customerDocType = docType,
                    customerDocNumber = docNumber,
                    customerPhonePrefix = phonePrefix,
                    customerPhoneNumber = phoneNumber,
                    bankCode = "PATRIA",
                    bankName = "Plataforma Patria",
                    concept = concept.trim().ifEmpty { "Cobro Monedero Patria" },
                    otpMasked = Formatters.maskOtp(confirmationCode),
                    isSimulation = false,
                    gatewayMessage = response.message,
                    merchantName = settings.merchantName,
                    merchantRif = settings.merchantRif
                )
                val insertedId = dao.insert(entity)
                entity.copy(id = insertedId)
            }
        } else {
            delay(1000)
            val simulatedDecline = confirmationCode.endsWith("00")
            val status = if (simulatedDecline) TransactionStatus.RECHAZADO else TransactionStatus.APROBADO
            val message = if (simulatedDecline) {
                "SIMULACIÓN: Código Patria inválido o saldo insuficiente en monedero (prueba de rechazo)."
            } else {
                "SIMULACIÓN: Cobro Patria aprobado en entorno de pruebas. No se debitó dinero real."
            }
            val entity = TransactionEntity(
                referenceNumber = generateReference("SIM-PAT"),
                method = PaymentMethod.PATRIA.name,
                status = status.name,
                amountBs = amountBs,
                exchangeRate = settings.referenceRateBsPerUsd,
                customerDocType = docType,
                customerDocNumber = docNumber,
                customerPhonePrefix = phonePrefix,
                customerPhoneNumber = phoneNumber,
                bankCode = "PATRIA",
                bankName = "Plataforma Patria",
                concept = concept.trim().ifEmpty { "Cobro Monedero Patria" },
                otpMasked = Formatters.maskOtp(confirmationCode),
                isSimulation = true,
                gatewayMessage = message,
                merchantName = settings.merchantName,
                merchantRif = settings.merchantRif
            )
            val insertedId = dao.insert(entity)
            Result.success(entity.copy(id = insertedId))
        }
    }

    private fun generateReference(prefix: String): String {
        val number = Random.nextInt(100000, 999999)
        val suffix = Random.nextInt(10, 99)
        return "$prefix-$number$suffix"
    }
}
