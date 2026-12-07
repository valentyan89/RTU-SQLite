package ru.mirea.sqlite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import ru.mirea.sqlite.presentation.editor.EditorScreen
import ru.mirea.sqlite.presentation.editor.SqlViewModel
import ru.mirea.sqlite.presentation.examples.ExamplesScreen
import ru.mirea.sqlite.presentation.home.HomeScreen
import ru.mirea.sqlite.presentation.tables.TablesScreen

/**
 * Открывает список операций после выбора учебной роли.
 */
@Composable
internal fun AppNavHost(model: SqlViewModel) {
    var backStack by rememberSaveable { mutableStateOf(arrayListOf(Screen.Home)) }
    val uiState by model.uiState.collectAsStateWithLifecycle()

    val goBack: () -> Unit = {
        if (backStack.size > 1) backStack = ArrayList(backStack.dropLast(1))
    }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        entryProvider = { screen ->
            NavEntry(screen) {
                val state = uiState
                val role = state.role
                when (screen) {
                    Screen.Home -> HomeScreen(onSelect = {
                        model.selectRole(it)
                        backStack = arrayListOf(Screen.Home, Screen.Operations)
                    })
                    Screen.Operations -> if (role != null) {
                        ExamplesScreen(
                            role = role,
                            onBack = goBack,
                            onSelect = {
                                model.selectOperation(it)
                                backStack = arrayListOf(Screen.Home, Screen.Operations, Screen.Editor)
                            },
                            onConsole = {
                                model.selectOperation(null)
                                backStack = arrayListOf(Screen.Home, Screen.Operations, Screen.Editor)
                            },
                            onTables = {
                                backStack = arrayListOf(Screen.Home, Screen.Operations, Screen.Tables)
                            },
                        )
                    } else Unit
                    Screen.Tables -> if (role != null) {
                        TablesScreen(role, goBack) { table ->
                            model.selectOperation(table)
                            backStack = arrayListOf(Screen.Home, Screen.Operations, Screen.Tables, Screen.Table)
                        }
                    } else Unit
                    Screen.Table -> if (role != null && state.operation != null) {
                        LaunchedEffect(state.operation.id, state.running) {
                            if (state.result == null && !state.running) model.runQuery()
                        }
                        EditorScreen(state = state, model = model, onBack = goBack)
                    } else Unit
                    Screen.Editor -> if (role != null) {
                        EditorScreen(state = state, model = model, onBack = goBack)
                    } else Unit
                }
            }
        },
    )
}

/** Экраны выбора роли, операций и выполнения запроса. */
private enum class Screen { Home, Operations, Editor, Tables, Table }
