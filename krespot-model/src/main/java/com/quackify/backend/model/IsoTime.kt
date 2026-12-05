package com.quackify.backend.model

import java.util.Calendar
import java.util.TimeZone

/**
 * ISO-8601 instant parsing that also works below API 26. java.time only
 * exists from Android 8.0; with minSdk 24 the direct Instant.parse calls hit
 * NoClassDefFoundError inside runCatching on Android 7.x, so every activity
 * timestamp read as 0 and nothing in What's New was ever flagged new.
 */
object IsoTime {

    private val PATTERN = Regex(
        """(\d{4})-(\d{2})-(\d{2})[Tt ](\d{2}):(\d{2}):(\d{2})(?:\.(\d{1,9}))?(Z|z|[+-]\d{2}:?\d{2})"""
    )

    fun parseMillis(value: String): Long? {
        val text = value.trim()
        if (text.isEmpty()) return null
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            return runCatching { java.time.Instant.parse(text).toEpochMilli() }.getOrNull()
        }
        val m = PATTERN.matchEntire(text) ?: return null
        val g = m.groupValues
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(g[1].toInt(), g[2].toInt() - 1, g[3].toInt(), g[4].toInt(), g[5].toInt(), g[6].toInt())
        }
        val millis = g[7].takeIf { it.isNotEmpty() }?.padEnd(3, '0')?.take(3)?.toInt() ?: 0
        val zone = g[8]
        val offsetMs = if (zone.equals("Z", ignoreCase = true)) 0L else {
            val digits = zone.substring(1).replace(":", "")
            val minutes = digits.substring(0, 2).toInt() * 60 + digits.substring(2, 4).toInt()
            (if (zone[0] == '-') -1L else 1L) * minutes * 60_000L
        }
        return calendar.timeInMillis + millis - offsetMs
    }
}
