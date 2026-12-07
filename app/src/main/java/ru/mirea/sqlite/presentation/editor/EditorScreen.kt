package ru.mirea.sqlite.presentation.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.ui.kit.PrimaryAction
import ru.mirea.sqlite.ui.kit.OperationField
import ru.mirea.sqlite.ui.kit.SecondaryAction
import ru.mirea.sqlite.ui.kit.SettingToggle
import ru.mirea.sqlite.ui.kit.SqlEditorField
import ru.mirea.sqlite.ui.kit.SqlPanel

/**
 * Отображает форму операции или SQL-консоль, а также результат выполнения.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditorScreen(
    state: SqlUiState,
    model: SqlViewModel,
    onBack: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val operation = state.operation
    val canEditSql = state.role == WarehouseRole.Administrator
    val editingExample = operation != null && state.showSql && canEditSql
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text(if (operation == null) "SQL-консоль" else "Операция") },
                navigationIcon = {
                    SecondaryAction("Назад", onBack, Modifier.padding(horizontal = 8.dp))
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (operation == null) {
                if (!canEditSql) {
                    Text(
                        "Только чтение. Доступны таблицы и представления этой роли.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SqlEditorField(
                    value = state.sql,
                    onValueChange = model::edit,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(operation.title, style = MaterialTheme.typography.headlineSmall)
                SettingToggle(
                    if (canEditSql) "Редактировать SQL" else "Показать SQL",
                    state.showSql,
                    onCheckedChange = model::setSqlVisible,
                )
                if (editingExample) {
                    SqlEditorField(
                        value = state.editedSql.orEmpty(),
                        onValueChange = model::editExampleSql,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (state.showSql) {
                    SqlPanel(Modifier.fillMaxWidth()) {
                        SelectionContainer(Modifier.padding(12.dp)) {
                            Text(
                                text = operation.sql,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                    }
                }
                if (!editingExample) {
                    operation.fields.forEachIndexed { index, field ->
                        OperationField(
                            label = field.label,
                            value = state.inputs.getOrElse(index) { "" },
                            onValueChange = { model.editInput(index, it) },
                            numeric = field.positiveInteger,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            PrimaryAction(
                label = when {
                    operation == null || editingExample -> "Выполнить"
                    operation.writes -> "Сохранить"
                    else -> "Показать результат"
                },
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    focus.clearFocus()
                    model.runQuery()
                },
                enabled = !state.running && when {
                    editingExample -> !state.editedSql.isNullOrBlank()
                    operation == null -> state.sql.isNotBlank()
                    else -> true
                },
            )
            if (state.running) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Результат", style = MaterialTheme.typography.titleMedium)
            when (val result = state.result) {
                null -> ResultMessage("Здесь появится результат запроса.")
                SqlResult.Done -> ResultMessage("Команда выполнена.")
                is SqlResult.Error -> ResultMessage(result.message, isError = true)
                is SqlResult.Rows -> SqlPanel(Modifier.fillMaxWidth()) {
                    ResultTable(result, Modifier.padding(12.dp))
                }
            }
        }
    }
}

/**
 * Показывает статус выполнения или текст ошибки SQLite.
 */
@Composable
private fun ResultMessage(message: String, isError: Boolean = false) {
    SqlPanel(Modifier.fillMaxWidth()) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * Отображает столбцы и строки результата с прокруткой.
 */
@Composable
private fun ResultTable(result: SqlResult.Rows, modifier: Modifier) {
    val scroll = rememberScrollState()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (result.truncated) "Первые ${result.values.size} строк"
            else "Строк: ${result.values.size}",
            style = MaterialTheme.typography.bodySmall,
        )
        if (result.columns.isNotEmpty()) {
            Column(Modifier.horizontalScroll(scroll).width(160.dp * result.columns.size)) {
                ResultRow(result.columns, header = true)
                HorizontalDivider()
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(result.values) { row ->
                        ResultRow(row)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/**
 * Отображает ячейки одной строки таблицы одинаковой ширины.
 */
@Composable
private fun ResultRow(cells: List<String>, header: Boolean = false) {
    Row {
        cells.forEach { cell ->
            Text(
                text = cell,
                modifier = Modifier.width(160.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = if (header) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}
