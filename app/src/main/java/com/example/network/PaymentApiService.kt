package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CreateDepositRequest(
  @Json(name = "amount") val amount: Int,
  @Json(name = "method") val method: String,
  @Json(name = "playerId") val playerId: String,
)

@JsonClass(generateAdapter = true)
data class CreateDepositResponse(
  @Json(name = "reference") val reference: String,
  @Json(name = "appIntentUri") val appIntentUri: String? = null,
  @Json(name = "targetPackage") val targetPackage: String? = null,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class VerifyDepositResponse(
  @Json(name = "reference") val reference: String,
  @Json(name = "verified") val verified: Boolean,
  @Json(name = "amountCredited") val amountCredited: Int = 0,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class WithdrawRequest(
  @Json(name = "amount") val amount: Int,
  @Json(name = "bankName") val bankName: String,
  @Json(name = "accountNumber") val accountNumber: String,
  @Json(name = "accountName") val accountName: String,
  @Json(name = "playerId") val playerId: String,
)

@JsonClass(generateAdapter = true)
data class WithdrawResponse(
  @Json(name = "reference") val reference: String = "",
  @Json(name = "accepted") val accepted: Boolean,
  @Json(name = "debitedAmount") val debitedAmount: Int = 0,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
)

interface PaymentApiService {
  @POST("api/payments/create")
  suspend fun createDeposit(@Body request: CreateDepositRequest): CreateDepositResponse

  @GET("api/payments/verify/{reference}")
  suspend fun verifyDeposit(@Path("reference") reference: String): VerifyDepositResponse

  @POST("api/payouts/withdraw")
  suspend fun submitWithdrawal(@Body request: WithdrawRequest): WithdrawResponse
}

object PaymentBackendClient {

  val isConfigured: Boolean
    get() = BuildConfig.PAYMENT_BACKEND_URL.isNotBlank()

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val okHttpClient: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = if (BuildConfig.DEBUG) {
        HttpLoggingInterceptor.Level.BASIC
      } else {
        HttpLoggingInterceptor.Level.NONE
      }
    }
    OkHttpClient.Builder()
      .addInterceptor(logging)
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build()
  }

  fun createServiceOrNull(): PaymentApiService? {
    val rawUrl = BuildConfig.PAYMENT_BACKEND_URL.trim()
    if (rawUrl.isEmpty()) return null
    val normalizedUrl = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
    return Retrofit.Builder()
      .baseUrl(normalizedUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(PaymentApiService::class.java)
  }
}
