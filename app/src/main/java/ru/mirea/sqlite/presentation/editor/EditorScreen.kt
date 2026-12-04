package ru.mirea.sqlite.presentation.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.ui.kit.PrimaryAction
import ru.mirea.sqlite.ui.kit.SecondaryAction
import ru.mirea.sqlite.ui.kit.SqlEditorField
import ru.mirea.sqlite.ui.kit.SqlPanel

/**
 * Отображает SQL-редактор, кнопку запуска и результат запроса.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditorScreen(
    model: SqlViewModel,
    onBack: () -> Unit,
    onExamples: () -> Unit,
) {
    val focus = LocalFocusManager.current
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("SQL-редактор", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    SecondaryAction("Назад", onBack, Modifier.padding(horizontal = 8.dp))
                },
                actions = {
                    SecondaryAction("Примеры", onExamples, Modifier.padding(end = 16.dp))
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SqlEditorField(
                value = model.sql,
                onValueChange = model::edit,
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryAction(
                label = "Выполнить",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    focus.clearFocus()
                    model.runQuery()
                },
                enabled = !model.running && model.sql.isNotBlank(),
            )
            if (model.running) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Результат", style = MaterialTheme.typography.titleMedium)
            when (val result = model.result) {
                null -> ResultMessage("Здесь появится результат запроса.")
                SqlResult.Done -> ResultMessage("Команда выполнена.")
                is SqlResult.Error -> ResultMessage(result.message, isError = true)
                is SqlResult.Rows -> SqlPanel(Modifier.weight(1f).fillMaxWidth()) {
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
                LazyColumn {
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
