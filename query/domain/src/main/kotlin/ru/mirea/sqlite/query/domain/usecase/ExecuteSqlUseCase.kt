package ru.mirea.sqlite.query.domain.usecase

import ru.mirea.sqlite.query.domain.repository.SqlRepository

/**
 * Предоставляет сценарий выполнения SQL-команды из редактора.
 */
class ExecuteSqlUseCase(private val repository: SqlRepository) {
    /**
     * Передаёт SQL-команду репозиторию и возвращает результат.
     */
    suspend operator fun invoke(sql: String) = repository.execute(sql)
}
