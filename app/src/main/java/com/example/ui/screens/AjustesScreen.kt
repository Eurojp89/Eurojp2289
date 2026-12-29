package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.preferences.MerchantSettings
import com.example.domain.VenezuelaCatalog
import com.example.ui.components.BankBadge
import com.example.ui.components.BankPickerSheet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PatriaGoldContainer
import com.example.ui.theme.PatriaOnGoldContainer
import com.example.util.Formatters

@Composable
fun AjustesScreen(
    settings: MerchantSettings,
    transactionCount: Int,
    onSaveMerchant: (name: String, rif: String, phone: String, bankCode: String) -> Unit,
    onSaveRate: (String) -> Unit,
    onSaveGateway: (simulationMode: Boolean, baseUrl: String, apiKey: String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var merchantName by remember { mutableStateOf(settings.merchantName) }
    var merchantRif by remember { mutableStateOf(settings.merchantRif) }
    var merchantPhone by remember { mutableStateOf(settings.merchantPhone) }
    var merchantBankCode by remember { mutableStateOf(settings.merchantBankCode) }
    var rateInput by remember {
        mutableStateOf(
            if (settings.referenceRateBsPerUsd > 0.0) {
                Formatters.formatAmountOnly(settings.referenceRateBsPerUsd)
            } else {
                ""
            }
        )
    }
    var simulationMode by remember { mutableStateOf(settings.simulationMode) }
    var gatewayUrl by remember { mutableStateOf(settings.gatewayBaseUrl) }
    var gatewayToken by remember { mutableStateOf(settings.gatewayApiKey) }

    var showBankPicker by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(settings) {
        merchantName = settings.merchantName
        merchantRif = settings.merchantRif
        merchantPhone = settings.merchantPhone
        merchantBankCode = settings.merchantBankCode
        simulationMode = settings.simulationMode
        gatewayUrl = settings.gatewayBaseUrl
        gatewayToken = settings.gatewayApiKey
        if (settings.referenceRateBsPerUsd > 0.0 && rateInput.isBlank()) {
            rateInput = Formatters.formatAmountOnly(settings.referenceRateBsPerUsd)
        }
    }

    val selectedBank = VenezuelaCatalog.findByCode(merchantBankCode) ?: VenezuelaCatalog.banks.first()

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 32.dp)
        ) {
            // 1. Pasarela & Mode Configuration
            SettingsSectionCard(
                icon = if (simulationMode) Icons.Rounded.Science else Icons.Rounded.VerifiedUser,
                title = "Pasarela Bancaria / API",
                subtitle = "Configura cómo se ejecutan los cobros C2P y Patria"
            ) {
                Surface(
                    color = if (simulationMode) PatriaGoldContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = if (simulationMode) "Modo Simulación (Pruebas)" else "Pasarela Real (HTTPS)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (simulationMode) PatriaOnGoldContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (simulationMode) {
                                    "Genera comprobantes de prueba sin mover fondos reales."
                                } else {
                                    "Envía solicitudes HTTPS firmadas a tu backend afiliado."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (simulationMode) {
                                    PatriaOnGoldContainer.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                }
                            )
                        }
                        Switch(
                            checked = simulationMode,
                            onCheckedChange = { simulationMode = it },
                            modifier = Modifier.testTag("simulation_mode_switch")
                        )
                    }
                }

                AnimatedVisibility(visible = !simulationMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = gatewayUrl,
                            onValueChange = { gatewayUrl = it },
                            label = { Text("URL base de tu API (HTTPS)") },
                            placeholder = { Text("https://api.tucomercio.com") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gateway_url_input")
                        )
                        OutlinedTextField(
                            value = gatewayToken,
                            onValueChange = { gatewayToken = it },
                            label = { Text("API Key / Bearer Token") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gateway_token_input")
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Endpoints esperados:\nPOST /api/v1/c2p/charge\nPOST /api/v1/patria/request\nPOST /api/v1/patria/confirm",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSaveGateway(simulationMode, gatewayUrl, gatewayToken) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_gateway_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar configuración API")
                }
            }

            // 2. Reference Exchange Rate
            SettingsSectionCard(
                icon = Icons.Rounded.CurrencyExchange,
                title = "Tasa de referencia manual",
                subtitle = "Muestra el equivalente en USD al escribir un monto en Bs."
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { raw ->
                            rateInput = raw.filter { it.isDigit() || it == ',' || it == '.' }.take(10)
                        },
                        label = { Text("Bs. por 1 USD") },
                        placeholder = { Text("Ej. 45,00") },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reference_rate_input")
                    )
                    Button(
                        onClick = { onSaveRate(rateInput) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("save_rate_button")
                    ) {
                        Text("Aplicar")
                    }
                }
            }

            // 3. Merchant Profile
            SettingsSectionCard(
                icon = Icons.Rounded.Storefront,
                title = "Datos del comercio",
                subtitle = "Aparecen en los comprobantes compartidos"
            ) {
                OutlinedTextField(
                    value = merchantName,
                    onValueChange = { merchantName = it },
                    label = { Text("Nombre comercial") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("merchant_name_input")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = merchantRif,
                        onValueChange = { merchantRif = it.uppercase() },
                        label = { Text("RIF") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("merchant_rif_input")
                    )
                    OutlinedTextField(
                        value = merchantPhone,
                        onValueChange = { merchantPhone = it },
                        label = { Text("Teléfono") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("merchant_phone_input")
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showBankPicker = true }
                        .testTag("merchant_bank_selector")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        BankBadge(bank = selectedBank, size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Banco receptor",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${selectedBank.fullName} (${selectedBank.code})",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }

                Button(
                    onClick = { onSaveMerchant(merchantName, merchantRif, merchantPhone, merchantBankCode) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_merchant_button")
                ) {
                    Text("Guardar datos del comercio")
                }
            }

            // 4. Local History Quick Reference
            SettingsSectionCard(
                icon = Icons.Rounded.AccountBalance,
                title = "Directorio rápido de SMS C2P",
                subtitle = "Números cortos oficiales para orientar al cliente"
            ) {
                val smsBanks = remember {
                    VenezuelaCatalog.banks.filter { !it.smsShortcode.isNullOrBlank() }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    smsBanks.forEachIndexed { idx, bank ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${bank.shortName} (${bank.code})",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "\"${bank.smsCommand}\" → ${bank.smsShortcode}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < smsBanks.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Plataforma Patria",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Código SMS → ${VenezuelaCatalog.PATRIA_SMS_SHORTCODE}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // 5. Clear History
            if (transactionCount > 0) {
                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("clear_history_button")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Borrar historial local ($transactionCount)")
                }
            }
        }
    }

    if (showBankPicker) {
        BankPickerSheet(
            selectedBankCode = merchantBankCode,
            onSelectBank = { merchantBankCode = it },
            onDismiss = { showBankPicker = false }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("¿Borrar historial local?") },
            text = { Text("Se eliminarán los $transactionCount comprobantes almacenados en este dispositivo.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                    }
                ) {
                    Text("Borrar todo", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
