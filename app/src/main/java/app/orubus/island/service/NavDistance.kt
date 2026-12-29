package app.orubus.island.service

/** Keep screen and notification distances in sync. Never read a suffix of a larger number. */
internal object NavDistance {
    val pattern = Regex(
        """(?<![\d.,])(\d{1,4}(?:[.,]\d{1,2})?)[\s\u00a0\u202f]*(км|метров|метра|м|km|mi|ft|m)\.?(?![\p{L}/])""",
        RegexOption.IGNORE_CASE,
    )

    fun meters(label: String): Double {
        val match = pattern.matchEntire(label.trim()) ?: return -1.0
        val value = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return -1.0
        return when (match.groupValues[2].lowercase()) {
            "км", "km" -> value * 1000.0
            "mi" -> value * 1609.344
            "ft" -> value * 0.3048
            else -> value
        }
    }
}
