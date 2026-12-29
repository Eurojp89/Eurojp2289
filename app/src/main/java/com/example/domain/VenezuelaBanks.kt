package com.example.domain

import androidx.compose.ui.graphics.Color

data class VenezuelanBank(
    val code: String,
    val shortName: String,
    val fullName: String,
    val initials: String,
    val brandColor: Color,
    val otpLength: Int,
    val smsShortcode: String?,
    val smsCommand: String?,
    val appInstruction: String,
    val isPopular: Boolean = false
) {
    val customerInstructionText: String
        get() = buildString {
            append("Para autorizar tu cobro en $shortName ($code), genera tu clave de pago C2P de $otpLength dígitos:\n")
            if (!smsShortcode.isNullOrBlank() && !smsCommand.isNullOrBlank()) {
                append("• SMS: envía \"$smsCommand\" al $smsShortcode\n")
            }
            append("• App: $appInstruction")
        }
}

object VenezuelaCatalog {
    val docTypes = listOf("V", "E", "J", "G", "P", "C")
    val patriaDocTypes = listOf("V", "E")
    val phonePrefixes = listOf("0412", "0414", "0424", "0416", "0426")

    const val PATRIA_SMS_SHORTCODE = "67373"
    const val PATRIA_PORTAL_URL = "https://www.patria.org.ve"
    const val PATRIA_OTP_LENGTH = 6

    val banks: List<VenezuelanBank> = listOf(
        VenezuelanBank(
            code = "0102",
            shortName = "BDV",
            fullName = "Banco de Venezuela",
            initials = "BV",
            brandColor = Color(0xFF0056A3),
            otpLength = 6,
            smsShortcode = "2661 / 2662",
            smsCommand = "Clave de pago",
            appInstruction = "En BDV Digital entra en PagomóvilBDV → Clave de pago → Generar.",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0134",
            shortName = "Banesco",
            fullName = "Banesco Banco Universal",
            initials = "BA",
            brandColor = Color(0xFF007A33),
            otpLength = 8,
            smsShortcode = "2846",
            smsCommand = "Clave dinámica",
            appInstruction = "En BanescoMóvil abre Clave Dinámica o PagoMóvil → Autorizar C2P.",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0105",
            shortName = "Mercantil",
            fullName = "Banco Mercantil",
            initials = "MC",
            brandColor = Color(0xFF003B8E),
            otpLength = 8,
            smsShortcode = "24024",
            smsCommand = "SCP",
            appInstruction = "En Tpago selecciona 'Generar clave temporal de pago' (C2P).",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0108",
            shortName = "Provincial",
            fullName = "BBVA Provincial",
            initials = "PV",
            brandColor = Color(0xFF004481),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En BBVA Provincial App entra en Dinero Rápido → Clave de compra C2P.",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0191",
            shortName = "BNC",
            fullName = "Banco Nacional de Crédito",
            initials = "BN",
            brandColor = Color(0xFF0D4F2C),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En BNC Móvil abre Menú → Clave Dinámica / Pago Móvil C2P.",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0172",
            shortName = "Bancamiga",
            fullName = "Bancamiga Banco Universal",
            initials = "BM",
            brandColor = Color(0xFF008489),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Bancamiga Suite ve a Pago Móvil → Generar Token C2P.",
            isPopular = true
        ),
        VenezuelanBank(
            code = "0114",
            shortName = "Bancaribe",
            fullName = "Bancaribe",
            initials = "BC",
            brandColor = Color(0xFF0099A8),
            otpLength = 6,
            smsShortcode = "22741",
            smsCommand = "Clave C2P",
            appInstruction = "En Mi Conexión Bancaribe abre Pago Móvil → Clave dinámica.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0163",
            shortName = "Tesoro",
            fullName = "Banco del Tesoro",
            initials = "BT",
            brandColor = Color(0xFFB71C1C),
            otpLength = 6,
            smsShortcode = "2383",
            smsCommand = "Clave C2P",
            appInstruction = "En Tesoro Pago Móvil selecciona 'Generar clave dinámica de pago'.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0175",
            shortName = "Bicentenario",
            fullName = "Banco Digital de los Trabajadores",
            initials = "BD",
            brandColor = Color(0xFF1565C0),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Tu Banca Digital ve a Pago Móvil → Generar clave OTP.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0115",
            shortName = "Exterior",
            fullName = "Banco Exterior",
            initials = "BE",
            brandColor = Color(0xFF1B5E20),
            otpLength = 6,
            smsShortcode = "278",
            smsCommand = "C2P",
            appInstruction = "En Exterior Pago Móvil solicita la Clave Temporal de cobro.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0151",
            shortName = "BFC",
            fullName = "BFC Banco Fondo Común",
            initials = "BF",
            brandColor = Color(0xFF283593),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En BFC Móvil entra a Pago Móvil → Solicitar Token C2P.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0174",
            shortName = "Banplus",
            fullName = "Banplus Banco Universal",
            initials = "BP",
            brandColor = Color(0xFF00695C),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Banplus On Line genera tu Token de Pago Móvil C2P.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0138",
            shortName = "Plaza",
            fullName = "Banco Plaza",
            initials = "PL",
            brandColor = Color(0xFF37474F),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Tu Pago Móvil Plaza selecciona 'Clave de pago dinámico'.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0104",
            shortName = "BVC",
            fullName = "Venezolano de Crédito",
            initials = "VC",
            brandColor = Color(0xFF455A64),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En V.C. Móvil abre Pago Móvil → Generar clave dinámica.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0128",
            shortName = "Caroní",
            fullName = "Banco Caroní",
            initials = "CR",
            brandColor = Color(0xFF5D4037),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Caroní Pago Móvil solicita la clave de autorización C2P.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0171",
            shortName = "Activo",
            fullName = "Banco Activo",
            initials = "AC",
            brandColor = Color(0xFF006064),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Activo Digital genera el código temporal de pago móvil.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0177",
            shortName = "Banfanb",
            fullName = "Banco de la Fuerza Armada Nacional",
            initials = "FB",
            brandColor = Color(0xFF33691E),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Banfanb en Línea abre Pago Móvil → Clave dinámica.",
            isPopular = false
        ),
        VenezuelanBank(
            code = "0196",
            shortName = "R4",
            fullName = "R4 Banco Microfinanciero",
            initials = "R4",
            brandColor = Color(0xFF0E7490),
            otpLength = 6,
            smsShortcode = null,
            smsCommand = null,
            appInstruction = "En Mi R4 ingresa a Pago Móvil → Código C2P / Token.",
            isPopular = false
        )
    )

    fun findByCode(code: String): VenezuelanBank? = banks.firstOrNull { it.code == code }
}
