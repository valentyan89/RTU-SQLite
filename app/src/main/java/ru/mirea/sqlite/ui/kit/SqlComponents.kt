package ru.mirea.sqlite.ui.kit

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

private val EditorShape = RoundedCornerShape(
    topStart = 28.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 8.dp,
)
private val ActionShape = RoundedCornerShape(50)
private val PanelShape = RoundedCornerShape(
    topStart = 24.dp, topEnd = 8.dp, bottomEnd = 24.dp, bottomStart = 24.dp,
)

/**
 * Отображает многострочное поле для ввода одной SQL-команды.
 */
@Composable
internal fun SqlEditorField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text("SQL-запрос") },
        supportingText = { Text("Одна SQL-команда за запуск") },
        shape = EditorShape,
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
        minLines = 4,
        maxLines = 7,
    )
}

/**
 * Отображает основную кнопку и учитывает её доступность.
 */
@Composable
internal fun PrimaryAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 52.dp).pressScale(interactionSource),
        enabled = enabled,
        shape = ActionShape,
        interactionSource = interactionSource,
    ) {
        Text(label)
    }
}

/**
 * Отображает кнопку для дополнительного действия или перехода.
 */
@Composable
internal fun SecondaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.pressScale(interactionSource),
        shape = ActionShape,
        interactionSource = interactionSource,
    ) {
        Text(label)
    }
}

/**
 * Меняет масштаб по событиям нажатия самой кнопки.
 * В прокручиваемом контейнере Compose откладывает это событие, чтобы распознать свайп.
 */
@Composable
private fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val shrink by animateDpAsState(
        targetValue = if (pressed) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = if (pressed) 90 else 160),
        label = "buttonPressShrink",
    )
    return graphicsLayer {
        val shrinkPx = shrink.toPx()
        val width = size.width.coerceAtLeast(1f)
        val height = size.height.coerceAtLeast(1f)
        scaleX = 1f - (shrinkPx / width).coerceIn(0f, 1f)
        scaleY = 1f - (shrinkPx / height).coerceIn(0f, 1f)
    }
}

/**
 * Отображает панель с общим оформлением и необязательным действием по нажатию.
 */
@Composable
internal fun SqlPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    if (onClick == null) {
        Surface(modifier = modifier, shape = PanelShape, color = color, content = content)
    } else {
        Surface(onClick = onClick, modifier = modifier, shape = PanelShape, color = color, content = content)
    }
}
