package ru.mirea.sqlite.query.domain.repository

import ru.mirea.sqlite.query.domain.model.SqlResult

/**
 * Описывает выполнение SQL-команды для слоя приложения.
 */
interface SqlRepository {
    /**
     * Выполняет одну SQL-команду и возвращает её результат.
     */
    suspend fun execute(sql: String): SqlResult
}
