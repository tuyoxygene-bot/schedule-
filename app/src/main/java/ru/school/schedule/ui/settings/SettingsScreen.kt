package ru.school.schedule.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.school.schedule.R
import ru.school.schedule.data.BellTimeEntity
import ru.school.schedule.ui.ScheduleViewModel
import ru.school.schedule.ui.formatMinutes

/** Состояние открытого диалога времени урока. */
data class BellDialogState(
    val existing: BellTimeEntity?
)

/**
 * Экран настройки звонков: время каждого урока задаётся один раз
 * и автоматически подставляется во все дни недели.
 */
@Composable
fun SettingsScreen(
    viewModel: ScheduleViewModel,
    bellTimes: List<BellTimeEntity>
) {
    var dialogState by remember { mutableStateOf<BellDialogState?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        bellTimes.forEach { bell ->
            BellTimeRow(
                bell = bell,
                onEdit = { dialogState = BellDialogState(existing = bell) },
                onDelete = { viewModel.deleteBellTime(bell.lessonNumber) }
            )
        }

        Button(
            onClick = { dialogState = BellDialogState(existing = null) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.add_bell_time))
        }
    }

    dialogState?.let { state ->
        BellTimeEditDialog(
            viewModel = viewModel,
            existing = state.existing,
            onDismiss = { dialogState = null }
        )
    }
}

/** Строка с временем урока и кнопками изменения/удаления. */
@Composable
private fun BellTimeRow(
    bell: BellTimeEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.bell_lesson, bell.lessonNumber),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        R.string.time_range,
                        formatMinutes(bell.startMinutes),
                        formatMinutes(bell.endMinutes)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.content_description_edit)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.content_description_delete)
                )
            }
        }
    }
}
