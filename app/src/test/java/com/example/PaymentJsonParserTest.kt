package com.example

import com.example.network.CreateDepositResponse
import com.example.network.PaymentJsonParser
import com.example.network.PaymentProviderUnavailableException
import com.example.network.VerifyDepositResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentJsonParserTest {

  @Test
  fun parsesCleanAndSlightlyLenientJson() {
    val bodyWithLeadingWarning = "Warning: test\n{\"reference\":\"VND_123\",\"status\":\"pending\",\"message\":\"OK\"}"
    val parsed = PaymentJsonParser.parseLenient<CreateDepositResponse>(bodyWithLeadingWarning)
    assertEquals("VND_123", parsed.reference)
    assertEquals("pending", parsed.status)
  }

  @Test(expected = PaymentProviderUnavailableException::class)
  fun htmlErrorPageMapsToCleanProviderUnavailableException() {
    PaymentJsonParser.parseLenient<CreateDepositResponse>("<!DOCTYPE html><html><body>Error</body></html>")
  }

  @Test
  fun verifyResponseOnlyConfirmsWhenPaidOrVerified() {
    val pending = PaymentJsonParser.parseLenient<VerifyDepositResponse>(
      "{\"reference\":\"VND_1\",\"verified\":false,\"amountCredited\":0,\"status\":\"pending\"}"
    )
    assertFalse(pending.isConfirmedPaid)

    val paid = PaymentJsonParser.parseLenient<VerifyDepositResponse>(
      "{\"reference\":\"VND_1\",\"verified\":true,\"amountCredited\":500,\"status\":\"success\"}"
    )
    assertTrue(paid.isConfirmedPaid)
    assertEquals(500, paid.resolvedAmountCredited)
  }
}
