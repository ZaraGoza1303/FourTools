package com.example.fourtools.util

import java.security.MessageDigest
import java.time.Instant
import java.time.format.DateTimeFormatter

object TokenGenerator {

    private const val PREFIX = "FOURTOOLS"

    fun generateApprovalToken(requestId: String): String {
        val timestamp = Instant.now().plusSeconds(24 * 60 * 60).toString()
        val rawToken = "$PREFIX-$requestId-$timestamp"
        val signature = hashSHA256(rawToken).take(8)
        return "$PREFIX-APPROVAL-$requestId-$timestamp-$signature"
    }

    fun verifyToken(token: String): TokenInfo? {
        return try {
            val parts = token.split("-")
            if (parts.size < 5 || parts[0] != PREFIX || parts[1] != "APPROVAL") {
                return null
            }
            val requestId = parts[2]
            val expiry = parts[3] + "-" + parts[4]
            TokenInfo(requestId, expiry)
        } catch (e: Exception) {
            null
        }
    }

    fun getExpiryTimestamp(token: String): Instant? {
        val info = verifyToken(token) ?: return null
        return try {
            Instant.parse(info.expiryTimestamp)
        } catch (e: Exception) {
            null
        }
    }

    private fun hashSHA256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }

    data class TokenInfo(
        val requestId: String,
        val expiryTimestamp: String
    )
}