package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionStatus
import com.example.data.preferences.MerchantPreferences
import com.example.data.preferences.MerchantSettings
import com.example.data.repository.PatriaChallenge
import com.example.data.repository.PaymentRepository
import com.example.domain.VenezuelaCatalog
import com.example.domain.VenezuelanBank
import com.example.util.Formatters
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    COBRAR,
    HISTORIAL,
    AJUSTES
}

enum class HistoryFilter(val label: String) {
    TODOS("Todos"),
    C2P("C2P"),
    PATRIA("Patria"),
    APROBADOS("Aprobados"),
    RECHAZADOS("Rechazados")
}

data class ChargeFormState(
    val method: PaymentMethod = PaymentMethod.C2P,
    val amountInput: String = "",
    val concept: String = "",
    val selectedBankCode: String = "0102",
    val docType: String = "V",
    val docNumber: String = "",
    val phonePrefix: String = "0414",
    val phoneNumber: String = "",
    val otpCode: String = "",
    val patriaChallenge: PatriaChallenge? = null,
    val patriaSecondsRemaining: Int = 0,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrorAmount: String? = null,
    val fieldErrorDoc: String? = null,
    val fieldErrorPhone: String? = null,
    val fieldErrorOtp: String? = null
) {
    val selectedBank: VenezuelanBank
        get() = VenezuelaCatalog.findByCode(selectedBankCode) ?: VenezuelaCatalog.banks.first()

    val amountBs: Double
        get() = Formatters.parseUserAmount(amountInput)

    val expectedOtpLength: Int
        get() = if (method == PaymentMethod.PATRIA) {
            VenezuelaCatalog.PATRIA_OTP_LENGTH
        } else {
            selectedBank.otpLength
        }
}

data class HistoryStats(
    val totalTodayBs: Double = 0.0,
    val approvedTodayCount: Int = 0,
    val totalApprovedCount: Int = 0
)

class CobroYaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PaymentRepository = PaymentRepository(
        dao = AppDatabase.getInstance(application).transactionDao(),
        preferences = MerchantPreferences(application)
    )

    private var patriaTimerJob: Job? = null

    val settings: StateFlow<MerchantSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MerchantSettings()
    )

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.transactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(AppTab.COBRAR)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _form = MutableStateFlow(ChargeFormState())
    val form: StateFlow<ChargeFormState> = _form.asStateFlow()

    private val _historyFilter = MutableStateFlow(HistoryFilter.TODOS)
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    private val _activeReceipt = MutableStateFlow<TransactionEntity?>(null)
    val activeReceipt: StateFlow<TransactionEntity?> = _activeReceipt.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        allTransactions,
        _historyFilter,
        _historyQuery
    ) { list, filter, query ->
        val q = query.trim().lowercase()
        list.filter { tx ->
            val matchesFilter = when (filter) {
                HistoryFilter.TODOS -> true
                HistoryFilter.C2P -> tx.paymentMethod == PaymentMethod.C2P
                HistoryFilter.PATRIA -> tx.paymentMethod == PaymentMethod.PATRIA
                HistoryFilter.APROBADOS -> tx.transactionStatus == TransactionStatus.APROBADO
                HistoryFilter.RECHAZADOS -> tx.transactionStatus == TransactionStatus.RECHAZADO
            }
            val matchesQuery = q.isEmpty() ||
                tx.referenceNumber.lowercase().contains(q) ||
                tx.customerDocNumber.contains(q) ||
                tx.formattedDoc.lowercase().contains(q) ||
                tx.customerPhoneNumber.contains(q) ||
                tx.bankName.lowercase().contains(q) ||
                tx.bankCode.contains(q) ||
                tx.concept.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val historyStats: StateFlow<HistoryStats> = allTransactions.combine(settings) { list, _ ->
        val todayKey = Formatters.formatDayKey(System.currentTimeMillis())
        val approvedToday = list.filter {
            it.transactionStatus == TransactionStatus.APROBADO &&
                Formatters.formatDayKey(it.timestampMillis) == todayKey
        }
        HistoryStats(
            totalTodayBs = approvedToday.sumOf { it.amountBs },
            approvedTodayCount = approvedToday.size,
            totalApprovedCount = list.count { it.transactionStatus == TransactionStatus.APROBADO }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryStats()
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setPaymentMethod(method: PaymentMethod) {
        patriaTimerJob?.cancel()
        _form.update { current ->
            val nextDocType = if (method == PaymentMethod.PATRIA && current.docType !in VenezuelaCatalog.patriaDocTypes) {
                "V"
            } else {
                current.docType
            }
            current.copy(
                method = method,
                docType = nextDocType,
                otpCode = "",
                patriaChallenge = null,
                patriaSecondsRemaining = 0,
                errorMessage = null,
                fieldErrorOtp = null
            )
        }
    }

    fun updateAmount(raw: String) {
        val sanitized = raw.filter { it.isDigit() || it == ',' || it == '.' }
            .take(12)
        _form.update { it.copy(amountInput = sanitized, fieldErrorAmount = null, errorMessage = null) }
    }

    fun appendQuickAmount(addBs: Double) {
        val current = _form.value.amountBs
        val next = current + addBs
        val formatted = if (next % 1.0 == 0.0) {
            next.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", next).replace('.', ',')
        }
        _form.update { it.copy(amountInput = formatted, fieldErrorAmount = null, errorMessage = null) }
    }

    fun updateConcept(value: String) {
        _form.update { it.copy(concept = value.take(60)) }
    }

    fun selectBank(code: String) {
        val maxLen = VenezuelaCatalog.findByCode(code)?.otpLength ?: 6
        _form.update {
            it.copy(
                selectedBankCode = code,
                otpCode = it.otpCode.take(maxLen),
                fieldErrorOtp = null,
                errorMessage = null
            )
        }
    }

    fun updateDocType(type: String) {
        _form.update { it.copy(docType = type, fieldErrorDoc = null) }
    }

    fun updateDocNumber(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(9)
        _form.update { it.copy(docNumber = digits, fieldErrorDoc = null, errorMessage = null) }
    }

    fun updatePhonePrefix(prefix: String) {
        _form.update { it.copy(phonePrefix = prefix, fieldErrorPhone = null) }
    }

    fun updatePhoneNumber(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(7)
        _form.update { it.copy(phoneNumber = digits, fieldErrorPhone = null, errorMessage = null) }
    }

    fun updateOtpCode(raw: String) {
        val maxLen = _form.value.expectedOtpLength
        val digits = raw.filter { it.isDigit() }.take(maxLen)
        _form.update { it.copy(otpCode = digits, fieldErrorOtp = null, errorMessage = null) }
    }

    fun pasteOtpFromText(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(_form.value.expectedOtpLength)
        if (digits.isNotEmpty()) {
            _form.update { it.copy(otpCode = digits, fieldErrorOtp = null, errorMessage = null) }
        } else {
            _snackbarMessage.value = "El portapapeles no contiene dígitos numéricos"
        }
    }

    fun resetPatriaChallenge() {
        patriaTimerJob?.cancel()
        _form.update {
            it.copy(
                patriaChallenge = null,
                patriaSecondsRemaining = 0,
                otpCode = "",
                fieldErrorOtp = null,
                errorMessage = null
            )
        }
    }

    fun resetFormForNewCharge() {
        patriaTimerJob?.cancel()
        _activeReceipt.value = null
        _form.update {
            it.copy(
                amountInput = "",
                concept = "",
                docNumber = "",
                phoneNumber = "",
                otpCode = "",
                patriaChallenge = null,
                patriaSecondsRemaining = 0,
                errorMessage = null,
                fieldErrorAmount = null,
                fieldErrorDoc = null,
                fieldErrorPhone = null,
                fieldErrorOtp = null
            )
        }
    }

    fun submitC2pCharge() {
        val current = _form.value
        val amountErr = if (current.amountBs <= 0.0) "Ingresa un monto mayor a 0" else null
        val docErr = if (current.docNumber.length < 6) "Cédula de 6 a 9 dígitos" else null
        val phoneErr = if (current.phoneNumber.length != 7) "Teléfono de 7 dígitos" else null
        val otpErr = if (current.otpCode.length < 4 || current.otpCode.length != current.selectedBank.otpLength) {
            "Ingresa los ${current.selectedBank.otpLength} dígitos del código ${current.selectedBank.shortName}"
        } else {
            null
        }

        if (amountErr != null || docErr != null || phoneErr != null || otpErr != null) {
            _form.update {
                it.copy(
                    fieldErrorAmount = amountErr,
                    fieldErrorDoc = docErr,
                    fieldErrorPhone = phoneErr,
                    fieldErrorOtp = otpErr
                )
            }
            return
        }

        viewModelScope.launch {
            _form.update { it.copy(isProcessing = true, errorMessage = null) }
            val result = repository.processC2pCharge(
                settings = settings.value,
                bankCode = current.selectedBankCode,
                docType = current.docType,
                docNumber = current.docNumber,
                phonePrefix = current.phonePrefix,
                phoneNumber = current.phoneNumber,
                amountBs = current.amountBs,
                otpCode = current.otpCode,
                concept = current.concept
            )
            result.fold(
                onSuccess = { tx ->
                    _form.update { it.copy(isProcessing = false, otpCode = "") }
                    _activeReceipt.value = tx
                },
                onFailure = { error ->
                    _form.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = error.localizedMessage ?: "No se pudo procesar el cobro"
                        )
                    }
                }
            )
        }
    }

    fun requestPatriaCode() {
        val current = _form.value
        val amountErr = if (current.amountBs <= 0.0) "Ingresa un monto mayor a 0" else null
        val docErr = if (current.docNumber.length < 6) "Cédula de 6 a 9 dígitos" else null
        val phoneErr = if (current.phoneNumber.length != 7) "Teléfono de 7 dígitos" else null

        if (amountErr != null || docErr != null || phoneErr != null) {
            _form.update {
                it.copy(
                    fieldErrorAmount = amountErr,
                    fieldErrorDoc = docErr,
                    fieldErrorPhone = phoneErr
                )
            }
            return
        }

        viewModelScope.launch {
            _form.update { it.copy(isProcessing = true, errorMessage = null) }
            val result = repository.requestPatriaVerification(
                settings = settings.value,
                docType = current.docType,
                docNumber = current.docNumber,
                phonePrefix = current.phonePrefix,
                phoneNumber = current.phoneNumber,
                amountBs = current.amountBs,
                concept = current.concept
            )
            result.fold(
                onSuccess = { challenge ->
                    _form.update {
                        it.copy(
                            isProcessing = false,
                            patriaChallenge = challenge,
                            patriaSecondsRemaining = challenge.expiresInSeconds,
                            otpCode = "",
                            fieldErrorOtp = null
                        )
                    }
                    startPatriaCountdown(challenge.expiresInSeconds)
                },
                onFailure = { error ->
                    _form.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = error.localizedMessage ?: "No se pudo solicitar el código Patria"
                        )
                    }
                }
            )
        }
    }

    fun confirmPatriaCharge() {
        val current = _form.value
        val challenge = current.patriaChallenge ?: return
        if (current.otpCode.length != VenezuelaCatalog.PATRIA_OTP_LENGTH) {
            _form.update {
                it.copy(fieldErrorOtp = "Ingresa el código de 6 dígitos enviado por 67373")
            }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(isProcessing = true, errorMessage = null) }
            val result = repository.confirmPatriaCharge(
                settings = settings.value,
                sessionId = challenge.sessionId,
                docType = current.docType,
                docNumber = current.docNumber,
                phonePrefix = current.phonePrefix,
                phoneNumber = current.phoneNumber,
                amountBs = current.amountBs,
                confirmationCode = current.otpCode,
                concept = current.concept
            )
            result.fold(
                onSuccess = { tx ->
                    patriaTimerJob?.cancel()
                    _form.update {
                        it.copy(
                            isProcessing = false,
                            patriaChallenge = null,
                            patriaSecondsRemaining = 0,
                            otpCode = ""
                        )
                    }
                    _activeReceipt.value = tx
                },
                onFailure = { error ->
                    _form.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = error.localizedMessage ?: "Error al confirmar cobro Patria"
                        )
                    }
                }
            )
        }
    }

    private fun startPatriaCountdown(initialSeconds: Int) {
        patriaTimerJob?.cancel()
        patriaTimerJob = viewModelScope.launch {
            var remaining = initialSeconds
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
                _form.update { it.copy(patriaSecondsRemaining = remaining) }
            }
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _historyFilter.value = filter
    }

    fun setHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    fun openReceipt(tx: TransactionEntity) {
        _activeReceipt.value = tx
    }

    fun dismissReceipt() {
        _activeReceipt.value = null
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            if (_activeReceipt.value?.id == id) {
                _activeReceipt.value = null
            }
            _snackbarMessage.value = "Comprobante eliminado"
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarMessage.value = "Historial local borrado"
        }
    }

    fun saveMerchantProfile(name: String, rif: String, phone: String, bankCode: String) {
        viewModelScope.launch {
            repository.saveMerchantProfile(name, rif, phone, bankCode)
            _snackbarMessage.value = "Datos del comercio guardados"
        }
    }

    fun saveReferenceRate(rawRate: String) {
        val parsed = Formatters.parseUserAmount(rawRate)
        viewModelScope.launch {
            repository.saveReferenceRate(parsed)
            _snackbarMessage.value = if (parsed > 0.0) {
                "Tasa ref. actualizada: ${Formatters.formatBs(parsed)} / USD"
            } else {
                "Tasa de referencia desactivada"
            }
        }
    }

    fun saveGatewayConfig(simulationMode: Boolean, baseUrl: String, apiKey: String) {
        if (!simulationMode && !baseUrl.trim().startsWith("https://", ignoreCase = true)) {
            _snackbarMessage.value = "La URL de la pasarela real debe comenzar con https://"
            return
        }
        viewModelScope.launch {
            repository.saveGatewayConfig(simulationMode, baseUrl, apiKey)
            _snackbarMessage.value = if (simulationMode) {
                "Modo Simulación activado"
            } else {
                "Configuración de pasarela HTTPS guardada"
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        patriaTimerJob?.cancel()
        super.onCleared()
    }
}
