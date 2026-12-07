package ru.mirea.sqlite.presentation.tables

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.query.domain.model.WarehouseQuery
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.model.warehouseTables
import ru.mirea.sqlite.ui.kit.SecondaryAction
import ru.mirea.sqlite.ui.kit.SqlPanel

/** Показывает названия доступных исходных таблиц и открывает выбранную. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TablesScreen(role: WarehouseRole, onBack: () -> Unit, onSelect: (WarehouseQuery) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Исходные таблицы") },
                navigationIcon = { SecondaryAction("Назад", onBack, Modifier.padding(horizontal = 8.dp)) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(warehouseTables.filter { it.isAvailableTo(role) }, key = { it.id }) { table ->
                SqlPanel(modifier = Modifier.fillMaxWidth(), onClick = { onSelect(table) }) {
                    Text(
                        text = table.title,
                        modifier = Modifier.padding(16.dp),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}
