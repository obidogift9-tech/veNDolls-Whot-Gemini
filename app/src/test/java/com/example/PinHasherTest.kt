package com.example

import com.example.security.PinHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {

  @Test
  fun validatesNigerian11DigitPhoneAnd4DigitPin() {
    assertTrue(PinHasher.isValidNigerianPhone("08012345678"))
    assertFalse(PinHasher.isValidNigerianPhone("0801234567"))
    assertFalse(PinHasher.isValidNigerianPhone("080123456789"))
    assertFalse(PinHasher.isValidNigerianPhone("0801234567a"))

    assertTrue(PinHasher.isValidPin("1234"))
    assertFalse(PinHasher.isValidPin("123"))
    assertFalse(PinHasher.isValidPin("12345"))
    assertFalse(PinHasher.isValidPin("12ab"))
  }

  @Test
  fun hashesPinWithUniqueSaltAndVerifiesCorrectly() {
    val hash1 = PinHasher.hashPin("4829")
    val hash2 = PinHasher.hashPin("4829")

    assertFalse(hash1.contains("4829"))
    assertTrue(hash1.startsWith("pbkdf2_sha256:"))
    assertNotEquals(hash1, hash2)

    assertTrue(PinHasher.verifyPin("4829", hash1))
    assertTrue(PinHasher.verifyPin("4829", hash2))
    assertFalse(PinHasher.verifyPin("0000", hash1))
    assertFalse(PinHasher.verifyPin("482", hash1))
    assertFalse(PinHasher.verifyPin("4829", "invalid-format"))
  }
}
