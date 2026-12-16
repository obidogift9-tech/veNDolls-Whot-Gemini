package com.example

import com.example.network.CreateDepositResponse
import com.example.network.FreepageChallengeSolver
import com.example.network.GetBalanceResponse
import com.example.network.PaymentJsonParser
import com.example.network.PaymentProviderUnavailableException
import com.example.network.VerifyDepositResponse
import com.example.network.WithdrawResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class PaymentJsonParserTest {

  @Test
  fun parsesGetBalanceKeyConnected() {
    val body = "{\"ok\":true,\"playerId\":\"player\",\"balance\":0,\"currency\":\"NGN\",\"keyConnected\":true}"
    val parsed = PaymentJsonParser.parseLenient<GetBalanceResponse>(body)
    assertTrue(parsed.ok)
    assertTrue(parsed.keyConnected)
    assertEquals(0, parsed.balance)
    assertEquals("NGN", parsed.currency)
  }

  @Test
  fun parsesCleanAndSlightlyLenientJson() {
    val bodyWithLeadingWarning = "Warning: test\n{\"ok\":true,\"paymentUrl\":\"https://checkout.paystack.com/abc\",\"reference\":\"WHOT1700000000\",\"status\":\"pending\"}"
    val parsed = PaymentJsonParser.parseLenient<CreateDepositResponse>(bodyWithLeadingWarning)
    assertEquals(true, parsed.ok)
    assertEquals("WHOT1700000000", parsed.reference)
    assertEquals("https://checkout.paystack.com/abc", parsed.resolvedCheckoutUrl)
  }

  @Test
  fun resolvesCheckoutUrlAliasesAndNestedData() {
    val flat = PaymentJsonParser.parseLenient<CreateDepositResponse>(
      "{\"ok\":true,\"reference\":\"WHOT1\",\"authorization_url\":\"https://checkout.paystack.com/xyz\",\"status\":\"pending\"}"
    )
    assertEquals("https://checkout.paystack.com/xyz", flat.resolvedCheckoutUrl)

    val nested = PaymentJsonParser.parseLenient<CreateDepositResponse>(
      "{\"status\":true,\"data\":{\"authorization_url\":\"https://checkout.paystack.com/nested\",\"reference\":\"WHOT_NESTED\"}}"
    )
    assertEquals(true, nested.ok)
    assertEquals("WHOT_NESTED", nested.reference)
    assertEquals("https://checkout.paystack.com/nested", nested.resolvedCheckoutUrl)
  }

  @Test(expected = PaymentProviderUnavailableException::class)
  fun htmlErrorPageMapsToCleanProviderUnavailableException() {
    PaymentJsonParser.parseLenient<CreateDepositResponse>("<!DOCTYPE html><html><body>Error</body></html>")
  }

  @Test
  fun verifyResponseOnlyConfirmsWhenPaidOrVerified() {
    val pending = PaymentJsonParser.parseLenient<VerifyDepositResponse>(
      "{\"ok\":false,\"reference\":\"WHOT1\",\"verified\":false,\"amountCredited\":0,\"status\":\"pending\"}"
    )
    assertFalse(pending.isConfirmedPaid)

    val paid = PaymentJsonParser.parseLenient<VerifyDepositResponse>(
      "{\"ok\":true,\"reference\":\"WHOT1\",\"verified\":true,\"amountCredited\":500,\"status\":\"success\"}"
    )
    assertTrue(paid.isConfirmedPaid)
    assertEquals(500, paid.resolvedAmountCredited)
  }

  @Test
  fun solvesFreepageAesChallengeCookie() {
    val keyHex = "000102030405060708090a0b0c0d0e0f"
    val ivHex = "101112131415161718191a1b1c1d1e1f"
    val expectedCookieHex = "31323334353637383930616263646566"

    val keyBytes = keyHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val ivBytes = ivHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val plainBytes = expectedCookieHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    val cipher = Cipher.getInstance("AES/CBC/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), IvParameterSpec(ivBytes))
    val cipherHex = cipher.doFinal(plainBytes).joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    val html = """
      <html><body><script type="text/javascript" src="/aes.js"></script>
      <script>
      var a=toNumbers("$keyHex"),b=toNumbers("$ivHex"),c=toNumbers("$cipherHex");
      document.cookie="__test="+toHex(slowAES.decrypt(c,2,a,b))+"; expires=Thu, 31-Dec-37 23:55:55 GMT; path=/";
      location.href="https://uchavendolls-whot.freepage.cc/whot-pay.php?action=initialize&i=1";
      </script></body></html>
    """.trimIndent()

    val solved = FreepageChallengeSolver.solve(html)
    assertNotNull(solved)
    assertEquals("__test", solved!!.name)
    assertEquals(expectedCookieHex, solved.value)
    assertEquals("1", solved.queryParamI)
  }

  @Test
  fun parsesAutoWithdrawSuccessAndFailureResponses() {
    val successJson = """
      {"ok":true,"accepted":true,"success":true,"debitedAmount":2500,"reference":"wdr_123","status":"paid","message":"Withdrawal successful! ₦2500 sent to your OPay account."}
    """.trimIndent()
    val parsedSuccess = PaymentJsonParser.parseLenient<WithdrawResponse>(successJson)
    assertTrue(parsedSuccess.isAccepted)
    assertEquals(2500, parsedSuccess.debitedAmount)
    assertEquals("paid", parsedSuccess.status)

    val failedJson = """
      {"ok":false,"accepted":false,"success":false,"debitedAmount":0,"status":"insufficient_provider_funds","message":"Insufficient funds, try later"}
    """.trimIndent()
    val parsedFailed = PaymentJsonParser.parseLenient<WithdrawResponse>(failedJson)
    assertFalse(parsedFailed.isAccepted)
    assertEquals(0, parsedFailed.debitedAmount)
    assertEquals("Insufficient funds, try later", parsedFailed.message)
  }
}
