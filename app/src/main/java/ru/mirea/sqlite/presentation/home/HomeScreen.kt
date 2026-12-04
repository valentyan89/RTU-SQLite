package ru.mirea.sqlite.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.mirea.sqlite.ui.kit.PrimaryAction
import ru.mirea.sqlite.ui.kit.SecondaryAction

/**
 * Стартовый экран, с которого можно открыть редактор или список примеров.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(onEditor: () -> Unit, onExamples: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("SQLite") }) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PrimaryAction("SQL-редактор", onEditor, Modifier.fillMaxWidth())
            SecondaryAction("Примеры запросов", onExamples, Modifier.fillMaxWidth())
        }
    }
}
