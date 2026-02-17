package com.kanvatask.app.presentation.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.kanvatask.app.presentation.state.SubtaskUi

@Composable
fun SubtaskList(
    subtasks: List<SubtaskUi>,
    onSubtaskAdded: (String) -> Unit,
    onSubtaskToggled: (String) -> Unit,
    onSubtaskDeleted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newSubtaskText by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Subtareas",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        subtasks.forEach { subtask ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = subtask.isChecked,
                    onCheckedChange = { onSubtaskToggled(subtask.id) }
                )
                Text(
                    text = subtask.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (subtask.isChecked) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (subtask.isChecked)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "X",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .clickable { onSubtaskDeleted(subtask.id) }
                        .padding(8.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newSubtaskText,
                onValueChange = { newSubtaskText = it },
                placeholder = { Text("Agregar subtarea...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onKeyEvent {
                        if (it.key == Key.Enter && newSubtaskText.isNotBlank()) {
                            onSubtaskAdded(newSubtaskText)
                            newSubtaskText = ""
                            true
                        } else false
                    }
            )
            TextButton(
                onClick = {
                    if (newSubtaskText.isNotBlank()) {
                        onSubtaskAdded(newSubtaskText)
                        newSubtaskText = ""
                    }
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("+")
            }
        }
    }
}
