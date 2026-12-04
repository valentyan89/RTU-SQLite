package ru.mirea.sqlite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import ru.mirea.sqlite.presentation.editor.EditorScreen
import ru.mirea.sqlite.presentation.editor.SqlViewModel
import ru.mirea.sqlite.presentation.examples.ExamplesScreen
import ru.mirea.sqlite.presentation.home.HomeScreen

/**
 * Управляет стеком экранов и подставляет выбранный пример в редактор.
 */
@Composable
internal fun AppNavHost(model: SqlViewModel) {
    var backStack by rememberSaveable { mutableStateOf(arrayListOf(Screen.Home)) }

    val goBack: () -> Unit = {
        if (backStack.size > 1) backStack = ArrayList(backStack.dropLast(1))
    }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        entryProvider = { screen ->
            NavEntry(screen) {
                when (screen) {
                    Screen.Home -> HomeScreen(
                        onEditor = { backStack = arrayListOf(Screen.Home, Screen.Editor) },
                        onExamples = { backStack = arrayListOf(Screen.Home, Screen.Examples) },
                    )
                    Screen.Editor -> EditorScreen(
                        model = model,
                        onBack = goBack,
                        onExamples = { backStack = arrayListOf(Screen.Home, Screen.Editor, Screen.Examples) },
                    )
                    Screen.Examples -> ExamplesScreen(
                        onBack = goBack,
                        onSelect = {
                            model.edit(it.sql)
                            backStack = arrayListOf(Screen.Home, Screen.Editor)
                        },
                    )
                }
            }
        },
    )
}

/**
 * Экраны, доступные через навигацию приложения.
 */
private enum class Screen { Home, Editor, Examples }
