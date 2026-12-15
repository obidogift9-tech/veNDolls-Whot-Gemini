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
    val bodyWithLeadingWarning = "Warning: test\n{\"ok\":true,\"paymentUrl\":\"https://checkout.paystack.com/abc\",\"reference\":\"WHOT1700000000\",\"status\":\"pending\"}"
    val parsed = PaymentJsonParser.parseLenient<CreateDepositResponse>(bodyWithLeadingWarning)
    assertEquals(true, parsed.ok)
    assertEquals("WHOT1700000000", parsed.reference)
    assertEquals("https://checkout.paystack.com/abc", parsed.resolvedCheckoutUrl)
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
}
