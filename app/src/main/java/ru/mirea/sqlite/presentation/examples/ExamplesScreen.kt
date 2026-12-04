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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.ui.kit.SecondaryAction
import ru.mirea.sqlite.ui.kit.SqlPanel

/**
 * Показывает список запросов, которые можно подставить в редактор.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExamplesScreen(onBack: () -> Unit, onSelect: (SqlExample) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Примеры запросов") },
                navigationIcon = {
                    SecondaryAction("Назад", onBack, Modifier.padding(horizontal = 8.dp))
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(examples) { example ->
                SqlPanel(modifier = Modifier.fillMaxWidth(), onClick = { onSelect(example) }) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(example.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = example.sql,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
