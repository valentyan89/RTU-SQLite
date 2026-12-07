package ru.mirea.sqlite.presentation.home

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
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.model.warehouseQueries
import ru.mirea.sqlite.ui.kit.AccessBadge
import ru.mirea.sqlite.ui.kit.SqlPanel

/** Показывает роли, доступные в учебном режиме. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(onSelect: (WarehouseRole) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Склад и производство") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Выберите роль", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Учебный режим. Роли переключаются без входа в аккаунт.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(WarehouseRole.entries, key = { it.name }) { role ->
                SqlPanel(modifier = Modifier.fillMaxWidth(), onClick = { onSelect(role) }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val canWrite = warehouseQueries.any { it.writes && it.isAvailableTo(role) }
                        AccessBadge(canWrite = canWrite, label = if (canWrite) "Чтение и запись" else "Только чтение")
                        Text(role.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            role.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
