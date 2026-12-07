package ru.mirea.sqlite.presentation.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.mirea.sqlite.query.domain.model.WarehouseQuery
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.model.warehouseQueries
import ru.mirea.sqlite.query.domain.model.warehouseTables
import ru.mirea.sqlite.query.domain.usecase.ExecuteSqlUseCase

/** Управляет состоянием формы и выполняет запросы от имени выбранной учебной роли. */
@HiltViewModel
class SqlViewModel @Inject constructor(
    private val executeSql: ExecuteSqlUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(restoreState())
    internal val uiState: StateFlow<SqlUiState> = _uiState.asStateFlow()

    private var screenRevision = 0

    /** Начинает работу от имени выбранной роли и очищает предыдущую форму. */
    fun selectRole(value: WarehouseRole) {
        savedStateHandle["role"] = value.name
        changeOperation(operation = null, role = value, sql = warehouseQueries.first().sql)
    }

    /** Открывает форму операции либо консоль администратора базы. */
    fun selectOperation(value: WarehouseQuery?) {
        val state = _uiState.value
        changeOperation(value, state.role, state.sql)
    }

    /** Показывает шаблон запроса или открывает его редактирование для администратора. */
    fun setSqlVisible(visible: Boolean) {
        _uiState.update { state ->
            val editedSql = if (visible && state.role == WarehouseRole.Administrator) {
                state.editedSql ?: state.operation?.let { operation ->
                    var next = 0
                    Regex("""\?(\d*)""").replace(operation.sql) { marker ->
                        val index = marker.groupValues[1].toIntOrNull()?.minus(1) ?: next
                        next = maxOf(next, index + 1)
                        val input = state.inputs.getOrElse(index) { "" }
                        "'${input.replace("'", "''")}'"
                    }
                }
            } else {
                state.editedSql
            }
            state.copy(showSql = visible, editedSql = editedSql, result = null)
        }
    }

    /** Обновляет текст редактируемого примера. */
    fun editExampleSql(value: String) {
        _uiState.update { state ->
            if (state.role == WarehouseRole.Administrator && state.showSql && state.operation != null) {
                state.copy(editedSql = value)
            } else state
        }
    }

    /** Сохраняет введённое значение поля формы. */
    fun editInput(index: Int, value: String) {
        val fields = _uiState.value.inputs
        if (index !in fields.indices) return
        val inputs = fields.mapIndexed { fieldIndex, field ->
            if (fieldIndex == index) value else field
        }
        savedStateHandle["inputs"] = ArrayList(inputs)
        _uiState.update { it.copy(inputs = inputs, editedSql = null) }
    }

    /** Сохраняет текст команды в SQL-консоли. */
    fun edit(value: String) {
        savedStateHandle["sql"] = value
        _uiState.update { it.copy(sql = value) }
    }

    /** Запускает команду с текущими правами и сохраняет результат для открытой формы. */
    fun runQuery() {
        val state = _uiState.value
        val role = state.role ?: return
        val operation = state.operation
        val consoleSql = if (operation == null) state.sql
        else state.editedSql?.takeIf { state.showSql && role == WarehouseRole.Administrator }
        if (state.running || consoleSql?.isBlank() == true) return
        val revision = screenRevision
        _uiState.update { it.copy(running = true) }
        viewModelScope.launch {
            try {
                val response = if (consoleSql != null) executeSql.executeConsole(role, consoleSql)
                else executeSql.executeOperation(role, checkNotNull(operation).id, state.inputs)
                if (screenRevision == revision) _uiState.update { it.copy(result = response) }
            } finally {
                _uiState.update { it.copy(running = false) }
            }
        }
    }

    /** Обновляет форму одним снимком состояния при переходе к другой операции. */
    private fun changeOperation(operation: WarehouseQuery?, role: WarehouseRole?, sql: String) {
        val inputs = operation?.fields.orEmpty().map { it.initialValue }
        savedStateHandle["operation"] = operation?.id
        savedStateHandle["inputs"] = ArrayList(inputs)
        savedStateHandle["sql"] = sql
        screenRevision++
        _uiState.update {
            it.copy(
                role = role, operation = operation, inputs = inputs, sql = sql,
                result = null, showSql = false, editedSql = null,
            )
        }
    }

    /** Восстанавливает роль, операцию и черновик после пересоздания процесса. */
    private fun restoreState(): SqlUiState {
        val roleName = savedStateHandle.get<String>("role")
        val role = WarehouseRole.entries.firstOrNull { it.name == roleName }
        val operationId = savedStateHandle.get<String>("operation")
        val operation = (warehouseQueries + warehouseTables).firstOrNull {
            role != null && it.id == operationId && it.isAvailableTo(role)
        }
        val fields = operation?.fields.orEmpty()
        val inputs = savedStateHandle.get<ArrayList<String>>("inputs")
            ?.takeIf { it.size == fields.size }
            ?.toList()
            ?: fields.map { it.initialValue }
        return SqlUiState(
            role = role,
            operation = operation,
            inputs = inputs,
            sql = savedStateHandle.get<String>("sql") ?: warehouseQueries.first().sql,
        )
    }
}
