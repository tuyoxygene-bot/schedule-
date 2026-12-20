package ru.school.schedule.ui

import java.util.Locale

/** Форматирует минуты от полуночи в строку «ЧЧ:ММ», например 510 -> "08:30". */
fun formatMinutes(minutes: Int): String =
    String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)
