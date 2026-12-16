package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object PinHasher {
  private const val PREFIX = "pbkdf2_sha256"
  private const val ITERATIONS = 60_000
  private const val SALT_BYTES = 16
  private const val KEY_BYTES = 32
  private val secureRandom = SecureRandom()

  fun isValidNigerianPhone(phone: String): Boolean {
    val trimmed = phone.trim()
    return trimmed.length == 11 && trimmed.all { it.isDigit() }
  }

  fun isValidPin(pin: String): Boolean {
    return pin.length == 4 && pin.all { it.isDigit() }
  }

  fun hashPin(pin: String): String {
    require(isValidPin(pin)) { "PIN must be exactly 4 digits." }
    val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
    val derived = pbkdf2HmacSha256(
      password = pin.toByteArray(Charsets.UTF_8),
      salt = salt,
      iterations = ITERATIONS,
      outputLength = KEY_BYTES,
    )
    return "$PREFIX:$ITERATIONS:${bytesToHex(salt)}:${bytesToHex(derived)}"
  }

  fun verifyPin(pin: String, storedHash: String): Boolean {
    if (!isValidPin(pin) || storedHash.isBlank()) return false
    val parts = storedHash.split(':')
    if (parts.size != 4 || parts[0] != PREFIX) return false
    val iterations = parts[1].toIntOrNull()?.takeIf { it in 10_000..500_000 } ?: return false
    val salt = hexToBytes(parts[2]) ?: return false
    val expected = hexToBytes(parts[3]) ?: return false
    if (expected.isEmpty()) return false

    val actual = pbkdf2HmacSha256(
      password = pin.toByteArray(Charsets.UTF_8),
      salt = salt,
      iterations = iterations,
      outputLength = expected.size,
    )
    return MessageDigest.isEqual(actual, expected)
  }

  private fun pbkdf2HmacSha256(
    password: ByteArray,
    salt: ByteArray,
    iterations: Int,
    outputLength: Int,
  ): ByteArray {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(password, "HmacSHA256"))

    val hashLen = mac.macLength
    val blocks = (outputLength + hashLen - 1) / hashLen
    val output = ByteArray(blocks * hashLen)

    for (blockIdx in 1..blocks) {
      val blockInput = ByteArray(salt.size + 4)
      System.arraycopy(salt, 0, blockInput, 0, salt.size)
      blockInput[salt.size] = ((blockIdx ushr 24) and 0xFF).toByte()
      blockInput[salt.size + 1] = ((blockIdx ushr 16) and 0xFF).toByte()
      blockInput[salt.size + 2] = ((blockIdx ushr 8) and 0xFF).toByte()
      blockInput[salt.size + 3] = (blockIdx and 0xFF).toByte()

      var u = mac.doFinal(blockInput)
      val t = u.copyOf()
      for (iter in 2..iterations) {
        u = mac.doFinal(u)
        for (i in t.indices) {
          t[i] = (t[i].toInt() xor u[i].toInt()).toByte()
        }
      }
      System.arraycopy(t, 0, output, (blockIdx - 1) * hashLen, hashLen)
    }

    return output.copyOf(outputLength)
  }

  private fun bytesToHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
    for (b in bytes) {
      append("%02x".format(b.toInt() and 0xFF))
    }
  }

  private fun hexToBytes(hex: String): ByteArray? {
    if (hex.isEmpty() || hex.length % 2 != 0) return null
    return runCatching {
      ByteArray(hex.length / 2) { idx ->
        hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
      }
    }.getOrNull()
  }
}
