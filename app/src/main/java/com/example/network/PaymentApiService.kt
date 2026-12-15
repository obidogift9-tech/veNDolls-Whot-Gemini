package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CreateDepositRequest(
  @Json(name = "action") val action: String = "create_payment",
  @Json(name = "amount") val amount: Int,
  @Json(name = "method") val method: String,
  @Json(name = "playerId") val playerId: String,
  @Json(name = "email") val email: String,
)

@JsonClass(generateAdapter = true)
data class CreateDepositResponse(
  @Json(name = "ok") val ok: Boolean? = null,
  @Json(name = "reference") val reference: String = "",
  @Json(name = "paymentUrl") val paymentUrl: String? = null,
  @Json(name = "appIntentUri") val appIntentUri: String? = null,
  @Json(name = "deepLink") val deepLink: String? = null,
  @Json(name = "targetPackage") val targetPackage: String? = null,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
) {
  val resolvedAppUri: String?
    get() = appIntentUri?.takeIf { it.isNotBlank() } ?: deepLink?.takeIf { it.isNotBlank() }

  val resolvedCheckoutUrl: String?
    get() = paymentUrl?.takeIf { it.isNotBlank() }
}

@JsonClass(generateAdapter = true)
data class VerifyDepositResponse(
  @Json(name = "ok") val ok: Boolean? = null,
  @Json(name = "reference") val reference: String = "",
  @Json(name = "verified") val verified: Boolean? = null,
  @Json(name = "paid") val paid: Boolean? = null,
  @Json(name = "amountCredited") val amountCredited: Int? = null,
  @Json(name = "amount") val amount: Int? = null,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
) {
  val isConfirmedPaid: Boolean
    get() = (ok != false) && (
      verified == true ||
        paid == true ||
        status.equals("success", ignoreCase = true) ||
        status.equals("paid", ignoreCase = true) ||
        status.equals("completed", ignoreCase = true)
      )

  val resolvedAmountCredited: Int
    get() = amountCredited ?: amount ?: 0
}

@JsonClass(generateAdapter = true)
data class WithdrawRequest(
  @Json(name = "action") val action: String = "withdraw",
  @Json(name = "amount") val amount: Int,
  @Json(name = "bankName") val bankName: String,
  @Json(name = "accountNumber") val accountNumber: String,
  @Json(name = "accountName") val accountName: String,
  @Json(name = "playerId") val playerId: String,
)

@JsonClass(generateAdapter = true)
data class WithdrawResponse(
  @Json(name = "ok") val ok: Boolean? = null,
  @Json(name = "reference") val reference: String = "",
  @Json(name = "accepted") val accepted: Boolean? = null,
  @Json(name = "success") val success: Boolean? = null,
  @Json(name = "debitedAmount") val debitedAmount: Int = 0,
  @Json(name = "status") val status: String = "pending",
  @Json(name = "message") val message: String? = null,
) {
  val isAccepted: Boolean
    get() = accepted == true || success == true
}

class PaymentProviderUnavailableException(message: String = "Payment provider not connected yet.") :
  Exception(message)

interface PaymentApiService {
  @POST
  suspend fun createDepositRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "create_payment",
    @Body request: CreateDepositRequest,
  ): Response<ResponseBody>

  @GET
  suspend fun verifyDepositRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "confirm-deposit",
    @Query("reference") reference: String,
  ): Response<ResponseBody>

  @POST
  suspend fun submitWithdrawalRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "withdraw",
    @Body request: WithdrawRequest,
  ): Response<ResponseBody>
}

object PaymentJsonParser {
  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  inline fun <reified T> parseLenient(rawBody: String?): T {
    val cleaned = extractJsonCandidate(rawBody)
      ?: throw PaymentProviderUnavailableException("Payment provider not connected yet.")
    val adapter: JsonAdapter<T> = moshi.adapter(T::class.java).lenient()
    return runCatching { adapter.fromJson(cleaned) }.getOrNull()
      ?: throw PaymentProviderUnavailableException("Payment provider not connected yet.")
  }

  fun extractJsonCandidate(rawBody: String?): String? {
    val text = rawBody?.trim()?.removePrefix("\uFEFF") ?: return null
    if (text.isEmpty()) return null
    val lower = text.lowercase()
    if (lower.startsWith("<!doctype") || lower.startsWith("<html")) {
      return null
    }
    val startIdx = text.indexOf('{')
    val endIdx = text.lastIndexOf('}')
    if (startIdx < 0 || endIdx <= startIdx) {
      return null
    }
    return text.substring(startIdx, endIdx + 1)
  }
}

object PaymentBackendClient {

  val endpointUrl: String
    get() = BuildConfig.PAYMENT_BACKEND_URL.trim()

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
      .connectTimeout(25, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .build()
  }

  val service: PaymentApiService by lazy {
    val base = endpointUrl.substringBeforeLast("/", "https://uchavendolls-whot.freepage.cc") + "/"
    Retrofit.Builder()
      .baseUrl(base)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(PaymentJsonParser.moshi).asLenient())
      .build()
      .create(PaymentApiService::class.java)
  }
}
