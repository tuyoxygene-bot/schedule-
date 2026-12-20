package ru.school.schedule.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * accent-цвета для предметов.
 * Цвет предмета определяется стабильным хешем его названия:
 * один и тот же предмет всегда получает один и тот же цвет,
 * а новый предмет, добавленный пользователем, — автоматически.
 * Для тёмной темы взята более светлая палитра той же размерности.
 */
private val lightPalette = listOf(
    Color(0xFF6750A4), // фиолетовый
    Color(0xFF00696D), // бирюзовый
    Color(0xFF7A5900), // янтарный
    Color(0xFFB3261E), // красный
    Color(0xFF4A6572), // стальной
    Color(0xFF8C3D6B)  // сливовый
)

private val darkPalette = listOf(
    Color(0xFFD0BCFF),
    Color(0xFF4FD8CB),
    Color(0xFFF2B950),
    Color(0xFFFFB4AB),
    Color(0xFF9FC7D8),
    Color(0xFFF2B8DA)
)

/** Возвращает accent-цвет предмета с учётом текущей темы. */
@Composable
fun subjectColor(subject: String): Color {
    val palette = if (isSystemInDarkTheme()) darkPalette else lightPalette
    val index = (subject.hashCode() and Int.MAX_VALUE) % palette.size
    return palette[index]
}
