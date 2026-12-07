package ru.mirea.sqlite.query.domain.repository

import ru.mirea.sqlite.query.domain.model.SqlResult

/**
 * Описывает выполнение SQL-команды для слоя приложения.
 */
interface SqlRepository {
    /**
     * Выполняет одну SQL-команду и возвращает её результат.
     */
    suspend fun execute(sql: String, arguments: List<String> = emptyList()): SqlResult

    /** Выполняет чтение в изолированной копии разрешённых источников. */
    suspend fun readConsole(sql: String, sources: List<String>): SqlResult
}
