package com.kanvatask.app.presentation.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kanvatask.app.presentation.state.CanvasToolbarState
import com.kanvatask.app.presentation.state.NoteMode
import com.kanvatask.app.presentation.ui.theme.DividerColor
import com.kanvatask.app.presentation.ui.theme.OnSurface
import com.kanvatask.app.presentation.ui.theme.PrimaryBlue
import com.kanvatask.app.presentation.ui.theme.StrokeBlack
import com.kanvatask.app.presentation.ui.theme.StrokeBlue
import com.kanvatask.app.presentation.ui.theme.StrokeGreen
import com.kanvatask.app.presentation.ui.theme.StrokeOrange
import com.kanvatask.app.presentation.ui.theme.StrokeRed

private data class ColorOption(val color: Color, val argb: Long)

private val colorOptions = listOf(
    ColorOption(StrokeBlack, 0xFF212121),
    ColorOption(StrokeRed, 0xFFE53935),
    ColorOption(StrokeBlue, 0xFF1E88E5),
    ColorOption(StrokeGreen, 0xFF43A047),
    ColorOption(StrokeOrange, 0xFFFB8C00)
)

private val strokeWidths = listOf(2f, 4f, 8f)
private val strokeLabels = listOf("S", "M", "L")

@Composable
fun CanvasToolbar(
    state: CanvasToolbarState,
    onColorSelected: (Long) -> Unit,
    onStrokeWidthSelected: (Float) -> Unit,
    onEraserToggled: () -> Unit,
    onClearAll: () -> Unit,
    onNoteModeToggled: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDrawMode = state.noteMode == NoteMode.DRAW

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mode toggle
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(DividerColor)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                    .background(if (!isDrawMode) PrimaryBlue.copy(alpha = 0.3f) else Color.Transparent)
                    .clickable { if (isDrawMode) onNoteModeToggled() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Escribir",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (!isDrawMode) PrimaryBlue else OnSurface
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                    .background(if (isDrawMode) PrimaryBlue.copy(alpha = 0.3f) else Color.Transparent)
                    .clickable { if (!isDrawMode) onNoteModeToggled() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Dibujar",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isDrawMode) PrimaryBlue else OnSurface
                )
            }
        }

        Box(
            modifier = Modifier
                .size(1.dp, 24.dp)
                .background(DividerColor)
        )

        // Drawing tools — dimmed when in WRITE mode
        Row(
            modifier = Modifier.alpha(if (isDrawMode) 1f else 0.35f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            colorOptions.forEach { option ->
                val isSelected = !state.isErasing && state.selectedColor == option.argb
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(option.color)
                        .then(
                            if (isSelected) Modifier.border(2.dp, OnSurface, CircleShape)
                            else Modifier.border(1.dp, DividerColor, CircleShape)
                        )
                        .clickable(enabled = isDrawMode) { onColorSelected(option.argb) }
                )
            }

            Box(
                modifier = Modifier
                    .size(1.dp, 24.dp)
                    .background(DividerColor)
            )

            strokeWidths.forEachIndexed { index, width ->
                val isSelected = state.strokeWidth == width
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) PrimaryBlue.copy(alpha = 0.3f) else Color.Transparent)
                        .clickable(enabled = isDrawMode) { onStrokeWidthSelected(width) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strokeLabels[index],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) PrimaryBlue else OnSurface
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(1.dp, 24.dp)
                    .background(DividerColor)
            )

            TextButton(onClick = onEraserToggled, enabled = isDrawMode) {
                Text(
                    text = if (state.isErasing) "Borrador ON" else "Borrador",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isErasing) PrimaryBlue else OnSurface
                )
            }

            TextButton(onClick = onClearAll, enabled = isDrawMode) {
                Text(
                    text = "Limpiar",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
