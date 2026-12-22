package com.ourwrapped.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Siempre en español, sin importar el idioma del teléfono. */
private val SPANISH: Locale = Locale.forLanguageTag("es")
private val LONG_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM", SPANISH)

/**
 * "2026-03-14" → "14 de marzo".
 * Si la fecha no es válida, devuelve el texto tal cual (la app no se cae;
 * el test StoryJsonTest ya avisa de fechas mal escritas).
 */
fun formatLongDate(isoDate: String): String = try {
    LocalDate.parse(isoDate).format(LONG_DATE)
} catch (e: DateTimeParseException) {
    isoDate
}
