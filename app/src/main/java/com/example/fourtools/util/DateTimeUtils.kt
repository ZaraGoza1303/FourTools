package com.example.fourtools.util

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.hours

object DateTimeUtils {

    private fun parseTimestamp(input: String): Instant {
        android.util.Log.d("TIMESTAMP_RAW", "input: '$input'")
        val normalized = input
            .trim()
            .replace(" ", "T")
            .replace(Regex("(\\.\\d{3})\\d+"), "$1")
            .replace(Regex("\\+00:00$"), "Z")
            .replace(Regex("\\+00$"), "Z")
        android.util.Log.d("TIMESTAMP_RAW", "normalized: '$normalized'")
        return Instant.parse(normalized)
    }

    fun getCountdown(expiresAt: String?): String {
        if (expiresAt.isNullOrEmpty()) return "Token tidak valid"
        return try {
            val expiry = parseTimestamp(expiresAt)
            val now = Clock.System.now()
            val diff = expiry - now

            when {
                diff.isNegative() -> "Expired"
                diff < 60.minutes -> "${diff.inWholeMinutes}m"
                diff < 24.hours -> {
                    val h = diff.inWholeHours
                    val m = diff.inWholeMinutes % 60
                    "${h}j ${m}m"
                }
                else -> {
                    val d = diff.inWholeDays
                    val h = diff.inWholeHours % 24
                    "${d}h ${h}j"
                }
            }
        } catch (e: Exception) {
            "Error"
        }
    }

    fun getCountdownMinutes(expiresAt: String?): Long {
        if (expiresAt.isNullOrEmpty()) return 0
        return try {
            val diff = parseTimestamp(expiresAt) - Clock.System.now()
            diff.inWholeMinutes.coerceAtLeast(0)
        } catch (e: Exception) {
            0
        }
    }

    fun isExpired(expiresAt: String?): Boolean {
        if (expiresAt.isNullOrEmpty()) return false
        return try {
            parseTimestamp(expiresAt) < Clock.System.now()
        } catch (e: Exception) {
            false
        }
    }

    fun formatTimestamp(timestamp: String?): String {
        if (timestamp.isNullOrEmpty()) return "-"
        return try {
            val instant = parseTimestamp(timestamp)
            val local = instant.toLocalDateTime(TimeZone.of("Asia/Jakarta"))
            "%02d %s %d, %02d:%02d".format(
                local.dayOfMonth,
                local.month.name.take(3).lowercase().replaceFirstChar { it.titlecase() },
                local.year,
                local.hour,
                local.minute
            )
        } catch (e: Exception) {
            timestamp
        }
    }

    fun formatDateOnly(timestamp: String?): String {
        if (timestamp.isNullOrEmpty()) return "-"
        return try {
            val instant = parseTimestamp(timestamp)
            val local = instant.toLocalDateTime(TimeZone.of("Asia/Jakarta"))
            "%04d-%02d-%02d".format(local.year, local.monthNumber, local.dayOfMonth)
        } catch (e: Exception) {
            timestamp
        }
    }

    // Public function for java.time.Instant (used in Repository)
    fun parseInstant(input: String): java.time.Instant {
        val normalized = input
            .trim()
            .replace(" ", "T")
            .replace(Regex("(\\.\\d{3})\\d+"), "$1")
            .replace(Regex("\\+00:00$"), "Z")
            .replace(Regex("\\+00$"), "Z")
        return java.time.Instant.parse(normalized)
    }
}