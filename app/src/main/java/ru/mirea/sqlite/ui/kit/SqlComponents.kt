package ru.mirea.sqlite.ui.kit

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val ParameterShape = RoundedCornerShape(24.dp)
private val EditorShape = RoundedCornerShape(10.dp)
private val ActionShape = RoundedCornerShape(14.dp)
private val PanelShape = RoundedCornerShape(16.dp)

/**
 * Отображает многострочное поле для ввода одной SQL-команды.
 */
@Composable
internal fun SqlEditorField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text("SQL-запрос") },
        supportingText = { Text("Одна SQL-команда за запуск") },
        shape = EditorShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
        minLines = 1,
        maxLines = 7,
    )
}

/** Открывает SQL-консоль и показывает доступный режим работы. */
@Composable
internal fun ConsoleAction(readOnly: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.pressScale(interactionSource),
        interactionSource = interactionSource,
        shape = ActionShape,
        color = colors.primary,
        contentColor = colors.onPrimary,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.onPrimary.copy(alpha = 0.14f),
                contentColor = colors.onPrimary,
            ) {
                Text(
                    ">_",
                    Modifier.padding(horizontal = 10.dp, vertical = 7.dp).semantics {
                        hideFromAccessibility()
                    },
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("SQL-консоль", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (readOnly) "Только чтение" else "Чтение и запись",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text("›", Modifier.semantics { hideFromAccessibility() }, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/** Отображает поле формы с клавиатурой, подходящей для его значения. */
@Composable
internal fun OperationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        shape = ParameterShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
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
    OutlinedButton(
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
    val colors = MaterialTheme.colorScheme
    val border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.35f))
    if (onClick == null) {
        Surface(modifier = modifier, shape = PanelShape, color = colors.surfaceContainerHigh, content = content)
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = PanelShape,
            color = colors.surface,
            border = border,
            content = content,
        )
    }
}

/** Отмечает доступ к чтению, записи или обоим действиям. */
@Composable
internal fun AccessBadge(canWrite: Boolean, label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CutCornerShape(topEnd = 6.dp),
        color = if (canWrite) colors.tertiaryContainer else colors.secondaryContainer,
        contentColor = if (canWrite) colors.onTertiaryContainer else colors.onSecondaryContainer,
    ) {
        Text(label, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
    }
}

/** Отображает подписанный переключатель для двоичной настройки. */
@Composable
internal fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}
