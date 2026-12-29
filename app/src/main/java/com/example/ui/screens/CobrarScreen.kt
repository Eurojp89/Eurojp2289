package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PaymentMethod
import com.example.data.preferences.MerchantSettings
import com.example.domain.VenezuelaCatalog
import com.example.ui.ChargeFormState
import com.example.ui.HistoryStats
import com.example.ui.components.BankBadge
import com.example.ui.components.BankPickerSheet
import com.example.ui.components.OperationModePill
import com.example.ui.components.OtpSlotInput
import com.example.ui.components.PatriaBadge
import com.example.ui.components.PrefixSelectorButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PatriaGold
import com.example.ui.theme.PatriaGoldContainer
import com.example.ui.theme.PatriaOnGoldContainer
import com.example.ui.theme.PatriaPrimary
import com.example.util.Formatters

@Composable
fun CobrarScreen(
    form: ChargeFormState,
    settings: MerchantSettings,
    stats: HistoryStats,
    onSelectMethod: (PaymentMethod) -> Unit,
    onAmountChange: (String) -> Unit,
    onQuickAmountAdd: (Double) -> Unit,
    onConceptChange: (String) -> Unit,
    onSelectBank: (String) -> Unit,
    onDocTypeChange: (String) -> Unit,
    onDocNumberChange: (String) -> Unit,
    onPhonePrefixChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onPasteOtp: () -> Unit,
    onShareBankInstruction: (String) -> Unit,
    onOpenPatriaPortal: () -> Unit,
    onSubmitC2p: () -> Unit,
    onRequestPatriaCode: () -> Unit,
    onConfirmPatriaCharge: () -> Unit,
    onResetPatriaChallenge: () -> Unit,
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBankPicker by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeroSummaryBanner(
                settings = settings,
                stats = stats,
                onModeClick = onGoToSettings
            )

            if (!settings.isRealGatewayReady) {
                SimulationNoticeCard(onConfigureClick = onGoToSettings)
            }

            PaymentMethodSelector(
                selected = form.method,
                onSelect = onSelectMethod
            )

            AmountInputCard(
                amountInput = form.amountInput,
                amountBs = form.amountBs,
                exchangeRate = settings.referenceRateBsPerUsd,
                errorText = form.fieldErrorAmount,
                onAmountChange = onAmountChange,
                onQuickAdd = onQuickAmountAdd
            )

            AnimatedContent(
                targetState = form.method,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "payment_method_content"
            ) { method ->
                if (method == PaymentMethod.C2P) {
                    C2pFormSection(
                        form = form,
                        onOpenBankPicker = { showBankPicker = true },
                        onDocTypeChange = onDocTypeChange,
                        onDocNumberChange = onDocNumberChange,
                        onPhonePrefixChange = onPhonePrefixChange,
                        onPhoneNumberChange = onPhoneNumberChange,
                        onConceptChange = onConceptChange,
                        onOtpChange = onOtpChange,
                        onPasteOtp = onPasteOtp,
                        onShareInstruction = onShareBankInstruction,
                        onSubmit = onSubmitC2p
                    )
                } else {
                    PatriaFormSection(
                        form = form,
                        onDocTypeChange = onDocTypeChange,
                        onDocNumberChange = onDocNumberChange,
                        onPhonePrefixChange = onPhonePrefixChange,
                        onPhoneNumberChange = onPhoneNumberChange,
                        onConceptChange = onConceptChange,
                        onOtpChange = onOtpChange,
                        onPasteOtp = onPasteOtp,
                        onOpenPatriaPortal = onOpenPatriaPortal,
                        onRequestCode = onRequestPatriaCode,
                        onConfirmCharge = onConfirmPatriaCharge,
                        onResetChallenge = onResetPatriaChallenge
                    )
                }
            }

            AnimatedVisibility(visible = form.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = form.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }

    if (showBankPicker) {
        BankPickerSheet(
            selectedBankCode = form.selectedBankCode,
            onSelectBank = onSelectBank,
            onDismiss = { showBankPicker = false }
        )
    }
}

@Composable
private fun HeroSummaryBanner(
    settings: MerchantSettings,
    stats: HistoryStats,
    onModeClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cobro_banner)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.2f)
            .clip(RoundedCornerShape(24.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_cobro_banner,
            contentDescription = stringResource(R.string.cd_banner_art),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xE6052F23),
                            Color(0x99073D2D),
                            Color(0x22073D2D)
                        )
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = settings.merchantName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = settings.merchantRif,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
                OperationModePill(
                    isSimulation = !settings.isRealGatewayReady,
                    modifier = Modifier.clickable(onClick = onModeClick)
                )
            }

            Column {
                Text(
                    text = "Cobrado hoy (${stats.approvedTodayCount} aprobados)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatBs(stats.totalTodayBs),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SimulationNoticeCard(onConfigureClick: () -> Unit) {
    Surface(
        color = PatriaGoldContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PatriaOnGoldContainer.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = PatriaOnGoldContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sim_banner_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = PatriaOnGoldContainer
                )
                Text(
                    text = "Sin débito real. Usa código terminado en 00 para probar rechazo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PatriaOnGoldContainer.copy(alpha = 0.85f)
                )
            }
            TextButton(
                onClick = onConfigureClick,
                modifier = Modifier.testTag("sim_banner_config_button")
            ) {
                Text(
                    text = "API",
                    color = PatriaOnGoldContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    selected: PaymentMethod,
    onSelect: (PaymentMethod) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        ) {
            MethodTabItem(
                label = stringResource(R.string.mode_c2p),
                subtitle = "Clave por banco",
                icon = Icons.Rounded.AccountBalance,
                selected = selected == PaymentMethod.C2P,
                activeColor = MaterialTheme.colorScheme.primary,
                onClick = { onSelect(PaymentMethod.C2P) },
                testTag = "method_tab_c2p",
                modifier = Modifier.weight(1f)
            )
            MethodTabItem(
                label = stringResource(R.string.mode_patria),
                subtitle = "Cédula y teléfono",
                icon = Icons.Rounded.VerifiedUser,
                selected = selected == PaymentMethod.PATRIA,
                activeColor = PatriaPrimary,
                onClick = { onSelect(PaymentMethod.PATRIA) },
                testTag = "method_tab_patria",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MethodTabItem(
    label: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AmountInputCard(
    amountInput: String,
    amountBs: Double,
    exchangeRate: Double,
    errorText: String?,
    onAmountChange: (String) -> Unit,
    onQuickAdd: (Double) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (errorText != null) 1.5.dp else 1.dp,
            color = if (errorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Monto a cobrar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (exchangeRate > 0.0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "≈ ${Formatters.formatUsd(amountBs / exchangeRate)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amountInput,
                onValueChange = onAmountChange,
                prefix = {
                    Text(
                        text = "Bs. ",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                placeholder = {
                    Text(
                        text = "0,00",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMono)
                    )
                },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = errorText != null,
                supportingText = if (errorText != null) {
                    { Text(errorText) }
                } else {
                    null
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                listOf(50.0, 100.0, 250.0, 500.0, 1000.0).forEach { quick ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onQuickAdd(quick) }
                            .testTag("quick_add_${quick.toInt()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = "+${quick.toInt()}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun C2pFormSection(
    form: ChargeFormState,
    onOpenBankPicker: () -> Unit,
    onDocTypeChange: (String) -> Unit,
    onDocNumberChange: (String) -> Unit,
    onPhonePrefixChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onConceptChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onPasteOtp: () -> Unit,
    onShareInstruction: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val bank = form.selectedBank

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Bank Selector Card + SMS/App instruction
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Banco del cliente",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenBankPicker)
                        .testTag("bank_selector_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        BankBadge(bank = bank, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bank.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Código ${bank.code} · Clave dinámica de ${bank.otpLength} dígitos",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Cambiar banco",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = bank.brandColor.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    tint = bank.brandColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "¿Cómo obtiene el cliente el código?",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = bank.brandColor
                                )
                            }
                            TextButton(
                                onClick = { onShareInstruction(bank.customerInstructionText) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.testTag("share_bank_instruction_button")
                            ) {
                                Icon(
                                    Icons.Outlined.Share,
                                    contentDescription = null,
                                    tint = bank.brandColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Enviar", color = bank.brandColor)
                            }
                        }
                        if (!bank.smsShortcode.isNullOrBlank() && !bank.smsCommand.isNullOrBlank()) {
                            Text(
                                text = "SMS: envía \"${bank.smsCommand}\" al ${bank.smsShortcode}.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = bank.appInstruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Customer Data Card
        CustomerDataCard(
            docTypes = VenezuelaCatalog.docTypes,
            docType = form.docType,
            docNumber = form.docNumber,
            docError = form.fieldErrorDoc,
            phonePrefix = form.phonePrefix,
            phoneNumber = form.phoneNumber,
            phoneError = form.fieldErrorPhone,
            phoneLabel = "Teléfono afiliado a Pago Móvil",
            concept = form.concept,
            onDocTypeChange = onDocTypeChange,
            onDocNumberChange = onDocNumberChange,
            onPhonePrefixChange = onPhonePrefixChange,
            onPhoneNumberChange = onPhoneNumberChange,
            onConceptChange = onConceptChange
        )

        // Dynamic OTP Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                OtpSlotInput(
                    value = form.otpCode,
                    length = bank.otpLength,
                    label = "Código / Clave dinámica (${bank.shortName})",
                    helperText = "Pide al cliente el código de ${bank.otpLength} dígitos recibido por SMS o su app bancaria.",
                    errorText = form.fieldErrorOtp,
                    onValueChange = onOtpChange,
                    onPasteClick = onPasteOtp,
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        Button(
            onClick = onSubmit,
            enabled = !form.isProcessing,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("submit_c2p_button")
        ) {
            if (form.isProcessing) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Procesando cobro...")
            } else {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                val label = if (form.amountBs > 0.0) {
                    "Cobrar ${Formatters.formatBs(form.amountBs)}"
                } else {
                    stringResource(R.string.action_charge_c2p)
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun PatriaFormSection(
    form: ChargeFormState,
    onDocTypeChange: (String) -> Unit,
    onDocNumberChange: (String) -> Unit,
    onPhonePrefixChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onConceptChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onPasteOtp: () -> Unit,
    onOpenPatriaPortal: () -> Unit,
    onRequestCode: () -> Unit,
    onConfirmCharge: () -> Unit,
    onResetChallenge: () -> Unit
) {
    val challenge = form.patriaChallenge

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Patria Platform Header Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PatriaPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PatriaBadge(size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Plataforma Patria · Monedero",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PatriaPrimary
                        )
                        Text(
                            text = "Cobro con cédula y teléfono registrado en patria.org.ve",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = PatriaGoldContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "SMS de confirmación: ${VenezuelaCatalog.PATRIA_SMS_SHORTCODE}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PatriaOnGoldContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(
                        onClick = onOpenPatriaPortal,
                        modifier = Modifier.testTag("open_patria_portal_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = PatriaPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Portal Patria", color = PatriaPrimary)
                    }
                }
            }
        }

        AnimatedContent(
            targetState = challenge != null,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "patria_steps"
        ) { hasChallenge ->
            if (!hasChallenge) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    CustomerDataCard(
                        docTypes = VenezuelaCatalog.patriaDocTypes,
                        docType = form.docType,
                        docNumber = form.docNumber,
                        docError = form.fieldErrorDoc,
                        phonePrefix = form.phonePrefix,
                        phoneNumber = form.phoneNumber,
                        phoneError = form.fieldErrorPhone,
                        phoneLabel = "Teléfono registrado en Patria",
                        concept = form.concept,
                        onDocTypeChange = onDocTypeChange,
                        onDocNumberChange = onDocNumberChange,
                        onPhonePrefixChange = onPhonePrefixChange,
                        onPhoneNumberChange = onPhoneNumberChange,
                        onConceptChange = onConceptChange
                    )

                    Button(
                        onClick = onRequestCode,
                        enabled = !form.isProcessing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PatriaPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("request_patria_code_button")
                    ) {
                        if (form.isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Solicitando código...")
                        } else {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_request_patria),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                val activeChallenge = challenge!!
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, PatriaPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Paso 2 · Confirmar débito",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PatriaPrimary
                                    )
                                    Text(
                                        text = "${form.docType}-${form.docNumber} · ${form.phonePrefix}-${form.phoneNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = PatriaGoldContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = PatriaOnGoldContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        val mins = form.patriaSecondsRemaining / 60
                                        val secs = form.patriaSecondsRemaining % 60
                                        Text(
                                            text = String.format(java.util.Locale.US, "%d:%02d", mins, secs),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = PatriaOnGoldContainer
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeChallenge.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            OtpSlotInput(
                                value = form.otpCode,
                                length = VenezuelaCatalog.PATRIA_OTP_LENGTH,
                                label = "Código de confirmación Patria (67373)",
                                helperText = "Ingresa el código de 6 dígitos recibido en el teléfono del cliente.",
                                errorText = form.fieldErrorOtp,
                                onValueChange = onOtpChange,
                                onPasteClick = onPasteOtp,
                                accentColor = PatriaPrimary
                            )
                        }
                    }

                    Button(
                        onClick = onConfirmCharge,
                        enabled = !form.isProcessing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PatriaPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("confirm_patria_button")
                    ) {
                        if (form.isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Confirmando cobro...")
                        } else {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Confirmar ${Formatters.formatBs(form.amountBs)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onResetChallenge,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("patria_back_step_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Modificar cédula o teléfono")
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerDataCard(
    docTypes: List<String>,
    docType: String,
    docNumber: String,
    docError: String?,
    phonePrefix: String,
    phoneNumber: String,
    phoneError: String?,
    phoneLabel: String,
    concept: String,
    onDocTypeChange: (String) -> Unit,
    onDocNumberChange: (String) -> Unit,
    onPhonePrefixChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onConceptChange: (String) -> Unit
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
            Text(
                text = "Datos del cliente",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Cédula / RIF row
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PrefixSelectorButton(
                    selected = docType,
                    options = docTypes,
                    onSelect = onDocTypeChange,
                    testTag = "doc_type_selector"
                )
                OutlinedTextField(
                    value = docNumber,
                    onValueChange = onDocNumberChange,
                    label = { Text("Cédula o RIF") },
                    placeholder = { Text("12345678") },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = docError != null,
                    supportingText = if (docError != null) {
                        { Text(docError) }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doc_number_input")
                )
            }

            // Phone row
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PrefixSelectorButton(
                    selected = phonePrefix,
                    options = VenezuelaCatalog.phonePrefixes,
                    onSelect = onPhonePrefixChange,
                    testTag = "phone_prefix_selector"
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = onPhoneNumberChange,
                    label = { Text(phoneLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("1234567") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    isError = phoneError != null,
                    supportingText = if (phoneError != null) {
                        { Text(phoneError) }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("phone_number_input")
                )
            }

            // Optional concept
            OutlinedTextField(
                value = concept,
                onValueChange = onConceptChange,
                label = { Text("Concepto (opcional)") },
                placeholder = { Text("Ej. Venta de mercancía") },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("concept_input")
            )
        }
    }
}
