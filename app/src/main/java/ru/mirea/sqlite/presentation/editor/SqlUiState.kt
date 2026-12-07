package ru.mirea.sqlite.presentation.editor

import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.model.WarehouseQuery
import ru.mirea.sqlite.query.domain.model.WarehouseRole

/** Снимок состояния выбранной роли, формы запроса и его результата. */
internal data class SqlUiState(
    val role: WarehouseRole?,
    val operation: WarehouseQuery?,
    val inputs: List<String>,
    val sql: String,
    val result: SqlResult? = null,
    val running: Boolean = false,
    val showSql: Boolean = false,
    val editedSql: String? = null,
)
