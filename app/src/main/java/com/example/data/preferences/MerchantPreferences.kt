package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cobroya_settings")

data class MerchantSettings(
    val merchantName: String = "Mi Comercio",
    val merchantRif: String = "J-000000000",
    val merchantPhone: String = "0414-0000000",
    val merchantBankCode: String = "0102",
    val referenceRateBsPerUsd: Double = 0.0,
    val simulationMode: Boolean = true,
    val gatewayBaseUrl: String = "",
    val gatewayApiKey: String = ""
) {
    val isRealGatewayReady: Boolean
        get() = !simulationMode &&
            gatewayBaseUrl.trim().startsWith("https://", ignoreCase = true) &&
            gatewayApiKey.isNotBlank()
}

class MerchantPreferences(private val context: Context) {
    private object Keys {
        val MERCHANT_NAME = stringPreferencesKey("merchant_name")
        val MERCHANT_RIF = stringPreferencesKey("merchant_rif")
        val MERCHANT_PHONE = stringPreferencesKey("merchant_phone")
        val MERCHANT_BANK_CODE = stringPreferencesKey("merchant_bank_code")
        val REFERENCE_RATE = doublePreferencesKey("reference_rate_bs_usd")
        val SIMULATION_MODE = booleanPreferencesKey("simulation_mode")
        val GATEWAY_BASE_URL = stringPreferencesKey("gateway_base_url")
        val GATEWAY_API_KEY = stringPreferencesKey("gateway_api_key")
    }

    val settingsFlow: Flow<MerchantSettings> = context.dataStore.data.map { prefs ->
        MerchantSettings(
            merchantName = prefs[Keys.MERCHANT_NAME] ?: "Mi Comercio",
            merchantRif = prefs[Keys.MERCHANT_RIF] ?: "J-000000000",
            merchantPhone = prefs[Keys.MERCHANT_PHONE] ?: "0414-0000000",
            merchantBankCode = prefs[Keys.MERCHANT_BANK_CODE] ?: "0102",
            referenceRateBsPerUsd = prefs[Keys.REFERENCE_RATE] ?: 0.0,
            simulationMode = prefs[Keys.SIMULATION_MODE] ?: true,
            gatewayBaseUrl = prefs[Keys.GATEWAY_BASE_URL] ?: "",
            gatewayApiKey = prefs[Keys.GATEWAY_API_KEY] ?: ""
        )
    }

    suspend fun updateMerchantProfile(
        name: String,
        rif: String,
        phone: String,
        bankCode: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MERCHANT_NAME] = name.trim().ifEmpty { "Mi Comercio" }
            prefs[Keys.MERCHANT_RIF] = rif.trim().uppercase()
            prefs[Keys.MERCHANT_PHONE] = phone.trim()
            prefs[Keys.MERCHANT_BANK_CODE] = bankCode
        }
    }

    suspend fun updateReferenceRate(rate: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REFERENCE_RATE] = if (rate >= 0.0) rate else 0.0
        }
    }

    suspend fun updateGatewayConfig(
        simulationMode: Boolean,
        baseUrl: String,
        apiKey: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIMULATION_MODE] = simulationMode
            prefs[Keys.GATEWAY_BASE_URL] = baseUrl.trim()
            prefs[Keys.GATEWAY_API_KEY] = apiKey.trim()
        }
    }
}
