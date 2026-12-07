package ru.mirea.sqlite.query.domain.usecase

import ru.mirea.sqlite.query.domain.model.SqlResult
import ru.mirea.sqlite.query.domain.model.WarehouseRole
import ru.mirea.sqlite.query.domain.model.warehouseQueries
import ru.mirea.sqlite.query.domain.model.warehouseTables
import ru.mirea.sqlite.query.domain.repository.SqlRepository

/**
 * Предоставляет сценарий выполнения SQL-команды из редактора.
 */
class ExecuteSqlUseCase(private val repository: SqlRepository) {
    /** Выбирает режим консоли и источники данных по правам роли. */
    suspend fun executeConsole(role: WarehouseRole, sql: String): SqlResult =
        if (role == WarehouseRole.Administrator) repository.execute(sql)
        else repository.readConsole(sql, role.consoleSources())

    /** Проверяет доступ и передаёт значения полей как параметры запроса. */
    suspend fun executeOperation(role: WarehouseRole, id: String, values: List<String>): SqlResult {
        val query = (warehouseQueries + warehouseTables).firstOrNull { it.id == id && it.isAvailableTo(role) }
            ?: return SqlResult.Error("Операция недоступна для выбранной роли.")
        if (query.fields.size != values.size) return SqlResult.Error("Заполните все поля.")
        val arguments = values.map(String::trim)
        for ((field, value) in query.fields.zip(arguments)) {
            if (value.isBlank()) return SqlResult.Error("Заполните поле «${field.label}».")
            if (field.positiveInteger && (value.toLongOrNull() ?: 0L) <= 0L) {
                return SqlResult.Error("Поле «${field.label}» должно содержать положительное целое число.")
            }
        }
        return repository.execute(query.sql, arguments)
    }
}
