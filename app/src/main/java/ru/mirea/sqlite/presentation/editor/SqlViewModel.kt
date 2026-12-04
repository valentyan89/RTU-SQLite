package ru.mirea.sqlite.presentation.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import ru.mirea.sqlite.presentation.examples.examples
import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.usecase.ExecuteSqlUseCase

/**
 * Хранит текст запроса, состояние выполнения и последний результат.
 */
@HiltViewModel
class SqlViewModel @Inject constructor(
    private val executeSql: ExecuteSqlUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    /**
     * Текст команды, который восстанавливается из сохранённого состояния.
     */
    var sql by mutableStateOf(savedStateHandle.get<String>("sql") ?: examples.first().sql)
        private set
    /**
     * Последний результат запроса или ошибка выполнения.
     */
    var result by mutableStateOf<SqlResult?>(null)
        private set
    /**
     * Признак выполнения запроса, пока повторный запуск недоступен.
     */
    var running by mutableStateOf(false)
        private set

    /**
     * Обновляет текст редактора и сохраняет его для восстановления.
     */
    fun edit(value: String) {
        sql = value
        savedStateHandle["sql"] = value
    }

    /**
     * Выполняет текущую команду и обновляет состояние экрана.
     */
    fun runQuery() {
        if (running || sql.isBlank()) return
        val query = sql
        running = true
        viewModelScope.launch {
            try {
                result = executeSql(query)
            } finally {
                running = false
            }
        }
    }
}
