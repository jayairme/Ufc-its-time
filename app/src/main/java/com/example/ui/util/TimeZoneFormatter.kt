package com.example.ui.util

import java.util.Locale

object TimeZoneFormatter {
    val supportedZones = listOf("ET", "CT", "MT", "PT", "GMT")

    private val offsetFromEtHours = mapOf(
        "ET" to 0,
        "CT" to -1,
        "MT" to -2,
        "PT" to -3,
        "GMT" to 5,
    )

    /**
     * Converts a formatted Eastern Time string like "8:00 PM ET" or "3:30 PM ET" into the selected zone.
     */
    fun convertFromEt(etTimeString: String, targetZone: String): String {
        if (!etTimeString.contains("ET")) return etTimeString
        val offset = offsetFromEtHours[targetZone] ?: 0
        if (offset == 0) return etTimeString

        val regex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)\s*ET""", RegexOption.IGNORE_CASE)
        val match = regex.find(etTimeString) ?: return etTimeString
        val hour12 = match.groupValues[1].toIntOrNull() ?: return etTimeString
        val minute = match.groupValues[2].toIntOrNull() ?: return etTimeString
        val amPm = match.groupValues[3].uppercase(Locale.US)

        var hour24 = when {
            amPm == "AM" && hour12 == 12 -> 0
            amPm == "PM" && hour12 != 12 -> hour12 + 12
            else -> hour12
        }

        hour24 += offset
        var daySuffix = ""
        if (hour24 >= 24) {
            hour24 -= 24
            daySuffix = " (+1d)"
        } else if (hour24 < 0) {
            hour24 += 24
        }

        val outAmPm = if (hour24 >= 12) "PM" else "AM"
        val outHour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = String.format(Locale.US, "%02d", minute)
        return "$outHour12:$minStr $outAmPm $targetZone$daySuffix"
    }
}
