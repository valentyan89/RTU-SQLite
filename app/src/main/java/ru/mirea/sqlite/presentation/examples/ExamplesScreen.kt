package ru.mirea.sqlite.presentation.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.query.domain.model.WarehouseQuery
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.model.warehouseQueries
import ru.mirea.sqlite.ui.kit.AccessBadge
import ru.mirea.sqlite.ui.kit.ConsoleAction
import ru.mirea.sqlite.ui.kit.SecondaryAction
import ru.mirea.sqlite.ui.kit.SqlPanel

/** Показывает только те формы и отчёты, которые доступны выбранной роли. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExamplesScreen(
    role: WarehouseRole,
    onBack: () -> Unit,
    onSelect: (WarehouseQuery) -> Unit,
    onConsole: () -> Unit,
    onTables: () -> Unit,
) {
    val (writes, reads) = warehouseQueries.filter { it.isAvailableTo(role) }.partition { it.writes }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Операции") },
                navigationIcon = { SecondaryAction("Роли", onBack, Modifier.padding(horizontal = 8.dp)) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text(role.title, style = MaterialTheme.typography.headlineSmall) }
            item {
                ConsoleAction(
                    readOnly = role != WarehouseRole.Administrator,
                    onClick = onConsole,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                SecondaryAction("Исходные таблицы", onTables, Modifier.fillMaxWidth())
            }
            if (writes.isNotEmpty()) {
                item { Text("Запись", style = MaterialTheme.typography.titleMedium) }
                items(writes, key = { it.id }) { OperationCard(it, onSelect) }
            }
            item { Text("Чтение", style = MaterialTheme.typography.titleMedium) }
            items(reads, key = { it.id }) { OperationCard(it, onSelect) }
        }
    }
}

/** Открывает карточку выбранного отчёта или формы. */
@Composable
private fun OperationCard(query: WarehouseQuery, onSelect: (WarehouseQuery) -> Unit) {
    SqlPanel(modifier = Modifier.fillMaxWidth(), onClick = { onSelect(query) }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val canWrite = query.writes
            AccessBadge(canWrite = canWrite, label = if (canWrite) "Запись" else "Чтение")
            Text(query.title, style = MaterialTheme.typography.titleMedium)
        }
    }
}
