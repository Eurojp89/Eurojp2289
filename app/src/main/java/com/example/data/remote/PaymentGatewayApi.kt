package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class C2pChargeRequest(
    val bankCode: String,
    val customerDocType: String,
    val customerDocNumber: String,
    val customerPhone: String,
    val amountBs: Double,
    val otpCode: String,
    val concept: String,
    val merchantRif: String,
    val merchantPhone: String
)

@JsonClass(generateAdapter = true)
data class PatriaOtpRequest(
    val customerDocType: String,
    val customerDocNumber: String,
    val customerPhone: String,
    val amountBs: Double,
    val concept: String,
    val merchantRif: String
)

@JsonClass(generateAdapter = true)
data class PatriaOtpResponse(
    val sessionId: String,
    val message: String,
    val expiresInSeconds: Int = 180
)

@JsonClass(generateAdapter = true)
data class PatriaConfirmRequest(
    val sessionId: String,
    val customerDocType: String,
    val customerDocNumber: String,
    val customerPhone: String,
    val amountBs: Double,
    val confirmationCode: String,
    val merchantRif: String
)

@JsonClass(generateAdapter = true)
data class GatewayChargeResponse(
    val approved: Boolean,
    val referenceNumber: String,
    val message: String,
    val status: String = if (approved) "APROBADO" else "RECHAZADO"
)

interface PaymentGatewayApi {
    @POST("api/v1/c2p/charge")
    suspend fun chargeC2p(
        @Header("Authorization") bearerToken: String,
        @Body request: C2pChargeRequest
    ): GatewayChargeResponse

    @POST("api/v1/patria/request")
    suspend fun requestPatriaOtp(
        @Header("Authorization") bearerToken: String,
        @Body request: PatriaOtpRequest
    ): PatriaOtpResponse

    @POST("api/v1/patria/confirm")
    suspend fun confirmPatriaCharge(
        @Header("Authorization") bearerToken: String,
        @Body request: PatriaConfirmRequest
    ): GatewayChargeResponse
}

object PaymentGatewayClient {
    fun create(baseUrl: String): PaymentGatewayApi {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(PaymentGatewayApi::class.java)
    }
}
