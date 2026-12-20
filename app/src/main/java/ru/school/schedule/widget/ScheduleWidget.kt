package ru.school.schedule.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.ColorProvider
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import java.time.LocalDate
import java.time.LocalTime
import ru.school.schedule.R
import ru.school.schedule.data.AppDatabase
import ru.school.schedule.data.ScheduleRepository
import ru.school.schedule.data.UpcomingLesson
import ru.school.schedule.ui.formatMinutes

private val widgetBackground = ColorProvider(Color(0xFF4F378B))
private val widgetPrimaryText = ColorProvider(Color(0xFFFFFFFF))
private val widgetSecondaryText = ColorProvider(Color(0xFFE0D7F5))

/**
 * Виджет на главном экране: показывает до трёх ближайших уроков сегодняшнего дня.
 * Данные читаются из Room при каждом обновлении виджета.
 */
class ScheduleWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { ScheduleWidgetContent() }
    }
}

@Composable
private fun ScheduleWidgetContent() {
    val context = LocalContext.current
    var upcoming by remember { mutableStateOf<List<UpcomingLesson>>(emptyList()) }

    // Однократная загрузка данных при отрисовке виджета
    LaunchedEffect(Unit) {
        val repository = ScheduleRepository(AppDatabase.get(context))
        val today = LocalDate.now().dayOfWeek.value
        val now = LocalTime.now()
        val nowMinutes = now.hour * 60 + now.minute
        upcoming = if (today <= 6) {
            repository.getUpcomingLessons(dayOfWeek = today, nowMinutes = nowMinutes, limit = 3)
        } else {
            emptyList()
        }
    }

    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(widgetBackground)
            .padding(16.dp)
    ) {
        Text(
            text = context.getString(R.string.widget_title),
            style = TextStyle(
                color = widgetPrimaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )

        if (upcoming.isEmpty()) {
            Text(
                text = context.getString(R.string.widget_empty),
                modifier = GlanceModifier.padding(8.dp),
                style = TextStyle(color = widgetSecondaryText, fontSize = 14.sp)
            )
        } else {
            upcoming.forEach { item ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = timeLabel(item),
                        style = TextStyle(color = widgetSecondaryText, fontSize = 14.sp)
                    )
                    Text(
                        text = "  ${item.lesson.subject}",
                        style = TextStyle(color = widgetPrimaryText, fontSize = 14.sp)
                    )
                }
            }
        }
    }
}

/** Подпись времени урока «08:30–09:15». */
private fun timeLabel(item: UpcomingLesson): String =
    "${formatMinutes(item.bellTime.startMinutes)}–${formatMinutes(item.bellTime.endMinutes)}"
