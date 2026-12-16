package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

@JsonClass(generateAdapter = true)
data class CreateDepositRequest(
  @Json(name = "action") val action: String = "initialize",
  @Json(name = "amount") val amount: Int,
  @Json(name = "method") val method: String,
  @Json(name = "playerId") val playerId: String,
  @Json(name = "email") val email: String,
  @Json(name = "phone") val phone: String? = null,
  @Json(name = "fullName") val fullName: String? = null,
)

data class GetBalanceResponse(
  val ok: Boolean = false,
  val playerId: String = "player",
  val balance: Int = 0,
  val currency: String = "NGN",
  val keyConnected: Boolean = false,
  val message: String? = null,
)

data class CreateDepositResponse(
  val ok: Boolean? = null,
  val reference: String = "",
  val paymentUrl: String? = null,
  val appIntentUri: String? = null,
  val targetPackage: String? = null,
  val status: String = "pending",
  val message: String? = null,
) {
  val resolvedAppUri: String?
    get() = appIntentUri?.takeIf { it.isNotBlank() }

  val resolvedCheckoutUrl: String?
    get() = paymentUrl?.takeIf { it.isNotBlank() }?.trim()
}

data class VerifyDepositResponse(
  val ok: Boolean? = null,
  val reference: String = "",
  val verified: Boolean? = null,
  val paid: Boolean? = null,
  val amountCredited: Int? = null,
  val amount: Int? = null,
  val status: String = "pending",
  val message: String? = null,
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
  @Json(name = "action") val action: String = "withdraw-auto",
  @Json(name = "amount") val amount: Int,
  @Json(name = "bankName") val bankName: String,
  @Json(name = "accountNumber") val accountNumber: String,
  @Json(name = "accountName") val accountName: String,
  @Json(name = "playerId") val playerId: String,
  @Json(name = "phone") val phone: String? = null,
  @Json(name = "fullName") val fullName: String? = null,
  @Json(name = "loggedIn") val loggedIn: Boolean = true,
)

data class WithdrawResponse(
  val ok: Boolean? = null,
  val reference: String = "",
  val accepted: Boolean? = null,
  val success: Boolean? = null,
  val debitedAmount: Int = 0,
  val status: String = "pending",
  val message: String? = null,
) {
  val isAccepted: Boolean
    get() = accepted == true || success == true
}

class PaymentProviderUnavailableException(
  message: String = "Payment server returned an unexpected response. Try again.",
) : Exception(message)

@JsonClass(generateAdapter = true)
data class AccountSyncRequest(
  @Json(name = "action") val action: String = "sync-account",
  @Json(name = "playerId") val playerId: String,
  @Json(name = "phone") val phone: String,
  @Json(name = "fullName") val fullName: String,
  @Json(name = "pinHash") val pinHash: String,
)

@JsonClass(generateAdapter = true)
data class MatchSyncRequest(
  @Json(name = "action") val action: String = "record-match",
  @Json(name = "playerId") val playerId: String,
  @Json(name = "phone") val phone: String,
  @Json(name = "fullName") val fullName: String,
  @Json(name = "wins") val wins: Int,
  @Json(name = "games") val games: Int,
  @Json(name = "balance") val balance: Int,
  @Json(name = "ownerEarnings") val ownerEarnings: Int,
  @Json(name = "ownerEarningsAdded") val ownerEarningsAdded: Int,
  @Json(name = "stake") val stake: Int,
  @Json(name = "result") val result: String,
)

interface PaymentApiService {
  @GET
  suspend fun getBalanceRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "get-balance",
    @Query("playerId") playerId: String,
  ): Response<ResponseBody>

  @POST
  suspend fun createDepositRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "initialize",
    @Body request: CreateDepositRequest,
  ): Response<ResponseBody>

  @GET
  suspend fun createDepositGet(
    @Url endpointUrl: String,
    @Query("action") action: String = "initialize",
    @Query("amount") amount: Int,
    @Query("method") method: String,
    @Query("playerId") playerId: String,
    @Query("email") email: String,
  ): Response<ResponseBody>

  @GET
  suspend fun verifyDepositRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "verify",
    @Query("reference") reference: String,
    @Query("playerId") playerId: String,
  ): Response<ResponseBody>

  @POST
  suspend fun submitWithdrawalRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "withdraw-auto",
    @Body request: WithdrawRequest,
  ): Response<ResponseBody>

  @POST
  suspend fun syncAccountRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "sync-account",
    @Body request: AccountSyncRequest,
  ): Response<ResponseBody>

  @POST
  suspend fun syncMatchRaw(
    @Url endpointUrl: String,
    @Query("action") action: String = "record-match",
    @Body request: MatchSyncRequest,
  ): Response<ResponseBody>
}

object PaymentJsonParser {
  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val mapAdapter: JsonAdapter<Map<String, Any?>> by lazy {
    val type = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    moshi.adapter<Map<String, Any?>>(type).lenient()
  }

  fun parseMap(rawBody: String?): Map<String, Any?> {
    val cleaned = extractJsonCandidate(rawBody)
      ?: throw PaymentProviderUnavailableException()
    return runCatching { mapAdapter.fromJson(cleaned) }.getOrNull()
      ?: throw PaymentProviderUnavailableException()
  }

  inline fun <reified T> parseLenient(rawBody: String?): T {
    val map = parseMap(rawBody)
    val result: Any = when (T::class) {
      GetBalanceResponse::class -> toGetBalanceResponse(map)
      CreateDepositResponse::class -> toCreateDepositResponse(map)
      VerifyDepositResponse::class -> toVerifyDepositResponse(map)
      WithdrawResponse::class -> toWithdrawResponse(map)
      else -> {
        val cleaned = extractJsonCandidate(rawBody) ?: throw PaymentProviderUnavailableException()
        val adapter: JsonAdapter<T> = moshi.adapter(T::class.java).lenient()
        return runCatching { adapter.fromJson(cleaned) }.getOrNull()
          ?: throw PaymentProviderUnavailableException()
      }
    }
    @Suppress("UNCHECKED_CAST")
    return result as T
  }

  fun toGetBalanceResponse(map: Map<String, Any?>): GetBalanceResponse {
    return GetBalanceResponse(
      ok = boolOrNull(map["ok"]) ?: false,
      playerId = strOrNull(map["playerId"]) ?: "player",
      balance = intOrNull(map["balance"]) ?: 0,
      currency = strOrNull(map["currency"]) ?: "NGN",
      keyConnected = boolOrNull(map["keyConnected"]) ?: false,
      message = strOrNull(map["message"]),
    )
  }

  fun toCreateDepositResponse(map: Map<String, Any?>): CreateDepositResponse {
    val data = asMap(map["data"])
    val statusBool = boolOrNull(map["status"])
    val okVal = boolOrNull(map["ok"]) ?: statusBool
    val statusStr = strOrNull(map["status"])
      ?: strOrNull(data?.get("status"))
      ?: if (statusBool == true) "pending" else "unknown"

    val reference = firstNonBlank(
      strOrNull(map["reference"]),
      strOrNull(data?.get("reference")),
      strOrNull(map["trxref"]),
      strOrNull(data?.get("trxref")),
    ).orEmpty()

    val checkoutUrl = firstNonBlank(
      strOrNull(map["authorization_url"]),
      strOrNull(map["authorizationUrl"]),
      strOrNull(map["paymentUrl"]),
      strOrNull(map["payment_url"]),
      strOrNull(map["checkoutUrl"]),
      strOrNull(map["checkout_url"]),
      strOrNull(map["url"]),
      strOrNull(data?.get("authorization_url")),
      strOrNull(data?.get("authorizationUrl")),
      strOrNull(data?.get("paymentUrl")),
      strOrNull(data?.get("checkoutUrl")),
      strOrNull(data?.get("url")),
    )

    val appUri = firstNonBlank(
      strOrNull(map["appIntentUri"]),
      strOrNull(map["deepLink"]),
      strOrNull(data?.get("appIntentUri")),
      strOrNull(data?.get("deepLink")),
    )

    return CreateDepositResponse(
      ok = okVal,
      reference = reference,
      paymentUrl = checkoutUrl,
      appIntentUri = appUri,
      targetPackage = strOrNull(map["targetPackage"]) ?: strOrNull(data?.get("targetPackage")),
      status = statusStr,
      message = strOrNull(map["message"]),
    )
  }

  fun toVerifyDepositResponse(map: Map<String, Any?>): VerifyDepositResponse {
    val data = asMap(map["data"])
    val statusBool = boolOrNull(map["status"])
    val okVal = boolOrNull(map["ok"]) ?: statusBool
    val statusStr = firstNonBlank(
      strOrNull(data?.get("status")),
      strOrNull(map["status"]),
    ) ?: if (statusBool == true) "success" else "pending"

    val topAmountCredited = intOrNull(map["amountCredited"])
    val topAmount = intOrNull(map["amount"])
    val dataAmountRaw = intOrNull(data?.get("amount"))
    val resolvedDataNaira = if (dataAmountRaw != null && dataAmountRaw > 0) {
      if (dataAmountRaw >= 10_000 || strOrNull(data?.get("gateway_response")) != null) {
        dataAmountRaw / 100
      } else {
        dataAmountRaw
      }
    } else {
      null
    }

    return VerifyDepositResponse(
      ok = okVal,
      reference = firstNonBlank(
        strOrNull(map["reference"]),
        strOrNull(data?.get("reference")),
      ).orEmpty(),
      verified = boolOrNull(map["verified"]),
      paid = boolOrNull(map["paid"]),
      amountCredited = topAmountCredited ?: topAmount ?: resolvedDataNaira,
      amount = topAmount ?: resolvedDataNaira,
      status = statusStr,
      message = firstNonBlank(
        strOrNull(map["message"]),
        strOrNull(data?.get("gateway_response")),
      ),
    )
  }

  fun toWithdrawResponse(map: Map<String, Any?>): WithdrawResponse {
    return WithdrawResponse(
      ok = boolOrNull(map["ok"]),
      reference = strOrNull(map["reference"]).orEmpty(),
      accepted = boolOrNull(map["accepted"]),
      success = boolOrNull(map["success"]),
      debitedAmount = intOrNull(map["debitedAmount"]) ?: 0,
      status = strOrNull(map["status"]) ?: "pending",
      message = strOrNull(map["message"]),
    )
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

  private fun asMap(value: Any?): Map<*, *>? = value as? Map<*, *>

  private fun strOrNull(value: Any?): String? = (value as? String)?.trim()?.takeIf { it.isNotEmpty() }

  private fun boolOrNull(value: Any?): Boolean? = when (value) {
    is Boolean -> value
    is Number -> value.toInt() != 0
    is String -> when (value.trim().lowercase()) {
      "true", "1", "yes" -> true
      "false", "0", "no" -> false
      else -> null
    }
    else -> null
  }

  private fun intOrNull(value: Any?): Int? = when (value) {
    is Number -> value.toInt()
    is String -> value.trim().toDoubleOrNull()?.toInt()
    else -> null
  }

  private fun firstNonBlank(vararg values: String?): String? = values.firstOrNull { !it.isNullOrBlank() }
}

data class SolvedChallengeCookie(
  val name: String,
  val value: String,
  val queryParamI: String? = null,
)

object FreepageChallengeSolver {
  private val toNumbersRegex = Regex("""\b([a-zA-Z_]\w*)\s*=\s*toNumbers\(\s*["']([0-9a-fA-F]+)["']\s*\)""")
  private val decryptRegex = Regex("""slowAES\.decrypt\(\s*([a-zA-Z_]\w*)\s*,\s*2\s*,\s*([a-zA-Z_]\w*)\s*,\s*([a-zA-Z_]\w*)\s*\)""")
  private val cookieNameRegex = Regex("""document\.cookie\s*=\s*["']([^=;"']+)\s*=""")
  private val locationHrefRegex = Regex("""location\.href\s*=\s*["']([^"']+)["']""")

  fun isChallengeHtml(body: String?): Boolean {
    if (body.isNullOrBlank()) return false
    return body.contains("slowAES.decrypt", ignoreCase = true) &&
      body.contains("toNumbers(", ignoreCase = true)
  }

  fun solve(html: String): SolvedChallengeCookie? {
    if (!isChallengeHtml(html)) return null

    val vars = mutableMapOf<String, String>()
    toNumbersRegex.findAll(html).forEach { match ->
      vars[match.groupValues[1]] = match.groupValues[2]
    }

    val decryptMatch = decryptRegex.find(html)
    val cipherHex: String
    val keyHex: String
    val ivHex: String
    if (decryptMatch != null) {
      cipherHex = vars[decryptMatch.groupValues[1]] ?: return null
      keyHex = vars[decryptMatch.groupValues[2]] ?: return null
      ivHex = vars[decryptMatch.groupValues[3]] ?: return null
    } else {
      keyHex = vars["a"] ?: return null
      ivHex = vars["b"] ?: return null
      cipherHex = vars["c"] ?: return null
    }

    val keyBytes = hexToBytes(keyHex) ?: return null
    val ivBytes = hexToBytes(ivHex) ?: return null
    val cipherBytes = hexToBytes(cipherHex) ?: return null
    if (keyBytes.size != 16 || ivBytes.size != 16 || cipherBytes.isEmpty() || cipherBytes.size % 16 != 0) {
      return null
    }

    val decrypted = runCatching {
      val cipher = Cipher.getInstance("AES/CBC/NoPadding")
      cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), IvParameterSpec(ivBytes))
      cipher.doFinal(cipherBytes)
    }.getOrNull() ?: return null

    val cookieName = cookieNameRegex.find(html)?.groupValues?.getOrNull(1)?.trim()?.ifEmpty { "__test" } ?: "__test"
    val cookieValue = bytesToHex(decrypted)
    val href = locationHrefRegex.find(html)?.groupValues?.getOrNull(1)
    val queryI = href?.toHttpUrlOrNull()?.queryParameter("i")

    return SolvedChallengeCookie(
      name = cookieName,
      value = cookieValue,
      queryParamI = queryI,
    )
  }

  private fun hexToBytes(hex: String): ByteArray? {
    if (hex.length % 2 != 0) return null
    return runCatching {
      ByteArray(hex.length / 2) { idx ->
        hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
      }
    }.getOrNull()
  }

  private fun bytesToHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
    for (b in bytes) {
      append("%02x".format(b.toInt() and 0xFF))
    }
  }
}

private class InMemoryCookieJar : CookieJar {
  private val store = ConcurrentHashMap<String, MutableList<Cookie>>()

  override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
    if (cookies.isEmpty()) return
    val list = store.getOrPut(url.host) { mutableListOf() }
    synchronized(list) {
      for (cookie in cookies) {
        list.removeAll { it.name == cookie.name && it.domain == cookie.domain && it.path == cookie.path }
        list.add(cookie)
      }
    }
  }

  override fun loadForRequest(url: HttpUrl): List<Cookie> {
    val list = store[url.host] ?: return emptyList()
    val now = System.currentTimeMillis()
    synchronized(list) {
      list.removeAll { it.expiresAt < now }
      return list.filter { it.matches(url) }
    }
  }

  fun putChallengeCookie(url: HttpUrl, name: String, value: String) {
    val cookie = Cookie.Builder()
      .name(name)
      .value(value)
      .domain(url.host)
      .path("/")
      .build()
    saveFromResponse(url, listOf(cookie))
  }

  fun cookieHeaderFor(url: HttpUrl): String? {
    val cookies = loadForRequest(url)
    if (cookies.isEmpty()) return null
    return cookies.joinToString("; ") { "${it.name}=${it.value}" }
  }
}

private class FreepageChallengeInterceptor(
  private val cookieJar: InMemoryCookieJar,
) : Interceptor {
  override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
    var request = chain.request().newBuilder()
      .header("User-Agent", BROWSER_USER_AGENT)
      .header("Accept", "application/json, text/plain, */*")
      .apply {
        cookieJar.cookieHeaderFor(chain.request().url)?.let { cookieHeader ->
          header("Cookie", cookieHeader)
        }
      }
      .build()

    var response = chain.proceed(request)
    var attempts = 0
    while (attempts < 2) {
      val contentType = response.header("Content-Type").orEmpty().lowercase()
      if (contentType.contains("application/json")) {
        break
      }
      val peeked = runCatching { response.peekBody(65_536L).string() }.getOrNull() ?: break
      val solved = FreepageChallengeSolver.solve(peeked) ?: break

      cookieJar.putChallengeCookie(request.url, solved.name, solved.value)
      response.close()

      val nextUrlBuilder = request.url.newBuilder()
      if (!solved.queryParamI.isNullOrBlank() && request.url.queryParameter("i") == null) {
        nextUrlBuilder.addQueryParameter("i", solved.queryParamI)
      }
      val nextUrl = nextUrlBuilder.build()
      val cookieHeader = cookieJar.cookieHeaderFor(nextUrl) ?: "${solved.name}=${solved.value}"

      request = request.newBuilder()
        .url(nextUrl)
        .header("Cookie", cookieHeader)
        .build()

      response = chain.proceed(request)
      attempts++
    }
    return response
  }

  private companion object {
    const val BROWSER_USER_AGENT =
      "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
  }
}

object PaymentBackendClient {

  val endpointUrl: String
    get() = BuildConfig.PAYMENT_BACKEND_URL.trim()

  private val cookieJar = InMemoryCookieJar()

  private val okHttpClient: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = if (BuildConfig.DEBUG) {
        HttpLoggingInterceptor.Level.BASIC
      } else {
        HttpLoggingInterceptor.Level.NONE
      }
    }
    OkHttpClient.Builder()
      .cookieJar(cookieJar)
      .addInterceptor(FreepageChallengeInterceptor(cookieJar))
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
